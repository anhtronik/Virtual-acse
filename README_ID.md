# Notif API Sender

APK Android pengganti MacroDroid untuk membaca notifikasi dari aplikasi pilihan, lalu mengirim HTTP POST JSON ke API.

## Fitur yang sudah dibuat

- Baca notifikasi masuk memakai `NotificationListenerService`.
- Pilih aplikasi yang dipantau, misalnya DANA, ShopeePay, Shopee, atau aplikasi lain.
- Kirim otomatis ke URL API metode POST.
- Body `application/json` bisa diubah sendiri melalui template.
- Mendukung Basic Auth username/password.
- Delay kirim, contoh 10 detik.
- Bersihkan notifikasi setelah sukses dikirim.
- Filter wajib mengandung kata tertentu.
- Blokir notifikasi kalau mengandung kata tertentu.
- Tombol Tes API.
- Log sukses/gagal dan response server.
- Buka halaman izin akses notifikasi dari APK.

## Cara build APK

1. Buka Android Studio.
2. Pilih **File > Open**.
3. Buka folder `NotifApiSender`.
4. Tunggu Gradle sync selesai.
5. Pilih **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. Install APK ke HP.

## Cara pakai di HP

1. Buka APK **Notif API Sender**.
2. Klik **Buka Izin Akses Notifikasi**.
3. Aktifkan izin untuk **Notif API Sender**.
4. Isi **URL API POST**.
5. Jika API kamu memakai Basic Auth, centang **Gunakan Basic Auth**, lalu isi username dan password.
6. Klik **Pilih Aplikasi yang Dipantau**, pilih DANA/ShopeePay/Shopee/aplikasi lain, lalu simpan.
7. Atur delay, filter, dan template JSON sesuai kebutuhan.
8. Klik **Simpan Pengaturan**.
9. Klik **Tes API Sekarang** untuk memastikan server menerima request.

## Template default

```json
{
  "brand": "{not_app_name}",
  "content": "{notification}{not_sub_text}{not_title}{not_text_lines}{not_text_big}",
  "package": "{package}",
  "title": "{not_title}",
  "text": "{not_text}",
  "time": "{time}"
}
```

## Variabel yang bisa dipakai

- `{not_app_name}` = nama aplikasi, contoh DANA.
- `{notification}` = gabungan isi notifikasi.
- `{not_title}` = judul notifikasi.
- `{not_text}` = isi text notifikasi.
- `{not_sub_text}` = sub text notifikasi.
- `{not_text_lines}` = isi notifikasi multiline.
- `{not_text_big}` = isi notifikasi panjang.
- `{package}` = package name aplikasi.
- `{time}` = waktu notifikasi.
- `{key}` = key notifikasi Android.

## Catatan penting

- APK ini wajib diberi izin **Akses Notifikasi**.
- Kalau HP sering mematikan aplikasi di background, buka **Pengaturan Baterai APK** lalu nonaktifkan optimasi baterai untuk APK ini.
- Jangan hardcode username/password di source. Isi dari aplikasi setelah APK terpasang.
- Folder `server-php-example` hanya contoh endpoint sederhana. Kalau API kamu sudah ada, folder itu tidak wajib dipakai.
