package com.example.bookforest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookforest.data.local.ReadingSessionEntity
import com.example.bookforest.data.model.BookGenre
import com.example.bookforest.data.model.ForestLevel
import com.example.bookforest.ui.components.BookCoverCard
import com.example.bookforest.ui.components.IsometricForestCanvas
import com.example.bookforest.ui.components.TreeIllustration
import com.example.bookforest.ui.theme.CherryDark
import com.example.bookforest.ui.theme.CherryLight
import com.example.bookforest.ui.theme.CherryMid
import com.example.bookforest.ui.theme.CreamBackground
import com.example.bookforest.ui.theme.CypressDark
import com.example.bookforest.ui.theme.CypressMid
import com.example.bookforest.ui.theme.DangerSoftBg
import com.example.bookforest.ui.theme.DangerText
import com.example.bookforest.ui.theme.DemoAmberBg
import com.example.bookforest.ui.theme.DemoAmberText
import com.example.bookforest.ui.theme.ForestGreen
import com.example.bookforest.ui.theme.ForestGreenDark
import com.example.bookforest.ui.theme.ForestMintContainer
import com.example.bookforest.ui.theme.MapleDark
import com.example.bookforest.ui.theme.MapleLight
import com.example.bookforest.ui.theme.MapleMid
import com.example.bookforest.ui.theme.OakMid
import com.example.bookforest.ui.theme.PalmDark
import com.example.bookforest.ui.theme.PineDark
import com.example.bookforest.ui.theme.ProgressTrack
import com.example.bookforest.ui.theme.SoftBeige
import com.example.bookforest.ui.theme.SoftBeigeInput
import com.example.bookforest.ui.theme.StatsBlueBg
import com.example.bookforest.ui.theme.SurfaceWhite
import com.example.bookforest.ui.theme.TextPrimary
import com.example.bookforest.ui.theme.TextSecondary
import com.example.bookforest.ui.theme.WitheredMid
import com.example.bookforest.ui.viewmodel.BookForestUiState
import com.example.bookforest.ui.viewmodel.TreeGrowthStage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ForestScreen(
    uiState: BookForestUiState,
    onDismissLevelUpMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSession by remember { mutableStateOf<ReadingSessionEntity?>(null) }
    val stats = uiState.stats

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ormanım",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${stats.healthyTreeCount} ağaç · ${stats.witheredTreeCount} kuruyan",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Surface(
                shape = CircleShape,
                color = DemoAmberBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = DemoAmberText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${stats.currentStreakDays} gün",
                        color = DemoAmberText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LegendDotItem(color = OakMid, label = "Roman · Meşe")
            LegendDotItem(color = PineDark, label = "Bilim Kurgu · Çam")
            LegendDotItem(color = CherryMid, label = "Şiir · Kiraz")
            LegendDotItem(color = MapleMid, label = "Biyografi · Akçaağaç")
            LegendDotItem(color = PalmDark, label = "Seyahat · Palmiye")
            LegendDotItem(color = CypressMid, label = "Akademik · Selvi")
            LegendDotItem(color = WitheredMid, label = "Kurumuş")
        }

        uiState.lastLevelUpMessage?.let { message ->
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ForestMintContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message,
                        color = ForestGreenDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismissLevelUpMessage,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Kapat",
                            tint = ForestGreenDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        IsometricForestCanvas(
            sessions = uiState.sessions,
            forestLevel = stats.forestLevel,
            selectedSessionId = selectedSession?.id,
            onTreeClick = { clicked -> selectedSession = clicked }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Detay için ağaca dokununun",
            color = TextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        ForestExpansionCard(
            healthyTreeCount = stats.healthyTreeCount,
            forestLevel = stats.forestLevel
        )

        Spacer(modifier = Modifier.height(16.dp))
    }

    selectedSession?.let { session ->
        TreeDetailBottomSheet(
            session = session,
            onDismiss = { selectedSession = null }
        )
    }
}

@Composable
private fun LegendDotItem(
    color: Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun ForestExpansionCard(
    healthyTreeCount: Int,
    forestLevel: ForestLevel
) {
    val target = forestLevel.nextLevelTarget
    val progress = if (target == null || target <= 0) {
        1f
    } else {
        (healthyTreeCount.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    }
    val remaining = if (target == null) 0 else (target - healthyTreeCount).coerceAtLeast(0)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Orman Seviyesi (${forestLevel.levelNumber}/5)",
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    shape = CircleShape,
                    color = ForestMintContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (target != null) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = null,
                                tint = ForestGreenDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                        }
                        Text(
                            text = if (target != null) {
                                "Seviye ${forestLevel.levelNumber + 1}"
                            } else {
                                "Kadim Orman"
                            },
                            color = ForestGreenDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(ProgressTrack)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(ForestGreen)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (target != null) {
                    "$healthyTreeCount / $target canlı ağaç · $remaining ağaç sonra Seviye ${forestLevel.levelNumber + 1}"
                } else {
                    "$healthyTreeCount canlı ağaç · En yüksek seviye olan Kadim Orman'a ulaştın!"
                },
                color = TextSecondary,
                fontSize = 13.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TreeDetailBottomSheet(
    session: ReadingSessionEntity,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val locale = remember { Locale.forLanguageTag("tr-TR") }
    val fullDate = remember(session.createdAt) {
        SimpleDateFormat("d MMMM", locale).format(Date(session.createdAt))
    }
    val shortDate = remember(session.createdAt) {
        SimpleDateFormat("d MMM", locale).format(Date(session.createdAt))
    }
    val durationLabel = if (session.durationSeconds < 60) {
        "${session.durationSeconds} sn"
    } else {
        "${session.durationMinutes} dk"
    }

    val backdropColor = when {
        session.isWithered -> SoftBeige
        session.genreEnum == BookGenre.SIIR -> CherryLight.copy(alpha = 0.35f)
        session.genreEnum == BookGenre.BIYOGRAFI -> MapleLight.copy(alpha = 0.25f)
        session.genreEnum == BookGenre.AKADEMIK -> StatsBlueBg
        else -> ForestMintContainer
    }
    val badgeBg = when {
        session.isWithered -> DangerSoftBg
        session.genreEnum == BookGenre.SIIR -> CherryLight.copy(alpha = 0.35f)
        session.genreEnum == BookGenre.BIYOGRAFI -> MapleLight.copy(alpha = 0.25f)
        session.genreEnum == BookGenre.AKADEMIK -> StatsBlueBg
        else -> ForestMintContainer
    }
    val badgeTextColor = when {
        session.isWithered -> DangerText
        session.genreEnum == BookGenre.SIIR -> CherryDark
        session.genreEnum == BookGenre.BIYOGRAFI -> MapleDark
        session.genreEnum == BookGenre.SEYAHATNAME -> PalmDark
        session.genreEnum == BookGenre.AKADEMIK -> CypressDark
        else -> ForestGreenDark
    }
    val badgeText = if (session.isWithered) {
        "Kurumuş · Erken Çıkış"
    } else {
        "${session.genreEnum.displayName} · ${session.genreEnum.treeName}"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(backdropColor),
                contentAlignment = Alignment.Center
            ) {
                TreeIllustration(
                    genre = session.genreEnum,
                    stage = TreeGrowthStage.MATURE,
                    isWithered = session.isWithered,
                    modifier = Modifier.size(86.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                BookCoverCard(
                    title = session.bookTitle,
                    coverColorHex = session.bookCoverColorHex,
                    width = 44.dp,
                    height = 62.dp,
                    cornerRadius = 8.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = session.bookTitle,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = badgeBg
                    ) {
                        Text(
                            text = badgeText,
                            color = badgeTextColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SoftBeigeInput
            ) {
                Text(
                    text = "${session.bookTitle} • $durationLabel • ${session.pagesRead} sayfa • $fullDate",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TreeStatTile(
                    icon = Icons.Rounded.Schedule,
                    value = durationLabel,
                    label = "Odak",
                    modifier = Modifier.weight(1f)
                )
                TreeStatTile(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    value = session.pagesRead.toString(),
                    label = "Sayfa",
                    modifier = Modifier.weight(1f)
                )
                TreeStatTile(
                    icon = Icons.Rounded.CalendarToday,
                    value = shortDate,
                    label = "Tarih",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TreeStatTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = ForestMintContainer
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ForestGreenDark,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = ForestGreenDark,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}
