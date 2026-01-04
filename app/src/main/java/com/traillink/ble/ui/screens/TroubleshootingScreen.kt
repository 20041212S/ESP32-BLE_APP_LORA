package com.traillink.ble.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TroubleshootingScreen(onNavigateBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(
                "Troubleshooting",
                style = MaterialTheme.typography.headlineMedium
            )
            OutlinedButton(onClick = onNavigateBack) {
                Text("Back")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            TroubleshootingItem(
                title = "1. Bluetooth Type Mismatch",
                description = "Ensure ESP32 uses BLE (not Classic Bluetooth). This app only supports BLE."
            )
            
            TroubleshootingItem(
                title = "2. ESP32 Not Advertising",
                description = "Verify ESP32 code has started BLE advertising. Check Serial Monitor."
            )
            
            TroubleshootingItem(
                title = "3. App Permissions",
                description = "Android 12+ requires Bluetooth and Location permissions. Enable them in Settings → Apps → Trail Link BLE."
            )
            
            TroubleshootingItem(
                title = "4. UUID Mismatch",
                description = "Service UUID must be: 6E400001-B5A3-F393-E0A9-E50E24DCCA9E\nTX: 6E400002-B5A3-F393-E0A9-E50E24DCCA9E\nRX: 6E400003-B5A3-F393-E0A9-E50E24DCCA9E"
            )
            
            TroubleshootingItem(
                title = "5. Already Connected",
                description = "ESP32 allows only one connection. Disconnect other devices/apps first."
            )
            
            TroubleshootingItem(
                title = "6. Power Issues",
                description = "Use quality USB cable, ensure stable 5V power, try resetting ESP32."
            )
            
            TroubleshootingItem(
                title = "7. Connection Sequence",
                description = "1. Enable Bluetooth\n2. Start scan\n3. Wait for device\n4. Tap Connect\n5. Wait for Ready status"
            )
        }
    }
}

@Composable
fun TroubleshootingItem(title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

