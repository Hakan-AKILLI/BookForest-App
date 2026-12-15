package com.example.bookforest.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookforest.ui.theme.CreamBackground
import com.example.bookforest.ui.theme.DemoAmberBg
import com.example.bookforest.ui.theme.DemoAmberText
import com.example.bookforest.ui.theme.ForestGreen
import com.example.bookforest.ui.theme.ForestGreenDark
import com.example.bookforest.ui.theme.ForestMintContainer
import com.example.bookforest.ui.theme.StatsBlueBg
import com.example.bookforest.ui.theme.StatsBlueIcon
import com.example.bookforest.ui.theme.SurfaceWhite
import com.example.bookforest.ui.theme.TextPrimary
import com.example.bookforest.ui.theme.TextSecondary
import com.example.bookforest.ui.viewmodel.BookForestUiState
import com.example.bookforest.ui.viewmodel.DailyFocusPoint
import java.text.NumberFormat
import java.util.Locale

@Composable
fun StatsScreen(
    uiState: BookForestUiState,
    modifier: Modifier = Modifier
) {
    val stats = uiState.stats
    val numberFormatter = remember {
        NumberFormat.getIntegerInstance(Locale.forLanguageTag("tr-TR"))
    }
    val formattedPages = numberFormatter.format(stats.totalPagesRead)
    val hours = stats.totalFocusMinutes / 60
    val minutes = stats.totalFocusMinutes % 60
    val formattedDuration = if (hours > 0) {
        "$hours sa $minutes dk"
    } else {
        "$minutes dk"
    }

    val subtitle = if (stats.hasReadToday || stats.weeklyTotalMinutes >= 60) {
        "Bu hafta harika gidiyorsun"
    } else {
        "Okuma serini büyütmeye devam et"
    }

    val weeklyPoints = remember(stats.weeklyPoints) {
        if (stats.weeklyPoints.isNotEmpty()) {
            stats.weeklyPoints
        } else {
            listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz").map {
                DailyFocusPoint(dayLabel = it, minutes = 0, isToday = false)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "İstatistikler",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatMetricCard(
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                iconBg = ForestMintContainer,
                iconTint = ForestGreen,
                value = formattedPages,
                label = "Toplam okunan sayfa",
                modifier = Modifier.weight(1f)
            )
            StatMetricCard(
                icon = Icons.Rounded.Schedule,
                iconBg = StatsBlueBg,
                iconTint = StatsBlueIcon,
                value = formattedDuration,
                label = "Toplam odak süresi",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatMetricCard(
                icon = Icons.Rounded.Park,
                iconBg = ForestMintContainer,
                iconTint = ForestGreen,
                value = stats.healthyTreeCount.toString(),
                label = "Büyütülen ağaç",
                modifier = Modifier.weight(1f)
            )
            StatMetricCard(
                icon = Icons.Rounded.LocalFireDepartment,
                iconBg = DemoAmberBg,
                iconTint = DemoAmberText,
                value = "${stats.currentStreakDays} gün",
                label = "Günlük seri",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        WeeklyFocusBarChartCard(
            points = weeklyPoints,
            weeklyTotalMinutes = stats.weeklyTotalMinutes
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = ForestMintContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (!stats.hasReadToday) {
                        "Serini korumak için bugün bir seans daha oku"
                    } else {
                        "Bugünkü okumanı tamamladın, serin güvende!"
                    },
                    color = ForestGreenDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun StatMetricCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = value,
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WeeklyFocusBarChartCard(
    points: List<DailyFocusPoint>,
    weeklyTotalMinutes: Int
) {
    val maxMinutes = remember(points) {
        maxOf(points.maxOfOrNull { it.minutes } ?: 0, 60)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Haftalık odak (dk)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Toplam $weeklyTotalMinutes dk",
                    color = ForestGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEach { point ->
                    val targetFraction = if (point.minutes <= 0) {
                        0f
                    } else {
                        (point.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                    }
                    val animatedFraction by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = tween(durationMillis = 500),
                        label = "weeklyBar_${point.dayLabel}"
                    )
                    val barHeightDp = if (point.minutes <= 0) {
                        6.dp
                    } else {
                        (18f + animatedFraction * 106f).dp
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (point.minutes > 0) point.minutes.toString() else "-",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (point.isToday) FontWeight.SemiBold else FontWeight.Normal
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier.height(124.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(barHeightDp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (point.isToday) ForestGreen else Color(0xFFA6C9B1)
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = point.dayLabel,
                            color = if (point.isToday) ForestGreenDark else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (point.isToday) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
