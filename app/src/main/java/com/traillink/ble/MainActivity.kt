package com.traillink.ble

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.traillink.ble.ui.screens.DashboardScreen
import com.traillink.ble.ui.screens.ConnectionScreen
import com.traillink.ble.ui.screens.MessageComposerScreen
import com.traillink.ble.ui.screens.MessageHistoryScreen
import com.traillink.ble.ui.screens.TroubleshootingScreen
import com.traillink.ble.ui.theme.TrailLinkTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrailLinkTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val viewModel: com.traillink.ble.ui.viewmodel.MainViewModel = hiltViewModel()
                    
                    NavHost(
                        navController = navController,
                        startDestination = "connection"
                    ) {
                        composable("connection") {
                            ConnectionScreen(
                                viewModel = viewModel,
                                onNavigateToDashboard = { navController.navigate("dashboard") }
                            )
                        }
                        composable("dashboard") {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToMessages = { navController.navigate("messages") },
                                onNavigateToHistory = { navController.navigate("history") },
                                onNavigateToTroubleshooting = { navController.navigate("troubleshooting") }
                            )
                        }
                        composable("messages") {
                            MessageComposerScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("history") {
                            MessageHistoryScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("troubleshooting") {
                            TroubleshootingScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}



