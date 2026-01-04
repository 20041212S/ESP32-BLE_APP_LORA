package com.traillink.ble.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.traillink.ble.ble.DeviceInfo
import com.traillink.ble.ble.ScanState
import com.traillink.ble.ui.viewmodel.MainViewModel

@Composable
fun ConnectionScreen(
    viewModel: MainViewModel,
    onNavigateToDashboard: () -> Unit
) {
    val scanState by viewModel.scanState.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()
    
    LaunchedEffect(connectionState) {
        if (connectionState is com.traillink.ble.ble.ConnectionState.Ready) {
            onNavigateToDashboard()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Trail Link",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(32.dp))
        
        when (val state = scanState) {
            is ScanState.Idle -> {
                Button(
                    onClick = { viewModel.startScan() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Scan for ESP32 Devices")
                }
            }
            is ScanState.Scanning -> {
                Text("Scanning for devices...")
                Spacer(modifier = Modifier.height(16.dp))
                state.devices.forEach { device ->
                    DeviceItem(
                        device = device,
                        onConnect = { viewModel.connectToDevice(device.address) }
                    )
                }
                Button(onClick = { viewModel.stopScan() }) {
                    Text("Stop Scan")
                }
            }
            is ScanState.Error -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Error: ${state.message}",
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = { viewModel.startScan() }) {
                        Text("Retry Scan")
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceItem(device: DeviceInfo, onConnect: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(device.name, style = MaterialTheme.typography.titleMedium)
                Text(device.address, style = MaterialTheme.typography.bodySmall)
                Text("RSSI: ${device.rssi} dBm", style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = onConnect) {
                Text("Connect")
            }
        }
    }
}

