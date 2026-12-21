package com.example.bookforest.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bookforest.data.model.BookGenre
import com.example.bookforest.data.model.ReadingStatus

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ownerUid: String = "",
    val title: String,
    val author: String,
    val totalPages: Int,
    val currentPage: Int = 0,
    val genre: String = BookGenre.ROMAN.name,
    val status: String = ReadingStatus.READING.name,
    val coverColorHex: Long = 0xFF7E3535L,
    val createdAt: Long = System.currentTimeMillis()
) {
    val genreEnum: BookGenre
        get() = BookGenre.fromName(genre)

    val statusEnum: ReadingStatus
        get() = ReadingStatus.fromName(status)

    val progressFraction: Float
        get() = if (totalPages <= 0) 0f else (currentPage.toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)

    val progressPercent: Int
        get() = (progressFraction * 100).toInt().coerceIn(0, 100)
}
