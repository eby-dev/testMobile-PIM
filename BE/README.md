# Backend PIM Sales Visit

Backend Laravel ini menyediakan REST API untuk aplikasi Mobile dan halaman Web sederhana untuk melihat data customer, produk, dan kunjungan sales. Data disimpan di MySQL.

## Menjalankan backend

Panduan instalasi, konfigurasi database, dan menjalankan server ada di [README utama](../README.md). Daftar endpoint dan contoh request API ada di [API.md](API.md).

Setelah server berjalan, buka halaman Web melalui:

- Lokal: `http://127.0.0.1:8000/dashboard`
- Publik: `https://pim.ahmadabuhasan.com/dashboard`

Halaman Web hanya untuk melihat data dan hanya akun admin yang dapat mengaksesnya. Halaman login tersedia di `/login` pada host yang sama.

## Akun seeder

| Pengguna | Email | Password | Akses |
| --- | --- | --- | --- |
| Admin | `admin@pim.test` | `admin` | Web |
| Sales 1 | `sales1@pim.test` | `sales1` | Mobile |
| Sales 2 | `sales2@pim.test` | `sales2` | Mobile |
| Sales 3 | `sales3@pim.test` | `sales3` | Mobile |

## Data seeder

Seeder membuat empat akun di atas dan delapan produk PIM contoh. Seeder tidak membuat customer atau kunjungan, jadi tabel tersebut kosong setelah database di-reset.

Untuk mengulang database dari awal dan mengisi data seeder, jalankan dari folder `BE/`:

```bash
php artisan migrate:fresh --seed
```

Perintah ini menghapus seluruh tabel dan data yang ada sebelum menjalankan ulang migration dan seeder.
