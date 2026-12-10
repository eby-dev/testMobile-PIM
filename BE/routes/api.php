<?php

use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\CustomerController;
use App\Http\Controllers\Api\ProductController;
use App\Http\Controllers\Api\VisitController;
use App\Http\Middleware\PreventAdminMobileAccess;
use Illuminate\Support\Facades\Route;

Route::post('/login', [AuthController::class, 'login']);

Route::middleware(['auth:sanctum', PreventAdminMobileAccess::class])->group(function (): void {
    Route::post('/logout', [AuthController::class, 'logout']);
    Route::apiResource('customers', CustomerController::class)->only(['index', 'store', 'show', 'update']);
    Route::get('/products', [ProductController::class, 'index']);
    Route::get('/visits', [VisitController::class, 'index']);
    Route::get('/visits/active', [VisitController::class, 'active']);
    Route::get('/visits/{visit}', [VisitController::class, 'show']);
    Route::post('/visits/check-in', [VisitController::class, 'checkIn']);
    Route::put('/visits/{visit}/products', [VisitController::class, 'saveProducts']);
    Route::post('/visits/{visit}/check-out', [VisitController::class, 'checkOut']);
    Route::post('/visits/{visit}/cancel', [VisitController::class, 'cancel']);
});
