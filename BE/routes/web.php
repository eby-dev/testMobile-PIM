<?php

use App\Http\Controllers\DashboardAuthController;
use App\Http\Controllers\DashboardController;
use App\Http\Middleware\EnsureDashboardAdmin;
use Illuminate\Support\Facades\Route;

Route::redirect('/', '/dashboard');
Route::get('/login', [DashboardAuthController::class, 'show'])->name('login');
Route::post('/login', [DashboardAuthController::class, 'login'])->name('login.submit');
Route::post('/logout', [DashboardAuthController::class, 'logout'])->middleware('auth')->name('logout');

Route::middleware(['auth', EnsureDashboardAdmin::class])->prefix('dashboard')->name('dashboard.')->group(function (): void {
    Route::get('/', [DashboardController::class, 'index'])->name('index');
    Route::get('/customers', [DashboardController::class, 'customers'])->name('customers');
    Route::get('/products', [DashboardController::class, 'products'])->name('products');
    Route::get('/visits', [DashboardController::class, 'visits'])->name('visits');
    Route::get('/visits/{visit}', [DashboardController::class, 'showVisit'])->name('visits.show');
});
