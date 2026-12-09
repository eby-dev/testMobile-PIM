<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\User;
use App\Models\Visit;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\ValidationException;

class VisitController extends Controller
{
    private const DETAILS = ['customer', 'products', 'competitorProducts'];

    public function index(Request $request): JsonResponse
    {
        return response()->json($request->user()->visits()->with(self::DETAILS)->latest('check_in_at')->paginate(20));
    }

    public function active(Request $request): JsonResponse
    {
        $visit = $request->user()->visits()->where('status', 'active')->with(self::DETAILS)->first();

        return response()->json(['data' => $visit]);
    }

    public function show(Request $request, Visit $visit): JsonResponse
    {
        $this->ensureOwner($request, $visit);

        return response()->json(['data' => $visit->load(self::DETAILS)]);
    }

    public function checkIn(Request $request): JsonResponse
    {
        $data = $request->validate([
            'customer_id' => ['required', 'integer', 'exists:customers,id'],
            'latitude' => ['required', 'numeric', 'between:-90,90'],
            'longitude' => ['required', 'numeric', 'between:-180,180'],
        ]);

        $visit = DB::transaction(function () use ($request, $data): Visit {
            /** @var User $user */
            $user = User::query()->lockForUpdate()->findOrFail($request->user()->id);
            if ($user->visits()->where('status', 'active')->exists()) {
                throw ValidationException::withMessages(['visit' => ['Selesaikan atau batalkan kunjungan aktif terlebih dahulu.']]);
            }

            $alreadyVisited = $user->visits()
                ->where('customer_id', $data['customer_id'])
                ->whereIn('status', ['active', 'completed'])
                ->whereDate('check_in_at', now()->toDateString())
                ->exists();
            if ($alreadyVisited) {
                throw ValidationException::withMessages(['customer_id' => ['Customer ini sudah dikunjungi hari ini.']]);
            }

            return $user->visits()->create([
                'customer_id' => $data['customer_id'],
                'status' => 'active',
                'check_in_at' => now(),
                'check_in_latitude' => $data['latitude'],
                'check_in_longitude' => $data['longitude'],
            ]);
        });

        return response()->json(['message' => 'Check-in berhasil.', 'data' => $visit->load(self::DETAILS)], 201);
    }

    public function saveProducts(Request $request, Visit $visit): JsonResponse
    {
        $this->ensureOwner($request, $visit);
        $data = $request->validate([
            'competitor_confirmed' => ['sometimes', 'boolean'],
            'competitor_products' => ['sometimes', 'array'],
            'competitor_products.*' => ['required', 'string', 'max:255'],
            'pim_confirmed' => ['sometimes', 'boolean'],
            'product_ids' => ['sometimes', 'array'],
            'product_ids.*' => ['integer', 'distinct', 'exists:products,id'],
        ]);
        if ($visit->status !== 'active') {
            throw ValidationException::withMessages(['visit' => ['Informasi produk hanya dapat diubah pada kunjungan aktif.']]);
        }

        DB::transaction(function () use ($visit, $data): void {
            $visit = Visit::query()->lockForUpdate()->findOrFail($visit->id);
            if ($visit->status !== 'active') {
                throw ValidationException::withMessages(['visit' => ['Informasi produk hanya dapat diubah pada kunjungan aktif.']]);
            }
            foreach (['competitor_confirmed', 'pim_confirmed'] as $field) {
                if (array_key_exists($field, $data)) {
                    $visit->{$field} = $data[$field];
                }
            }
            $visit->save();

            if (array_key_exists('product_ids', $data)) {
                $visit->products()->sync($data['product_ids']);
            }
            if (array_key_exists('competitor_products', $data)) {
                $visit->competitorProducts()->delete();
                $names = collect($data['competitor_products'])->map(fn (string $name) => trim($name))->filter()->unique()->values();
                foreach ($names as $name) {
                    $visit->competitorProducts()->create(['product_name' => $name]);
                }
            }
        });

        return response()->json(['message' => 'Informasi produk berhasil disimpan.', 'data' => $visit->fresh()->load(self::DETAILS)]);
    }

    public function checkOut(Request $request, Visit $visit): JsonResponse
    {
        $this->ensureOwner($request, $visit);
        $data = $request->validate([
            'latitude' => ['required', 'numeric', 'between:-90,90'],
            'longitude' => ['required', 'numeric', 'between:-180,180'],
        ]);

        return DB::transaction(function () use ($visit, $data): JsonResponse {
            $visit = Visit::query()->lockForUpdate()->findOrFail($visit->id);
            if ($visit->status !== 'active') {
                throw ValidationException::withMessages(['visit' => ['Kunjungan ini tidak lagi aktif.']]);
            }
            if (! $visit->competitor_confirmed || ! $visit->pim_confirmed) {
                throw ValidationException::withMessages(['products' => ['Konfirmasi produk kompetitor dan PIM/Helmigs sebelum check-out.']]);
            }

            $visit->update([
                'status' => 'completed', 'check_out_at' => now(),
                'check_out_latitude' => $data['latitude'], 'check_out_longitude' => $data['longitude'],
            ]);

            return response()->json(['message' => 'Check-out berhasil.', 'data' => $visit->load(self::DETAILS)]);
        });
    }

    public function cancel(Request $request, Visit $visit): JsonResponse
    {
        $this->ensureOwner($request, $visit);
        $data = $request->validate(['reason' => ['required', 'string', 'max:1000']]);

        return DB::transaction(function () use ($visit, $data): JsonResponse {
            $visit = Visit::query()->lockForUpdate()->findOrFail($visit->id);
            if ($visit->status !== 'active') {
                throw ValidationException::withMessages(['visit' => ['Hanya kunjungan aktif yang dapat dibatalkan.']]);
            }
            $visit->update(['status' => 'cancelled', 'cancellation_reason' => trim($data['reason'])]);

            return response()->json(['message' => 'Kunjungan berhasil dibatalkan.', 'data' => $visit->load(self::DETAILS)]);
        });
    }

    private function ensureOwner(Request $request, Visit $visit): void
    {
        abort_unless($visit->user_id === $request->user()->id, 404);
    }
}
