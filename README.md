# WearPhones — Android Studio Project (Kotlin + Jetpack Compose)

Proyek Android Studio native untuk companion app earphone **HTC NE40C** dan **Vivan Infinity GT2S**.

## Cara Membuka & Build APK
1. Ekstrak folder `WearPhones`.
2. Buka **Android Studio** (disarankan Ladybug / 2024.2 atau lebih baru).
3. Pilih **Open** → arahkan ke folder `WearPhones`.
4. Tunggu **Gradle Sync** selesai (membutuhkan koneksi internet untuk mengunduh dependensi Jetpack Compose & Material 3).
5. Hubungkan HP Android (USB Debugging aktif) lalu klik **Run ▶**, atau pilih **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Fitur Utama
- **Desain Sesuai Referensi:** Tema hitam `#000000`, kartu `#1C1C1E`, ring baterai hijau `#30D158`, morphing dock `#21211F` dengan aksen champagne `#CBB194` dan sub-pill `#EBE5DD`.
- **Animasi Hardware Compose Canvas:** Model berbeda sesuai earphone aktif (**HTC NE40C** smart-screen case + rotary knob, **Vivan Infinity GT2S** semi-in-ear + oval case LED hijau).
- **Integrasi Bluetooth Android Asli (`BluetoothDeviceManager.kt`):** Izin runtime `BLUETOOTH_CONNECT` & `BLUETOOTH_SCAN` (Android 12+), membaca perangkat Bluetooth terpasang (`bondedDevices`), auto-match `NE40`/`HTC` dan `GT2S`/`Vivan`, serta pembacaan level baterai perangkat bila didukung.
- **Audio & Utilitas:**
  - Player open-case monokrom
  - Equalizer 10-band dengan kurva Compose Canvas langsung
  - Audio Tidur & Timer
  - Terjemahan AI (8 mode) + pembacaan frasa via **Android TextToSpeech**
  - Cari Perangkat dengan nada sonar 2,6 kHz Kiri / Kanan / Keduanya via **Android AudioTrack**
  - Tabel **Audit Perangkat** HTC NE40C vs Vivan Infinity GT2S (tanpa klaim ANC palsu)
