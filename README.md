# PIM Sales Visit

Aplikasi mobile untuk mengelola customer dan mencatat kunjungan sales. Mobile memakai API Laravel; data aplikasi disimpan di MySQL.

## Isi project

- `BE/` — Laravel REST API, halaman Web admin, autentikasi Sanctum, dan database.
- `Android/` — aplikasi native Kotlin dengan MVVM dan Material Design 3.
- `BE/API.md` — endpoint, payload, dan aturan API.

## Menjalankan backend

1. Buat database MySQL, lalu salin `BE/.env.example` menjadi `BE/.env`.
2. Atur `DB_*`, `APP_URL`, dan `APP_TIMEZONE=Asia/Jakarta` di `.env`. Untuk akses melalui tunnel gunakan URL HTTPS publik, misalnya `https://pim.ahmadabuhasan.com`.
3. Dari folder `BE/`, jalankan:

   ```bash
   composer install
   php artisan key:generate
   php artisan migrate --seed
   php artisan storage:link
   php artisan serve --host=0.0.0.0
   ```

| Pengguna | Email | Password | Akses |
| --- | --- | --- | --- |
| Admin | `admin@pim.test` | `admin` | Web |
| Sales 1 | `sales1@pim.test` | `sales1` | Mobile |
| Sales 2 | `sales2@pim.test` | `sales2` | Mobile |
| Sales 3 | `sales3@pim.test` | `sales3` | Mobile |

## Menjalankan Mobile

Buka folder `Android/` di Android Studio. Atur `API_BASE_URL` di `Android/local.properties`, dengan garis `sdk.dir` tetap dipertahankan:

```properties
API_BASE_URL=https://pim.ahmadabuhasan.com/api/
```

Emulator lokal biasanya menggunakan `http://10.0.2.2:8000/api/`. Untuk perangkat fisik, gunakan IP komputer pada jaringan yang sama atau URL HTTPS publik.

## APK

Untuk membuat APK debug, jalankan `gradlew.bat assembleDebug` dari folder `Android/`. APK akan berada di `Android/app/build/outputs/apk/debug/app-debug.apk`.
