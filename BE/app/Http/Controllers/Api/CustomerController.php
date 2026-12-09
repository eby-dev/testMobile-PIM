<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Customer;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;

class CustomerController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $customers = Customer::query()
            ->when($request->filled('search'), fn ($query) => $query->where('name', 'like', '%'.$request->string('search').'%'))
            ->orderBy('name')
            ->paginate(20);

        return response()->json($customers);
    }

    public function store(Request $request): JsonResponse
    {
        $data = $this->validatedData($request, false);
        if ($request->hasFile('photo')) {
            $data['photo_path'] = $request->file('photo')->store('customers', 'public');
        }
        $data['created_by'] = $request->user()->id;

        $customer = Customer::create($data);

        return response()->json([
            'message' => 'Customer berhasil ditambahkan.',
            'possible_duplicate' => $this->possibleDuplicate($customer),
            'data' => $customer,
        ], 201);
    }

    public function show(Customer $customer): JsonResponse
    {
        return response()->json(['data' => $customer]);
    }

    public function update(Request $request, Customer $customer): JsonResponse
    {
        $data = $this->validatedData($request, true);
        if ($request->hasFile('photo')) {
            if ($customer->photo_path) {
                Storage::disk('public')->delete($customer->photo_path);
            }
            $data['photo_path'] = $request->file('photo')->store('customers', 'public');
        }
        $customer->update($data);

        return response()->json([
            'message' => 'Customer berhasil diperbarui.',
            'possible_duplicate' => $this->possibleDuplicate($customer),
            'data' => $customer->refresh(),
        ]);
    }

    private function validatedData(Request $request, bool $partial): array
    {
        $data = $request->validate([
            'name' => $partial ? ['sometimes', 'required', 'string', 'max:255'] : ['required', 'string', 'max:255'],
            'address' => $partial ? ['sometimes', 'required', 'string', 'max:2000'] : ['required', 'string', 'max:2000'],
            'city' => $partial ? ['sometimes', 'required', 'string', 'max:150'] : ['required', 'string', 'max:150'],
            'contact_person' => $partial ? ['sometimes', 'required', 'string', 'max:255'] : ['required', 'string', 'max:255'],
            'photo' => [$partial ? 'sometimes' : 'nullable', 'image', 'max:5120'],
        ]);
        unset($data['photo']);

        return $data;
    }

    private function possibleDuplicate(Customer $customer): bool
    {
        return Customer::query()
            ->where('id', '<>', $customer->id)
            ->whereRaw('LOWER(name) = ?', [mb_strtolower($customer->name)])
            ->whereRaw('LOWER(city) = ?', [mb_strtolower($customer->city)])
            ->exists();
    }
}
