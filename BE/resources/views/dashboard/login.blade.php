<!doctype html>
<html lang="id">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Masuk · PIM Sales Visit</title>
    <style>
        * { box-sizing: border-box; } body { margin: 0; background: #f5f5f5; color: #252525; font: 15px Arial, Helvetica, sans-serif; }
        .page { min-height: 100vh; display: grid; place-items: center; padding: 20px; }
        .card { width: min(100%, 380px); padding: 26px; background: white; border: 1px solid #e5e7eb; border-radius: 8px; }
        h1 { margin: 0 0 6px; font-size: 22px; } p { margin: 0 0 20px; color: #6b7280; font-size: 14px; }
        label { display: block; margin: 15px 0 6px; font-size: 14px; } input { width: 100%; padding: 10px; border: 1px solid #d1d5db; border-radius: 5px; font: inherit; }
        button { width: 100%; margin-top: 18px; padding: 10px; border: 0; border-radius: 5px; background: #D40F07; color: white; font: inherit; cursor: pointer; }
        .error { color: #b91c1c; font-size: 13px; margin-top: 5px; }
    </style>
</head>
<body><div class="page"><div class="card">
    <h1>PIM Sales Visit</h1><p>Masuk untuk melihat data aplikasi.</p>
    <p style="margin-top:-10px">Akun demo: <strong>admin@pim.test</strong> / <strong>admin</strong></p>
    <form method="post" action="{{ route('login.submit') }}">
        @csrf
        <label for="email">Email</label>
        <input id="email" name="email" type="email" value="{{ old('email') }}" autocomplete="username" required autofocus>
        @error('email')<div class="error">{{ $message }}</div>@enderror
        <label for="password">Password</label>
        <input id="password" name="password" type="password" autocomplete="current-password" required>
        @error('password')<div class="error">{{ $message }}</div>@enderror
        <button type="submit">Masuk</button>
    </form>
</div></div></body>
</html>
