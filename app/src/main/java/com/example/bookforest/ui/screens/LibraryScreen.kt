package com.example.bookforest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookforest.data.local.BookEntity
import com.example.bookforest.data.model.BookGenre
import com.example.bookforest.data.model.ReadingStatus
import com.example.bookforest.data.remote.BookSearchResult
import com.example.bookforest.ui.components.BookCoverCard
import com.example.bookforest.ui.theme.BookCoverColors
import com.example.bookforest.ui.theme.CreamBackground
import com.example.bookforest.ui.theme.DangerSoftBg
import com.example.bookforest.ui.theme.DangerText
import com.example.bookforest.ui.theme.DemoAmberBg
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
import com.example.bookforest.ui.viewmodel.RemoteSearchState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    uiState: BookForestUiState,
    onAddManualBook: (String, String, Int, BookGenre, ReadingStatus, Long) -> Unit,
    onUpdateBook: (BookEntity) -> Unit,
    onDeleteBook: (BookEntity) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearchBooks: () -> Unit,
    onClearSearch: () -> Unit,
    onFocusWithBook: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(ReadingStatus.READING) }
    var showAddSheet by remember { mutableStateOf(false) }
    var selectedBookForDetail by remember { mutableStateOf<BookEntity?>(null) }

    val filteredBooks = remember(uiState.books, selectedTab) {
        uiState.books.filter { it.statusEnum == selectedTab }
    }

    val subtitleText = when (selectedTab) {
        ReadingStatus.READING -> "${filteredBooks.size} kitap okuyorsun"
        ReadingStatus.TO_READ -> "${filteredBooks.size} kitap sırada"
        ReadingStatus.FINISHED -> "${filteredBooks.size} kitap bitirdin"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Kitaplığım",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable {
                        onClearSearch()
                        showAddSheet = true
                    },
                shape = CircleShape,
                color = ForestGreen,
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Kitap Ekle",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        ReadingStatusTabs(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredBooks.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SurfaceWhite,
                shadowElevation = 1.dp
            ) {
                Text(
                    text = "Bu rafta henüz kitap yok.\nSağ üstteki + butonundan yeni kitap ekleyebilirsin.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(28.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(
                    items = filteredBooks,
                    key = { it.id }
                ) { book ->
                    BookListCard(
                        book = book,
                        onClick = { selectedBookForDetail = book }
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        AddBookBottomSheet(
            searchState = uiState.search,
            onSearchQueryChange = onSearchQueryChange,
            onSearchBooks = onSearchBooks,
            onClearSearch = onClearSearch,
            onAddManual = { title, author, totalPages, genre, status, coverColorHex ->
                onAddManualBook(title, author, totalPages, genre, status, coverColorHex)
                onClearSearch()
                showAddSheet = false
                selectedTab = status
            },
            onDismiss = {
                onClearSearch()
                showAddSheet = false
            }
        )
    }

    selectedBookForDetail?.let { detailBook ->
        BookDetailBottomSheet(
            book = detailBook,
            onDismiss = { selectedBookForDetail = null },
            onSave = { updated ->
                onUpdateBook(updated)
                selectedBookForDetail = null
            },
            onDelete = {
                onDeleteBook(detailBook)
                selectedBookForDetail = null
            },
            onFocusWithBook = { updated ->
                onUpdateBook(updated)
                selectedBookForDetail = null
                onFocusWithBook(updated.id)
            }
        )
    }
}

@Composable
private fun ReadingStatusTabs(
    selectedTab: ReadingStatus,
    onTabSelected: (ReadingStatus) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SoftBeige,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ReadingStatus.entries.forEach { status ->
                val isSelected = status == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) ForestGreen else Color.Transparent)
                        .clickable { onTabSelected(status) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = status.displayName,
                        color = if (isSelected) Color.White else TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun BookListCard(
    book: BookEntity,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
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
                coverColorHex = book.coverColorHex
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(ProgressTrack)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(book.progressFraction)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(ForestGreen)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "%${book.progressPercent} okundu",
                        color = ForestGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${book.currentPage} / ${book.totalPages} sayfa",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddBookBottomSheet(
    searchState: RemoteSearchState,
    onSearchQueryChange: (String) -> Unit,
    onSearchBooks: () -> Unit,
    onClearSearch: () -> Unit,
    onAddManual: (String, String, Int, BookGenre, ReadingStatus, Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var titleText by remember { mutableStateOf("") }
    var authorText by remember { mutableStateOf("") }
    var pagesText by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf<BookGenre?>(null) }
    var selectedCoverColor by remember { mutableLongStateOf(BookCoverColors.first()) }
    var selectedStatus by remember { mutableStateOf(ReadingStatus.READING) }
    var filledFromApiMissingGenre by remember { mutableStateOf(false) }
    var filledFromApiTitle by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val parsedPages = pagesText.trim().toIntOrNull() ?: 0

    fun applySearchResult(result: BookSearchResult) {
        titleText = result.title
        authorText = result.author
        pagesText = result.pageCount.toString()
        selectedGenre = result.suggestedGenre
        selectedCoverColor = result.suggestedGenre?.defaultCoverColor ?: BookCoverColors.first()
        filledFromApiTitle = result.title
        filledFromApiMissingGenre = (result.suggestedGenre == null)
        validationError = null
        onClearSearch()
        coroutineScope.launch {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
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
                .verticalScroll(scrollState)
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kitap Ekle",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Surface(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                    shape = CircleShape,
                    color = SoftBeige
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Kapat",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = searchState.query,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Kitap veya yazar ara",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                },
                trailingIcon = {
                    if (searchState.query.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = onSearchBooks,
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "Ara",
                                    color = ForestGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Temizle",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = bookFieldColors(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchBooks() })
            )

            if (searchState.isLoading || searchState.results.isNotEmpty() || searchState.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Bulunan kitaplar",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary,
                    letterSpacing = 0.6.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (searchState.isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape),
                        color = ForestGreen,
                        trackColor = ProgressTrack
                    )
                }

                searchState.errorMessage?.let { message ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = message,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }

                searchState.results.take(4).forEachIndexed { index, result ->
                    Spacer(modifier = Modifier.height(8.dp))
                    val cardBg = if (index == 0) ForestMintContainer else SoftBeigeInput
                    val detectedGenre = result.suggestedGenre
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { applySearchResult(result) },
                        shape = RoundedCornerShape(16.dp),
                        color = cardBg
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BookCoverCard(
                                title = result.title,
                                coverColorHex = detectedGenre?.defaultCoverColor ?: 0xFF6B756EL,
                                width = 42.dp,
                                height = 58.dp,
                                cornerRadius = 8.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = result.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${result.author} · ${result.pageCount} sayfa",
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (detectedGenre != null) {
                                        "${detectedGenre.displayName} · ${detectedGenre.treeName}"
                                    } else {
                                        "Tür belirtilmemiş · Manuel seç"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (detectedGenre != null) ForestGreen else DemoAmberText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { applySearchResult(result) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ForestGreen,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Seç",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = SoftBeige)
                Text(
                    text = "veya manuel gir",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = SoftBeige)
            }

            if (filledFromApiTitle != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (filledFromApiMissingGenre) DemoAmberBg else ForestMintContainer
                ) {
                    Text(
                        text = "Kitabın türünü lütfen kontrol ediniz",
                        color = if (filledFromApiMissingGenre) DemoAmberText else ForestGreenDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Kitap adı",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = titleText,
                onValueChange = {
                    titleText = it
                    validationError = null
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Örn. Nutuk", color = TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = bookFieldColors()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1.2f)) {
                    Text(
                        text = "Yazar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = authorText,
                        onValueChange = { authorText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Yazar adı", color = TextSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = bookFieldColors()
                    )
                }

                Column(modifier = Modifier.weight(0.8f)) {
                    Text(
                        text = "Sayfa sayısı",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = pagesText,
                        onValueChange = { input ->
                            pagesText = input.filter { it.isDigit() }.take(5)
                            validationError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("320", color = TextSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = bookFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tür (Ağaç tipi) *",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                selectedGenre?.let { genre ->
                    Surface(
                        shape = CircleShape,
                        color = ForestMintContainer
                    ) {
                        Text(
                            text = genre.treeName,
                            color = ForestGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            if (selectedGenre == null) {
                Spacer(modifier = Modifier.height(4.dp))
                val isErrorHighlight = validationError != null
                Text(
                    text = if (filledFromApiMissingGenre) {
                        "Bu kitap için bir tür belirleymemdik. Ağacını belirlemek için tür seçmelisin."
                    } else {
                        "Kitap eklemek için ağacını belirleyecek bir tür seç."
                    },
                    fontSize = 12.sp,
                    fontWeight = if (filledFromApiMissingGenre || isErrorHighlight) FontWeight.SemiBold else FontWeight.Normal,
                    color = when {
                        isErrorHighlight -> DangerText
                        filledFromApiMissingGenre -> DemoAmberText
                        else -> TextSecondary
                    }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BookGenre.entries.forEach { genre ->
                    SelectablePill(
                        label = genre.displayName,
                        selected = selectedGenre == genre,
                        onClick = {
                            selectedGenre = genre
                            selectedCoverColor = genre.defaultCoverColor
                            filledFromApiMissingGenre = false
                            validationError = null
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Kapak rengi",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BookCoverColors.forEach { colorHex ->
                    val isSelected = selectedCoverColor == colorHex
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(colorHex))
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.dp, ForestGreenDark, CircleShape)
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { selectedCoverColor = colorHex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Raf",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(ReadingStatus.READING, ReadingStatus.TO_READ).forEach { status ->
                    SelectablePill(
                        label = status.displayName,
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            validationError?.let { errorMsg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = DangerSoftBg
                ) {
                    Text(
                        text = errorMsg,
                        color = DangerText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Button(
                onClick = {
                    val genre = selectedGenre
                    when {
                        titleText.isBlank() -> {
                            validationError = "Lütfen kitap adını gir."
                        }
                        parsedPages <= 0 -> {
                            validationError = "Lütfen geçerli bir sayfa sayısı gir."
                        }
                        genre == null -> {
                            validationError = "Lütfen ağacını belirlemek için bir kitap türü seç."
                        }
                        else -> {
                            validationError = null
                            onAddManual(
                                titleText,
                                authorText,
                                parsedPages,
                                genre,
                                selectedStatus,
                                selectedCoverColor
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Kitaplığıma Ekle",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BookDetailBottomSheet(
    book: BookEntity,
    onDismiss: () -> Unit,
    onSave: (BookEntity) -> Unit,
    onDelete: () -> Unit,
    onFocusWithBook: (BookEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var currentPageText by remember(book.id) { mutableStateOf(book.currentPage.toString()) }
    var selectedStatus by remember(book.id) { mutableStateOf(book.statusEnum) }
    var selectedGenre by remember(book.id) { mutableStateOf(book.genreEnum) }

    val editedPage = (currentPageText.toIntOrNull() ?: 0).coerceIn(0, book.totalPages.coerceAtLeast(1))
    val previewFraction = if (book.totalPages <= 0) 0f else (editedPage.toFloat() / book.totalPages.toFloat()).coerceIn(0f, 1f)
    val previewPercent = (previewFraction * 100).toInt().coerceIn(0, 100)

    fun buildUpdatedBook(): BookEntity {
        val autoStatus = if (book.totalPages > 0 && editedPage >= book.totalPages) {
            ReadingStatus.FINISHED
        } else {
            selectedStatus
        }
        return book.copy(
            currentPage = editedPage,
            status = autoStatus.name,
            genre = selectedGenre.name
        )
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
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BookCoverCard(
                    title = book.title,
                    coverColorHex = book.coverColorHex,
                    width = 66.dp,
                    height = 94.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = ForestMintContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${selectedGenre.displayName} · ${selectedGenre.treeName}",
                            color = ForestGreenDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(ProgressTrack)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(previewFraction)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(ForestGreen)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "%$previewPercent okundu",
                    color = ForestGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "$editedPage / ${book.totalPages} sayfa",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Kaldığın sayfa",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        val next = (editedPage - 10).coerceAtLeast(0)
                        currentPageText = next.toString()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("-10", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                }

                OutlinedTextField(
                    value = currentPageText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }.take(5)
                        val clamped = digits.toIntOrNull()?.coerceAtMost(book.totalPages)
                        currentPageText = clamped?.toString() ?: ""
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = bookFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedButton(
                    onClick = {
                        val next = (editedPage + 10).coerceAtMost(book.totalPages)
                        currentPageText = next.toString()
                        if (next >= book.totalPages) {
                            selectedStatus = ReadingStatus.FINISHED
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+10", color = ForestGreen, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Okuma durumu",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReadingStatus.entries.forEach { status ->
                    SelectablePill(
                        label = status.displayName,
                        selected = selectedStatus == status,
                        onClick = {
                            selectedStatus = status
                            if (status == ReadingStatus.FINISHED) {
                                currentPageText = book.totalPages.toString()
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Tür",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BookGenre.entries.forEach { genre ->
                    SelectablePill(
                        label = genre.displayName,
                        selected = selectedGenre == genre,
                        onClick = { selectedGenre = genre }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            val canFocusBook = selectedStatus != ReadingStatus.FINISHED &&
                (book.totalPages <= 0 || editedPage < book.totalPages)

            if (canFocusBook) {
                Button(
                    onClick = { onFocusWithBook(buildUpdatedBook()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Bu Kitapla Odaklan",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onSave(buildUpdatedBook()) },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestMintContainer,
                        contentColor = ForestGreenDark
                    )
                ) {
                    Text("Kaydet", fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onDelete,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerSoftBg,
                        contentColor = DangerText
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sil", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ForestGreen else SoftBeigeInput
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else TextPrimary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun bookFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = SoftBeigeInput,
    unfocusedContainerColor = SoftBeigeInput,
    focusedBorderColor = ForestGreen,
    unfocusedBorderColor = SoftBeige,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = ForestGreen
)
