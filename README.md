# WearPhones

Aplikasi companion web/PWA untuk earphone TWS **HTC NE40C** dan **Vivan Infinity GT2S**.

## Struktur Berkas
- `index.html` — Aplikasi utama WearPhones (standalone HTML/CSS/JS tanpa dependensi eksternal berat)
- `manifest.json` — Konfigurasi Web App Manifest (PWA, tema hitam `#000000`)
- `sw.js` — Service worker sederhana untuk cache offline
- `README.md` — Dokumentasi audit spesifikasi & panduan menjalankan aplikasi

## Audit Spesifikasi Perangkat

| Aspek | HTC NE40 / NE40C | Vivan Infinity GT2S |
| --- | --- | --- |
| **Bluetooth** | V6.0 (BT 5.3 pada sebagian daftar), jarak ±10 m | BT 5.4 (edisi One Piece mencantumkan BT 6.0) |
| **Driver & Audio** | Φ13 mm, 20 Hz–20 kHz, SBC/AAC, 16 Ω | 13 mm Titanium Alloy, Extra Bass |
| **Latensi Rendah** | Mode Game via layar case | 38 ms Low Latency / Game Mode |
| **Baterai** | Earbud ±3,5 jam (hingga 9 jam pada varian manual), total hingga 48 jam (case 400 mAh), cas ±1,5 jam, USB-C | Total hingga 38 jam (8 jam earbuds + 30 jam case), cas <1,5 jam, fast charge 10 mnt = 2 jam, USB-C |
| **Charging Case** | Layar sentuh warna + rotary knob samping | Layar LED digital indikator baterai |
| **Peredam Bising** | Tanpa ANC aktif (isolasi suara & NR panggilan HD v2.0) | Tanpa ANC aktif (ENC panggilan) |
| **Desain & Tahan Air** | In-ear dengan ear tips (manual menyebut tidak tahan air / daftar lain IPX5) | Semi-in-ear tanpa ear tips, IPX4 |
| **Fitur Khusus** | Terjemahan AI hingga 134 bahasa, kontrol kamera/TikTok via case | Kontrol sentuh langsung + mode game 38 ms |

## Cara Menjalankan
1. **Browser langsung:** Buka `index.html` di Chrome, Edge, atau Safari.
2. **Server lokal (untuk fitur PWA/service worker):**
   ```bash
   python3 -m http.server 8080
   ```
   Lalu buka `http://localhost:8080`.
3. **Bungkus ke Android (opsional via Capacitor):**
   ```bash
   npm init -y
   npm install @capacitor/core @capacitor/cli @capacitor/android
   npx cap init WearPhones com.wearphones.app --web-dir .
   npx cap add android
   npx cap sync
   npx cap open android
   ```
