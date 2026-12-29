package com.wearphones.app

import android.Manifest
import android.os.Build
import android.os.Bundle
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wearphones.app.audio.FindMySoundPlayer
import com.wearphones.app.bluetooth.BluetoothDeviceManager
import com.wearphones.app.bluetooth.BondedBtDevice
import com.wearphones.app.data.EarphoneId
import com.wearphones.app.data.htcNe40cProfile
import com.wearphones.app.data.vivanGt2sProfile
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
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private lateinit var btManager: BluetoothDeviceManager
    private val sonarPlayer = FindMySoundPlayer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        btManager = BluetoothDeviceManager(this)
        tts = TextToSpeech(this, this)

        setContent {
            WearPhonesTheme {
                WearPhonesApp(
                    btManager = btManager,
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
        sonarPlayer.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun WearPhonesApp(
    btManager: BluetoothDeviceManager,
    sonarPlayer: FindMySoundPlayer,
    onSpeak: (String) -> Unit
) {
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(MainTab.DEVICE) }
    var selectedSubIndex by remember { mutableIntStateOf(0) }
    var selectedEarphone by remember { mutableStateOf(EarphoneId.HTC_NE40C) }
    var selectedModeIndex by remember { mutableIntStateOf(0) }

    var hasBtPerm by remember { mutableStateOf(btManager.hasBluetoothPermission()) }
    var bondedDevices by remember { mutableStateOf<List<BondedBtDevice>>(emptyList()) }
    var realBatteryOverride by remember { mutableStateOf<Int?>(null) }
    var isMatchedBt by remember { mutableStateOf(false) }

    fun refreshBluetooth() {
        hasBtPerm = btManager.hasBluetoothPermission()
        if (hasBtPerm) {
            val list = btManager.getBondedDevices()
            bondedDevices = list
            val firstMatch = list.firstOrNull { it.matchedProfile != null }
            if (firstMatch != null) {
                isMatchedBt = true
                realBatteryOverride = firstMatch.batteryLevel
                firstMatch.matchedProfile?.let { selectedEarphone = it }
            }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshBluetooth()
    }

    LaunchedEffect(Unit) {
        refreshBluetooth()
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
                realBatteryOverride = realBatteryOverride,
                isBluetoothMatched = isMatchedBt,
                onSelectProfile = {
                    selectedEarphone = it
                    selectedModeIndex = 0
                },
                onSelectMode = { selectedModeIndex = it },
                onOpenAudit = {
                    selectedTab = MainTab.PROFILE
                    selectedSubIndex = 0
                },
                onOpenFind = {
                    selectedTab = MainTab.PROFILE
                    selectedSubIndex = 1
                }
            )

            MainTab.SOUND -> when (selectedSubIndex) {
                0 -> SoundPlayerScreen(profile = profile)
                1 -> EqualizerScreen()
                else -> SleepTimerScreen()
            }

            MainTab.TRANSLATE -> TranslationScreen(
                showPhraseInput = selectedSubIndex == 1,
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
                            permLauncher.launch(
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
                        device.matchedProfile?.let {
                            selectedEarphone = it
                            isMatchedBt = true
                            realBatteryOverride = device.batteryLevel
                            selectedTab = MainTab.DEVICE
                        }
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
