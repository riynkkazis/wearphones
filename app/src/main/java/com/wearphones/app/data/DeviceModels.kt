package com.wearphones.app.data

enum class EarphoneId {
    HTC_NE40C,
    VIVAN_GT2S
}

data class TouchControlItem(
    val gesture: String,
    val action: String
)

data class SpecRow(
    val label: String,
    val htcValue: String,
    val vivanValue: String
)

data class EarphoneProfile(
    val id: EarphoneId,
    val name: String,
    val shortName: String,
    val subtitle: String,
    val bluetoothVersion: String,
    val driverSpec: String,
    val latencyNote: String,
    val batteryTotal: String,
    val batteryCaseDetail: String,
    val waterResistance: String,
    val noiseControlNote: String,
    val defaultLeftBattery: Int,
    val defaultRightBattery: Int,
    val defaultCaseBattery: Int,
    val modes: List<String>,
    val touchControls: List<TouchControlItem>,
    val specialFeatures: List<String>
)

val htcNe40cProfile = EarphoneProfile(
    id = EarphoneId.HTC_NE40C,
    name = "HTC NE40C",
    shortName = "NE40C",
    subtitle = "Smart Touch Screen Case · AI 134 Bahasa",
    bluetoothVersion = "Bluetooth V6.0 (varian BT 5.3)",
    driverSpec = "Φ13 mm · 20 Hz–20 kHz · 16 Ω · AAC/SBC",
    latencyNote = "Mode Game via layar case",
    batteryTotal = "Hingga 48 jam",
    batteryCaseDetail = "Earbud ±3,5 jam (varian 9 jam) · Case 400 mAh · Cas ±1,5 jam",
    waterResistance = "Manual: Tidak / Daftar lain: IPX5",
    noiseControlNote = "Tanpa ANC aktif — isolasi suara & NR panggilan HD v2.0",
    defaultLeftBattery = 96,
    defaultRightBattery = 94,
    defaultCaseBattery = 72,
    modes = listOf("Normal", "NR Panggilan", "Low Latency"),
    touchControls = listOf(
        TouchControlItem("2× ketuk Kiri / Kanan", "Play/Pause · Jawab/Tutup panggilan"),
        TouchControlItem("3× ketuk Kiri / Kanan", "Lagu berikutnya"),
        TouchControlItem("Tahan 2 detik Kiri", "Aktifkan Asisten Suara"),
        TouchControlItem("Rotary Knob Case", "Volume, navigasi menu, kamera & TikTok")
    ),
    specialFeatures = listOf(
        "Layar sentuh warna Ultra HD pada charging case",
        "Terjemahan AI hingga 134 bahasa",
        "Kontrol kamera & scroll TikTok langsung dari case"
    )
)

val vivanGt2sProfile = EarphoneProfile(
    id = EarphoneId.VIVAN_GT2S,
    name = "Vivan Infinity GT2S",
    shortName = "GT2S",
    subtitle = "Semi-In-Ear · 38ms Low Latency · ENC",
    bluetoothVersion = "Bluetooth 5.4 (One Piece ed.: BT 6.0)",
    driverSpec = "13 mm Titanium Alloy · Extra Bass",
    latencyNote = "38 ms Low Latency / Game Mode",
    batteryTotal = "Hingga 38 jam",
    batteryCaseDetail = "8 jam earbuds + 30 jam case · Fast charge 10 mnt = 2 jam",
    waterResistance = "IPX4 (tahan percikan & keringat)",
    noiseControlNote = "Tanpa ANC aktif — ENC khusus peredam bising panggilan",
    defaultLeftBattery = 88,
    defaultRightBattery = 90,
    defaultCaseBattery = 64,
    modes = listOf("Normal", "ENC Panggilan", "Game 38ms"),
    touchControls = listOf(
        TouchControlItem("2× ketuk Kiri / Kanan", "Play/Pause · Jawab/Tutup panggilan"),
        TouchControlItem("3× ketuk Kanan", "Lagu berikutnya"),
        TouchControlItem("3× ketuk Kiri", "Lagu sebelumnya"),
        TouchControlItem("Tahan 2 detik Kanan", "Mode Game Low Latency 38 ms"),
        TouchControlItem("Tahan 2 detik Kiri", "Asisten Suara / Siri"),
        TouchControlItem("Tahan 2 detik L / R (telepon)", "Tolak panggilan masuk")
    ),
    specialFeatures = listOf(
        "Desain semi-in-ear ringan tanpa ear tips karet",
        "Layar LED digital indikator baterai case",
        "Sertifikasi Postel resmi 102829/SDPPI/2024"
    )
)

