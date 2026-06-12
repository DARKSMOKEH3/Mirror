package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsBypassSheet(
    onClose: () -> Unit
) {
    val darkBg = Color(0xFF050505)
    val cardBg = Color(0xFF0D0D0D)
    val neonGreen = Color(0xFF00FF41)
    val textLight = Color(0xFFE0E0E0)
    val greyMuted = Color(0xFF888888)

    Card(
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = darkBg),
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .border(1.dp, neonGreen.copy(alpha = 0.2f), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = neonGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "پیکربندی دور زدن فیلترینگ و تحریم",
                        color = textLight,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "بستن",
                        tint = greyMuted
                    )
                }
            }

            Text(
                text = "برای دریافت حداکثر سرعت از مخازن در شرایط فیلترینگ و تحریم شدید لینوکس در ایران، پیکربندی‌های توصیه‌شده زیر را در دستگاه خود کپی و اجرا نمایید.",
                color = greyMuted,
                fontSize = 13.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Right,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section 1: DNS Bypass
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(cardBg)
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Dns,
                                contentDescription = null,
                                tint = Color.Cyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "۱. تنظیم دی‌ان‌اس ضدتحریم (تجویز اول)",
                                color = textLight,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "تنظیم DNS شکن یا ۴۰۳ برای همگام‌سازی صحیح و عبور از خطای 403 Forbidden:",
                            color = greyMuted,
                            fontSize = 12.sp,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // DNS configuration box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "DNS 1: 10.202.10.202 (Shecan)\nDNS 2: 10.202.10.102\n\nDNS 3: 10.202.10.10 (403.online)\nDNS 4: 10.202.10.11",
                                color = neonGreen,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Section 2: APT-FAST integration
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(cardBg)
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ElectricBolt,
                                contentDescription = null,
                                tint = Color.Yellow,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "۲. شتاب‌دهنده APT-Fast (دانلود چند نخی)",
                                color = textLight,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "به جای دستور پیش‌فرض apt-get، با استفاده از موتور aria2 دانلودها را تا ۱۰ کانکشن همزمان موازی کنید:",
                            color = greyMuted,
                            fontSize = 12.sp,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "sudo add-apt-repository ppa:apt-fast/stable\nsudo apt-get update\nsudo apt-get install apt-fast",
                                color = neonGreen,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Section 3: APT Proxy setting
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(cardBg)
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = neonGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "۳. تنظیم پروکسی مستقیم برای APT",
                                color = textLight,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "پیکربندی پروکسی محلی (مثلا v2ray یا Tor) روی پورت ۱۰۸۰۸ یا ۹۰۵۰ برای دانلود مخازن مسدود شده:",
                            color = greyMuted,
                            fontSize = 12.sp,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "echo 'Acquire::http::Proxy \"http://127.0.0.1:10809/\";' | sudo tee -a /etc/apt/apt.conf.d/80proxy\necho 'Acquire::https::Proxy \"http://127.0.0.1:10809/\";' | sudo tee -a /etc/apt/apt.conf.d/80proxy",
                                color = neonGreen,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = neonGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "فهمیدم، برگشت به داشبورد",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
