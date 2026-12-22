package com.example.bookforest.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.bookforest.data.local.BookEntity
import com.example.bookforest.data.model.BookGenre
import com.example.bookforest.ui.components.BookCoverCard
import com.example.bookforest.ui.components.TreeIllustration
import com.example.bookforest.ui.theme.CreamBackground
import com.example.bookforest.ui.theme.DangerSoftBg
import com.example.bookforest.ui.theme.DangerText
import com.example.bookforest.ui.theme.DemoAmberBg
import com.example.bookforest.ui.theme.DemoAmberBorder
import com.example.bookforest.ui.theme.DemoAmberText
import com.example.bookforest.ui.theme.ForestGreen
import com.example.bookforest.ui.theme.ForestGreenDark
import com.example.bookforest.ui.theme.ForestMintContainer
import com.example.bookforest.ui.theme.ProgressTrack
import com.example.bookforest.ui.theme.SoftBeige
import com.example.bookforest.ui.theme.SoftBeigeInput
import com.example.bookforest.ui.theme.SurfaceWhite
import com.example.bookforest.ui.theme.TextPrimary
import com.example.bookforest.ui.theme.TextSecondary
import com.example.bookforest.ui.viewmodel.BookForestUiState
import com.example.bookforest.ui.viewmodel.FocusDurationOption
import com.example.bookforest.ui.viewmodel.TreeGrowthStage

