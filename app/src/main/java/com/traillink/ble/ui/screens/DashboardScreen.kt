package com.traillink.ble.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.traillink.ble.ui.viewmodel.MainViewModel

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToMessages: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToTroubleshooting: () -> Unit = {}
) {
    val deviceInfo by viewModel.deviceInfo.collectAsState()
    val rssi by viewModel.rssi.collectAsState()
    val messageCount by viewModel.messageCount.collectAsState()
    val latestSent by viewModel.latestSentMessage.collectAsState()
    val latestReceived by viewModel.latestReceivedMessage.collectAsState()
    
    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Trail Link",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    deviceInfo?.name ?: "Connected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
        
        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Stats Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Signal Strength: $rssi dBm")
                    Text("Total Messages: $messageCount")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Latest Messages
            latestSent?.let { sent ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Last Sent:", style = MaterialTheme.typography.labelSmall)
                        Text(sent.content)
                    }
                }
            }
            
            latestReceived?.let { received ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Last Received:", style = MaterialTheme.typography.labelSmall)
                        Text(received.content)
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Navigation Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = onNavigateToMessages) {
                        Text("Send Message")
                    }
                    Button(onClick = onNavigateToHistory) {
                        Text("History")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(onClick = onNavigateToTroubleshooting) {
                        Text("Troubleshooting")
                    }
                    Button(onClick = { viewModel.disconnect() }) {
                        Text("Disconnect")
                    }
                }
            }
        }
    }
}

