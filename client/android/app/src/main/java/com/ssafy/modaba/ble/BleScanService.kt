package com.ssafy.modaba.ble

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.ssafy.modaba.R
import com.ssafy.modaba.app.MainActivity

class BleScanService : Service() {
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        manager.adapter
    }
    private val scanner by lazy { bluetoothAdapter?.bluetoothLeScanner }
    private val advertiser by lazy { bluetoothAdapter?.bluetoothLeAdvertiser }
    private val scanSettings = ScanSettings.Builder()
        .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
        .build()
    private val advertiseSettings = AdvertiseSettings.Builder()
        .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
        .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
        .setConnectable(false)
        .build()
    private var wakeLock: PowerManager.WakeLock? = null
    private var isScanning = false
    private var isAdvertising = false
    private var pendingAdvertiseId: String? = null
    private var currentAdvertiseId: String? = null
    private var targetHoldStartMs: Long? = null
    private var targetTagged = false
    private var currentTargetId: String? = null

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device ?: return
            val address = try {
                device.address
            } catch (_: SecurityException) {
                return
            }
            val name = try {
                device.name
            } catch (_: SecurityException) {
                null
            }
            val targetId = BleScanStore.targetId.value
            if (targetId != currentTargetId.orEmpty()) {
                currentTargetId = targetId.ifBlank { null }
                targetHoldStartMs = null
                targetTagged = false
                BleScanStore.setTargetTagged(false)
                BleScanStore.setTargetRssi(null)
            }
            val advertisedId = extractAdvertisedId(result)
            BleScanStore.updateDevice(
                BleDevice(
                    address = address,
                    name = name,
                    advertisedId = advertisedId,
                    rssi = result.rssi,
                    lastSeen = System.currentTimeMillis()
                )
            )
            if (targetId.isNotBlank() && advertisedId == targetId) {
                handleTargetRssi(result.rssi)
            }
        }

        override fun onScanFailed(errorCode: Int) {
            BleScanStore.setMessage("스캔 실패: $errorCode")
            stopScanning()
            stopSelf()
        }
    }

    private val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
            isAdvertising = true
            currentAdvertiseId = pendingAdvertiseId
            pendingAdvertiseId = null
            BleScanStore.setAdvertising(true)
        }

        override fun onStartFailure(errorCode: Int) {
            isAdvertising = false
            pendingAdvertiseId = null
            BleScanStore.setAdvertising(false)
            BleScanStore.setMessage("광고 시작 실패: $errorCode")
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        BleScanStore.setMyId(BleIdStore.getOrCreate(this))
        when (intent?.action) {
            ACTION_STOP -> {
                stopScanning()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_REFRESH -> {
                if (isScanning) {
                    startAdvertising()
                } else {
                    stopAdvertising()
                }
                return START_STICKY
            }
            else -> {
                if (!hasPermissions()) {
                    BleScanStore.setMessage("스캔 권한이 필요합니다.")
                    stopSelf()
                    return START_NOT_STICKY
                }
                startForeground(NOTIFICATION_ID, buildNotification())
                startScanning()
                return START_STICKY
            }
        }
    }

    override fun onDestroy() {
        stopScanning()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startScanning() {
        if (isScanning) return
        targetHoldStartMs = null
        targetTagged = false
        BleScanStore.setTargetTagged(false)
        val adapter = bluetoothAdapter
        if (!hasPermissions()) {
            BleScanStore.setMessage("스캔 권한이 필요합니다.")
            stopSelf()
            return
        }
        if (adapter == null) {
            BleScanStore.setMessage("블루투스를 지원하지 않습니다.")
            stopSelf()
            return
        }
        if (!adapter.isEnabled) {
            BleScanStore.setMessage("블루투스가 꺼져 있습니다.")
            stopSelf()
            return
        }
        if (scanner == null) {
            BleScanStore.setMessage("BLE 스캐너를 사용할 수 없습니다.")
            stopSelf()
            return
        }

        try {
            acquireWakeLock()
            scanner?.startScan(null, scanSettings, scanCallback)
            isScanning = true
            BleScanStore.setScanning(true)
            BleScanStore.setMessage(null)
            startAdvertising()
        } catch (_: SecurityException) {
            BleScanStore.setMessage("스캔 권한이 필요합니다.")
            stopSelf()
        }
    }

    private fun stopScanning() {
        if (isScanning) {
            try {
                scanner?.stopScan(scanCallback)
            } catch (_: Exception) {
                // Ignore stop failures.
            }
            isScanning = false
        }
        BleScanStore.setScanning(false)
        targetHoldStartMs = null
        targetTagged = false
        BleScanStore.setTargetTagged(false)
        stopAdvertising()
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    @SuppressLint("WakelockTimeout")
    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Modaba:BleScan")
            .apply {
                setReferenceCounted(false)
                acquire()
            }
    }

    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) {
                it.release()
            }
        }
        wakeLock = null
    }

    private fun extractAdvertisedId(result: ScanResult): String? {
        val record = result.scanRecord ?: return null
        val data = record.getServiceData(BLE_ID_SERVICE_UUID) ?: return null
        return data.toString(Charsets.UTF_8).trim().takeIf { it.isNotBlank() }
    }

    private fun startAdvertising() {
        val adapter = bluetoothAdapter
        if (adapter == null) {
            BleScanStore.setMessage("블루투스를 지원하지 않습니다.")
            stopAdvertising()
            return
        }
        if (!adapter.isEnabled) {
            BleScanStore.setMessage("블루투스가 꺼져 있습니다.")
            stopAdvertising()
            return
        }
        val advertiserInstance = advertiser
        if (advertiserInstance == null) {
            BleScanStore.setMessage("BLE 광고를 지원하지 않습니다.")
            stopAdvertising()
            return
        }
        val myId = BleScanStore.myId.value
        val sanitizedId = sanitizeBleId(myId)
        if (sanitizedId.isBlank()) {
            BleScanStore.setMessage("내 ID를 설정하세요.")
            stopAdvertising()
            return
        }
        if (isAdvertising && sanitizedId == currentAdvertiseId) return

        stopAdvertising()
        val advertiseData = AdvertiseData.Builder()
            .addServiceUuid(BLE_ID_SERVICE_UUID)
            .addServiceData(BLE_ID_SERVICE_UUID, encodeBleId(sanitizedId))
            .setIncludeDeviceName(false)
            .build()

        pendingAdvertiseId = sanitizedId
        try {
            advertiserInstance.startAdvertising(advertiseSettings, advertiseData, advertiseCallback)
        } catch (_: SecurityException) {
            BleScanStore.setMessage("광고 권한이 필요합니다.")
        }
    }

    private fun stopAdvertising() {
        if (!isAdvertising && pendingAdvertiseId == null) return
        try {
            advertiser?.stopAdvertising(advertiseCallback)
        } catch (_: Exception) {
            // Ignore stop failures.
        }
        isAdvertising = false
        pendingAdvertiseId = null
        BleScanStore.setAdvertising(false)
    }

    private fun handleTargetRssi(rssi: Int) {
        BleScanStore.setTargetRssi(rssi)
        val meetsThreshold = rssi >= TARGET_RSSI_THRESHOLD
        val now = SystemClock.elapsedRealtime()
        if (meetsThreshold) {
            if (targetHoldStartMs == null) {
                targetHoldStartMs = now
            }
            val heldFor = now - (targetHoldStartMs ?: now)
            if (heldFor >= TARGET_HOLD_MS && !targetTagged) {
                targetTagged = true
                BleScanStore.setTargetTagged(true)
                BleScanStore.setMessage("상대가 태깅되었습니다.")
                vibrateTagged()
            }
        } else {
            targetHoldStartMs = null
            if (targetTagged) {
                targetTagged = false
                BleScanStore.setTargetTagged(false)
            }
        }
    }

    private fun vibrateTagged() {
        val vibrator = if (Build.VERSION.SDK_INT >= 31) {
            val manager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (!vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(200)
        }
    }

    private fun hasPermissions(): Boolean {
        val permissions = when {
            Build.VERSION.SDK_INT >= 33 -> listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.POST_NOTIFICATIONS
            )
            Build.VERSION.SDK_INT >= 31 -> listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE
            )
            else -> listOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        return permissions.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val openPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(this, BleScanService::class.java).setAction(ACTION_STOP)
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("BLE 스캔 중")
            .setContentText("10cm 태깅 탐지를 유지합니다.")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(openPendingIntent)
            .setOngoing(true)
            .addAction(
                NotificationCompat.Action.Builder(0, "스캔 중지", stopPendingIntent).build()
            )
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "BLE 스캔",
            NotificationManager.IMPORTANCE_LOW
        )
        manager.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "ble_scan"
        private const val NOTIFICATION_ID = 2001
        private const val ACTION_STOP = "com.ssafy.modaba.ble.ACTION_STOP"
        private const val ACTION_REFRESH = "com.ssafy.modaba.ble.ACTION_REFRESH"
        private const val TARGET_RSSI_THRESHOLD = -10
        private const val TARGET_HOLD_MS = 500L

        fun start(context: Context) {
            val intent = Intent(context, BleScanService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun refresh(context: Context) {
            val intent = Intent(context, BleScanService::class.java).setAction(ACTION_REFRESH)
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, BleScanService::class.java).setAction(ACTION_STOP)
            context.startService(intent)
        }
    }
}
