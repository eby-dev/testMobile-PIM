# Dokumentasi API

Base URL lokal: `http://127.0.0.1:8000/api`. Selain login, kirim header `Accept: application/json` dan `Authorization: Bearer <token>`. Request biasa memakai JSON; upload foto customer memakai `multipart/form-data`.

Request tanpa autentikasi mengembalikan 401. Sales hanya dapat melihat dan mengubah kunjungannya sendiri. Contoh error validasi (HTTP 422):

```json
{
  "message": "The email field is required.",
  "errors": { "email": ["The email field is required."] }
}
```

## Autentikasi

- `POST /login` — body: `email`, `password`. Respons 200 berisi `message`, `token`, dan `user`.
- `POST /logout` — menghapus token aktif.

Contoh respons login:

```json
{
  "message": "Login berhasil.",
  "token": "<token>",
  "user": { "id": 1, "name": "Sales 1", "email": "sales1@pim.test" }
}
```

Akun sales untuk login API Mobile: `sales1@pim.test` / `sales1`, `sales2@pim.test` / `sales2`, atau `sales3@pim.test` / `sales3`. Akun admin `admin@pim.test` hanya digunakan untuk halaman Web.

## Customer

- `GET /customers?search=nama&page=1` — daftar customer bersama, 20 data per halaman; pencarian berdasarkan nama.
- `POST /customers` — tambah customer. `name`, `address`, `city`, dan `contact_person` wajib. `photo` opsional, gambar maksimal 5 MB.
- `GET /customers/{id}` — detail customer.
- `PUT /customers/{id}` — ubah customer. Untuk multipart, kirim `_method=PUT`; semua field bersifat opsional untuk pembaruan sebagian.

Respons customer menyertakan `photo_path` sebagai path penyimpanan dan `photo_url` sebagai URL publik jika ada foto. Kemungkinan nama dan kota duplikat ditandai dengan `possible_duplicate`, tetapi customer tetap dapat disimpan.

## Produk

- `GET /products` — daftar master produk dari seeder. Tidak tersedia pengelolaan produk melalui aplikasi.

## Kunjungan

- `GET /visits?page=1` — riwayat kunjungan sales yang sedang login, terbaru lebih dulu.
- `GET /visits/active` — kunjungan aktif atau `data: null`.
- `GET /visits/{id}` — detail kunjungan, produk, koordinat, waktu, dan status konfirmasi.
- `POST /visits/check-in` — body JSON: `customer_id`, `latitude`, `longitude`.
- `PUT /visits/{id}/products` — simpan `competitor_products` (daftar teks), `product_ids` (daftar ID master), serta `competitor_confirmed` dan `pim_confirmed` (boolean).
- `POST /visits/{id}/check-out` — body JSON: `latitude`, `longitude`. Kedua bagian produk harus sudah dikonfirmasi.
- `POST /visits/{id}/cancel` — body JSON: `reason` wajib diisi. Hanya kunjungan aktif yang dapat dibatalkan.

Check-in dan check-out wajib mengirim koordinat valid. Satu sales hanya dapat memiliki satu kunjungan aktif dan satu kunjungan aktif/selesai ke customer yang sama pada hari yang sama. Kunjungan yang dibatalkan tidak menghalangi check-in ulang.
