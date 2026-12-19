<p align="center">
  <img src="docs/logo.svg" alt="OtoBridge" width="420" />
</p>

<p align="center">
  <b>Android Auto di layar mobil yang cuma punya CarbitLink atau QDLink.</b><br />
  Gratis dan open source. Lewat kabel atau hotspot HP.
</p>

<p align="center"><a href="README.md">English</a> · Bahasa Indonesia</p>

Banyak head unit hanya menyediakan mirroring CarbitLink (disebut juga EasyConnection) atau QDLink. OtoBridge berjalan di HP, menjalankan sesi Android Auto, lalu mengirimnya ke layar mobil. Sentuhan di layar mobil dikirim balik ke Android Auto.

<p align="center">
  <img src="docs/screenshots/home.png" alt="Layar utama OtoBridge" height="420" />
</p>

## Status

OtoBridge 2.0.0 belum dites di mobil. Semua unit test lolos, dan app sudah terbukti mengenali hotspot di HP asli. APK pertama akan dirilis setelah tes di mobil. Sebelum itu, silakan [build sendiri](#build).

## Apakah jalan di mobil saya?

Hasil berikut dilaporkan untuk AA Bridge, aplikasi yang menjadi dasar OtoBridge:

- **Dites pembuatnya:** Geely Emgrand 2026, CarbitLink lewat kabel dan nirkabel, serta QDLink lewat kabel.
- **Laporan pemilik mobil:** Geely Atlas Pro 2023 (CarbitLink, kabel), Livan X3 Pro (CarbitLink), Chery Tiggo 8 (QDLink), BAIC BJ30, dan Changan CS35 Plus.

Mobil lain dengan CarbitLink, EasyConnection, atau aplikasi "phone link" mungkin juga bisa. Kalau sudah mencoba, buka [issue](../../issues) dan tulis model serta tahun mobil, nama aplikasi phone link di layar mobil, pakai kabel atau hotspot, dan hasilnya.

## Yang dibutuhkan

- HP Android 10 ke atas dengan Android Auto
- Mobil yang layarnya punya CarbitLink, EasyConnection, atau QDLink
- Kabel data USB, atau hotspot HP

## Cara pasang

Aplikasi akan memandu langkah ini saat pertama kali dibuka:

1. Izinkan notifikasi, lokasi, dan mikrofon.
2. Nyalakan mode developer Android Auto: buka pengaturan Android Auto, lalu tekan Version 10 kali.
3. Nyalakan server Android Auto: tekan ⋮, lalu Start head unit server.
4. Sambungkan ke mobil:
   - **Kabel:** colok HP ke port USB bawaan mobil, lalu pilih OtoBridge dan Always.
   - **Hotspot:** nyalakan hotspot HP, sambungkan mobil ke hotspot itu, dan biarkan layar mobil di halaman phone link. Lalu tekan Connect without a cable.

Kalau AA Bridge masih terpasang, hapus dulu. Keduanya menjawab sambungan mobil yang sama.

## Kalau ada masalah

- **"Android Auto needs a tap":** server Android Auto berhenti saat HP di-restart. Tekan notifikasinya, lalu ⋮ dan Start head unit server.
- **Berhenti di "Starting…":** buka Settings → Apps → Android Auto → Force stop, lalu nyalakan lagi servernya.
- **"Charging only":** kabel atau port USB-nya tidak menyalurkan data. Coba kabel data di port USB bawaan mobil.
- **Yang terbuka malah QDLink:** buka Settings → Apps → QDLink → Open by default, hapus pilihannya, lalu colok lagi dan pilih OtoBridge.

## Batasan

- Mode developer Android Auto bukan fitur resmi, jadi update Android Auto bisa membuatnya berhenti jalan.
- Mobil dengan QDLink hanya bisa lewat kabel.
- Keyboard di layar mobil muncul saat mobil berhenti, diukur dari kecepatan GPS HP, karena CarbitLink tidak mengirim kecepatan mobil. Tanpa sinyal GPS, misalnya di terowongan atau parkiran bawah tanah, keyboard tetap terkunci.

## Build

Butuh JDK 17 dan Android SDK.

```bash
./gradlew assembleDebug
```

## Kredit dan lisensi

OtoBridge adalah versi modifikasi dari [AA Bridge](https://github.com/alimorgaan/AA-Bridge) buatan Ali Morgan (alimorgaan), yang dibuat berdasarkan [CarAALink](https://github.com/JObersi10/CarAALink) buatan JObersi10. Daftar lengkap dan perubahannya ada di [README bahasa Inggris](README.md#credits).

Lisensi GPL-3.0, lihat [LICENSE](LICENSE). Tanpa garansi.

Android Auto adalah merek dagang Google LLC. OtoBridge tidak berafiliasi dengan Google maupun pembuat CarbitLink atau QDLink.
