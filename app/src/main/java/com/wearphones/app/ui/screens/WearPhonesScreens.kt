package com.wearphones.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wearphones.app.bluetooth.BondedBtDevice
import com.wearphones.app.data.EarphoneId
import com.wearphones.app.data.EarphoneProfile
import com.wearphones.app.data.auditComparisonRows
import com.wearphones.app.data.eqFreqLabels
import com.wearphones.app.data.eqPresets
import com.wearphones.app.data.sleepSounds
import com.wearphones.app.data.supportedProfiles
import com.wearphones.app.data.translationModes
import com.wearphones.app.ui.components.BatteryRingsRow
import com.wearphones.app.ui.components.EarphoneHeroAnimation
import com.wearphones.app.ui.theme.WpAccent
import com.wearphones.app.ui.theme.WpCard
import com.wearphones.app.ui.theme.WpCardElevated
import com.wearphones.app.ui.theme.WpDivider
import com.wearphones.app.ui.theme.WpGreen
import com.wearphones.app.ui.theme.WpSubPill
import com.wearphones.app.ui.theme.WpTextPrimary
import com.wearphones.app.ui.theme.WpTextSecondary
import kotlinx.coroutines.delay

@Composable
fun DeviceHomeScreen(
    profile: EarphoneProfile,
    selectedModeIndex: Int,
    realBatteryOverride: Int?,
    isBluetoothMatched: Boolean,
    onSelectProfile: (EarphoneId) -> Unit,
    onSelectMode: (Int) -> Unit,
    onOpenAudit: () -> Unit,
    onOpenFind: () -> Unit
) {
    val leftBat = realBatteryOverride ?: profile.defaultLeftBattery
    val rightBat = realBatteryOverride ?: profile.defaultRightBattery
    val caseBat = profile.defaultCaseBattery

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // Header brand + status
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "WearPhones",
                    color = WpTextSecondary,
                    fontSize = 12.sp,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = profile.name,
                    color = WpTextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isBluetoothMatched) WpGreen.copy(alpha = 0.16f) else WpCard)
                    .border(
                        1.dp,
                        if (isBluetoothMatched) WpGreen else WpDivider,
                        CircleShape
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isBluetoothMatched) "BT Terhubung" else "Mode Profil",
                    color = if (isBluetoothMatched) WpGreen else WpTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Device switcher pill (HTC NE40C / Vivan GT2S)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(WpCard)
                .padding(4.dp)
        ) {
            supportedProfiles.forEach { item ->
                val active = item.id == profile.id
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (active) WpCardElevated else Color.Transparent)
                        .clickable { onSelectProfile(item.id) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.name,
                        color = if (active) WpTextPrimary else WpTextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Animated hardware model matching selected earphone
        EarphoneHeroAnimation(
            earphoneId = profile.id,
            caseBattery = caseBat
        )

        // Green circular battery rings (ref 232281.jpg)
        BatteryRingsRow(left = leftBat, right = rightBat, casePct = caseBat)

        Spacer(modifier = Modifier.height(22.dp))

        // Listening Mode selector (honest: NO fake ANC)
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Mode Mendengarkan",
                color = WpTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = profile.noiseControlNote,
                color = WpTextSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(WpCard)
                    .padding(4.dp)
            ) {
                profile.modes.forEachIndexed { idx, modeName ->
                    val active = idx == selectedModeIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (active) Color(0xFF636366) else Color.Transparent)
                            .clickable { onSelectMode(idx) }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = modeName,
                            color = if (active) WpTextPrimary else WpTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Grouped settings card — Touch Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(WpCard)
                .padding(16.dp)
        ) {
            Text(
                text = "Kontrol Sentuh · ${profile.shortName}",
                color = WpTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(10.dp))
            profile.touchControls.forEachIndexed { i, item ->
                if (i > 0) {
                    HorizontalDivider(
                        color = WpDivider,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.gesture,
                        color = WpTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = item.action,
                        color = WpTextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick action rows
        QuickActionRow(
            title = "Cari Perangkat (Sonar)",
            subtitle = "Bunyikan beep Kiri / Kanan via AudioTrack",
            onClick = onOpenFind
        )
        Spacer(modifier = Modifier.height(10.dp))
        QuickActionRow(
            title = "Audit Spesifikasi Lengkap",
            subtitle = "Bandingkan HTC NE40C vs Vivan Infinity GT2S",
            onClick = onOpenAudit
        )

        Spacer(modifier = Modifier.height(130.dp))
    }
}

@Composable
private fun QuickActionRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(WpCard)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = WpTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = WpTextSecondary, fontSize = 12.sp)
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = WpTextSecondary
        )
    }
}

