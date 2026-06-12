package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.DashboardScreen
import com.example.ui.SettingsBypassSheet
import com.example.ui.TerminalSplash
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.LinuxMirrorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                // Initialize modern viewmodel with local provider factory
                val context = LocalContext.current
                val viewModel: LinuxMirrorViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = LinuxMirrorViewModel.provideFactory(context)
                )

                var showSplash by remember { mutableStateOf(true) }
                var showDnsBypass by remember { mutableStateOf(false) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        AnimatedContent(
                            targetState = showSplash,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "screen_transition"
                        ) { splashActive ->
                            if (splashActive) {
                                TerminalSplash(onFinished = { showSplash = false })
                            } else {
                                DashboardScreen(
                                    viewModel = viewModel,
                                    onShowDnsBypass = { showDnsBypass = true }
                                )
                            }
                        }

                        // Proxy settings / anti-filter options overlay
                        if (showDnsBypass) {
                            Dialog(
                                onDismissRequest = { showDnsBypass = false },
                                properties = DialogProperties(usePlatformDefaultWidth = false)
                            ) {
                                SettingsBypassSheet(
                                    onClose = { showDnsBypass = false }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
