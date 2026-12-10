<?php

namespace App\Http\Controllers;

use App\Http\Middleware\EnsureDashboardAdmin;
use App\Models\Customer;
use App\Models\Product;
use App\Models\User;
use App\Models\Visit;
use Illuminate\Database\Eloquent\Builder;
use Illuminate\Http\Request;
use Illuminate\View\View;

class DashboardController extends Controller
{
    public function index(): View
    {
        $salesPeople = User::query()
            ->where('email', '!=', EnsureDashboardAdmin::EMAIL)
            ->withCount('visits')
            ->orderByDesc('visits_count')
            ->limit(5)
            ->get();

        return view('dashboard.index', [
            'customerCount' => Customer::count(),
            'productCount' => Product::count(),
            'visitCount' => Visit::count(),
            'salesCount' => User::whereHas('visits')->count(),
            'activeVisitCount' => Visit::where('status', 'active')->count(),
            'recentVisits' => Visit::with(['customer', 'user'])->latest('check_in_at')->limit(8)->get(),
            'salesPeople' => $salesPeople,
        ]);
    }

    public function customers(Request $request): View
    {
        $search = trim((string) $request->query('q', ''));
        $customers = Customer::query()
            ->with('creator')
            ->withCount('visits')
            ->when($search !== '', function (Builder $query) use ($search): void {
                $query->where(function (Builder $query) use ($search): void {
                    $query->where('name', 'like', "%{$search}%")
                        ->orWhere('city', 'like', "%{$search}%")
                        ->orWhere('contact_person', 'like', "%{$search}%");
                });
            })
            ->orderBy('name')
            ->paginate(15)
            ->withQueryString();

        return view('dashboard.customers', compact('customers', 'search'));
    }

    public function products(Request $request): View
    {
        $search = trim((string) $request->query('q', ''));
        $products = Product::query()
            ->when($search !== '', function (Builder $query) use ($search): void {
                $query->where('item_code', 'like', "%{$search}%")
                    ->orWhere('description', 'like', "%{$search}%");
            })
            ->orderBy('item_code')
            ->paginate(20)
            ->withQueryString();

        return view('dashboard.products', compact('products', 'search'));
    }

    public function visits(Request $request): View
    {
        $search = trim((string) $request->query('q', ''));
        $status = (string) $request->query('status', '');
        $visits = Visit::query()
            ->with(['customer', 'user'])
            ->when(in_array($status, ['active', 'completed', 'cancelled'], true), fn (Builder $query) => $query->where('status', $status))
            ->when($search !== '', function (Builder $query) use ($search): void {
                $query->where(function (Builder $query) use ($search): void {
                    $query->whereHas('customer', fn (Builder $customerQuery) => $customerQuery->where('name', 'like', "%{$search}%"))
                        ->orWhereHas('user', fn (Builder $userQuery) => $userQuery->where('name', 'like', "%{$search}%"));
                });
            })
            ->latest('check_in_at')
            ->paginate(15)
            ->withQueryString();

        return view('dashboard.visits', compact('visits', 'search', 'status'));
    }

    public function showVisit(Visit $visit): View
    {
        $visit->load(['customer', 'user', 'products', 'competitorProducts']);

        return view('dashboard.visit-show', compact('visit'));
    }
}
