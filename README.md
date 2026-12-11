# PIM Sales Visit

Aplikasi technical test untuk membantu sales mengelola data customer dan mencatat kunjungan. Project terdiri dari aplikasi Android, REST API Laravel, dan halaman Web sederhana untuk melihat data.

## Isi repository

- [`Android/`](Android/README.md) — aplikasi Android native Kotlin dan panduan pemakaian.
- [`BE/`](BE/README.md) — backend Laravel, cara menjalankan, akun demo, dan halaman Web.
- [`BE/API.md`](BE/API.md) — dokumentasi endpoint API.

## Mulai menjalankan

1. Siapkan dan jalankan backend mengikuti [README Backend](BE/README.md).
2. Atur alamat API, lalu buka dan jalankan aplikasi mengikuti [README Android](Android/README.md).

Android harus dapat menjangkau alamat backend. Untuk perangkat fisik, gunakan alamat IP komputer di jaringan yang sama atau URL HTTPS publik. `localhost` pada ponsel menunjuk ke ponsel itu sendiri.

## Akun demo

| Peran | Email | Kata sandi | Digunakan untuk |
| --- | --- | --- | --- |
| Admin | `admin@pim.test` | `admin` | Halaman Web |
| Sales 1 | `sales1@pim.test` | `sales1` | Aplikasi Android |
| Sales 2 | `sales2@pim.test` | `sales2` | Aplikasi Android |
| Sales 3 | `sales3@pim.test` | `sales3` | Aplikasi Android |

Akun demo dibuat oleh database seeder. Gunakan hanya untuk lingkungan pengujian.
