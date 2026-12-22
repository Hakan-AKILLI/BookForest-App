package com.example.bookforest.ui.viewmodel

import com.example.bookforest.data.local.BookEntity
import com.example.bookforest.data.local.ReadingSessionEntity
import com.example.bookforest.data.model.ForestLevel
import com.example.bookforest.data.model.ReadingStatus
import com.example.bookforest.data.remote.BookSearchResult
import com.example.bookforest.data.social.SocialUiState
import java.util.Locale

enum class FocusDurationOption(
    val label: String,
    val totalSeconds: Int,
    val recordedMinutes: Int,
    val isDemo: Boolean = false
) {
    DEMO_15S("15 sn · Demo", 15, 1, isDemo = true),
    MIN_25("25 dk", 25 * 60, 25),
    MIN_45("45 dk", 45 * 60, 45),
    MIN_60("60 dk", 60 * 60, 60)
}

enum class TreeGrowthStage(val label: String) {
    SEED("Tohum"),
    SPROUT("Filiz"),
    SAPLING("Fidan"),
    MATURE("Ağaç")
}

data class FocusTimerState(
    val selectedBookId: Long? = null,
    val selectedDuration: FocusDurationOption = FocusDurationOption.MIN_25,
    val remainingSeconds: Int = FocusDurationOption.MIN_25.totalSeconds,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val showCompleteDialog: Boolean = false
) {
    val hasStarted: Boolean
        get() = isRunning || isPaused

    val elapsedSeconds: Int
        get() = (selectedDuration.totalSeconds - remainingSeconds).coerceAtLeast(0)

    val progress: Float
        get() = if (selectedDuration.totalSeconds <= 0) {
            0f
        } else {
            (elapsedSeconds.toFloat() / selectedDuration.totalSeconds.toFloat()).coerceIn(0f, 1f)
        }

    val growthStage: TreeGrowthStage
        get() = when {
            progress < 0.25f -> TreeGrowthStage.SEED
            progress < 0.50f -> TreeGrowthStage.SPROUT
            progress < 0.75f -> TreeGrowthStage.SAPLING
            else -> TreeGrowthStage.MATURE
        }

    val formattedTime: String
        get() = String.format(Locale.US, "%02d:%02d", remainingSeconds / 60, remainingSeconds % 60)
}

data class DailyFocusPoint(
    val dayLabel: String,
    val minutes: Int,
    val isToday: Boolean
)

data class ForestStatsState(
    val totalPagesRead: Int = 0,
    val totalFocusMinutes: Int = 0,
    val healthyTreeCount: Int = 0,
    val witheredTreeCount: Int = 0,
    val currentStreakDays: Int = 0,
    val hasReadToday: Boolean = false,
    val forestLevel: ForestLevel = ForestLevel.LEVEL_1,
    val weeklyPoints: List<DailyFocusPoint> = emptyList(),
    val weeklyTotalMinutes: Int = 0
)

data class RemoteSearchState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<BookSearchResult> = emptyList(),
    val errorMessage: String? = null
)

data class BookForestUiState(
    val books: List<BookEntity> = emptyList(),
    val sessions: List<ReadingSessionEntity> = emptyList(),
    val timer: FocusTimerState = FocusTimerState(),
    val stats: ForestStatsState = ForestStatsState(),
    val search: RemoteSearchState = RemoteSearchState(),
    val social: SocialUiState = SocialUiState(),
    val lastLevelUpMessage: String? = null
) {
    val focusableBooks: List<BookEntity>
        get() = books.filter { it.statusEnum != ReadingStatus.FINISHED }

    val activeFocusBook: BookEntity?
        get() {
            val available = focusableBooks
            val selected = timer.selectedBookId?.let { id ->
                available.firstOrNull { it.id == id }
            }
            return selected
                ?: available.firstOrNull { it.statusEnum == ReadingStatus.READING }
                ?: available.firstOrNull()
        }
}
