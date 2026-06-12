package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.PrayerTimesEntity
import kotlin.math.cos
import kotlin.math.sin

// Theme Colors matching original CSS
val BlueMain = Color(0xFF00428D)
val AccentYellow = Color(0xFFFFEB3B)
val DarkBg = Color(0xFF102A45)
val CanvasDark = Color(0xFF0A192F)
val SuccessGreen = Color(0xFF4CAF50)
val RedAlarm = Color(0xFFFF3B30)

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val currentHour by viewModel.currentHour.collectAsState()
    val currentMinute by viewModel.currentMinute.collectAsState()
    val currentSecond by viewModel.currentSecond.collectAsState()

    val gregorianDate by viewModel.gregorianDateString.collectAsState()
    val hijriDate by viewModel.hijriDateString.collectAsState()

    val countdownLabel by viewModel.countdownLabel.collectAsState()
    val countdownTimer by viewModel.countdownTimer.collectAsState()
    val activePrayerKey by viewModel.activePrayerKey.collectAsState()

    val showAdzanOverlay by viewModel.showAdzanOverlay.collectAsState()
    val adzanPrayerName by viewModel.adzanPrayerName.collectAsState()

    val prayerTimes by viewModel.prayerTimes.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B192C), Color(0xFF1E3E62))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Main Board Layout
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isLandscape = maxWidth >= 720.dp

            if (isLandscape) {
                // TV Kiosk Board Mode (Landscape)
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left Prayer Schedule Sidebar (360dp)
                    SidebarSection(
                        prayerTimes = prayerTimes,
                        activeKey = activePrayerKey,
                        modifier = Modifier
                            .width(360.dp)
                            .fillMaxHeight()
                            .padding(bottom = 50.dp) // Leave height for marquee footer
                    )

                    // Right Display Section
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(bottom = 50.dp)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        HeaderSection(
                            gregorianDate = gregorianDate,
                            hijriDate = hijriDate
                        )

                        // Analog and Digital Clock Center Container
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            AnalogClock(
                                hour = currentHour,
                                minute = currentMinute,
                                second = currentSecond
                            )
                        }

                        // Countdown widget target
                        CountdownWidget(
                            label = countdownLabel,
                            timerText = countdownTimer
                        )
                    }
                }
            } else {
                // Phone/Tablet Scrollable Stack Mode (Portrait)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 50.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HeaderSection(
                            gregorianDate = gregorianDate,
                            hijriDate = hijriDate,
                            isPortrait = true
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        AnalogClock(
                            hour = currentHour,
                            minute = currentMinute,
                            second = currentSecond,
                            sizeDp = 280
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        CountdownWidget(
                            label = countdownLabel,
                            timerText = countdownTimer,
                            isPortrait = true
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    SidebarSection(
                        prayerTimes = prayerTimes,
                        activeKey = activePrayerKey,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 500.dp)
                    )
                }
            }
        }

        // Running Text Footer Marquee spanning entire bottom
        MarqueeFooter(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(50.dp)
        )

        // Alarm Adzan Screen Overlays
        AnimatedVisibility(
            visible = showAdzanOverlay,
            enter = fadeIn(animationSpec = tween(600)),
            exit = fadeOut(animationSpec = tween(600))
        ) {
            AdzanOverlayScreen(
                prayerName = adzanPrayerName,
                onClose = { viewModel.closeAdzanOverlay() }
            )
        }
    }
}

