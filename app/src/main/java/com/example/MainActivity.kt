package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.GigGuardDatabase
import com.example.data.local.SessionPreferences
import com.example.data.repository.LocalGigGuardRepository
import com.example.domain.ConnectivityMonitor
import com.example.ui.navigation.GigGuardApp
import com.example.ui.theme.GigGuardTheme
import com.example.ui.viewmodel.GigGuardViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val database = GigGuardDatabase.getInstance(applicationContext)
        val sessionPrefs = SessionPreferences(applicationContext)
        val repository = LocalGigGuardRepository(
            dao = database.dao(),
            sessionPreferences = sessionPrefs
        )

        setContent {
            GigGuardTheme {
                val vm: GigGuardViewModel = viewModel(
                    factory = GigGuardViewModel.Factory(repository)
                )
                LaunchedEffect(applicationContext) {
                    ConnectivityMonitor.observeIsOnline(applicationContext).collect { online ->
                        vm.updateConnectivity(online)
                    }
                }
                GigGuardApp(viewModel = vm)
            }
        }
    }
}
