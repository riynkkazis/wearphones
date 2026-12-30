package com.wearphones.app.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Hearing
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.wearphones.app.media.LiveMediaInfo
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
    realBatteryLevel: Int?,
    isBluetoothConnected: Boolean,
    onSelectProfile: (EarphoneId) -> Unit,
    onSelectMode: (Int) -> Unit
) {
    var showDevicePicker by remember { mutableStateOf(false) }
    var expandHoldGestures by remember { mutableStateOf(false) }

    // Jujur: hanya tampilkan baterai asli dari Android Bluetooth (tanpa angka demo palsu)
    val leftPct = if (isBluetoothConnected) realBatteryLevel else null
    val rightPct = if (isBluetoothConnected) realBatteryLevel else null
    val casePct: Int? = null // Android standar tidak mengirim baterai case tanpa protokol privat vendor
    val caseText = casePct?.let { "$it%" } ?: if (isBluetoothConnected) "ON" else "--"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Animated side-by-side hardware (ref 232281.jpg)
        EarphoneHeroAnimation(
            earphoneId = profile.id,
            caseBatteryText = caseText
        )

        // 3 thin crisp green circular battery rings (ref 232281.jpg)
        BatteryRingsRow(
            leftPct = leftPct,
            rightPct = rightPct,
            casePct = casePct,
            isCharging = isBluetoothConnected
        )

        Spacer(modifier = Modifier.height(26.dp))

        // Grouped Name row ("Nom | Beats Studio Buds >" style from ref 232281.jpg)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(WpCard)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDevicePicker = !showDevicePicker }
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Nama", color = WpTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profile.name,
                        color = WpTextSecondary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = WpTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            AnimatedVisibility(visible = showDevicePicker) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    supportedProfiles.forEach { item ->
                        val active = item.id == profile.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) WpCardElevated else Color.Transparent)
                                .clickable {
                                    onSelectProfile(item.id)
                                    showDevicePicker = false
                                }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.name, color = WpTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(item.subtitle, color = WpTextSecondary, fontSize = 11.sp)
                            }
                            if (active) {
                                Text("Aktif", color = WpGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Listening Mode segmented control with icons (ref 232281.jpg "Mode d'écoute")
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Mode dengar",
                color = WpTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val icons = listOf(
                    Icons.Outlined.Hearing,
                    Icons.Outlined.GraphicEq,
                    Icons.Outlined.SportsEsports
                )
                profile.modes.forEachIndexed { idx, modeName ->
                    val active = idx == selectedModeIndex
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectMode(idx) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(CircleShape)
                                .background(if (active) Color(0xFF636366) else WpCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icons.getOrElse(idx) { Icons.Outlined.Hearing },
                                contentDescription = modeName,
                                tint = if (active) Color.White else WpTextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = modeName,
                            color = if (active) WpTextPrimary else WpTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                    if (idx < profile.modes.lastIndex) {
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = profile.noiseControlNote,
                color = WpTextSecondary,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Press & Hold row (ref 232281.jpg "Maintenir appuyé")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(WpCard)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandHoldGestures = !expandHoldGestures }
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tahan tekan", color = WpTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = WpTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            AnimatedVisibility(visible = expandHoldGestures) {
                Column(modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 14.dp)) {
                    profile.touchControls.forEachIndexed { idx, item ->
                        if (idx > 0) {
                            HorizontalDivider(color = WpDivider, modifier = Modifier.padding(vertical = 8.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.gesture, color = WpTextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Text(item.action, color = WpTextSecondary, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Sesuaikan aksi ketuk & tahan untuk ${profile.name}.",
            color = WpTextSecondary,
            fontSize = 12.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Call Controls grouped card (ref 232281.jpg "Commandes d'appel")
        Text(
            text = "Kontrol panggilan",
            color = WpTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, bottom = 8.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(WpCard)
                .padding(horizontal = 18.dp, vertical = 4.dp)
        ) {
            CallControlRow("Jawab panggilan", "Ketuk dua kali")
            HorizontalDivider(color = WpDivider)
            CallControlRow("Akhiri panggilan", "Ketuk dua kali")
            if (profile.id == EarphoneId.VIVAN_GT2S) {
                HorizontalDivider(color = WpDivider)
                CallControlRow("Tolak panggilan", "Tahan 2 detik L/R")
            }
        }

        Spacer(modifier = Modifier.height(140.dp))
    }
}

@Composable
private fun CallControlRow(title: String, action: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = WpTextPrimary, fontSize = 15.sp)
        Text(action, color = WpTextSecondary, fontSize = 14.sp)
    }
}

@Composable
fun SoundPlayerScreen(
    mediaInfo: LiveMediaInfo,
    volumeFraction: Float,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onRefreshMedia: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onRefreshMedia()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(34.dp))

        // Dramatic moody glowing open-case player (ref 232280.jpg)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Color(0xFF040404)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                // White inner halo glow matching ref 232280.jpg
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color.White.copy(alpha = if (mediaInfo.isPlaying) 0.42f else 0.22f),
                            Color.White.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy - 34f),
                        radius = 300f
                    ),
                    radius = 300f,
                    center = Offset(cx, cy - 34f)
                )

                // Open lid rim glow
                drawRoundRect(
                    color = Color.White.copy(alpha = if (mediaInfo.isPlaying) 0.92f else 0.55f),
                    topLeft = Offset(cx - 210f, cy - 132f),
                    size = Size(420f, 146f),
                    cornerRadius = CornerRadius(58f, 58f),
                    style = Stroke(width = 7f)
                )

                // Lower case shell
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF222224), Color(0xFF09090B))),
                    topLeft = Offset(cx - 210f, cy + 12f),
                    size = Size(420f, 136f),
                    cornerRadius = CornerRadius(54f, 54f)
                )

                // Two glowing earbuds peeking inside case
                drawCircle(color = Color(0xFF2E2E32), radius = 38f, center = Offset(cx - 115f, cy + 12f))
                drawCircle(color = Color(0xFF2E2E32), radius = 38f, center = Offset(cx + 115f, cy + 12f))

                // Case status LED
                drawCircle(
                    color = Color.White.copy(alpha = if (mediaInfo.isPlaying) 1f else 0.5f),
                    radius = 6f,
                    center = Offset(cx, cy + 84f)
                )
            }

            // Inside-lid real media metadata & controls (ref 232280.jpg)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 42.dp)
                    .padding(bottom = 112.dp)
            ) {
                Text(
                    text = mediaInfo.title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = mediaInfo.artist,
                    color = Color(0xFFD0D0D2),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPrev, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    IconButton(onClick = onPlayPause, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = if (mediaInfo.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Real system volume slider
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(WpCard)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Volume Media Sistem", color = WpTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("${(volumeFraction * 100).toInt()}%", color = WpAccent, fontSize = 13.sp)
            }
            Slider(
                value = volumeFraction,
                onValueChange = onVolumeChange,
                colors = SliderDefaults.colors(
                    thumbColor = WpSubPill,
                    activeTrackColor = WpSubPill,
                    inactiveTrackColor = WpCardElevated
                )
            )
        }

        if (!mediaInfo.hasAccess) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = WpSubPill, contentColor = Color.Black),
                shape = RoundedCornerShape(22.dp)
            ) {
                Text("Aktifkan Pembaca Judul Lagu (Spotify/YT)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(140.dp))
    }
}