@Composable
fun HeaderSection(gregorianDate: String, hijriDate: String, isPortrait: Boolean = false) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isPortrait) Alignment.CenterHorizontally else Alignment.End
    ) {
        Text(
            text = "BAITUL MUTTAQIN",
            color = AccentYellow,
            fontSize = if (isPortrait) 32.sp else 44.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 2.sp,
            textAlign = if (isPortrait) TextAlign.Center else TextAlign.Right,
            modifier = Modifier.drawBehind {
                // Subtle back glow matching the board
            }
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Dukuh Lorog RT. 02 RW. 03 Desa Siwalan, Kec. Siwalan, Pekalongan",
            color = Color.White.copy(alpha = 0.85f),
            fontSize = if (isPortrait) 12.sp else 14.sp,
            textAlign = if (isPortrait) TextAlign.Center else TextAlign.Right,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        // Date Pill Display with green indicator
        Row(
            modifier = Modifier
                .background(Color(0xFF003366), RoundedCornerShape(6.dp))
                .border(
                    width = 2.dp,
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(6.dp)
                )
                .drawBehind {
                    // Left draw indicator line in SuccessGreen
                    drawRect(
                        color = SuccessGreen,
                        topLeft = Offset(0f, 0f),
                        size = Size(8.dp.toPx(), size.height)
                    )
                }
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (hijriDate.isEmpty()) gregorianDate else "$gregorianDate / $hijriDate",
                color = Color.White,
                fontSize = if (isPortrait) 13.sp else 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SidebarSection(
    prayerTimes: PrayerTimesEntity?,
    activeKey: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(BlueMain.copy(alpha = 0.95f))
            .drawBehind {
                // Yellow indicator border on the right
                drawLine(
                    color = AccentYellow,
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = 5.dp.toPx()
                )
            }
    ) {
        // Sidebar header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "JADWAL SALAT",
                color = AccentYellow,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = "Masjid Baitul Muttaqin",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
        
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.15f))
        )

        // List of Sholat Times
        val imsakTime = prayerTimes?.imsak ?: "00:00"
        val fajrTime = prayerTimes?.fajr ?: "00:00"
        val dhuhrTime = prayerTimes?.dhuhr ?: "00:00"
        val asrTime = prayerTimes?.asr ?: "00:00"
        val maghribTime = prayerTimes?.maghrib ?: "00:00"
        val ishaTime = prayerTimes?.isha ?: "00:00"

        val listItems = listOf(
            PrayerItemData("Imsak", imsakTime, "imsak", null),
            PrayerItemData("Subuh", fajrTime, "fajr", getIqamahTimeString(fajrTime)),
            PrayerItemData("Dzuhur", dhuhrTime, "dhuhr", getIqamahTimeString(dhuhrTime)),
            PrayerItemData("Ashar", asrTime, "asr", getIqamahTimeString(asrTime)),
            PrayerItemData("Maghrib", maghribTime, "maghrib", getIqamahTimeString(maghribTime)),
            PrayerItemData("Isya", ishaTime, "isha", getIqamahTimeString(ishaTime))
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            listItems.forEach { item ->
                SholatItemRow(
                    item = item,
                    isActive = item.key == activeKey
                )
            }
        }
    }
}