@Composable
fun SoundPlayerScreen(profile: EarphoneProfile) {
    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0.28f) }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(500)
            progress = (progress + 0.005f).let { if (it > 1f) 0f else it }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Now Playing",
            color = WpTextSecondary,
            fontSize = 13.sp,
            letterSpacing = 1.sp
        )
        Text(
            text = profile.name,
            color = WpTextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(28.dp))

        // Moody monochrome glowing open-case player (ref 232280.jpg)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF070707)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                // White/silver inner lid glow
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = if (isPlaying) 0.32f else 0.16f), Color.Transparent),
                        center = Offset(cx, cy - 28f),
                        radius = 250f
                    ),
                    radius = 250f,
                    center = Offset(cx, cy - 28f)
                )

                // Open lid outline
                drawRoundRect(
                    color = Color.White.copy(alpha = if (isPlaying) 0.85f else 0.45f),
                    topLeft = Offset(cx - 190f, cy - 115f),
                    size = Size(380f, 128f),
                    cornerRadius = CornerRadius(48f, 48f),
                    style = Stroke(width = 6f)
                )

                // Case lower body
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF28282A), Color(0xFF0E0E10))),
                    topLeft = Offset(cx - 190f, cy + 8f),
                    size = Size(380f, 120f),
                    cornerRadius = CornerRadius(46f, 46f)
                )

                // Glowing LED dot
                drawCircle(
                    color = Color.White.copy(alpha = if (isPlaying) 1f else 0.5f),
                    radius = 6f,
                    center = Offset(cx, cy + 68f)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 86.dp)
            ) {
                Text(
                    text = "Midnight Echoes",
                    color = WpTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${profile.shortName} · Stereo Lossless Preview",
                    color = WpTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Slider(
            value = progress,
            onValueChange = { progress = it },
            colors = SliderDefaults.colors(
                thumbColor = WpSubPill,
                activeTrackColor = WpSubPill,
                inactiveTrackColor = WpCardElevated
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { progress = (progress - 0.1f).coerceAtLeast(0f) }) {
                Icon(Icons.Rounded.SkipPrevious, null, tint = WpTextPrimary, modifier = Modifier.size(34.dp))
            }
            Spacer(modifier = Modifier.width(20.dp))
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(WpSubPill)
                    .clickable { isPlaying = !isPlaying },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.Black,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.width(20.dp))
            IconButton(onClick = { progress = (progress + 0.1f).coerceAtMost(1f) }) {
                Icon(Icons.Rounded.SkipNext, null, tint = WpTextPrimary, modifier = Modifier.size(34.dp))
            }
        }

        Spacer(modifier = Modifier.height(130.dp))
    }
}

