# Cara Build APK lewat GitHub

Pakai cara ini kalau tidak punya laptop kuat untuk Android Studio. GitHub Actions akan build APK otomatis di server GitHub.

## 1. Upload project ke GitHub

1. Buka GitHub.
2. Buat repository baru, contoh: `NotifApiSender`.
3. Pilih **Private** supaya source tidak terlihat publik.
4. Upload semua isi folder `NotifApiSender` ke repository.
5. Pastikan file ini ikut ter-upload:

```text
.github/workflows/build-apk.yml
```

## 2. Jalankan build APK

1. Masuk ke repository GitHub kamu.
2. Buka tab **Actions**.
3. Pilih workflow **Build APK**.
4. Klik **Run workflow**.
5. Tunggu sampai proses selesai warna hijau.

## 3. Download APK

1. Klik hasil workflow yang sudah selesai.
2. Scroll ke bagian **Artifacts**.
3. Download file **NotifApiSender-debug-apk**.
4. Extract ZIP artifact itu.
5. Di dalamnya ada file:

```text
app-debug.apk
```

Install file itu ke HP Android.

## 4. Cara pakai APK

1. Buka APK **Notif API Sender**.
2. Klik **Buka Izin Akses Notifikasi**.
3. Aktifkan izin untuk APK.
4. Isi URL API POST kamu, contoh:

```text
https://auth.digitalizha.com/api/macrodroid/TOKEN_KAMU
```

5. Centang **Gunakan Basic Auth** kalau API kamu pakai username/password.
6. Pilih aplikasi yang mau dipantau, contoh DANA, ShopeePay, Shopee.
7. Klik **Simpan Pengaturan**.
8. Klik **Tes API Sekarang**.

## Catatan penting

- Jangan taruh username/password asli di source GitHub publik.
- Lebih aman pakai repository **Private**.
- Username/password API diisi dari dalam APK setelah ter-install.
- APK hasil workflow ini adalah debug APK. Untuk dipakai sendiri sudah bisa. Untuk upload Play Store perlu release signing.
