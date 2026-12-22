package com.example.bookforest.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookforest.data.local.BookEntity
import com.example.bookforest.data.local.ReadingSessionEntity
import com.example.bookforest.data.model.BookGenre
import com.example.bookforest.data.model.ForestLevel
import com.example.bookforest.data.model.ReadingStatus
import com.example.bookforest.data.repository.BookForestRepository
import com.example.bookforest.data.social.FriendCardItem
import com.example.bookforest.data.social.SocialRepository
import com.example.bookforest.data.social.SocialUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class BookForestViewModel(
    private val repository: BookForestRepository,
    private val socialRepository: SocialRepository
) : ViewModel() {

    private val currentUidFlow = MutableStateFlow(socialRepository.currentUid())
    private val timerState = MutableStateFlow(FocusTimerState())
    private val searchState = MutableStateFlow(RemoteSearchState())
    private val levelUpMessage = MutableStateFlow<String?>(null)
    private val socialState = MutableStateFlow(
        SocialUiState(isLoggedIn = socialRepository.isSignedIn())
    )

    private var timerJob: Job? = null
    private var searchJob: Job? = null
    private var socialJob: Job? = null

    private val localDataFlow = currentUidFlow.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(emptyList<BookEntity>() to emptyList<ReadingSessionEntity>())
        } else {
            combine(
                repository.getBooksForUser(uid),
                repository.getSessionsForUser(uid)
            ) { books, sessions -> books to sessions }
        }
    }

    val uiState: StateFlow<BookForestUiState> = combine(
        localDataFlow,
        timerState,
        searchState,
        socialState,
        levelUpMessage
    ) { (books, sessions), timer, search, social, levelMsg ->
        BookForestUiState(
            books = books,
            sessions = sessions,
            timer = timer,
            stats = calculateStats(sessions),
            search = search,
            social = social,
            lastLevelUpMessage = levelMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BookForestUiState(
            social = SocialUiState(isLoggedIn = socialRepository.isSignedIn())
        )
    )

    init {
        if (socialRepository.isSignedIn()) {
            startObservingSocial()
        }
    }

    fun addManualBook(
        title: String,
        author: String,
        totalPages: Int,
        genre: BookGenre,
        status: ReadingStatus,
        coverColorHex: Long
    ) {
        val uid = currentUidFlow.value ?: return
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return

        val cleanAuthor = author.trim().ifEmpty { "Bilinmeyen Yazar" }
        val safeTotalPages = totalPages.coerceAtLeast(1)
        val initialPage = if (status == ReadingStatus.FINISHED) safeTotalPages else 0

        viewModelScope.launch {
            val newBook = BookEntity(
                ownerUid = uid,
                title = cleanTitle,
                author = cleanAuthor,
                totalPages = safeTotalPages,
                currentPage = initialPage,
                genre = genre.name,
                status = status.name,
                coverColorHex = coverColorHex
            )
            val insertedId = repository.addBook(newBook)
            socialRepository.upsertCloudBook(newBook.copy(id = insertedId))
            if (status == ReadingStatus.READING && !timerState.value.hasStarted) {
                timerState.update { it.copy(selectedBookId = insertedId) }
            }
        }
    }

    fun updateBook(book: BookEntity) {
        viewModelScope.launch {
            repository.updateBook(book)
            socialRepository.upsertCloudBook(book)
        }
    }

    fun deleteBook(book: BookEntity) {
        viewModelScope.launch {
            repository.deleteBook(book)
            socialRepository.deleteCloudBook(book)
            if (timerState.value.selectedBookId == book.id && !timerState.value.hasStarted) {
                timerState.update { it.copy(selectedBookId = null) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchState.update { it.copy(query = query, errorMessage = null) }
    }

    fun searchBooks(query: String = searchState.value.query) {
        val trimmed = query.trim()
        searchJob?.cancel()

        if (trimmed.isEmpty()) {
            searchState.update {
                it.copy(
                    query = query,
                    isLoading = false,
                    results = emptyList(),
                    errorMessage = null
                )
            }
            return
        }

        searchState.update {
            it.copy(query = query, isLoading = true, errorMessage = null)
        }

        searchJob = viewModelScope.launch {
            repository.searchRemoteBooks(trimmed)
                .onSuccess { results ->
                    searchState.update {
                        it.copy(
                            isLoading = false,
                            results = results,
                            errorMessage = if (results.isEmpty()) {
                                "Sonuç bulunamadı. Aşağıdan manuel ekleyebilirsin."
                            } else {
                                null
                            }
                        )
                    }
                }
                .onFailure {
                    searchState.update {
                        it.copy(
                            isLoading = false,
                            results = emptyList(),
                            errorMessage = "Bağlantı hatası: İnternetini kontrol et veya aşağıdan manuel ekle."
                        )
                    }
                }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        searchState.value = RemoteSearchState()
    }

    fun selectFocusBook(bookId: Long) {
        timerState.update { it.copy(selectedBookId = bookId) }
    }

    fun selectDuration(option: FocusDurationOption) {
        if (timerState.value.hasStarted) return
        timerState.update {
            it.copy(
                selectedDuration = option,
                remainingSeconds = option.totalSeconds
            )
        }
    }

    fun startOrResumeTimer() {
        if (timerState.value.isRunning) return

        timerState.update {
            it.copy(
                isRunning = true,
                isPaused = false,
                showCompleteDialog = false
            )
        }

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (timerState.value.isRunning && timerState.value.remainingSeconds > 0) {
                delay(1_000L)
                val current = timerState.value
                if (!current.isRunning) break

                val nextRemaining = (current.remainingSeconds - 1).coerceAtLeast(0)
                if (nextRemaining == 0) {
                    timerState.update {
                        it.copy(
                            remainingSeconds = 0,
                            isRunning = false,
                            isPaused = false,
                            showCompleteDialog = true
                        )
                    }
                    break
                } else {
                    timerState.update { it.copy(remainingSeconds = nextRemaining) }
                }
            }
        }
    }

    fun pauseTimer() {
        if (!timerState.value.isRunning) return
        timerJob?.cancel()
        timerState.update { it.copy(isRunning = false, isPaused = true) }
    }

    fun abandonSession() {
        timerJob?.cancel()
        val currentTimer = timerState.value
        val activeBook = uiState.value.activeFocusBook
        val elapsed = currentTimer.elapsedSeconds

        timerState.update {
            it.copy(
                remainingSeconds = it.selectedDuration.totalSeconds,
                isRunning = false,
                isPaused = false,
                showCompleteDialog = false
            )
        }

        if (activeBook != null && elapsed > 0) {
            viewModelScope.launch {
                val withered = repository.recordWitheredSession(
                    book = activeBook,
                    elapsedSeconds = elapsed
                )
                socialRepository.upsertCloudSession(withered)
            }
        }
    }

    fun completeSessionAndPlantTree(pagesRead: Int) {
        val currentState = uiState.value
        val activeBook = currentState.activeFocusBook
        val duration = timerState.value.selectedDuration
        val oldHealthyCount = currentState.stats.healthyTreeCount
        val oldLevel = ForestLevel.fromHealthyTreeCount(oldHealthyCount)
        val newLevel = ForestLevel.fromHealthyTreeCount(oldHealthyCount + 1)

        timerState.update {
            it.copy(
                remainingSeconds = it.selectedDuration.totalSeconds,
                isRunning = false,
                isPaused = false,
                showCompleteDialog = false
            )
        }

        if (activeBook == null) return

        viewModelScope.launch {
            val (savedSession, updatedBook) = repository.recordCompletedSession(
                book = activeBook,
                durationMinutes = duration.recordedMinutes,
                durationSeconds = duration.totalSeconds,
                pagesRead = pagesRead
            )
            socialRepository.upsertCloudSession(savedSession)
            socialRepository.upsertCloudBook(updatedBook)
            if (newLevel.levelNumber > oldLevel.levelNumber) {
                levelUpMessage.value =
                    "Tebrikler! Ormanın Seviye ${newLevel.levelNumber} · ${newLevel.title} seviyesine yükseldi!"
            }
            val updatedStreak = if (currentState.stats.hasReadToday) {
                currentState.stats.currentStreakDays
            } else {
                currentState.stats.currentStreakDays + 1
            }
            socialRepository.syncMyReadingProgress(
                healthyTreeCount = oldHealthyCount + 1,
                currentStreakDays = updatedStreak,
                forestLevelTitle = "Seviye ${newLevel.levelNumber} · ${newLevel.title}",
                completedSessionToday = true
            )
        }
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            socialState.update { it.copy(authError = "Lütfen e-posta ve şifre gir.") }
            return
        }
        socialState.update { it.copy(isAuthLoading = true, authError = null) }
        viewModelScope.launch {
            socialRepository.signIn(email, password)
                .onSuccess {
                    currentUidFlow.value = socialRepository.currentUid()
                    timerState.value = FocusTimerState()
                    socialState.update { it.copy(isLoggedIn = true, isAuthLoading = false, authError = null) }
                    startObservingSocial()
                }
                .onFailure { err ->
                    socialState.update { it.copy(isAuthLoading = false, authError = err.message) }
                }
        }
    }

    fun signUp(displayName: String, email: String, password: String) {
        if (displayName.isBlank() || email.isBlank() || password.length < 6) {
            socialState.update {
                it.copy(authError = "Ad soyad, geçerli e-posta ve en az 6 karakterli şifre gir.")
            }
            return
        }
        socialState.update { it.copy(isAuthLoading = true, authError = null) }
        viewModelScope.launch {
            socialRepository.signUp(displayName, email, password)
                .onSuccess {
                    currentUidFlow.value = socialRepository.currentUid()
                    timerState.value = FocusTimerState()
                    socialState.update { it.copy(isLoggedIn = true, isAuthLoading = false, authError = null) }
                    startObservingSocial()
                }
                .onFailure { err ->
                    socialState.update { it.copy(isAuthLoading = false, authError = err.message) }
                }
        }
    }

    fun signOut() {
        timerJob?.cancel()
        searchJob?.cancel()
        socialJob?.cancel()
        socialRepository.signOut()
        currentUidFlow.value = null
        timerState.value = FocusTimerState()
        searchState.value = RemoteSearchState()
        levelUpMessage.value = null
        socialState.value = SocialUiState(isLoggedIn = false)
    }

    fun sendFriendRequest(codeOrEmail: String) {
        socialState.update { it.copy(isActionLoading = true, actionError = null, actionMessage = null) }
        viewModelScope.launch {
            socialRepository.sendFriendRequest(codeOrEmail)
                .onSuccess { msg ->
                    socialState.update { it.copy(isActionLoading = false, actionMessage = msg) }
                }
                .onFailure { err ->
                    socialState.update { it.copy(isActionLoading = false, actionError = err.message) }
                }
        }
    }

    fun acceptFriendRequest(pairId: String) {
        viewModelScope.launch {
            socialRepository.acceptFriendRequest(pairId)
                .onSuccess {
                    socialState.update { it.copy(actionMessage = "Arkadaşlık isteği kabul edildi!", actionError = null) }
                }
                .onFailure { err ->
                    socialState.update { it.copy(actionError = err.message) }
                }
        }
    }

    fun removeFriendship(pairId: String) {
        viewModelScope.launch {
            socialRepository.removeFriendship(pairId)
                .onFailure { err ->
                    socialState.update { it.copy(actionError = err.message) }
                }
        }
    }

    fun nudgeFriend(friend: FriendCardItem) {
        val senderName = socialState.value.currentUser?.displayName ?: "Arkadaşın"
        viewModelScope.launch {
            socialRepository.sendNudge(friend, senderName)
                .onSuccess {
                    socialState.update {
                        it.copy(actionMessage = "${friend.displayName} dürtüldü! Bildirim gönderildi.", actionError = null)
                    }
                }
                .onFailure { err ->
                    socialState.update { it.copy(actionError = err.message) }
                }
        }
    }

    fun clearSocialMessages() {
        socialState.update { it.copy(authError = null, actionMessage = null, actionError = null) }
    }

    private fun startObservingSocial() {
        val uid = socialRepository.currentUid() ?: return
        socialJob?.cancel()
        socialJob = viewModelScope.launch {
            launch {
                repository.syncWithCloud(uid, socialRepository)
                val syncedSessions = repository.getSessionsForUser(uid).first()
                if (syncedSessions.isNotEmpty()) {
                    val syncedStats = calculateStats(syncedSessions)
                    socialRepository.syncMyReadingProgress(
                        healthyTreeCount = syncedStats.healthyTreeCount,
                        currentStreakDays = syncedStats.currentStreakDays,
                        forestLevelTitle = "Seviye ${syncedStats.forestLevel.levelNumber} · ${syncedStats.forestLevel.title}",
                        completedSessionToday = syncedStats.hasReadToday
                    )
                }
            }
            socialRepository.observeSocialData(uid).collect { (profile, friends, incoming) ->
                socialState.update { current ->
                    current.copy(
                        isLoggedIn = true,
                        currentUser = profile,
                        friends = friends,
                        incomingRequests = incoming
                    )
                }
            }
        }
    }

    fun dismissCompleteDialog() {
        timerState.update {
            it.copy(
                remainingSeconds = it.selectedDuration.totalSeconds,
                isRunning = false,
                isPaused = false,
                showCompleteDialog = false
            )
        }
    }

    fun clearLevelUpMessage() {
        levelUpMessage.value = null
    }

    private fun calculateStats(sessions: List<ReadingSessionEntity>): ForestStatsState {
        val healthySessions = sessions.filter { !it.isWithered }
        val totalPagesRead = healthySessions.sumOf { it.pagesRead }
        val totalFocusMinutes = healthySessions.sumOf { it.durationMinutes }
        val healthyTreeCount = healthySessions.size
        val witheredTreeCount = sessions.size - healthyTreeCount
        val forestLevel = ForestLevel.fromHealthyTreeCount(healthyTreeCount)

        val todayStart = toDayStartMillis(System.currentTimeMillis())
        val minutesByDay = healthySessions.groupBy { toDayStartMillis(it.createdAt) }
            .mapValues { (_, list) -> list.sumOf { it.durationMinutes } }

        val dayLabels = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
        val weekCal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            timeInMillis = todayStart
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }

        val weeklyPoints = dayLabels.map { label ->
            val dayMillis = toDayStartMillis(weekCal.timeInMillis)
            val minutes = minutesByDay[dayMillis] ?: 0
            val point = DailyFocusPoint(
                dayLabel = label,
                minutes = minutes,
                isToday = dayMillis == todayStart
            )
            weekCal.add(Calendar.DAY_OF_YEAR, 1)
            point
        }

        val healthyDays = minutesByDay.keys
        val hasReadToday = todayStart in healthyDays

        val streakCal = Calendar.getInstance().apply {
            timeInMillis = todayStart
            if (!hasReadToday) {
                add(Calendar.DAY_OF_YEAR, -1)
            }
        }
        var streak = 0
        while (toDayStartMillis(streakCal.timeInMillis) in healthyDays) {
            streak++
            streakCal.add(Calendar.DAY_OF_YEAR, -1)
        }

        return ForestStatsState(
            totalPagesRead = totalPagesRead,
            totalFocusMinutes = totalFocusMinutes,
            healthyTreeCount = healthyTreeCount,
            witheredTreeCount = witheredTreeCount,
            currentStreakDays = streak,
            hasReadToday = hasReadToday,
            forestLevel = forestLevel,
            weeklyPoints = weeklyPoints,
            weeklyTotalMinutes = weeklyPoints.sumOf { it.minutes }
        )
    }

    private fun toDayStartMillis(timeMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        searchJob?.cancel()
        socialJob?.cancel()
    }
}
