# Panduan Android — PIM Sales Visit

Aplikasi Android native Kotlin untuk login sales, mengelola customer, dan mencatat kunjungan. Aplikasi mengambil dan menyimpan data melalui REST API pada backend.

## Persiapan dan menjalankan aplikasi

1. Pastikan backend sudah berjalan dan dapat diakses dari perangkat atau emulator. Panduan ada di [README Backend](../BE/README.md).
2. Buka folder `Android/` melalui Android Studio, lalu tunggu Gradle Sync selesai.
3. Atur `API_BASE_URL` pada `Android/local.properties`. Pertahankan konfigurasi `sdk.dir` yang dibuat Android Studio, lalu tambahkan alamat API, misalnya:

   ```properties
   API_BASE_URL=https://pim.ahmadabuhasan.com/api/
   ```

   Untuk emulator Android Studio dengan backend lokal, gunakan `http://10.0.2.2:8000/api/`. Untuk ponsel fisik, gunakan IP komputer di jaringan yang sama atau URL HTTPS publik. Pastikan URL diakhiri `/api/`.

4. Pilih konfigurasi `app`, lalu jalankan ke emulator atau perangkat Android.

`local.properties` berisi konfigurasi mesin lokal dan tidak perlu dimasukkan ke Git. Jika file belum ada, Android Studio akan membuatnya saat project dibuka.

## Cara menggunakan

1. **Login** dengan salah satu akun Sales pada tabel akun demo di [README utama](../README.md).
2. **Beranda** menampilkan jumlah kunjungan selesai hari ini dan kunjungan aktif, jika ada. Gunakan tombol untuk memilih customer atau melihat riwayat.
3. **Customer** menampilkan daftar customer. Gunakan pencarian, pilih **Tambah customer**, atau buka customer untuk melihat detail dan mengeditnya. Foto bersifat opsional dan dapat dipilih dari galeri atau kamera.
4. Dari detail customer, pilih **Check-in**. Izinkan akses lokasi saat diminta. Check-in mencatat waktu dan koordinat perangkat; proses memerlukan lokasi yang berhasil diperoleh.
5. Pada **Kunjungan aktif**, isi produk kompetitor sebagai teks dan pilih produk PIM/Helmigs yang dijual. Konfirmasikan kedua bagian, termasuk bila tidak ada produk yang dijual. **Simpan** menyimpan informasi produk; **Check-out** menyelesaikan kunjungan dan mencatat waktu serta koordinat.
6. Buka **Riwayat** untuk melihat kunjungan. Pilih kunjungan untuk melihat detailnya. Daftar dapat dimuat bertahap, dan tarik layar ke bawah untuk memperbarui data.
7. Buka **Profil** lalu pilih **Logout** untuk mengakhiri sesi.

Jika lokasi tidak tersedia atau izin ditolak, izinkan akses lokasi dan aktifkan layanan lokasi perangkat sebelum mencoba check-in atau check-out lagi.

## Membuat APK

Dari folder `Android/`, jalankan:

```bash
gradlew.bat assembleDebug
```

APK debug berada di `Android/app/build/outputs/apk/debug/app-debug.apk`. APK debug ditujukan untuk pengujian. Pastikan `API_BASE_URL` mengarah ke backend yang dapat dijangkau oleh perangkat penerima APK.

