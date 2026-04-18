package com.blesense.app

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.blesense.app.ui.theme.BleSenseColors

@Composable
fun BigAdvScannerScreen(
    navController: NavHostController,
    viewModel: BluetoothScanViewModel<Any?>
) {
    val devices by viewModel.devices.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    
    val darkBackground = BleSenseColors.BackgroundDark
    val darkSurface = BleSenseColors.SurfaceDark
    val darkCard = BleSenseColors.SurfaceLight
    val greenAccent = BleSenseColors.PrimaryGreen
    val textPrimary = BleSenseColors.TextPrimary
    val textSecondary = BleSenseColors.TextSecondary

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        backgroundColor = darkBackground,
        topBar = {
            TopAppBar(
                backgroundColor = darkSurface,
                elevation = 0.dp,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(greenAccent, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Sensors, null, tint = BleSenseColors.PrimaryGreenDark, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("BigAdv Scanner", color = textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Extended Adv + Raw Payload", color = textSecondary, fontSize = 10.sp)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = textPrimary)
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            
            // MAC Address Filter - Pre-filled with target sensor
            var macFilter by remember { mutableStateOf("DE:AD:BE:AF:BA:58") }
            
            OutlinedTextField(
                value = macFilter,
                onValueChange = { macFilter = it },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                placeholder = { Text("Filter by MAC (e.g. DE:AD...)", color = textSecondary, fontSize = 14.sp) },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    textColor = textPrimary,
                    cursorColor = greenAccent,
                    focusedBorderColor = greenAccent,
                    unfocusedBorderColor = textSecondary.copy(alpha = 0.3f),
                    backgroundColor = BleSenseColors.SurfaceLight
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Stats Row
            val filteredDevices = if (macFilter.isBlank()) devices else {
                devices.filter { it.address.contains(macFilter, ignoreCase = true) }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Nearby Devices (${filteredDevices.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                
                if (isScanning) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(greenAccent, RoundedCornerShape(3.dp)))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Scanning...", color = greenAccent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (filteredDevices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (macFilter.isNotBlank()) {
                            Text("No devices match filter", color = textSecondary)
                        } else {
                            CircularProgressIndicator(color = greenAccent)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Searching for BigAdv sensors...", color = textSecondary)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredDevices) { device ->
                        BigAdvDeviceItem(
                            device = device,
                            onClick = {
                                navController.navigate("raw_data_viewer/${Uri.encode(device.address)}")
                            },
                            cardColor = darkCard,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            accentColor = greenAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BigAdvDeviceItem(
    device: BluetoothScanViewModel.BluetoothDevice,
    onClick: () -> Unit,
    cardColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentColor: Color
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        backgroundColor = cardColor,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name ?: "Unknown Device",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Text(
                    text = device.address,
                    fontSize = 11.sp,
                    color = textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(accentColor, RoundedCornerShape(4.dp)))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "RSSI: ${device.rssi} dBm",
                        fontSize = 11.sp,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // Show parsed DataLogger summary if available
                val sensorData = device.sensorData
                if (sensorData is BluetoothScanViewModel.SensorData.DataLoggerData) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BleSenseColors.BackgroundDark.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            "DataLogger Active",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            "Packet ID: ${sensorData.currentPacketId} • ${sensorData.payloadAccel.size} points",
                            fontSize = 11.sp,
                            color = textPrimary
                        )
                    }
                }
            }
            
            IconButton(onClick = onClick) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = "View Raw",
                    tint = textSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
