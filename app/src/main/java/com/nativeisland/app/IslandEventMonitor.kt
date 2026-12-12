package com.nativeisland.app

import android.app.DownloadManager
import android.app.NotificationManager
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.nfc.NfcAdapter
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.PowerManager
import android.provider.Settings
import android.net.wifi.WifiManager

class IslandEventMonitor(private val context: Context, private val onEvent: (String, String, String) -> Unit) {
    private val handler = Handler(context.mainLooper)
    private val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val camera = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private var started = false
    private var batteryState = -1
    private var batteryLevel = -1
    private var vpnState: Boolean? = null
    private var torchState: Boolean? = null
    private var adbState: Int? = null
    private var wirelessAdbState: Int? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, intent: Intent?) {
            intent ?: return
            when (intent.action) {
                WifiManager.WIFI_STATE_CHANGED_ACTION -> when (intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN)) {
                    WifiManager.WIFI_STATE_ENABLED -> event("Wi-Fi", "Wi-Fi on", "Wireless network enabled", "◉")
                    WifiManager.WIFI_STATE_DISABLED -> event("Wi-Fi", "Wi-Fi off", "Wireless network disabled", "◉")
                }
                BluetoothAdapter.ACTION_STATE_CHANGED -> when (intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)) {
                    BluetoothAdapter.STATE_ON -> event("Bluetooth", "Bluetooth on", "Bluetooth is enabled", "ᛒ")
                    BluetoothAdapter.STATE_OFF -> event("Bluetooth", "Bluetooth off", "Bluetooth is disabled", "ᛒ")
                }
                BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED -> when (intent.getIntExtra(BluetoothAdapter.EXTRA_CONNECTION_STATE, BluetoothAdapter.STATE_DISCONNECTED)) {
                    BluetoothAdapter.STATE_CONNECTED -> event("Bluetooth", "Device connected", "A Bluetooth device connected", "ᛒ")
                    BluetoothAdapter.STATE_DISCONNECTED -> event("Bluetooth", "Device disconnected", "A Bluetooth device disconnected", "ᛒ")
                }
                NfcAdapter.ACTION_ADAPTER_STATE_CHANGED -> when (intent.getIntExtra(NfcAdapter.EXTRA_ADAPTER_STATE, NfcAdapter.STATE_OFF)) {
                    NfcAdapter.STATE_ON -> event("NFC", "NFC on", "Contactless communication enabled", "◉")
                    NfcAdapter.STATE_OFF -> event("NFC", "NFC off", "Contactless communication disabled", "◉")
                }
                Intent.ACTION_POWER_CONNECTED -> event("Battery", "Charging", "Power connected", "⚡")
                Intent.ACTION_POWER_DISCONNECTED -> event("Battery", "Unplugged", "Charger disconnected", "🔋")
                Intent.ACTION_BATTERY_LOW -> event("Battery", "Low battery", "Battery level is low", "▰")
                Intent.ACTION_BATTERY_CHANGED -> batteryChanged(intent)
                PowerManager.ACTION_POWER_SAVE_MODE_CHANGED -> {
                    val enabled = (context.getSystemService(Context.POWER_SERVICE) as PowerManager).isPowerSaveMode
                    event("Battery", if (enabled) "Battery Saver on" else "Battery Saver off", if (enabled) "Power saving enabled" else "Power saving disabled", "🔋")
                }
                AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                    val title = when (audio.ringerMode) {
                        AudioManager.RINGER_MODE_SILENT -> "Silent mode"
                        AudioManager.RINGER_MODE_VIBRATE -> "Vibrate mode"
                        else -> "Ring mode"
                    }
                    event("Sound", title, "Ringer mode changed", "♫")
                }
                NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED -> {
                    val enabled = notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
                    event("Do Not Disturb", if (enabled) "Do Not Disturb on" else "Do Not Disturb off", if (enabled) "Interruptions are silenced" else "Interruptions are allowed", "☾")
                }
                "android.hardware.usb.action.USB_DEVICE_ATTACHED" -> event("USB", "USB connected", "A USB device was connected", "⌁")
                "android.hardware.usb.action.USB_DEVICE_DETACHED" -> event("USB", "USB disconnected", "A USB device was disconnected", "⌁")
                "android.hardware.usb.action.USB_STATE" -> if (intent.getBooleanExtra("connected", false)) event("USB", "USB connected", "USB connection detected", "⌁")
                "android.net.wifi.WIFI_AP_STATE_CHANGED" -> {
                    val state = intent.getIntExtra("wifi_state", 0)
                    if (state == 13) event("Hotspot", "Hotspot on", "Personal hotspot is active", "◉")
                    if (state == 11) event("Hotspot", "Hotspot off", "Personal hotspot is inactive", "◉")
                }
                Intent.ACTION_PACKAGE_ADDED -> event("Apps", "App installed", intent.data?.schemeSpecificPart ?: "Installation complete", "↓")
                Intent.ACTION_PACKAGE_REMOVED -> if (!intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) event("Apps", "App uninstalled", intent.data?.schemeSpecificPart ?: "App removed", "▣")
                DownloadManager.ACTION_DOWNLOAD_COMPLETE -> event("Downloads", "Download completed", "Your download is ready", "↓")
            }
        }
    }

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (torchState == null) { torchState = enabled; return }
            if (torchState == enabled) return
            torchState = enabled
            event("Flashlight", if (enabled) "Flashlight on" else "Flashlight off", if (enabled) "Torch is active" else "Torch is off", "ϟ")
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = checkVpn()
        override fun onLost(network: Network) = checkVpn()
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = checkVpn()
    }

    private val settingsObserver = object : ContentObserver(handler) {
        override fun onChange(selfChange: Boolean) {
            val adb = Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0)
            if (adbState != null && adbState != adb) event("Debugging", if (adb == 1) "USB debugging on" else "USB debugging off", "Developer setting changed", "⌘")
            adbState = adb
            val wireless = Settings.Global.getInt(context.contentResolver, "adb_wifi_enabled", 0)
            if (wirelessAdbState != null && wirelessAdbState != wireless) event("Debugging", if (wireless == 1) "Wireless debugging on" else "Wireless debugging off", "Wireless debugging setting changed", "⌘")
            wirelessAdbState = wireless
        }
    }

    fun start() {
        if (started) return
        started = true
        val system = IntentFilter().apply {
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
            addAction(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_BATTERY_LOW)
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
            addAction("android.hardware.usb.action.USB_DEVICE_ATTACHED")
            addAction("android.hardware.usb.action.USB_DEVICE_DETACHED")
            addAction("android.hardware.usb.action.USB_STATE")
            addAction("android.net.wifi.WIFI_AP_STATE_CHANGED")
        }
        register(system)
        val packages = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }
        register(packages)
        try { camera.registerTorchCallback(torchCallback, handler) } catch (_: Exception) { }
        try { connectivity.registerDefaultNetworkCallback(networkCallback); checkVpn() } catch (_: Exception) { }
        try {
            context.contentResolver.registerContentObserver(Settings.Global.getUriFor(Settings.Global.ADB_ENABLED), false, settingsObserver)
            context.contentResolver.registerContentObserver(Settings.Global.getUriFor("adb_wifi_enabled"), false, settingsObserver)
            settingsObserver.onChange(false)
        } catch (_: Exception) { }
    }

    private fun register(filter: IntentFilter) {
        if (Build.VERSION.SDK_INT >= 33) context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        else @Suppress("DEPRECATION") context.registerReceiver(receiver, filter)
    }

    private fun batteryChanged(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val current = if (charging) 1 else 0
        if (batteryState != -1 && current != batteryState) event("Battery", if (charging) "Charging" else "Unplugged", if (charging) "Power connected" else "Power disconnected", "⚡")
        if (level in 0..20 && batteryLevel > 20) event("Battery", "Low battery", "$level% remaining", "▰")
        batteryState = current
        if (level >= 0) batteryLevel = level
    }

    private fun checkVpn() {
        val active = try { connectivity.allNetworks.any { n -> connectivity.getNetworkCapabilities(n)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true } } catch (_: Exception) { false }
        if (vpnState != null && vpnState != active) event("VPN", if (active) "VPN connected" else "VPN disconnected", if (active) "A VPN connection is active" else "VPN connection ended", "⬡")
        vpnState = active
    }

    private fun event(category: String, title: String, detail: String, icon: String) {
        onEvent(category, title, "$icon  $detail")
    }

    fun stop() {
        if (!started) return
        started = false
        try { context.unregisterReceiver(receiver) } catch (_: Exception) { }
        try { camera.unregisterTorchCallback(torchCallback) } catch (_: Exception) { }
        try { connectivity.unregisterNetworkCallback(networkCallback) } catch (_: Exception) { }
        try { context.contentResolver.unregisterContentObserver(settingsObserver) } catch (_: Exception) { }
    }
}
