package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun TerminalSplash(onFinished: () -> Unit) {
    val terminalGreen = Color(0xFF00FF41)
    val backgroundBg = Color(0xFF050505)
    val terminalDarkGreen = Color(0xFF0B2211)

    // Sequence States
    var showDiagLogs by remember { mutableStateOf(true) }
    val diagLogs = remember { mutableStateListOf<String>() }
    var typewriterOutput by remember { mutableStateOf("") }
    val targetTypewriterText = "IN THE NAME OF MALICIOUS"
    var typewriterFinished by remember { mutableStateOf(false) }

    // BLINKING cursor
    val infiniteTransition = rememberInfiniteTransition(label = "cursor_blink")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 500
                0f at 0
                0f at 249
                1f at 250
                1f at 499
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "cursor_blink_physics"
    )

    // SCAN LINE EFFECT
    val scanLineTransition = rememberInfiniteTransition(label = "scan_line")
    val scanLineY by scanLineTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan_line_physics"
    )

    // Diagnostics sequence
    LaunchedEffect(Unit) {
        val messages = listOf(
            "root@malicious.io:~# init_cyber_core_v36.sh",
            "[-] LOADING SYSTEM DEPENDENCIES...",
            "[ OK ] ATTACHING REPOSITorY COMPASS...",
            "[-] ENABLING INTEGRATED NETWORK INTERFACES...",
            "[ OK ] INTERNET CONTIGUOUS ROUTE ESTABLISHED.",
            "[-] ANALYSIS CRITICAL PORT CHECKS (80/443)...",
            "[ OK ] HANDSHAKE ENCRYPTION SUITES ACTIVATED.",
            "[-] BYPASSING KALI/DEBIAN/UBUNTU ISP FILTERS...",
            "[!] HEAVY SHIELDING DETECTED, INJECTING HYBRID BYPASS PROTOCOLS...",
            "[ OK ] COMPILING GEMINI GENERAL ENGINE CONTEXT...",
            "root@malicious.io:~# echo 'IN THE NAME OF MALICIOUS' --glowing --speed-hack"
        )
        for (m in messages) {
            diagLogs.add(m)
            delay(280)
        }
        delay(350)
        showDiagLogs = false

        // Typewriter Stage
        for (i in targetTypewriterText.indices) {
            typewriterOutput += targetTypewriterText[i]
            delay(100) // 100ms per character
        }
        typewriterFinished = true
        delay(1200) // Show full text for a bit
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBg)
            .drawWithContent {
                drawContent()
                // CRT CRT scan line
                val scanLinePos = size.height * scanLineY
                drawLine(
                    color = terminalGreen.copy(alpha = 0.12f),
                    start = Offset(0f, scanLinePos),
                    end = Offset(size.width, scanLinePos),
                    strokeWidth = 3.dp.toPx()
                )
            }
            .padding(16.dp)
            .safeDrawingPadding()
    ) {
        // Glowing Background Gradients
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(450.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(terminalDarkGreen.copy(alpha = 0.25f), Color.Transparent),
                        radius = 600f
                    )
                )
        )

        // Esc/Skip Button for Pros
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(6.dp))
                .border(1.dp, terminalGreen.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                .background(backgroundBg)
                .clickable { onFinished() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "SKIP BYPASS [ESC]",
                color = terminalGreen,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        // Diagnostic Console Mode
        if (showDiagLogs) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 48.dp, bottom = 48.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = null,
                        tint = terminalGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "BYPASS DECRYPTION LOGS",
                        color = terminalGreen,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .border(1.dp, terminalGreen.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.4f))
                        .padding(12.dp)
                ) {
                    val scrollState = rememberLazyListState()
                    LaunchedEffect(diagLogs.size) {
                        if (diagLogs.isNotEmpty()) {
                            scrollState.animateScrollToItem(diagLogs.size - 1)
                        }
                    }

                    LazyColumn(
                        state = scrollState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(diagLogs) { log ->
                            val isCmd = log.startsWith("root")
                            val isError = log.contains("!")
                            Text(
                                text = log,
                                color = if (isCmd) Color.Cyan else if (isError) Color.Red else terminalGreen.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        } else {
            // Typewriter "IN THE NAME OF MALICIOUS" Stage
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Hacker Group Heading
                Text(
                    text = "MALICIOUS.IO SECURE TUNNEL",
                    color = terminalGreen.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Typing output with glow
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = typewriterOutput,
                        color = terminalGreen,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center,
                        lineHeight = 32.sp,
                        modifier = Modifier.drawWithContent {
                            drawContent()
                        }
                    )
                    
                    // Blinking Console underscore
                    Text(
                        text = "_",
                        color = terminalGreen,
                        fontSize = 26.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .alpha(cursorAlpha)
                            .padding(start = 2.dp)
                    )
                }

                if (typewriterFinished) {
                    Text(
                        text = "DECRYPT SUCCESSful. EXECUTING DESKTOP MODULE...",
                        color = Color.Cyan.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = 28.dp)
                    )
                }
            }
        }

        // Sub footer decoration
        Text(
            text = "IP PROTECTION SECURE DECRYPT HOOD // LOCAL IRAN BYPASS ENGINE",
            color = terminalGreen.copy(alpha = 0.3f),
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