val supportedProfiles = listOf(htcNe40cProfile, vivanGt2sProfile)

val auditComparisonRows = listOf(
    SpecRow("Bluetooth", "V6.0 (BT 5.3)", "5.4 (ed. One Piece: 6.0)"),
    SpecRow("Driver", "Φ13 mm AAC/SBC", "13 mm Titanium Alloy"),
    SpecRow("Latensi", "Mode Game (case)", "38 ms Low Latency"),
    SpecRow("Baterai Total", "s.d. 48 jam (case 400 mAh)", "s.d. 38 jam (8 + 30 jam)"),
    SpecRow("Isi Ulang", "±1,5 jam, USB-C", "<1,5 jam, 10 mnt = 2 jam"),
    SpecRow("Case", "Layar sentuh + rotary knob", "LED digital baterai"),
    SpecRow("Peredam Bising", "Tanpa ANC (NR Panggilan)", "Tanpa ANC (ENC Panggilan)"),
    SpecRow("Tipe & Tahan Air", "In-ear · Manual: No / IPX5", "Semi-in-ear · IPX4"),
    SpecRow("Fitur Utama", "Terjemahan AI 134 bahasa", "Gaming 38 ms & Extra Bass")
)

data class EqPreset(val name: String, val bands: List<Float>)

val eqFreqLabels = listOf("32", "64", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")

val eqPresets = listOf(
    EqPreset("Flat", listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)),
    EqPreset("Extra Bass", listOf(6f, 5f, 4f, 2f, 0f, 0f, 1f, 2f, 2f, 1f)),
    EqPreset("Vokal", listOf(-2f, -1f, 0f, 2f, 4f, 4f, 3f, 1f, 0f, -1f)),
    EqPreset("Gaming", listOf(3f, 2f, 0f, -1f, 1f, 3f, 4f, 5f, 4f, 2f))
)

data class TranslationMode(val title: String, val desc: String)

val translationModes = listOf(
    TranslationMode("Bicara Bebas", "Percakapan dua arah real-time 134 bahasa"),
    TranslationMode("Tatap Muka", "Layar terbelah untuk lawan bicara langsung"),
    TranslationMode("Rapat Multibahasa", "Transkrip & ringkas pembicara otomatis"),
    TranslationMode("Telepon + Subtitle", "Subtitle panggilan suara instan"),
    TranslationMode("Catatan Suara AI", "Rekam & rangkum catatan rapat"),
    TranslationMode("Mesin Terjemahan", "Ketik atau ucapkan frasa cepat + TTS"),
    TranslationMode("Terjemahan Foto", "Pindai teks menu atau rambu"),
    TranslationMode("Subtitle Video", "Terjemahan audio media langsung")
)

data class SleepSound(val name: String, val subtitle: String, val frequencyHint: String)

val sleepSounds = listOf(
    SleepSound("Hujan Ringan", "Rintik lembut stabil untuk fokus", "Pink Noise"),
    SleepSound("Ombak Malam", "Gelombang pelan berirama tenang", "Brown Noise"),
    SleepSound("White Noise", "Menyamarkan bising sekitar", "Full Spectrum"),
    SleepSound("Suasana Kafe", "Ambient ruang hangat & sunyi", "Low-Mid Ambience")
)