@Composable
fun FocusScreen(
    uiState: BookForestUiState,
    onSelectBook: (Long) -> Unit,
    onSelectDuration: (FocusDurationOption) -> Unit,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onAbandon: () -> Unit,
    onCompleteSession: (Int) -> Unit,
    onDismissCompleteDialog: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showBookPicker by remember { mutableStateOf(false) }
    var showAbandonDialog by remember { mutableStateOf(false) }

    val timer = uiState.timer
    val activeBook = uiState.activeFocusBook
    val animatedProgress by animateFloatAsState(
        targetValue = timer.progress,
        animationSpec = tween(durationMillis = 450),
        label = "timerRingProgress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Odaklan",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (activeBook == null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SurfaceWhite,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (uiState.books.isEmpty()) {
                            "Odaklanmak için önce Kitaplığım'dan bir kitap ekle"
                        } else {
                            "Aktif okuduğun kitap kalmadı! Odaklanmak için yeni bir kitap ekle"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onNavigateToLibrary,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Kitaplığa Git", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            ActiveBookSelectorCard(
                book = activeBook,
                canChange = !timer.hasStarted,
                onChangeClick = { showBookPicker = true }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        DurationSelectorRow(
            selected = timer.selectedDuration,
            enabled = !timer.hasStarted,
            onSelect = onSelectDuration
        )

        Spacer(modifier = Modifier.height(22.dp))

        FocusTimerRing(
            progress = animatedProgress,
            formattedTime = timer.formattedTime,
            genre = activeBook?.genreEnum ?: BookGenre.ROMAN,
            stage = timer.growthStage
        )

        Spacer(modifier = Modifier.height(18.dp))

        GrowthStagesRow(currentStage = timer.growthStage)

        Spacer(modifier = Modifier.height(20.dp))

        if (!timer.hasStarted) {
            Button(
                onClick = onStartOrResume,
                enabled = activeBook != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White,
                    disabledContainerColor = SoftBeige,
                    disabledContentColor = TextSecondary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Başlat",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = if (timer.isRunning) onPause else onStartOrResume,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = if (timer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (timer.isRunning) "Durdur" else "Devam Et",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = { showAbandonDialog = true },
                    modifier = Modifier
                        .weight(0.9f)
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerSoftBg,
                        contentColor = DangerText
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Bırak",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Erken çıkarsan ağacın kurur",
            color = TextSecondary,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showBookPicker) {
        BookPickerBottomSheet(
            books = uiState.focusableBooks,
            selectedBookId = activeBook?.id,
            onSelect = { bookId ->
                onSelectBook(bookId)
                showBookPicker = false
            },
            onDismiss = { showBookPicker = false }
        )
    }

    if (showAbandonDialog) {
        AbandonConfirmDialog(
            onConfirmAbandon = {
                showAbandonDialog = false
                onAbandon()
            },
            onDismiss = { showAbandonDialog = false }
        )
    }

    if (timer.showCompleteDialog && activeBook != null) {
        SessionCompleteDialog(
            book = activeBook,
            onPlantTree = onCompleteSession,
            onDismiss = onDismissCompleteDialog
        )
    }
}

@Composable
private fun ActiveBookSelectorCard(
    book: BookEntity,
    canChange: Boolean,
    onChangeClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCoverCard(
                title = book.title,
                coverColorHex = book.coverColorHex,
                width = 44.dp,
                height = 62.dp,
                cornerRadius = 8.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Sayfa ${book.currentPage} / ${book.totalPages} · %${book.progressPercent}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = canChange, onClick = onChangeClick),
                shape = RoundedCornerShape(12.dp),
                color = if (canChange) ForestMintContainer else SoftBeige
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Değiştir",
                        color = if (canChange) ForestGreenDark else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (canChange) ForestGreenDark else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DurationSelectorRow(
    selected: FocusDurationOption,
    enabled: Boolean,
    onSelect: (FocusDurationOption) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FocusDurationOption.entries.forEach { option ->
            val isSelected = option == selected
            val containerColor = when {
                option.isDemo && isSelected -> Color(0xFFFBE2A6)
                option.isDemo -> DemoAmberBg
                isSelected -> ForestGreen
                else -> SurfaceWhite
            }
            val contentColor = when {
                option.isDemo -> DemoAmberText
                isSelected -> Color.White
                else -> TextPrimary
            }
            val border = when {
                option.isDemo && isSelected -> BorderStroke(2.dp, DemoAmberBorder)
                option.isDemo -> BorderStroke(1.dp, DemoAmberBorder)
                isSelected -> null
                else -> BorderStroke(1.dp, SoftBeige)
            }

            Surface(
                modifier = Modifier
                    .weight(if (option.isDemo) 1.35f else 1f)
                    .clip(CircleShape)
                    .clickable(enabled = enabled) { onSelect(option) },
                shape = CircleShape,
                color = containerColor,
                border = border
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option.label,
                        color = if (enabled || isSelected) contentColor else contentColor.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FocusTimerRing(
    progress: Float,
    formattedTime: String,
    genre: BookGenre,
    stage: TreeGrowthStage
) {
    Box(
        modifier = Modifier.size(252.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size(234.dp),
            shape = CircleShape,
            color = SurfaceWhite,
            shadowElevation = 3.dp
        ) {}

        Canvas(modifier = Modifier.size(242.dp)) {
            val strokePx = 10.dp.toPx()
            drawArc(
                color = ProgressTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (progress > 0f) {
                drawArc(
                    color = ForestGreen,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TreeIllustration(
                genre = genre,
                stage = stage,
                modifier = Modifier.size(116.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formattedTime,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreenDark,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun GrowthStagesRow(currentStage: TreeGrowthStage) {
    val stages = TreeGrowthStage.entries
    val currentIndex = stages.indexOf(currentStage)

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        stages.forEachIndexed { index, stage ->
            val bgColor = when {
                index == currentIndex -> ForestGreen
                index < currentIndex -> ForestMintContainer
                else -> SoftBeige
            }
            val textColor = when {
                index == currentIndex -> Color.White
                index < currentIndex -> ForestGreenDark
                else -> TextSecondary
            }

            Surface(
                shape = CircleShape,
                color = bgColor
            ) {
                Text(
                    text = stage.label,
                    color = textColor,
                    fontSize = 12.sp,
                    fontWeight = if (index == currentIndex) FontWeight.SemiBold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookPickerBottomSheet(
    books: List<BookEntity>,
    selectedBookId: Long?,
    onSelect: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Odaklanacağın Kitabı Seç",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(items = books, key = { it.id }) { book ->
                    val isSelected = book.id == selectedBookId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelect(book.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) ForestMintContainer else SoftBeigeInput
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BookCoverCard(
                                title = book.title,
                                coverColorHex = book.coverColorHex,
                                width = 40.dp,
                                height = 56.dp,
                                cornerRadius = 8.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = book.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${book.author} · %${book.progressPercent}",
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = ForestGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AbandonConfirmDialog(
    onConfirmAbandon: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = {
            Text(
                text = "Seansı bırakmak istediğine emin misin?",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "Erken çıkarsan ağacın kuruyacak ve ormana kurumuş ağaç olarak dikilecek.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmAbandon,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DangerSoftBg,
                    contentColor = DangerText
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Bırak", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Devam Et", color = ForestGreen, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
private fun SessionCompleteDialog(
    book: BookEntity,
    onPlantTree: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val remaining = (book.totalPages - book.currentPage).coerceAtLeast(0)
    val defaultPages = if (remaining in 1..14) remaining else 15
    var pagesText by remember(book.id) { mutableStateOf(defaultPages.toString()) }

    val enteredPages = (pagesText.toIntOrNull() ?: 0).coerceAtLeast(0)
    val nextPage = if (book.totalPages > 0) {
        (book.currentPage + enteredPages).coerceAtMost(book.totalPages)
    } else {
        book.currentPage + enteredPages
    }
    val previewPercent = if (book.totalPages <= 0) {
        0
    } else {
        ((nextPage.toFloat() / book.totalPages.toFloat()) * 100f).toInt().coerceIn(0, 100)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = SurfaceWhite,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(ForestMintContainer),
                    contentAlignment = Alignment.Center
                ) {
                    TreeIllustration(
                        genre = book.genreEnum,
                        stage = TreeGrowthStage.MATURE,
                        modifier = Modifier.size(86.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Tebrikler, yeni bir ağaç büyüttün!",
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Bu seansta kaç sayfa okudun?",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SoftBeigeInput)
                        .border(1.5.dp, ForestGreen, RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = pagesText,
                        onValueChange = { input ->
                            pagesText = input.filter { it.isDigit() }.take(4)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        cursorBrush = SolidColor(ForestGreen),
                        textStyle = TextStyle(
                            color = TextPrimary,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        ),
                        modifier = Modifier.width(72.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "sayfa",
                        color = TextSecondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ForestMintContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = ForestGreenDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${book.title} · %${book.progressPercent} → %$previewPercent",
                            color = ForestGreenDark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = { onPlantTree(enteredPages) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Park,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ormana Dik",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
