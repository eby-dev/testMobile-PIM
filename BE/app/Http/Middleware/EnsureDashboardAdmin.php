<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

class EnsureDashboardAdmin
{
    public const EMAIL = 'admin@pim.test';

    public function handle(Request $request, Closure $next): Response
    {
        abort_unless($request->user()?->email === self::EMAIL, 403);

        return $next($request);
    }
}