@Composable
fun EqualizerScreen() {
    var selectedPreset by remember { mutableStateOf(eqPresets.first().name) }
    var bands by remember { mutableStateOf(eqPresets.first().bands) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text("Equalizer 10-Band", color = WpTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Kurva respons audio langsung", color = WpTextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(16.dp))

        // Preset pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            eqPresets.forEach { preset ->
                val active = preset.name == selectedPreset
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (active) WpSubPill else WpCard)
                        .clickable {
                            selectedPreset = preset.name
                            bands = preset.bands
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = preset.name,
                        color = if (active) Color.Black else WpTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live EQ Curve Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(WpCard)
                .padding(16.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val midY = h / 2f

                // Zero dB line
                drawLine(
                    color = WpDivider,
                    start = Offset(0f, midY),
                    end = Offset(w, midY),
                    strokeWidth = 2f
                )

                val stepX = w / (bands.size - 1)
                val path = Path()
                bands.forEachIndexed { idx, value ->
                    val x = idx * stepX
                    val y = midY - (value / 10f) * (h * 0.42f)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = WpAccent,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
                bands.forEachIndexed { idx, value ->
                    val x = idx * stepX
                    val y = midY - (value / 10f) * (h * 0.42f)
                    drawCircle(color = WpSubPill, radius = 7f, center = Offset(x, y))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Band sliders
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(WpCard)
                .padding(14.dp)
        ) {
            bands.forEachIndexed { index, value ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${eqFreqLabels[index]}Hz",
                        color = WpTextSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.width(46.dp)
                    )
                    Slider(
                        value = value,
                        onValueChange = { newVal ->
                            selectedPreset = "Custom"
                            bands = bands.toMutableList().apply { this[index] = newVal }
                        },
                        valueRange = -10f..10f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = WpAccent,
                            activeTrackColor = WpAccent,
                            inactiveTrackColor = WpCardElevated
                        )
                    )
                    Text(
                        text = "${if (value >= 0) "+" else ""}${value.toInt()}",
                        color = WpTextPrimary,
                        fontSize = 11.sp,
                        modifier = Modifier.width(28.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(130.dp))
    }
}

@Composable
fun SleepTimerScreen() {
    var selectedSound by remember { mutableStateOf(sleepSounds.first().name) }
    var minutesLeft by remember { mutableIntStateOf(0) }

    LaunchedEffect(minutesLeft) {
        if (minutesLeft > 0) {
            delay(60_000)
            minutesLeft -= 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text("Audio Tidur & Timer", color = WpTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(
            text = if (minutesLeft > 0) "Timer aktif: $minutesLeft menit tersisa" else "Pilih suara latar & durasi",
            color = if (minutesLeft > 0) WpGreen else WpTextSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        sleepSounds.forEach { sound ->
            val active = sound.name == selectedSound
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (active) WpCardElevated else WpCard)
                    .border(1.dp, if (active) WpAccent else Color.Transparent, RoundedCornerShape(18.dp))
                    .clickable { selectedSound = sound.name }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(sound.name, color = WpTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(sound.subtitle, color = WpTextSecondary, fontSize = 12.sp)
                }
                Text(sound.frequencyHint, color = WpAccent, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(15, 30, 60, 0).forEach { mins ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (minutesLeft == mins && mins > 0) WpSubPill else WpCard)
                        .clickable { minutesLeft = mins }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (mins == 0) "Off" else "${mins}m",
                        color = if (minutesLeft == mins && mins > 0) Color.Black else WpTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(130.dp))
    }
}

@Composable
fun TranslationScreen(
    showPhraseInput: Boolean,
    onSpeakText: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("Halo, di mana pintu keberangkatan?") }
    var activeMode by remember { mutableStateOf(translationModes.first().title) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text("Terjemahan AI", color = WpTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Mendukung hingga 134 bahasa pada profil HTC NE40C", color = WpTextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(16.dp))

        if (!showPhraseInput) {
            translationModes.forEach { mode ->
                val active = mode.title == activeMode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (active) WpCardElevated else WpCard)
                        .border(1.dp, if (active) WpAccent.copy(alpha = 0.7f) else Color.Transparent, RoundedCornerShape(18.dp))
                        .clickable { activeMode = mode.title }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.title, color = WpTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(mode.desc, color = WpTextSecondary, fontSize = 12.sp)
                    }
                    if (active) {
                        Text("Aktif", color = WpAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                label = { Text("Frasa untuk dibacakan (TTS)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WpAccent,
                    unfocusedBorderColor = WpDivider,
                    focusedTextColor = WpTextPrimary,
                    unfocusedTextColor = WpTextPrimary,
                    focusedLabelColor = WpAccent,
                    unfocusedLabelColor = WpTextSecondary
                )
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = { onSpeakText(inputText) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = WpSubPill, contentColor = Color.Black),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Putar Suara (Android TTS)", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(130.dp))
    }
}

@Composable
fun AuditSpecsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text("Audit Perangkat", color = WpTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("HTC NE40 / NE40C vs Vivan Infinity GT2S", color = WpTextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(WpCard)
                .padding(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Aspek", color = WpTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.9f))
                Text("HTC NE40C", color = WpAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.1f))
                Text("Vivan GT2S", color = WpGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.1f))
            }
            HorizontalDivider(color = WpDivider, modifier = Modifier.padding(vertical = 8.dp))

            auditComparisonRows.forEachIndexed { idx, row ->
                if (idx > 0) {
                    HorizontalDivider(color = WpDivider.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 8.dp))
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(row.label, color = WpTextSecondary, fontSize = 11.sp, modifier = Modifier.weight(0.9f))
                    Text(row.htcValue, color = WpTextPrimary, fontSize = 11.sp, modifier = Modifier.weight(1.1f))
                    Text(row.vivanValue, color = WpTextPrimary, fontSize = 11.sp, modifier = Modifier.weight(1.1f))
                }
            }
        }

        Spacer(modifier = Modifier.height(130.dp))
    }
}

@Composable
fun FindEarbudsScreen(onPing: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text("Cari Perangkat", color = WpTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Memutar nada sonar 2.6 kHz via Android AudioTrack", color = WpTextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(34.dp))

        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(WpCard)
                .border(2.dp, WpAccent.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = WpAccent,
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { onPing("L") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = WpCard, contentColor = WpTextPrimary)
            ) {
                Text("Kiri (L)")
            }
            Button(
                onClick = { onPing("BOTH") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = WpSubPill, contentColor = Color.Black)
            ) {
                Text("Keduanya", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = { onPing("R") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = WpCard, contentColor = WpTextPrimary)
            ) {
                Text("Kanan (R)")
            }
        }

        Spacer(modifier = Modifier.height(130.dp))
    }
}

@Composable
fun BluetoothSettingsScreen(
    hasPermission: Boolean,
    isBtEnabled: Boolean,
    bondedDevices: List<BondedBtDevice>,
    onRequestPermission: () -> Unit,
    onRefreshDevices: () -> Unit,
    onSelectMatched: (BondedBtDevice) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Bluetooth Asli", color = WpTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = when {
                        !hasPermission -> "Izin Bluetooth belum diberikan"
                        !isBtEnabled -> "Bluetooth HP sedang nonaktif"
                        else -> "${bondedDevices.size} perangkat terpasang ditemukan"
                    },
                    color = WpTextSecondary,
                    fontSize = 13.sp
                )
            }
            IconButton(onClick = onRefreshDevices) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Muat ulang", tint = WpAccent)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!hasPermission) {
            Button(
                onClick = onRequestPermission,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = WpSubPill, contentColor = Color.Black),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.Rounded.Bluetooth, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Minta Izin Bluetooth", fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        bondedDevices.forEach { device ->
            val matched = device.matchedProfile != null
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(WpCard)
                    .border(1.dp, if (matched) WpGreen else Color.Transparent, RoundedCornerShape(18.dp))
                    .clickable { onSelectMatched(device) }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(device.name, color = WpTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(device.address, color = WpTextSecondary, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (matched) "Didukung" else "Umum",
                        color = if (matched) WpGreen else WpTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = device.batteryLevel?.let { "$it%" } ?: "--%",
                        color = WpTextPrimary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(130.dp))
    }
}
