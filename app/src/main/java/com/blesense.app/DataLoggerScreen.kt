package com.blesense.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import com.blesense.app.BluetoothScanViewModel
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.max
import java.util.Locale
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import kotlin.math.max
import kotlin.math.min
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.composed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.text.font.FontFamily.Companion.Monospace

// ─── Theme helpers ────────────────────────────────────────────────────────────

/** Lightweight enum used inside the screen – no dependency on system theme. */
enum class ThemeMode { LIGHT, DARK }

/**
 * All theme-sensitive colors in one place.
 * Pass [isLight] = true for the light palette, false for the original dark palette.
 */
data class DataLoggerTheme(val isLight: Boolean) {
    // Backgrounds
    val backgroundStart: Color
        get() = if (isLight) Color(0xFFF5F5F5) else com.blesense.app.ui.theme.BleSenseColors.BackgroundDark
    val backgroundEnd: Color
        get() = if (isLight) Color(0xFFE8E8E8) else com.blesense.app.ui.theme.BleSenseColors.SurfaceDark

    // General text
    val primaryText: Color   get() = if (isLight) Color(0xFF1A1A1A) else Color.White
    val secondaryText: Color get() = if (isLight) Color(0xFF666666) else Color.White.copy(alpha = 0.7f)
    val hintText: Color      get() = if (isLight) Color(0xFF888888) else Color.White.copy(alpha = 0.6f)

    // Card / surface
    val cardBackground: Color get() = if (isLight) Color(0xFFFFFFFF) else Color.White.copy(alpha = 0.15f)
    val cardBorder: Color     get() = if (isLight) Color(0xFFE0E0E0) else Color.White.copy(alpha = 0.3f)

    // Code / raw-data surfaces
    val codeSurface: Color    get() = if (isLight) Color(0xFFF5F5F5) else Color(0xFF1A2B1A)
    val rawDataSurface: Color get() = if (isLight) Color(0xFFFAFAFA) else Color(0xFF1E1E1E)

    // Monospace text inside code blocks
    val indexText: Color    get() = if (isLight) Color(0xFF999999) else Color(0xFF888888)
    val accelX: Color       get() = if (isLight) Color(0xFFD32F2F) else Color(0xFFFF6B6B)
    val accelY: Color       get() = if (isLight) Color(0xFF008080) else Color(0xFF4ECDC4)
    val accelZ: Color       get() = if (isLight) Color(0xFF2E7D6E) else Color(0xFF95E1D3)
    val rawDataText: Color  get() = if (isLight) Color(0xFF0D5A62) else Color(0xFF237C85)

    // Packet label colors
    val packetIdText: Color    get() = if (isLight) Color(0xFFE65100) else Color(0xFF674414)
    val timestampText: Color   get() = if (isLight) Color(0xFF424242) else Color.Black
    val rawLabelText: Color    get() = if (isLight) Color(0xFF4527A0) else Color(0xFF5644A2)
    val totalBytesText: Color  get() = if (isLight) Color(0xFF616161) else Color.Black

    // Received IDs chip
    val receivedIdText: Color  get() = if (isLight) Color(0xFF2E7D32) else Color(0xFFB2FF59)

    // Scrollbar thumb
    val scrollThumb: Color       get() = if (isLight) Color(0xFFBDBDBD) else Color.White.copy(alpha = 0.5f)
    val scrollThumbActive: Color get() = if (isLight) Color(0xFF757575) else Color.White

    // Upload badge
    val uploadSurface: Color get() = if (isLight) Color(0xFFE3F2FD) else Color(0xFF2196F3).copy(alpha = 0.2f)
    val uploadBorder: Color  get() = if (isLight) Color(0xFF1976D2) else Color(0xFF2196F3)
    val uploadText: Color    get() = if (isLight) Color(0xFF0D47A1) else Color(0xFF64B5F6)

    // Button colors
    val getDataButtonColor: Color get() = if (isLight) Color(0xFF388E3C) else Color(0xFF4CAF50)
    val pauseButtonColor: Color get() = if (isLight) Color(0xFFF57C00) else Color(0xFFFF9800)
    val resetButtonColor: Color get() = if (isLight) Color(0xFFD32F2F) else Color(0xFFF44336)
    val exportButtonColor: Color get() = if (isLight) Color(0xFF7B1FA2) else Color(0xFF9C27B0)
}

