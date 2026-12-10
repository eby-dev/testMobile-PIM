<!doctype html>
<html lang="id">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>@yield('title', 'Dashboard') · PIM Sales Visit</title>
    <style>
        :root { font-family: Arial, Helvetica, sans-serif; color: #252525; background: #f5f5f5; font-synthesis: none; }
        * { box-sizing: border-box; }
        body { margin: 0; }
        a { color: #b50d07; text-decoration: none; }
        a:hover { text-decoration: underline; }
        .topbar { background: #fff; border-bottom: 1px solid #e5e7eb; }
        .topbar-inner { max-width: 1180px; min-height: 62px; margin: auto; padding: 0 22px; display: flex; align-items: center; justify-content: space-between; gap: 20px; }
        .brand { color: #b50d07; font-size: 18px; font-weight: 700; white-space: nowrap; }
        nav { display: flex; gap: 22px; flex: 1; padding-left: 24px; }
        nav a { color: #555; font-size: 14px; }
        nav a.active { color: #b50d07; font-weight: 700; }
        .userbar { display: flex; align-items: center; gap: 14px; color: #666; font-size: 13px; }
        .logout { border: 0; background: none; color: #b50d07; font: inherit; cursor: pointer; padding: 0; }
        main { max-width: 1180px; margin: 0 auto; padding: 28px 22px 50px; }
        h1 { margin: 0 0 6px; font-size: 25px; }
        h2 { margin: 0 0 16px; font-size: 17px; }
        .muted, .subtitle { color: #6b7280; }
        .subtitle { margin: 0 0 22px; font-size: 14px; }
        .grid { display: grid; gap: 16px; }
        .stats { grid-template-columns: repeat(5, minmax(0, 1fr)); margin: 22px 0; }
        .two-col { grid-template-columns: minmax(0, 1.7fr) minmax(240px, 1fr); align-items: start; }
        .card { background: #fff; border: 1px solid #e5e7eb; border-radius: 7px; padding: 18px; }
        .stat-label { color: #6b7280; font-size: 13px; }
        .stat-value { margin-top: 9px; font-size: 27px; font-weight: 700; }
        .toolbar { display: flex; justify-content: space-between; align-items: center; gap: 16px; margin: 20px 0 12px; }
        .search { display: flex; gap: 8px; }
        input, select { border: 1px solid #d1d5db; border-radius: 5px; padding: 9px 10px; font: inherit; background: #fff; }
        input { min-width: 230px; }
        button, .button { border: 0; border-radius: 5px; background: #b50d07; color: white; padding: 9px 13px; font: inherit; cursor: pointer; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { text-align: left; padding: 12px 10px; border-bottom: 1px solid #eceff1; vertical-align: top; }
        th { color: #6b7280; font-size: 12px; font-weight: 600; white-space: nowrap; }
        tr:last-child td { border-bottom: 0; }
        .table-wrap { overflow-x: auto; }
        .badge { display: inline-block; padding: 4px 8px; border-radius: 12px; background: #f3f4f6; color: #4b5563; font-size: 12px; }
        .badge.active { background: #fff3cd; color: #805b00; }
        .badge.completed { background: #e8f5e9; color: #246b2a; }
        .badge.cancelled { background: #fee2e2; color: #991b1b; }
        .list { list-style: none; padding: 0; margin: 0; }
        .list li { display: flex; justify-content: space-between; gap: 12px; padding: 11px 0; border-bottom: 1px solid #eceff1; font-size: 14px; }
        .list li:last-child { border-bottom: 0; }
        .detail-grid { display: grid; grid-template-columns: 170px 1fr; gap: 10px 16px; font-size: 14px; }
        .detail-grid dt { color: #6b7280; }
        .detail-grid dd { margin: 0; overflow-wrap: anywhere; }
        .pagination { margin-top: 16px; }
        .pagination nav { padding: 0; justify-content: space-between; }
        .empty { color: #6b7280; text-align: center; padding: 28px 10px; }
        .photo { width: 42px; height: 42px; border-radius: 50%; object-fit: cover; background: #eee; }
        .login-page { min-height: 100vh; display: grid; place-items: center; padding: 20px; }
        .login-card { width: min(100%, 380px); background: white; padding: 26px; border: 1px solid #e5e7eb; border-radius: 8px; }
        .login-card label { display: block; margin: 15px 0 6px; font-size: 14px; }
        .login-card input { width: 100%; }
        .login-card button { width: 100%; margin-top: 18px; }
        .error { color: #b91c1c; font-size: 13px; margin-top: 5px; }
        @media (max-width: 850px) { .stats { grid-template-columns: repeat(2, 1fr); } .two-col { grid-template-columns: 1fr; } .topbar-inner { flex-wrap: wrap; padding-top: 12px; padding-bottom: 12px; } nav { order: 3; flex-basis: 100%; padding: 4px 0 0; overflow-x: auto; } }
        @media (max-width: 520px) { main { padding: 22px 14px 36px; } .topbar-inner { padding-left: 14px; padding-right: 14px; } .stats { gap: 10px; } .card { padding: 14px; } .toolbar { align-items: stretch; flex-direction: column; } .search { width: 100%; } input { min-width: 0; width: 100%; } .userbar { margin-left: auto; } .detail-grid { grid-template-columns: 1fr; gap: 4px; } .detail-grid dd { margin-bottom: 10px; } }
    </style>
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <a class="brand" href="{{ route('dashboard.index') }}">PIM Sales Visit</a>
        <nav>
            <a class="{{ request()->routeIs('dashboard.index') ? 'active' : '' }}" href="{{ route('dashboard.index') }}">Ringkasan</a>
            <a class="{{ request()->routeIs('dashboard.customers') ? 'active' : '' }}" href="{{ route('dashboard.customers') }}">Customer</a>
            <a class="{{ request()->routeIs('dashboard.products') ? 'active' : '' }}" href="{{ route('dashboard.products') }}">Produk PIM</a>
            <a class="{{ request()->routeIs('dashboard.visits*') ? 'active' : '' }}" href="{{ route('dashboard.visits') }}">Kunjungan</a>
        </nav>
        <div class="userbar">
            <span>{{ auth()->user()->name }}</span>
            <form method="post" action="{{ route('logout') }}">@csrf<button class="logout" type="submit">Keluar</button></form>
        </div>
    </div>
</header>
<main>
    @yield('content')
</main>
</body>
</html>
