# WearPhones — Android (Kotlin + Jetpack Compose)

Companion app Android native untuk **HTC NE40C** dan **Vivan Infinity GT2S**, siap di-build otomatis dengan **GitHub Actions** (tanpa perlu install Android Studio).

## Cara Build APK lewat GitHub Actions
1. Ekstrak arsip ini, lalu unggah seluruh isi folder `WearPhones/` (termasuk folder `.github/`) ke repository GitHub kamu di branch `main`.
2. Buka tab **Actions** di repository GitHub kamu.
3. Workflow **Build WearPhones APK** akan berjalan otomatis setiap kali `push` ke `main`/`master` (atau klik **Run workflow** untuk menjalankannya manual).
4. Setelah selesai (tanda centang hijau), buka hasil run tersebut lalu gulir ke bagian **Artifacts**.
5. Unduh **WearPhones-debug-apk**, ekstrak, dan install `app-debug.apk` di HP Android kamu.

## Fitur Utama
- **Desain Sesuai Referensi:** Latar hitam `#000000`, kartu `#1C1C1E`, ring baterai hijau `#30D158`, dan *morphing dock* `#21211F` dengan aksen `#CBB194` & sub-pill `#EBE5DD`.
- **Animasi Hardware Compose Canvas:** Model otomatis menyesuaikan **HTC NE40C** (case layar sentuh + rotary knob) dan **Vivan Infinity GT2S** (semi-in-ear + case oval LED hijau).
- **Integrasi Android Asli:** `BluetoothDeviceManager.kt` (`bondedDevices`, auto-match `NE40`/`HTC` & `GT2S`/`Vivan`, izin Android 12+), `FindMySoundPlayer.kt` (nada sonar 2,6 kHz via `AudioTrack`), dan **TextToSpeech** bawaan Android.
- **Layar Lengkap:** Perangkat (mode jujur tanpa ANC palsu & kontrol sentuh), Player monokrom, Equalizer 10-band, Audio Tidur & Timer, Terjemahan AI, Audit Perangkat, Cari Perangkat, dan Pengaturan Bluetooth.
