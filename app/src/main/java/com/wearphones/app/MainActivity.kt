package com.wearphones.app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.wearphones.app.audio.FindMySoundPlayer
import com.wearphones.app.audio.RealEqualizerController
import com.wearphones.app.audio.RealMediaController
import com.wearphones.app.audio.RealSleepNoisePlayer
import com.wearphones.app.bluetooth.BluetoothDeviceManager
import com.wearphones.app.bluetooth.BondedBtDevice
import com.wearphones.app.data.EarphoneId
import com.wearphones.app.data.htcNe40cProfile
import com.wearphones.app.data.vivanGt2sProfile
import com.wearphones.app.media.LiveMediaState
import com.wearphones.app.ui.components.MainTab
import com.wearphones.app.ui.components.MorphingDock
import com.wearphones.app.ui.screens.AuditSpecsScreen
import com.wearphones.app.ui.screens.BluetoothSettingsScreen
import com.wearphones.app.ui.screens.DeviceHomeScreen
import com.wearphones.app.ui.screens.EqualizerScreen
import com.wearphones.app.ui.screens.FindEarbudsScreen
import com.wearphones.app.ui.screens.SleepTimerScreen
import com.wearphones.app.ui.screens.SoundPlayerScreen
import com.wearphones.app.ui.screens.TranslationScreen
import com.wearphones.app.ui.theme.WearPhonesTheme
import com.wearphones.app.ui.theme.WpBackground
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private lateinit var btManager: BluetoothDeviceManager
    private lateinit var mediaController: RealMediaController
    private val eqController = RealEqualizerController()
    private val sleepPlayer = RealSleepNoisePlayer()
    private val sonarPlayer = FindMySoundPlayer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        btManager = BluetoothDeviceManager(this)
        mediaController = RealMediaController(this)
        eqController.init()
        tts = TextToSpeech(this, this)

        setContent {
            WearPhonesTheme {
                WearPhonesApp(
                    btManager = btManager,
                    mediaController = mediaController,
                    eqController = eqController,
                    sleepPlayer = sleepPlayer,
                    sonarPlayer = sonarPlayer,
                    onSpeak = { text ->
                        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "wp_tts")
                    }
                )
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("id", "ID")
        }
    }

    override fun onDestroy() {
        sleepPlayer.stop()
        sonarPlayer.stop()
        eqController.release()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun WearPhonesApp(
    btManager: BluetoothDeviceManager,
    mediaController: RealMediaController,
    eqController: RealEqualizerController,
    sleepPlayer: RealSleepNoisePlayer,
    sonarPlayer: FindMySoundPlayer,
    onSpeak: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val liveMedia by LiveMediaState.info.collectAsState()

    var selectedTab by remember { mutableStateOf(MainTab.DEVICE) }
    var selectedSubIndex by remember { mutableIntStateOf(0) }
    var selectedEarphone by remember { mutableStateOf(EarphoneId.HTC_NE40C) }
    var selectedModeIndex by remember { mutableIntStateOf(0) }

    var hasBtPerm by remember { mutableStateOf(btManager.hasBluetoothPermission()) }
    var bondedDevices by remember { mutableStateOf<List<BondedBtDevice>>(emptyList()) }
    var realBatteryLevel by remember { mutableStateOf<Int?>(null) }
    var isConnectedBt by remember { mutableStateOf(false) }

    var volumeFraction by remember { mutableFloatStateOf(mediaController.getVolumeFraction()) }

    var isNoisePlaying by remember { mutableStateOf(false) }
    var activeSoundName by remember { mutableStateOf("") }
    var sleepMinutesLeft by remember { mutableIntStateOf(0) }

    var recognizedText by remember { mutableStateOf("") }
    var isListeningVoice by remember { mutableStateOf(false) }

    fun refreshBluetooth() {
        hasBtPerm = btManager.hasBluetoothPermission()
        if (hasBtPerm) {
            val list = btManager.getBondedDevices()
            bondedDevices = list
            val connectedMatch = list.firstOrNull { it.isConnected && it.matchedProfile != null }
                ?: list.firstOrNull { it.isConnected }
            isConnectedBt = connectedMatch != null
            realBatteryLevel = connectedMatch?.batteryLevel
            connectedMatch?.matchedProfile?.let { selectedEarphone = it }
        }
    }

    // Listen to live Bluetooth connect/disconnect & battery updates
    DisposableEffect(Unit) {
        val receiver = btManager.registerStateReceiver { refreshBluetooth() }
        refreshBluetooth()
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
        }
    }

    // Real sleep countdown timer that stops noise & pauses system music
    LaunchedEffect(sleepMinutesLeft) {
        if (sleepMinutesLeft > 0) {
            delay(60_000)
            sleepMinutesLeft -= 1
            if (sleepMinutesLeft == 0) {
                sleepPlayer.stop()
                isNoisePlaying = false
                mediaController.pauseIfPlaying()
            }
        }
    }

    val btPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { refreshBluetooth() }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListeningVoice = false
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        if (!matches.isNullOrEmpty()) {
            recognizedText = matches[0]
        }
    }

    val profile = if (selectedEarphone == EarphoneId.HTC_NE40C) htcNe40cProfile else vivanGt2sProfile

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WpBackground)
            .statusBarsPadding()
    ) {
        when (selectedTab) {
            MainTab.DEVICE -> DeviceHomeScreen(
                profile = profile,
                selectedModeIndex = selectedModeIndex,
                realBatteryLevel = realBatteryLevel,
                isBluetoothConnected = isConnectedBt,
                onSelectProfile = {
                    selectedEarphone = it
                    selectedModeIndex = 0
                },
                onSelectMode = { selectedModeIndex = it }
            )

            MainTab.SOUND -> when (selectedSubIndex) {
                0 -> SoundPlayerScreen(
                    mediaInfo = liveMedia,
                    volumeFraction = volumeFraction,
                    onPlayPause = {
                        mediaController.playPause()
                        LiveMediaState.refreshFromSystem(context)
                    },
                    onNext = {
                        mediaController.next()
                        LiveMediaState.refreshFromSystem(context)
                    },
                    onPrev = {
                        mediaController.previous()
                        LiveMediaState.refreshFromSystem(context)
                    },
                    onVolumeChange = {
                        volumeFraction = it
                        mediaController.setVolumeFraction(it)
                    },
                    onRefreshMedia = { LiveMediaState.refreshFromSystem(context) }
                )

                1 -> EqualizerScreen(
                    isSystemEqReady = eqController.isAvailable,
                    onApplyCurve = { eqController.applyCurve(it) }
                )

                else -> SleepTimerScreen(
                    isNoisePlaying = isNoisePlaying,
                    activeSoundName = activeSoundName,
                    minutesLeft = sleepMinutesLeft,
                    onToggleSound = { name ->
                        if (isNoisePlaying && activeSoundName == name) {
                            sleepPlayer.stop()
                            isNoisePlaying = false
                        } else {
                            activeSoundName = name
                            isNoisePlaying = true
                            sleepPlayer.start(scope, name)
                        }
                    },
                    onSetTimer = { sleepMinutesLeft = it }
                )
            }

            MainTab.TRANSLATE -> TranslationScreen(
                showPhraseInput = selectedSubIndex == 1,
                recognizedText = recognizedText,
                isListening = isListeningVoice,
                onStartVoiceInput = {
                    try {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
                        }
                        isListeningVoice = true
                        speechLauncher.launch(intent)
                    } catch (_: Exception) {
                        isListeningVoice = false
                    }
                },
                onSpeakText = onSpeak
            )

            MainTab.PROFILE -> when (selectedSubIndex) {
                0 -> AuditSpecsScreen()
                1 -> FindEarbudsScreen(onPing = { channel ->
                    scope.launch { sonarPlayer.playSonarPing(channel) }
                })
                else -> BluetoothSettingsScreen(
                    hasPermission = hasBtPerm,
                    isBtEnabled = btManager.isBluetoothEnabled(),
                    bondedDevices = bondedDevices,
                    onRequestPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            btPermLauncher.launch(
                                arrayOf(
                                    Manifest.permission.BLUETOOTH_CONNECT,
                                    Manifest.permission.BLUETOOTH_SCAN
                                )
                            )
                        } else {
                            refreshBluetooth()
                        }
                    },
                    onRefreshDevices = { refreshBluetooth() },
                    onSelectMatched = { device ->
                        device.matchedProfile?.let { selectedEarphone = it }
                        isConnectedBt = device.isConnected
                        realBatteryLevel = device.batteryLevel
                        selectedTab = MainTab.DEVICE
                    }
                )
            }
        }

        MorphingDock(
            selectedTab = selectedTab,
            selectedSubTabIndex = selectedSubIndex,
            onSelectTab = { tab ->
                if (tab != selectedTab) {
                    selectedTab = tab
                    selectedSubIndex = 0
                }
            },
            onSelectSubTab = { selectedSubIndex = it },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
