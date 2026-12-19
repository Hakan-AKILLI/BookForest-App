package com.example.bookforest.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bookforest.data.model.BookGenre

@Entity(tableName = "reading_sessions")
data class ReadingSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ownerUid: String = "",
    val bookId: Long?,
    val bookTitle: String,
    val bookCoverColorHex: Long,
    val genre: String,
    val durationMinutes: Int,
    val durationSeconds: Int,
    val pagesRead: Int,
    val isWithered: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val genreEnum: BookGenre
        get() = BookGenre.fromName(genre)
}
