package com.wearphones.app.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.wearphones.app.data.EarphoneId

data class BondedBtDevice(
    val name: String,
    val address: String,
    val batteryLevel: Int?,
    val matchedProfile: EarphoneId?
)

class BluetoothDeviceManager(private val context: Context) {

    fun hasBluetoothPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isBluetoothEnabled(): Boolean {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter?.isEnabled == true
    }

    @SuppressLint("MissingPermission")
    fun getBondedDevices(): List<BondedBtDevice> {
        if (!hasBluetoothPermission()) return emptyList()
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter: BluetoothAdapter = manager?.adapter ?: return emptyList()
        if (!adapter.isEnabled) return emptyList()

        return adapter.bondedDevices.orEmpty().map { device ->
            val name = device.name ?: "Perangkat Bluetooth"
            BondedBtDevice(
                name = name,
                address = device.address,
                batteryLevel = readBatteryLevel(device),
                matchedProfile = matchProfile(name)
            )
        }.sortedByDescending { it.matchedProfile != null }
    }

    private fun matchProfile(name: String): EarphoneId? {
        val lower = name.lowercase()
        return when {
            lower.contains("ne40") || lower.contains("htc") -> EarphoneId.HTC_NE40C
            lower.contains("gt2s") || lower.contains("vivan") || lower.contains("infinity") -> EarphoneId.VIVAN_GT2S
            else -> null
        }
    }

    private fun readBatteryLevel(device: BluetoothDevice): Int? {
        return try {
            val method = device.javaClass.getMethod("getBatteryLevel")
            val level = method.invoke(device) as? Int
            if (level != null && level in 0..100) level else null
        } catch (_: Exception) {
            null
        }
    }
}