@Composable
fun SholatItemRow(item: PrayerItemData, isActive: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isActive) AccentYellow.copy(alpha = 0.18f) else Color.Transparent)
            .drawBehind {
                if (isActive) {
                    drawRect(
                        color = AccentYellow,
                        topLeft = Offset(0f, 0f),
                        size = Size(6.dp.toPx(), size.height)
                    )
                }
                // Underline/divider
                drawLine(
                    color = Color.White.copy(alpha = 0.12f),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon container drawing specific prayer arts
        Box(
            modifier = Modifier.size(50.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCustomPrayerIcon(item.key)
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))

        // Sholat meta & label info
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.label,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            item.iqamahTime?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .background(AccentYellow, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "IQAMAH $it",
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Sholat schedule time (Huge clock typeface!)
        Text(
            text = item.time,
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun CountdownWidget(label: String, timerText: String, isPortrait: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = if (isPortrait) Arrangement.Center else Arrangement.End
    ) {
        Row(
            modifier = Modifier
                .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(50.dp))
                .border(2.dp, AccentYellow, RoundedCornerShape(50.dp))
                .padding(horizontal = 24.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Icon representing remaining countdown
            Canvas(modifier = Modifier.size(24.dp)) {
                // Draw clock outline
                drawCircle(
                    color = Color.White,
                    radius = 10.dp.toPx(),
                    style = Stroke(width = 2.dp.toPx())
                )
                // Draw clock indicator hands
                drawLine(
                    color = Color.White,
                    start = center,
                    end = Offset(center.x, center.y - 6.dp.toPx()),
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    color = Color.White,
                    start = center,
                    end = Offset(center.x + 5.dp.toPx(), center.y),
                    strokeWidth = 2.dp.toPx()
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = timerText,
                color = RedAlarm,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun AnalogClock(hour: Int, minute: Int, second: Int, sizeDp: Int = 340) {
    val infiniteTransition = rememberInfiniteTransition(label = "SecondsBlink")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "DividerPulse"
    )

    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .background(CanvasDark.copy(alpha = 0.45f), CircleShape)
            .border(
                width = 8.dp,
                color = Color(0xFF102A45),
                shape = CircleShape
            )
            .border(
                width = 10.dp,
                color = AccentYellow.copy(alpha = 0.25f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        // Draw standard clock dial & hands onto Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2
            val centerOffset = Offset(size.width / 2, size.height / 2)

            // Draw center dot background pin
            drawCircle(
                color = Color(0xFF102A45),
                radius = 12.dp.toPx(),
                center = centerOffset
            )

            // Draw clean hour markings / scale labels (1 to 12) inside dial
            for (i in 1..12) {
                val angleRad = (i * 30 - 90) * (Math.PI / 180.0)
                val numberRadius = radius - 35.dp.toPx()
                val textLayoutResult = textMeasurer.measure(
                    text = i.toString(),
                    style = TextStyle(
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                )
                val x = centerOffset.x + numberRadius * cos(angleRad).toFloat() - (textLayoutResult.size.width / 2)
                val y = centerOffset.y + numberRadius * sin(angleRad).toFloat() - (textLayoutResult.size.height / 2)

                drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(x, y)
                )
            }

            // Draw Hour Hand
            val hourAngleDeg = (hour % 12) * 30f + (minute / 60f) * 30f
            rotate(hourAngleDeg, pivot = centerOffset) {
                drawLine(
                    color = Color.White,
                    start = centerOffset,
                    end = Offset(centerOffset.x, centerOffset.y - (radius * 0.45f)),
                    strokeWidth = 6.dp.toPx()
                )
            }

            // Draw Minute Hand
            val minAngleDeg = minute * 6f + (second / 60f) * 6f
            rotate(minAngleDeg, pivot = centerOffset) {
                drawLine(
                    color = AccentYellow,
                    start = centerOffset,
                    end = Offset(centerOffset.x, centerOffset.y - (radius * 0.70f)),
                    strokeWidth = 4.dp.toPx()
                )
            }

            // Draw Second Hand
            val secAngleDeg = second * 6f
            rotate(secAngleDeg, pivot = centerOffset) {
                drawLine(
                    color = RedAlarm,
                    start = centerOffset,
                    end = Offset(centerOffset.x, centerOffset.y - (radius * 0.85f)),
                    strokeWidth = 2.dp.toPx()
                )
            }

            // Center core gold dot pin
            drawCircle(
                color = Color.White,
                radius = 5.dp.toPx(),
                center = centerOffset
            )
            drawCircle(
                color = RedAlarm,
                radius = 3.dp.toPx(),
                center = centerOffset
            )
        }

        // Overlay Embedded flip-card Digital display in lower portion of the circle
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-55).dp)
                .background(Color.Transparent),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            DigitalCard(text = String.format("%02d", hour))
            
            Text(
                text = ":",
                color = Color.White.copy(alpha = alphaAnim),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .drawBehind { /* custom flash animations */ }
                    .offset(y = (-2).dp)
            )
            
            DigitalCard(text = String.format("%02d", minute))
            
            Text(
                text = ":",
                color = Color.White.copy(alpha = alphaAnim),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .offset(y = (-2).dp)
            )
            
            DigitalCard(text = String.format("%02d", second), isSeconds = true)
        }
    }
}

@Composable
fun DigitalCard(text: String, isSeconds: Boolean = false) {
    Box(
        modifier = Modifier
            .background(Color(0xFF111111), RoundedCornerShape(6.dp))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .widthIn(min = 34.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSeconds) RedAlarm else Color.White,
            fontSize = if (isSeconds) 15.sp else 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MarqueeFooter(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Color.Black)
            .drawBehind {
                // Top accent thin gold divider border of footer
                drawLine(
                    color = AccentYellow.copy(alpha = 0.3f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2.dp.toPx()
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Selamat Datang di Masjid Baitul Muttaqin \u2022 Mari Menjaga Kekhusyukan Sholat \u2022 Matikan atau Senyapkan Telepon Genggam \u2022 Perbanyak Dzikir dan Shalawat \u2022 Semoga Allah SWT Merahmati Kita Semua \u2022 ",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .fillMaxWidth()
                .basicMarquee(
                    iterations = Int.MAX_VALUE,
                    velocity = 50.dp
                )
                .padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun AdzanOverlayScreen(prayerName: String, onClose: () -> Unit) {
    Surface(
        color = Color.Black.copy(alpha = 0.96f),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "WAKTU ADZAN",
                color = AccentYellow,
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = prayerName,
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Beautiful mosque dome/mandala illustration built natively via Canvas
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(5.dp, BlueMain, RoundedCornerShape(20.dp))
                    .background(Color(0xFF0D233A)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw complex ornamental lines representing dynamic islamic architecture
                    val width = size.width
                    val height = size.height

                    // Draw stars
                    drawCircle(Color.White.copy(alpha = 0.4f), 2.dp.toPx(), Offset(width * 0.2f, height * 0.3f))
                    drawCircle(Color.White.copy(alpha = 0.6f), 3.dp.toPx(), Offset(width * 0.8f, height * 0.25f))
                    drawCircle(Color.White.copy(alpha = 0.3f), 2.dp.toPx(), Offset(width * 0.15f, height * 0.6f))
                    drawCircle(Color.White.copy(alpha = 0.5f), 1.5f.dp.toPx(), Offset(width * 0.75f, height * 0.7f))

                    // Mosque dome silhouette
                    val path = Path().apply {
                        moveTo(width * 0.5f, height * 0.25f) // Dome peak
                        cubicTo(
                            width * 0.44f, height * 0.27f,
                            width * 0.36f, height * 0.36f,
                            width * 0.35f, height * 0.55f
                        ) // Left dome arc
                        lineTo(width * 0.35f, height * 0.75f)
                        lineTo(width * 0.65f, height * 0.75f)
                        lineTo(width * 0.65f, height * 0.55f)
                        cubicTo(
                            width * 0.64f, height * 0.36f,
                            width * 0.56f, height * 0.27f,
                            width * 0.5f, height * 0.25f
                        ) // Right dome arc
                    }
                    drawPath(path, color = AccentYellow)

                    // Base architecture structure
                    drawRect(
                        color = AccentYellow,
                        topLeft = Offset(width * 0.28f, height * 0.75f),
                        size = Size(width * 0.44f, height * 0.1f)
                    )

                    // Dome arch door
                    val doorPath = Path().apply {
                        moveTo(width * 0.5f, height * 0.70f)
                        cubicTo(
                            width * 0.46f, height * 0.70f,
                            width * 0.45f, height * 0.73f,
                            width * 0.45f, height * 0.85f
                        )
                        lineTo(width * 0.55f, height * 0.85f)
                        cubicTo(
                            width * 0.55f, height * 0.73f,
                            width * 0.54f, height * 0.70f,
                            width * 0.5f, height * 0.70f
                        )
                    }
                    drawPath(doorPath, color = Color(0xFF0D233A))

                    // Moon at top right
                    val moonPath = Path().apply {
                        moveTo(width * 0.72f, height * 0.18f)
                        cubicTo(
                            width * 0.78f, height * 0.18f,
                            width * 0.82f, height * 0.22f,
                            width * 0.82f, height * 0.28f
                        )
                        cubicTo(
                            width * 0.82f, height * 0.31f,
                            width * 0.80f, height * 0.33f,
                            width * 0.78f, height * 0.35f
                        )
                        cubicTo(
                            width * 0.81f, height * 0.34f,
                            width * 0.84f, height * 0.31f,
                            width * 0.84f, height * 0.27f
                        )
                        cubicTo(
                            width * 0.84f, height * 0.21f,
                            width * 0.79f, height * 0.17f,
                            width * 0.72f, height * 0.18f
                        )
                    }
                    drawPath(moonPath, color = AccentYellow)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Segeralah berwudhu dan merapatkan shaf...",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentYellow,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .widthIn(min = 150.dp)
                    .height(50.dp)
                    .testTag("tutup_adzan_button"),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup Adzan",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tutup",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Custom Draw Helper to render gorgeous vector elements per prayer slot
fun DrawScope.drawCustomPrayerIcon(key: String) {
    val w = size.width
    val h = size.height
    val padding = 10.dp.toPx()

    when (key) {
        "imsak" -> {
            // Draw Pre-dawn Warning / Shield Flag outline
            val path = Path().apply {
                moveTo(padding, padding)
                lineTo(w - padding, padding)
                lineTo(w - padding, h * 0.6f)
                lineTo(w / 2, h - padding)
                lineTo(padding, h * 0.6f)
                close()
            }
            drawPath(path, color = AccentYellow, style = Stroke(width = 2.dp.toPx()))
            drawCircle(AccentYellow, radius = 3.dp.toPx(), center = Offset(w / 2, h / 2))
        }
        "fajr" -> {
            // Subuh: Rising Moon Twilight Crescent star
            val moonPath = Path().apply {
                moveTo(w * 0.3f, h * 0.3f)
                cubicTo(w * 0.55f, h * 0.3f, w * 0.75f, h * 0.5f, w * 0.75f, h * 0.7f)
                cubicTo(w * 0.75f, h * 0.78f, w * 0.7f, h * 0.85f, w * 0.65f, h * 0.9f)
                cubicTo(w * 0.75f, h * 0.85f, w * 0.85f, h * 0.75f, w * 0.85f, h * 0.65f)
                cubicTo(w * 0.85f, h * 0.45f, w * 0.60f, h * 0.25f, w * 0.3f, h * 0.3f)
            }
            drawPath(moonPath, color = AccentYellow)
            
            // Dawn star
            drawCircle(
                color = AccentYellow,
                radius = 3.dp.toPx(),
                center = Offset(w * 0.45f, h * 0.45f)
            )
        }
        "dhuhr" -> {
            // Dzuhur: High shining sun
            val c = Offset(w / 2, h / 2)
            val rad = 8.dp.toPx()
            drawCircle(color = AccentYellow, radius = rad)
            
            // Draw Sun Rays
            for (angle in 0 until 360 step 45) {
                rotate(angle.toFloat(), pivot = c) {
                    drawLine(
                        color = AccentYellow,
                        start = Offset(c.x, c.y - rad - 3.dp.toPx()),
                        end = Offset(c.x, c.y - rad - 9.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
        }
        "asr" -> {
            // Ashar: Sun shining behind a cloud
            // Draw cloud base
            val cloudPath = Path().apply {
                moveTo(w * 0.2f, h * 0.75f)
                lineTo(w * 0.8f, h * 0.75f)
                cubicTo(w * 0.9f, h * 0.75f, w * 0.9f, h * 0.6f, w * 0.8f, h * 0.55f)
                cubicTo(w * 0.8f, h * 0.35f, w * 0.6f, h * 0.35f, w * 0.5f, h * 0.45f)
                cubicTo(w * 0.4f, h * 0.35f, w * 0.25f, h * 0.4f, w * 0.25f, h * 0.55f)
                cubicTo(w * 0.15f, h * 0.58f, w * 0.15f, h * 0.75f, w * 0.2f, h * 0.75f)
            }
            // Draw tilted sun rays behind
            drawCircle(
                color = AccentYellow.copy(alpha = 0.5f),
                radius = 7.dp.toPx(),
                center = Offset(w * 0.65f, h * 0.4f)
            )
            drawPath(cloudPath, color = AccentYellow)
        }
        "maghrib" -> {
            // Maghrib: Sun setting behind beautiful Pekalongan mountains
            val horizonY = h * 0.7f
            
            // Mountains
            val mtPath = Path().apply {
                moveTo(padding, horizonY)
                lineTo(w * 0.45f, h * 0.4f)
                lineTo(w * 0.75f, h * 0.65f)
                lineTo(w - padding, horizonY)
            }
            
            // Sunset half circle
            drawArc(
                color = AccentYellow,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.35f, h * 0.45f),
                size = Size(w * 0.3f, h * 0.3f)
            )
            
            drawPath(mtPath, color = Color(0xFF0F3260))
            drawLine(
                color = AccentYellow,
                start = Offset(padding, horizonY),
                end = Offset(w - padding, horizonY),
                strokeWidth = 2.dp.toPx()
            )
        }
        "isha" -> {
            // Isya: Gorgeous Night sky Crescent and dots
            val moonPath = Path().apply {
                moveTo(w * 0.35f, h * 0.35f)
                cubicTo(w * 0.55f, w * 0.35f, w * 0.65f, h * 0.5f, w * 0.65f, h * 0.65f)
                cubicTo(w * 0.65f, h * 0.75f, w * 0.55f, h * 0.8f, w * 0.45f, h * 0.85f)
                cubicTo(w * 0.65f, h * 0.8f, w * 0.75f, h * 0.7f, w * 0.75f, h * 0.55f)
                cubicTo(w * 0.75f, h * 0.35f, w * 0.55f, h * 0.25f, w * 0.35f, h * 0.35f)
            }
            drawPath(moonPath, color = AccentYellow)
            
            // Mini star dots surrounding
            drawCircle(AccentYellow, radius = 1.5f.dp.toPx(), center = Offset(w * 0.35f, h * 0.65f))
            drawCircle(AccentYellow, radius = 1.5f.dp.toPx(), center = Offset(w * 0.55f, h * 0.25f))
        }
    }
}

private fun getIqamahTimeString(prayerTime: String): String {
    if (prayerTime == "00:00" || prayerTime == "--:--") return "00:00"
    val parts = prayerTime.split(":")
    if (parts.size >= 2) {
        val h = parts[0].trim().toIntOrNull() ?: return "00:00"
        val m = parts[1].trim().toIntOrNull() ?: return "00:00"
        
        // 10 minutes delay offset as configured (JEDA_IQAMAH = 10)
        val totalMins = h * 60 + m + 10
        val finalHour = (totalMins / 60) % 24
        val finalMin = totalMins % 60
        return String.format("%02d:%02d", finalHour, finalMin)
    }
    return "00:00"
}

data class PrayerItemData(
    val label: String,
    val time: String,
    val key: String,
    val iqamahTime: String?
)