// ─── BleCommandSender (unchanged) ────────────────────────────────────────────

class BleCommandSender(private val context: Context) {
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val adapter: BluetoothAdapter? = bluetoothManager.adapter
    private val advertiser: BluetoothLeAdvertiser? = adapter?.bluetoothLeAdvertiser

    private val companyId = 0x0059
    private var currentCallback: AdvertiseCallback? = null

    private fun hasAdvertisePermission(): Boolean {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_ADVERTISE) ==
                    PackageManager.PERMISSION_GRANTED
        } else true
    }

    fun sendCommand(command: ByteArray, durationMs: Long = 5000) {
        if (!hasAdvertisePermission() || advertiser == null || command.isEmpty()) return
        stopAdvertising()

        val data = AdvertiseData.Builder()
            .addManufacturerData(companyId, command)
            .setIncludeDeviceName(false)
            .setIncludeTxPowerLevel(false)
            .build()

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
            .setConnectable(false)
            .setTimeout(0)
            .build()

        currentCallback = object : AdvertiseCallback() {}

        try {
            advertiser.startAdvertising(settings, data, currentCallback)
            MainScope().launch {
                delay(durationMs)
                stopAdvertising()
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun stopAdvertising() {
        if (!hasAdvertisePermission()) return
        try {
            currentCallback?.let {
                advertiser?.stopAdvertising(it)
                currentCallback = null
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}

// ─── DataLoggerScreen ─────────────────────────────────────────────────────────

@SuppressLint("MissingPermission")
@Composable
fun DataLoggerScreen(
    deviceAddress: String,
    deviceName: String,
    navController: NavController,
    deviceId: String,
    viewModel: BluetoothScanViewModel<Any> = viewModel(factory = BluetoothScanViewModelFactory(LocalContext.current))
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val commandSender = remember { BleCommandSender(context) }

    // ── Theme state ────────────────────────────────────────────────────────────
    var themeMode by remember { mutableStateOf(ThemeMode.DARK) }
    val theme = remember(themeMode) { DataLoggerTheme(isLight = themeMode == ThemeMode.LIGHT) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val permissions = arrayOf(
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )
            val missing = permissions.filter {
                ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
            }
            if (missing.isNotEmpty()) permissionLauncher.launch(missing.toTypedArray())
        }
        val act = context as? Activity
        if (act != null && !act.isFinishing && !act.isDestroyed) {
            viewModel.startContinuousScan(act)
        }
    }

    var connectedDevice by remember { mutableStateOf<BluetoothScanViewModel.BluetoothDevice?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var isGettingData by remember { mutableStateOf(false) }
    var isResetting by remember { mutableStateOf(false) }
    var isPausing by remember { mutableStateOf(false) }
    var lastPacketCount by remember { mutableIntStateOf(0) }
    var isUploadingToDashboard by remember { mutableStateOf(false) }
    val activeTimeoutJob = remember { mutableStateOf<Job?>(null) }

    // ── CHANGE 1: Smart pause state ────────────────────────────────────────────
    // -1 means no pause is pending. Any value >= 0 is the packet count at which
    // the user clicked Pause; command fires at the next 100-packet boundary.
    var pauseRequestedAt by remember { mutableIntStateOf(-1) }

    val packetHistory by viewModel.dataLoggerPacketHistory.collectAsState()
    val devices by viewModel.devices.collectAsState()

    val currentDevice by remember(devices, deviceAddress) {
        derivedStateOf {
            devices.find {
                it.address == deviceAddress && (
                        it.name.contains("DataLogger", ignoreCase = true) ||
                                it.name.contains("Data Logger", ignoreCase = true))
            } ?: devices.find {
                it.name.contains("DataLogger", ignoreCase = true) ||
                        it.name.contains("Data Logger", ignoreCase = true)
            }
        }
    }

    LaunchedEffect(devices) {
        devices.find {
            it.name.contains("DataLogger", ignoreCase = true) ||
                    it.name.contains("Data Logger", ignoreCase = true)
        }?.let { connectedDevice = it }
    }

    DisposableEffect(navController) {
        onDispose {
            commandSender.stopAdvertising()
            viewModel.stopScan()
        }
    }

    LaunchedEffect(packetHistory.size) {
        if (packetHistory.size > lastPacketCount) {
            commandSender.stopAdvertising()
            activeTimeoutJob.value?.cancel()
            activeTimeoutJob.value = null
            isGettingData = false
            isResetting = false
            // NOTE: do NOT reset isPausing here — it stays true until the
            // smart-pause boundary fires (or the timeout hits).
        }
        val latestPacket = packetHistory.lastOrNull() as? BluetoothScanViewModel.SensorData.DataLoggerData
        if (latestPacket != null) {
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    withContext(Dispatchers.Main) { isUploadingToDashboard = true }
                    val points = latestPacket.payloadAccel.map {
                        mapOf("x" to it.first.toByte().toInt(), "y" to it.second.toByte().toInt(), "z" to it.third.toByte().toInt())
                    }
                    val dataMap = mapOf(
                        "packetId" to latestPacket.lastPacketId,
                        "totalPackets" to latestPacket.currentPacketId,
                        "points" to points,
                        "accel_x" to (points.getOrNull(0)?.get("x") ?: 0),
                        "accel_y" to (points.getOrNull(0)?.get("y") ?: 0),
                        "accel_z" to (points.getOrNull(0)?.get("z") ?: 0)
                    )
                    com.blesense.app.api.RetrofitClient.instance.sendSensorData(
                        com.blesense.app.api.SensorPacket(latestPacket.timestamp, dataMap)
                    )
                } catch (e: Exception) {
                    println("Dashboard API push error: ${e.message}")
                } finally {
                    withContext(Dispatchers.Main) { delay(500); isUploadingToDashboard = false }
                }
            }
        }
    }

    LaunchedEffect(packetHistory.isEmpty()) {
        if (packetHistory.isEmpty()) { isResetting = false; isPausing = false; pauseRequestedAt = -1 }
    }

    LaunchedEffect(isGettingData) {
        if (isGettingData) {
            activeTimeoutJob.value?.cancel()
            activeTimeoutJob.value = coroutineScope.launch { delay(40000); isGettingData = false }
        }
    }
    LaunchedEffect(isResetting) {
        if (isResetting) {
            activeTimeoutJob.value?.cancel()
            activeTimeoutJob.value = coroutineScope.launch { delay(40000); isResetting = false }
        }
    }
    LaunchedEffect(isPausing) {
        if (isPausing) {
            activeTimeoutJob.value?.cancel()
            activeTimeoutJob.value = coroutineScope.launch {
                delay(40000)
                isPausing = false
                pauseRequestedAt = -1
            }
        }
    }

    // ── CHANGE 2: Smart pause trigger ─────────────────────────────────────────
    // Fires the pause BLE command only when packet count crosses the next
    // 100-packet boundary after the user pressed Pause.
    LaunchedEffect(packetHistory.size) {
        if (pauseRequestedAt >= 0 && isPausing) {
            val current = packetHistory.size
            // Next multiple of 100 strictly above where the user clicked
            val nextBoundary = ((pauseRequestedAt / 100) + 1) * 100
            if (current >= nextBoundary) {
                commandSender.sendCommand(
                    byteArrayOf(0x59.toByte(), 0x00.toByte(), 0xAA.toByte(), 0xAA.toByte()),
                    10000
                )
                pauseRequestedAt = -1   // clear — command has been sent
                isPausing = false
                activeTimeoutJob.value?.cancel()
                activeTimeoutJob.value = null
            }
        }
    }

    // ── Background ─────────────────────────────────────────────────────────────
    val backgroundGradient = Brush.verticalGradient(listOf(theme.backgroundStart, theme.backgroundEnd))

    Box(
        modifier = Modifier.fillMaxSize().background(backgroundGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize().systemBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Header ─────────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.stopScan(); navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = theme.primaryText)
                }
                Text(
                    text = "Data Logger Data",
                    fontFamily = Monospace,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.primaryText
                )
                Row {
                    // ── Theme toggle button ────────────────────────────────────
                    IconButton(onClick = {
                        themeMode = if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                    }) {
                        Icon(
                            imageVector = if (themeMode == ThemeMode.DARK) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle theme",
                            tint = theme.primaryText
                        )
                    }
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                if (isRefreshing) return@launch
                                isRefreshing = true
                                try {
                                    viewModel.stopScan()
                                    delay(1000)
                                    val act = context as? Activity
                                    if (act != null && !act.isFinishing && !act.isDestroyed) {
                                        viewModel.startScan(act)
                                    }
                                    delay(15000)
                                } catch (e: Exception) {
                                    println("Refresh error: ${e.message}")
                                } finally {
                                    isRefreshing = false
                                }
                            }
                        },
                        enabled = !isRefreshing
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = theme.primaryText, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, "Refresh", tint = theme.primaryText)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val displayDevice = connectedDevice ?: currentDevice
            Text(
                "Device: Data Logger (${displayDevice?.address ?: deviceAddress})",
                fontSize = 16.sp, color = theme.primaryText, fontWeight = FontWeight.Bold
            )
            Text("Node ID: Data Logger", fontSize = 16.sp, color = theme.primaryText, fontWeight = FontWeight.Medium)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth()
            ) {
                val connectionColor = if (connectedDevice != null) Color.Green else Color.Red
                val connectionText  = if (connectedDevice != null) "Connected" else "Scanning..."
                Box(modifier = Modifier.size(12.dp).background(connectionColor, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(connectionText, color = theme.primaryText, fontSize = 14.sp, fontWeight = FontWeight.Medium)

                if (isUploadingToDashboard) {
                    Spacer(Modifier.width(16.dp))
                    Surface(
                        color = theme.uploadSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, theme.uploadBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(12.dp), color = theme.uploadText, strokeWidth = 2.dp)
                            Spacer(Modifier.width(6.dp))
                            Text("Uploading to Dashboard...", color = theme.uploadText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Action buttons ─────────────────────────────────────────────────
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        activeTimeoutJob.value?.cancel(); activeTimeoutJob.value = null
                        commandSender.stopAdvertising()
                        isResetting = false; isPausing = false; isGettingData = true
                        pauseRequestedAt = -1
                        lastPacketCount = packetHistory.size
                        commandSender.sendCommand(byteArrayOf(0xBB.toByte(), 0xCC.toByte()), 10000)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.getDataButtonColor),
                    modifier = Modifier.weight(1f),
                    enabled = !isGettingData
                ) {
                    if (isGettingData) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Get Data", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                // ── CHANGE 3: Smart Pause button ──────────────────────────────
                // Records the current packet count and waits for the next
                // 100-boundary before advertising the pause command.
                Button(
                    onClick = {
                        activeTimeoutJob.value?.cancel(); activeTimeoutJob.value = null
                        commandSender.stopAdvertising()
                        isGettingData = false; isResetting = false; isPausing = true
                        // Store current count — LaunchedEffect will watch for next boundary
                        pauseRequestedAt = packetHistory.size
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.pauseButtonColor),
                    modifier = Modifier.weight(1f),
                    enabled = !isPausing
                ) {
                    if (isPausing) {
                        // Show which boundary we are waiting for
                        val nextBoundary = ((pauseRequestedAt / 100) + 1) * 100
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                            Text(
                                text = "→$nextBoundary",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text("Pause", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Button(
                    onClick = {
                        activeTimeoutJob.value?.cancel(); activeTimeoutJob.value = null
                        commandSender.stopAdvertising()
                        isGettingData = false; isPausing = false; isResetting = true
                        pauseRequestedAt = -1
                        commandSender.sendCommand(byteArrayOf(0xFF.toByte(), 0xFF.toByte()), 10000)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.resetButtonColor),
                    modifier = Modifier.weight(1f),
                    enabled = !isResetting
                ) {
                    if (isResetting) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Reset", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Stats card ─────────────────────────────────────────────────────
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = theme.cardBackground),
                    border = BorderStroke(1.dp, theme.cardBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Packets Arrival", color = theme.primaryText, fontSize = 14.sp)
                            Text("${packetHistory.size}", color = theme.primaryText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        }
                        if (packetHistory.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            val receivedIds = packetHistory
                                .filterIsInstance<BluetoothScanViewModel.SensorData.DataLoggerData>()
                                .map { it.lastPacketId }.distinct().sorted()
                            Text(
                                text = "Received IDs: ${receivedIds.joinToString(", ")}",
                                color = theme.receivedIdText,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            // ── Show pending pause info ────────────────────────
                            if (isPausing && pauseRequestedAt >= 0) {
                                val nextBoundary = ((pauseRequestedAt / 100) + 1) * 100
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "⏸ Pause queued — command fires at packet #$nextBoundary (${packetHistory.size}/$nextBoundary received)",
                                    color = theme.pauseButtonColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Export button ──────────────────────────────────────────────────
            var isExporting by remember { mutableStateOf(false) }
            val createDocumentLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.CreateDocument("text/csv")
            ) { uri: Uri? ->
                if (uri != null && packetHistory.isNotEmpty()) {
                    isExporting = true
                    coroutineScope.launch {
                        withContext(Dispatchers.IO) {
                            try {
                                context.contentResolver.openOutputStream(uri)?.use { os ->
                                    val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
                                    os.write("Timestamp,Packet_ID,Total_Packets,Device_ID,Raw_Data_Bytes,Raw_Hex_String\n".toByteArray())
                                    packetHistory.reversed().forEach { packet ->
                                        val line = buildString {
                                            append(df.format(Date(packet.timestamp))); append(",")
                                            append(packet.lastPacketId); append(",")
                                            append(packet.currentPacketId); append(",")
                                            append(packet.deviceId); append(",")
                                            append(packet.rawData.split(" ").size); append(",")
                                            append("\"${packet.rawData}\""); append("\n")
                                        }
                                        os.write(line.toByteArray())
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            } finally {
                                withContext(Dispatchers.Main) { isExporting = false }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (packetHistory.isEmpty()) return@Button
                    val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                    createDocumentLauncher.launch("DataLogger_Raw_${deviceId}_$ts.csv")
                },
                enabled = packetHistory.isNotEmpty() && !isExporting,
                colors = ButtonDefaults.buttonColors(containerColor = theme.exportButtonColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isExporting) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(12.dp))
                        Text("Exporting Raw Data...", color = Color.White)
                    }
                } else {
                    Text("Export All Raw Data as CSV", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // ── Packet list ────────────────────────────────────────────────────
            val uniquePackets = packetHistory.distinctBy { it.currentPacketId }
            if (uniquePackets.isNotEmpty()) {
                val listState = rememberLazyListState()

                // ── CHANGE 4: Reversed list + auto-scroll to top on new packet ─
                val reversedPackets = remember(packetHistory) { packetHistory.reversed() }

                LaunchedEffect(packetHistory.size) {
                    if (packetHistory.isNotEmpty()) {
                        listState.animateScrollToItem(0)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                        itemsIndexed(
                            items = reversedPackets,
                            key = { index, packet -> "${packet.currentPacketId}_${packet.timestamp}_$index" }
                        ) { index, dataLoggerData ->
                            DataLoggerDisplay(
                                dataLoggerData = dataLoggerData,
                                viewModel = viewModel,
                                packetIndex = index,
                                theme = theme
                            )
                        }
                    }
                    DraggableScrollbar(
                        state = listState,
                        theme = theme,
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 2.dp, top = 20.dp, bottom = 20.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Device type: Data Logger", color = theme.primaryText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    CircularProgressIndicator(color = theme.primaryText, strokeWidth = 2.dp)
                    Spacer(Modifier.height(8.dp))
                    Text("Waiting for Data Packets...", color = theme.secondaryText, fontSize = 12.sp)
                    Text("Found ${devices.size} BLE devices", color = theme.hintText, fontSize = 12.sp)
                }
            }
        }
    }
}

// ─── Helpers ──────────────────────────────────────────────────────────────────

fun mapContinuousFFtoNA(points: List<List<Int>>): List<Triple<String, String, String>> {
    return points.map { point ->
        if (point.size >= 3 && point[0] == 255 && point[1] == 255 && point[2] == 255)
            Triple("--", "--", "--")
        else
            Triple(point[0].toString(), point[1].toString(), point[2].toString())
    }
}

// ─── DataLoggerDisplay ────────────────────────────────────────────────────────

@Composable
fun DataLoggerDisplay(
    dataLoggerData: BluetoothScanViewModel.SensorData.DataLoggerData,
    viewModel: BluetoothScanViewModel<Any>,
    packetIndex: Int,
    theme: DataLoggerTheme,          // ← injected theme
    modifier: Modifier = Modifier
) {
    val displayAccelPoints = remember(dataLoggerData.payloadAccel) {
        val original = dataLoggerData.payloadAccel
        val fixedList = when {
            original.size >= 80 -> original.take(80)
            original.isNotEmpty() -> {
                val filled = original.toMutableList()
                val last = original.last()
                repeat(80 - original.size) { filled.add(last) }
                filled
            }
            else -> List(80) { Triple(0, 0, 0) }
        }
        fixedList.map { triple ->
            val x = triple.first.toByte().toInt()
            val y = triple.second.toByte().toInt()
            val z = triple.third.toByte().toInt()
            if (x == -1 && y == -1 && z == -1) Triple("--", "--", "--")
            else Triple("%.3f".format(x / 6.4f), "%.3f".format(y / 6.4f), "%.3f".format(z / 6.4f))
        }
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (packetIndex == 0) {
            Text(
                text = "DataLogger - Large Data Packets",
                style = MaterialTheme.typography.titleLarge,
                color = theme.primaryText,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        Text(
            text = "Packet ID: ${dataLoggerData.lastPacketId} / ${dataLoggerData.currentPacketId}",
            style = MaterialTheme.typography.bodyLarge,
            color = theme.packetIdText,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Text(
            text = "Timestamp: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(dataLoggerData.timestamp))}",
            style = MaterialTheme.typography.bodyMedium,
            color = theme.timestampText,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.align(Alignment.Start)
        ) {
            Surface(color = theme.getDataButtonColor, shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = "80 Points",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(color = theme.codeSurface, shape = RoundedCornerShape(8.dp)) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(displayAccelPoints) { index, triple ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = "#${(index + 1).toString().padStart(2, '0')}",
                            color = theme.indexText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            modifier = Modifier.width(35.dp)
                        )
                        Text(
                            text = "X: ${triple.first.padStart(4, ' ')}",
                            color = if (triple.first == "--") Color.Gray else theme.accelX,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Y: ${triple.second.padStart(4, ' ')}",
                            color = if (triple.second == "--") Color.Gray else theme.accelY,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Z: ${triple.third.padStart(4, ' ')}",
                            color = if (triple.third == "--") Color.Gray else theme.accelZ,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Raw Data (${dataLoggerData.rawData.split(" ").size} bytes):",
            style = MaterialTheme.typography.bodyMedium,
            color = theme.rawLabelText,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Surface(color = theme.rawDataSurface, shape = RoundedCornerShape(8.dp)) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp).padding(12.dp)
            ) {
                val chunks = dataLoggerData.rawData.chunked(64)
                items(chunks.size) { i ->
                    Text(
                        text = chunks[i],
                        color = theme.rawDataText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                    if (i < chunks.size - 1) Spacer(Modifier.height(4.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Total payload: ${dataLoggerData.rawData.split(" ").size} bytes received",
            color = theme.totalBytesText,
            fontSize = 13.sp
        )
    }
}

// ─── DraggableScrollbar ───────────────────────────────────────────────────────

@Composable
fun DraggableScrollbar(
    state: LazyListState,
    theme: DataLoggerTheme,          // ← injected theme
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var isDragging by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxHeight().width(50.dp)) {
        val maxHeightPx = constraints.maxHeight.toFloat()
        val totalItems   = state.layoutInfo.totalItemsCount
        val visibleItems = state.layoutInfo.visibleItemsInfo

        if (totalItems > visibleItems.size && visibleItems.isNotEmpty()) {
            val thumbHeightPx = max(120f, maxHeightPx * (visibleItems.size.toFloat() / totalItems))
            val trackHeightPx = maxHeightPx - thumbHeightPx
            val scrollOffset  = state.firstVisibleItemIndex.toFloat() / (totalItems - visibleItems.size).coerceAtLeast(1)
            val thumbOffsetY  = with(LocalDensity.current) { (scrollOffset * trackHeightPx).toDp() }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(totalItems, maxHeightPx) {
                        detectVerticalDragGestures(
                            onDragStart = { isDragging = true },
                            onDragEnd   = { isDragging = false },
                            onVerticalDrag = { change, _ ->
                                val newScrollOffset = (change.position.y / maxHeightPx).coerceIn(0f, 1f)
                                val itemToScroll = (newScrollOffset * totalItems).toInt()
                                coroutineScope.launch {
                                    state.scrollToItem(itemToScroll.coerceIn(0, totalItems - 1))
                                }
                            }
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = thumbOffsetY)
                        .align(Alignment.TopEnd)
                        .width(10.dp)
                        .height(with(LocalDensity.current) { thumbHeightPx.toDp() })
                        .padding(end = 6.dp)
                        .background(
                            color = if (isDragging) theme.scrollThumbActive else theme.scrollThumb,
                            shape = RoundedCornerShape(8.dp)
                        )
                )
            }
        }
    }
}