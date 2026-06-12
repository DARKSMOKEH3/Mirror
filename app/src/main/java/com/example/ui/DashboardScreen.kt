package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FavoriteMirror
import com.example.data.MirrorItem
import com.example.viewmodel.LinuxMirrorViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    viewModel: LinuxMirrorViewModel,
    onShowDnsBypass: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }
    val scope = rememberCoroutineScope()

    // Observe StateFlow values
    val selectedOs by viewModel.selectedOs.collectAsState()
    val mirrorsList by viewModel.mirrorsList.collectAsState()
    val isBenchmarking by viewModel.isBenchmarking.collectAsState()
    val aiAdvice by viewModel.aiAdvice.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val favoriteMirrors by viewModel.favoriteMirrors.collectAsState()
    val benchmarkHistory by viewModel.benchmarkHistory.collectAsState()
    val customStatus by viewModel.customMirrorStatus.collectAsState()

    // Local UI states
    var customUrlInput by remember { mutableStateOf("") }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Mirrors List, 1: AI Advisor, 2: History & Favorites
    var showCopyToast by remember { mutableStateOf(false) }
    var copiedTextUrl by remember { mutableStateOf("") }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_trans")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val neonGreen = Color(0xFF00FF41)
    val textLight = Color(0xFFE0E0E0)
    val darkBg = Color(0xFF050505)
    val cardBg = Color(0xFF0D0D0D)
    val borderMuted = Color(0xFF1A1A1A)
    val greyMuted = Color(0xFF888888)

    // Trigger copy notifier
    fun copyToClipboard(url: String) {
        val clip = ClipData.newPlainText("linux-mirror", url)
        clipboardManager.setPrimaryClip(clip)
        copiedTextUrl = url
        scope.launch {
            showCopyToast = true
            delay(1800)
            showCopyToast = false
        }
        Toast.makeText(context, "آدرس کپی شد: $url", Toast.LENGTH_SHORT).show()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBg)
            .padding(16.dp)
            .safeDrawingPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // 1. Top Cyber Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SYSTEM PROTOCOL ACTIVE",
                        color = neonGreen.copy(alpha = pulseAlpha),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "IN THE NAME OF ",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "MALICIOUS",
                            color = neonGreen,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp
                        )
                    }
                }

                // Cyber controls area
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onShowDnsBypass,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(cardBg)
                            .border(1.dp, neonGreen.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "دی‌ان‌اس ضدتحریم",
                            tint = neonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(Color(0xFF111111))
                            .border(1.dp, Color(0xFF222222), RoundedCornerShape(19.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(neonGreen)
                        )
                    }
                }
            }

            // 2. OS Selection Grid (Double row style or custom tabs)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Kali", "Debian", "Ubuntu").forEach { os ->
                    val isSelected = selectedOs == os
                    val iconColor = when (os) {
                        "Ubuntu" -> if (isSelected) Color(0xFFE95420) else Color(0xFFE95420).copy(alpha = 0.6f)
                        else -> if (isSelected) neonGreen else greyMuted
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) neonGreen.copy(alpha = 0.05f) else Color(0xFF111111))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) neonGreen else Color(0xFF222222),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.selectOs(os) }
                            .padding(vertical = 14.dp)
                            .testTag("os_btn_$os"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = when (os) {
                                    "Kali" -> Icons.Default.Terminal
                                    "Debian" -> Icons.Default.Dns
                                    else -> Icons.Default.Speed
                                },
                                contentDescription = null,
                                tint = iconColor,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = when (os) {
                                    "Kali" -> "کالی"
                                    "Debian" -> "دبیان"
                                    else -> "اوبونتو"
                                },
                                color = if (isSelected) neonGreen else textLight.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // 3. Navigation Tabs
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = Color.Transparent,
                contentColor = neonGreen,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                        color = neonGreen
                    )
                },
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("میرورها", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { 
                        activeTab = 1
                        if (aiAdvice == null) {
                            viewModel.getAiRecommendations()
                        }
                    },
                    text = { Text("هوش مصنوعی", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text("تاریخچه و نشان‌شده", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                )
            }

            // 4. Dynamic Body Views
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (activeTab) {
                    0 -> {
                        // MIRRORS LIST TAB
                        Column(modifier = Modifier.fillMaxSize()) {
                            // AI Intelligence Card (Immersive UI Theme style)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF0F1412), Color(0xFF050505))
                                        )
                                    )
                                    .border(1.dp, Color(0xFF1A221E), RoundedCornerShape(16.dp))
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "هوش مصنوعی مسیریاب",
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "در حال تحلیل فیلترینگ و یافتن سریعترین مسیر به مخازن اصلی...",
                                                color = Color(0xFF888888),
                                                fontSize = 11.sp,
                                                lineHeight = 16.sp,
                                                textAlign = TextAlign.Right
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(neonGreen.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                                .border(1.dp, neonGreen.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "AI-ACTIVE",
                                                color = neonGreen,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Ambient progress bar
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.Black.copy(alpha = 0.4f))
                                            .border(1.dp, Color(0xFF222222), RoundedCornerShape(8.dp))
                                            .padding(8.dp)
                                    ) {
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(Color(0xFF222222))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(0.84f)
                                                        .fillMaxHeight()
                                                        .background(neonGreen)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "Bypassing Deep Packet Inspection",
                                                    color = Color(0xFF666666),
                                                    fontSize = 8.sp,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                                Text(
                                                    text = "84%",
                                                    color = neonGreen,
                                                    fontSize = 8.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Find Mirror Action Banner
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.runBenchmark() },
                                    colors = ButtonDefaults.buttonColors(containerColor = neonGreen),
                                    enabled = !isBenchmarking,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1.5f)
                                        .height(48.dp)
                                        .testTag("benchmark_button")
                                ) {
                                    if (isBenchmarking) {
                                        CircularProgressIndicator(
                                            color = Color.Black,
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("پینگ زنده شبکه...", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(Icons.Default.NetworkCheck, contentDescription = null, tint = Color.Black)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("تست پینگ و سرعت", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Button(
                                    onClick = { 
                                        activeTab = 1
                                        viewModel.getAiRecommendations()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = cardBg),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .border(1.dp, neonGreen.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                ) {
                                    Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = neonGreen)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("شتاب‌دهنده AI", color = textLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Custom Input Checker Block
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cardBg)
                                    .border(1.dp, borderMuted, RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "تست اختصاصی میرور دلخواه:",
                                    color = neonGreen.copy(alpha = 0.8f),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = customUrlInput,
                                        onValueChange = { customUrlInput = it },
                                        placeholder = { Text("https://example.com/kali", color = greyMuted, fontSize = 12.sp) },
                                        textStyle = androidx.compose.ui.text.TextStyle(
                                            color = textLight,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp
                                        ),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            unfocusedBorderColor = borderMuted,
                                            focusedBorderColor = neonGreen
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                                        keyboardActions = KeyboardActions(onGo = {
                                            viewModel.checkCustomMirror(customUrlInput)
                                        })
                                    )

                                    Button(
                                        onClick = { 
                                            viewModel.checkCustomMirror(customUrlInput)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = borderMuted),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("تست", color = textLight, fontSize = 12.sp)
                                    }
                                }

                                // Interactive outcome logs
                                if (customStatus != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(top = 8.dp)
                                    ) {
                                        Text(
                                            text = customStatus!!,
                                            color = if (customStatus!!.contains("✅")) neonGreen else if (customStatus!!.contains("❌")) Color.Red else Color.Cyan,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        IconButton(
                                            onClick = { viewModel.resetCustomMirrorStatus() },
                                            modifier = Modifier.size(16.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "بستن", tint = greyMuted, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                            }

                            // Header of Mirror Items List
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "بهترین میرورهای پیدا شده",
                                    color = Color(0xFF666666),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                val liveCount = mirrorsList.count { it.lastPingMs >= 0 }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(neonGreen.copy(alpha = 0.05f))
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "$liveCount Live Mirrors",
                                        color = neonGreen,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(mirrorsList) { item ->
                                    val isFav = favoriteMirrors.any { it.url == item.url }
                                    MirrorCard(
                                        item = item,
                                        isFavorite = isFav,
                                        onCardClick = { copyToClipboard(item.url) },
                                        onFavToggle = { viewModel.toggleFavorite(item.url, item.displayName) }
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        // AI ADVICE TAB
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (isAiLoading) {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(color = neonGreen)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "هوش مصنوعی در حال تحلیل شبکه...",
                                        color = textLight,
                                        fontSize = 13.sp
                                    )
                                }
                            } else if (aiAdvice != null) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Terminal, contentDescription = null, tint = neonGreen, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "کنسول هوش مصنوعی جمینی (متخصص دور زدن تحریم)",
                                            color = neonGreen,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .border(1.dp, neonGreen.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                            .background(Color.Black)
                                            .padding(14.dp)
                                    ) {
                                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                                            item {
                                                // Renders formatted markdown-like or code sections nicely
                                                Text(
                                                    text = aiAdvice!!,
                                                    color = textLight,
                                                    fontSize = 13.sp,
                                                    lineHeight = 22.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    textAlign = TextAlign.Right
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = { viewModel.getAiRecommendations() },
                                        colors = ButtonDefaults.buttonColors(containerColor = borderMuted),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, tint = textLight)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("بروزرسانی تحلیل AI", color = textLight, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = greyMuted,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "هیچ توصیه‌ای تولید نشده است",
                                        color = textLight,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { viewModel.getAiRecommendations() },
                                        colors = ButtonDefaults.buttonColors(containerColor = neonGreen),
                                    ) {
                                        Text("دریافت تحلیل هوش مصنوعی", color = Color.Black)
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // STATS, RECENT HISTORY & FAVORITES TAB
                        Column(modifier = Modifier.fillMaxSize()) {
                            
                            // Favorites Row Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "میرورهای نشان‌شده (${favoriteMirrors.size})",
                                    color = textLight,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (favoriteMirrors.isEmpty()) {
                                Text(
                                    text = "موردی نشان نشده است. برای ذخیره میرور، روی آیکون ستاره در تب اصلی کلیک کنید.",
                                    color = greyMuted,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(0.8f)
                                        .padding(bottom = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(favoriteMirrors) { fav ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(cardBg)
                                                .border(1.dp, borderMuted, RoundedCornerShape(8.dp))
                                                .clickable { copyToClipboard(fav.url) }
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = fav.displayName, color = neonGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text(text = fav.url, color = textLight.copy(alpha = 0.8f), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                                Text(text = "پلتفرم: ${fav.osType}", color = Color.Cyan.copy(alpha = 0.8f), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                            }
                                            IconButton(onClick = { viewModel.toggleFavorite(fav.url, fav.displayName) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Red.copy(alpha = 0.7f))
                                            }
                                        }
                                    }
                                }
                            }

                            Divider(color = borderMuted, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

                            // Benchmarks History Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تاریخچه بررسی‌های سرعت اخیر (${benchmarkHistory.size})",
                                    color = textLight,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                if (benchmarkHistory.isNotEmpty()) {
                                    TextButton(onClick = { viewModel.clearHistory() }) {
                                        Text("پاکسازی", color = Color.Red, fontSize = 11.sp)
                                    }
                                }
                            }

                            if (benchmarkHistory.isEmpty()) {
                                Text(
                                    text = "سابقه بررسی وجود ندارد. ابتدا تستی را انجام دهید.",
                                    color = greyMuted,
                                    fontSize = 11.sp
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(benchmarkHistory) { log ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(cardBg.copy(alpha = 0.5f))
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1.5f)) {
                                                Text(text = log.displayName, color = textLight, fontSize = 12.sp)
                                                Text(text = log.url, color = greyMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                            }

                                            Card(
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (log.pingMs >= 0) Color(0xFF031E0D) else Color(0xFF2D0706)
                                                ),
                                                shape = RoundedCornerShape(4.dp),
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            ) {
                                                Text(
                                                    text = if (log.pingMs >= 0) "${log.pingMs}ms" else "FAIL",
                                                    color = if (log.pingMs >= 0) neonGreen else Color.Red,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }

                                            Text(
                                                text = "OS: ${log.osType}",
                                                color = Color.Yellow.copy(alpha = 0.7f),
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. COPY TO CLIPBOARD ANIMATED OVERLAY TOAST
        AnimatedVisibility(
            visible = showCopyToast,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black)
                    .border(1.dp, neonGreen, RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = neonGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "کپی شد! به ترمینال انتقال دهید",
                        color = textLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun MirrorCard(
    item: MirrorItem,
    isFavorite: Boolean,
    onCardClick: () -> Unit,
    onFavToggle: () -> Unit
) {
    val cardBg = Color(0xFF0D0D0D)
    val neonGreen = Color(0xFF00FF41)
    val textLight = Color(0xFFE0E0E0)
    val greyMuted = Color(0xFF888888)
    val borderMuted = Color(0xFF1A1A1A)

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (item.lastPingMs >= 0) neonGreen.copy(alpha = 0.25f) else borderMuted, RoundedCornerShape(12.dp))
            .clickable { onCardClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left block: Favorite
            IconButton(onClick = onFavToggle) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "نشان کردن",
                    tint = if (isFavorite) neonGreen else greyMuted
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Middle block: URL & Name info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.displayName,
                        color = textLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (item.isOfficial) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Cyan.copy(alpha = 0.15f))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text("OFFICIAL", color = Color.Cyan, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                    }

                    // Location tag
                    Box(
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (item.location == "Iran") Color(0xFF0B2613) else Color(0xFF261D0B))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (item.location == "Iran") "IRAN LOCAL" else "GLOBAL",
                            color = if (item.location == "Iran") neonGreen else Color.Yellow,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.url,
                    color = greyMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right block: Ping Indicators
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.width(90.dp)
            ) {
                when {
                    item.isChecking -> {
                        CircularProgressIndicator(
                            color = neonGreen,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    item.lastPingMs == -2L -> {
                        Text(
                            text = "[ UNTESTED ]",
                            color = greyMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    item.lastPingMs == -1L -> {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Red.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "FILTERED / OFF",
                                color = Color.Red,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    else -> {
                        // Successful response ping rendering (lower ping = brighter green, higher = orange)
                        val color = if (item.lastPingMs < 100) neonGreen 
                                    else if (item.lastPingMs < 250) Color.Cyan
                                    else Color.Yellow

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(color.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${item.lastPingMs} ms",
                                color = color,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}