@Composable
fun EqualizerScreen(
    isSystemEqReady: Boolean,
    onApplyCurve: (List<Float>) -> Unit
) {
    var selectedPreset by remember { mutableStateOf(eqPresets.first().name) }
    var bands by remember { mutableStateOf(eqPresets.first().bands) }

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
                Text("Equalizer", color = WpTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (isSystemEqReady) "Terhubung ke Android AudioFX" else "AudioFX dibatasi oleh sistem HP",
                    color = if (isSystemEqReady) WpGreen else WpTextSecondary,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            onApplyCurve(preset.bands)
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(WpCard)
                .padding(16.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val midY = h / 2f
                drawLine(WpDivider, Offset(0f, midY), Offset(w, midY), strokeWidth = 2f)
                val stepX = w / (bands.size - 1)
                val path = Path()
                bands.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = midY - (v / 10f) * (h * 0.42f)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, WpAccent, style = Stroke(width = 5f, cap = StrokeCap.Round))
                bands.forEachIndexed { idx, v ->
                    drawCircle(WpSubPill, 6f, Offset(idx * stepX, midY - (v / 10f) * (h * 0.42f)))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(WpCard)
                .padding(14.dp)
        ) {
            bands.forEachIndexed { idx, value ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("${eqFreqLabels[idx]}Hz", color = WpTextSecondary, fontSize = 11.sp, modifier = Modifier.width(46.dp))
                    Slider(
                        value = value,
                        onValueChange = { newVal ->
                            selectedPreset = "Custom"
                            val updated = bands.toMutableList().apply { this[idx] = newVal }
                            bands = updated
                            onApplyCurve(updated)
                        },
                        valueRange = -10f..10f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = WpAccent,
                            activeTrackColor = WpAccent,
                            inactiveTrackColor = WpCardElevated
                        )
                    )
                    Text("${if (value >= 0) "+" else ""}${value.toInt()}", color = WpTextPrimary, fontSize = 11.sp, modifier = Modifier.width(28.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(140.dp))
    }
}

@Composable
fun SleepTimerScreen(
    isNoisePlaying: Boolean,
    activeSoundName: String,
    minutesLeft: Int,
    onToggleSound: (String) -> Unit,
    onSetTimer: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text("Audio Tidur", color = WpTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(
            text = when {
                isNoisePlaying && minutesLeft > 0 -> "Memutar $activeSoundName · Berhenti dalam $minutesLeft mnt"
                isNoisePlaying -> "Memutar $activeSoundName (AudioTrack asli)"
                else -> "Generator noise asli untuk bantu tidur"
            },
            color = if (isNoisePlaying) WpGreen else WpTextSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        sleepSounds.forEach { sound ->
            val playingThis = isNoisePlaying && activeSoundName == sound.name
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (playingThis) WpCardElevated else WpCard)
                    .border(1.dp, if (playingThis) WpGreen else Color.Transparent, RoundedCornerShape(18.dp))
                    .clickable { onToggleSound(sound.name) }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(sound.name, color = WpTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(sound.subtitle, color = WpTextSecondary, fontSize = 12.sp)
                }
                Icon(
                    imageVector = if (playingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = if (playingThis) WpGreen else WpSubPill
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Timer Otomatis (Jeda Musik + Noise)", color = WpTextSecondary, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(15, 30, 60, 0).forEach { mins ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (minutesLeft == mins && mins > 0) WpSubPill else WpCard)
                        .clickable { onSetTimer(mins) }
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

        Spacer(modifier = Modifier.height(140.dp))
    }
}

@Composable
fun TranslationScreen(
    showPhraseInput: Boolean,
    recognizedText: String,
    isListening: Boolean,
    onStartVoiceInput: () -> Unit,
    onSpeakText: (String) -> Unit
) {
    var inputText by remember(recognizedText) {
        mutableStateOf(if (recognizedText.isNotBlank()) recognizedText else "Halo, di mana pintu keberangkatan?")
    }
    var activeMode by remember { mutableStateOf(translationModes.first().title) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text("Terjemahan AI", color = WpTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Input mikrofon Android SpeechRecognizer + TTS", color = WpTextSecondary, fontSize = 13.sp)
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
                    if (active) Text("Aktif", color = WpAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                label = { Text("Teks hasil suara / ketikan") },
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
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onStartVoiceInput,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = WpCardElevated, contentColor = WpTextPrimary),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Icon(Icons.Outlined.Mic, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isListening) "Mendengarkan..." else "Rekam")
                }
                Button(
                    onClick = { onSpeakText(inputText) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = WpSubPill, contentColor = Color.Black),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Putar TTS", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(140.dp))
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
                if (idx > 0) HorizontalDivider(color = WpDivider.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(row.label, color = WpTextSecondary, fontSize = 11.sp, modifier = Modifier.weight(0.9f))
                    Text(row.htcValue, color = WpTextPrimary, fontSize = 11.sp, modifier = Modifier.weight(1.1f))
                    Text(row.vivanValue, color = WpTextPrimary, fontSize = 11.sp, modifier = Modifier.weight(1.1f))
                }
            }
        }

        Spacer(modifier = Modifier.height(140.dp))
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
        Text("Sonar 2,6 kHz via Android AudioTrack stereo", color = WpTextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(34.dp))

        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(WpCard)
                .border(2.dp, WpAccent.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.NotificationsActive, null, tint = WpAccent, modifier = Modifier.size(64.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { onPing("L") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = WpCard, contentColor = WpTextPrimary)
            ) { Text("Kiri") }
            Button(
                onClick = { onPing("BOTH") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = WpSubPill, contentColor = Color.Black)
            ) { Text("Keduanya", fontWeight = FontWeight.SemiBold) }
            Button(
                onClick = { onPing("R") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = WpCard, contentColor = WpTextPrimary)
            ) { Text("Kanan") }
        }

        Spacer(modifier = Modifier.height(140.dp))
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
                Text("Bluetooth", color = WpTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = when {
                        !hasPermission -> "Izin Bluetooth belum aktif"
                        !isBtEnabled -> "Bluetooth HP sedang nonaktif"
                        else -> "${bondedDevices.size} perangkat terpasang"
                    },
                    color = WpTextSecondary,
                    fontSize = 13.sp
                )
            }
            IconButton(onClick = onRefreshDevices) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = WpAccent)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (!hasPermission) {
            Button(
                onClick = onRequestPermission,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = WpSubPill, contentColor = Color.Black),
                shape = RoundedCornerShape(22.dp)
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
                    .border(
                        1.dp,
                        when {
                            device.isConnected -> WpGreen
                            matched -> WpAccent.copy(alpha = 0.6f)
                            else -> Color.Transparent
                        },
                        RoundedCornerShape(18.dp)
                    )
                    .clickable { onSelectMatched(device) }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(device.name, color = WpTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(
                        text = if (device.isConnected) "Terhubung · ${device.address}" else device.address,
                        color = if (device.isConnected) WpGreen else WpTextSecondary,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = device.batteryLevel?.let { "$it%" } ?: "--%",
                    color = WpTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(140.dp))
    }
}
