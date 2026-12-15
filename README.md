# Cloudiet ☁️

Pencatat kalori santai dengan database makanan Indonesia, olahraga terpandu, dan karakter awan **Kumo**.
Versi Android dibungkus dengan [Capacitor](https://capacitorjs.com); seluruh aplikasinya ada di `www/index.html`.

## Unduh & pasang APK
1. Buka tab **Releases** di repo ini dari HP, ketuk file `Cloudiet-v1.0.x.apk`.
2. Saat dipasang, izinkan "Install dari sumber tidak dikenal" untuk browser/file manager.
3. Versi baru bisa langsung dipasang menimpa yang lama; data tetap ada.

Setiap `git push` otomatis membangun APK baru lewat GitHub Actions (`.github/workflows/build-apk.yml`).

## Pindahkan data dari artefak Claude
Data di artefak dan di aplikasi tersimpan terpisah. Untuk memindahkan:
1. Di artefak: **Profil → Cadangan data → Buat kode cadangan → Salin kode**.
2. Di aplikasi: **Profil → Pulihkan dari kode**, tempel, ketuk dua kali.

## Pengingat (notifikasi)
Atur di **Profil → Pengingat**: sarapan, makan siang, makan malam, minum air (4×/hari),
olahraga, dan timbang mingguan. Jam bisa diubah. Pengingat hari ini otomatis dilewati
kalau sudah dicatat (misalnya makan siang sudah diisi → tidak diingatkan lagi).
Notifikasi dijadwalkan 2 minggu ke depan setiap aplikasi dibuka, dan diketuk akan langsung
membuka layar yang tepat.

## Ikon
Sumbernya `assets/logo.svg`. Setelah mengubahnya, jalankan `npm run icons` untuk membuat ulang
ikon launcher (termasuk adaptive & monokrom Android 13+), ikon notifikasi, dan splash.

## Kembangkan sendiri
```bash
npm ci
npx cap sync android      # salin www/ ke proyek Android (butuh Node 24+)
npx cap open android      # buka di Android Studio
```

## APK rilis (opsional)
Secara default APK ditandatangani dengan `android/app/debug.keystore` (kunci debug, bukan rahasia)
supaya update selalu bisa dipasang. Untuk kunci rilis sendiri, isi secrets repo:
`CLOUDIET_KEYSTORE_BASE64`, `CLOUDIET_KEYSTORE_PASSWORD`, `CLOUDIET_KEY_ALIAS`, `CLOUDIET_KEY_PASSWORD`.
Catatan: ganti kunci = harus uninstall versi lama sekali (buat kode cadangan dulu).
