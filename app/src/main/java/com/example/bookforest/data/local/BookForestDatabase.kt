package com.example.bookforest.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.bookforest.data.model.BookGenre
import com.example.bookforest.data.model.ReadingStatus
import java.util.concurrent.TimeUnit

@Database(
    entities = [BookEntity::class, ReadingSessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BookForestDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao
    abstract fun readingSessionDao(): ReadingSessionDao

    suspend fun prepopulateIfEmpty() {
        if (bookDao().getBookCount() > 0) return

        val now = System.currentTimeMillis()
        val dayMs = TimeUnit.DAYS.toMillis(1)

        val sucVeCezaId = bookDao().insertBook(
            BookEntity(
                title = "Suç ve Ceza",
                author = "Fyodor Dostoyevski",
                totalPages = 687,
                currentPage = 412,
                genre = BookGenre.ROMAN.name,
                status = ReadingStatus.READING.name,
                coverColorHex = 0xFF7E3535L,
                createdAt = now - 6 * dayMs
            )
        )
        val duneId = bookDao().insertBook(
            BookEntity(
                title = "Dune",
                author = "Frank Herbert",
                totalPages = 612,
                currentPage = 184,
                genre = BookGenre.BILIM_KURGU.name,
                status = ReadingStatus.READING.name,
                coverColorHex = 0xFFBC872BL,
                createdAt = now - 5 * dayMs
            )
        )
        val cileId = bookDao().insertBook(
            BookEntity(
                title = "Çile",
                author = "Necip Fazıl Kısakürek",
                totalPages = 218,
                currentPage = 98,
                genre = BookGenre.SIIR.name,
                status = ReadingStatus.READING.name,
                coverColorHex = 0xFF684785L,
                createdAt = now - 4 * dayMs
            )
        )
        val sefillerId = bookDao().insertBook(
            BookEntity(
                title = "Sefiller",
                author = "Victor Hugo",
                totalPages = 720,
                currentPage = 88,
                genre = BookGenre.ROMAN.name,
                status = ReadingStatus.READING.name,
                coverColorHex = 0xFF335C75L,
                createdAt = now - 3 * dayMs
            )
        )
        bookDao().insertBook(
            BookEntity(
                title = "1984",
                author = "George Orwell",
                totalPages = 352,
                currentPage = 0,
                genre = BookGenre.BILIM_KURGU.name,
                status = ReadingStatus.TO_READ.name,
                coverColorHex = 0xFF2E6B4EL,
                createdAt = now - 2 * dayMs
            )
        )
        bookDao().insertBook(
            BookEntity(
                title = "Simyacı",
                author = "Paulo Coelho",
                totalPages = 184,
                currentPage = 184,
                genre = BookGenre.ROMAN.name,
                status = ReadingStatus.FINISHED.name,
                coverColorHex = 0xFFB85D3BL,
                createdAt = now - 1 * dayMs
            )
        )

        if (readingSessionDao().getSessionCount() == 0) {
            readingSessionDao().insertSessions(
                listOf(
                    ReadingSessionEntity(
                        bookId = sucVeCezaId,
                        bookTitle = "Suç ve Ceza",
                        bookCoverColorHex = 0xFF7E3535L,
                        genre = BookGenre.ROMAN.name,
                        durationMinutes = 25,
                        durationSeconds = 25 * 60,
                        pagesRead = 18,
                        isWithered = false,
                        createdAt = now - 6 * dayMs
                    ),
                    ReadingSessionEntity(
                        bookId = duneId,
                        bookTitle = "Dune",
                        bookCoverColorHex = 0xFFBC872BL,
                        genre = BookGenre.BILIM_KURGU.name,
                        durationMinutes = 45,
                        durationSeconds = 45 * 60,
                        pagesRead = 32,
                        isWithered = false,
                        createdAt = now - 5 * dayMs
                    ),
                    ReadingSessionEntity(
                        bookId = cileId,
                        bookTitle = "Çile",
                        bookCoverColorHex = 0xFF684785L,
                        genre = BookGenre.SIIR.name,
                        durationMinutes = 25,
                        durationSeconds = 25 * 60,
                        pagesRead = 18,
                        isWithered = false,
                        createdAt = now - 4 * dayMs
                    ),
                    ReadingSessionEntity(
                        bookId = sefillerId,
                        bookTitle = "Sefiller",
                        bookCoverColorHex = 0xFF335C75L,
                        genre = BookGenre.ROMAN.name,
                        durationMinutes = 10,
                        durationSeconds = 10 * 60,
                        pagesRead = 0,
                        isWithered = true,
                        createdAt = now - 3 * dayMs - 3_600_000L
                    ),
                    ReadingSessionEntity(
                        bookId = sucVeCezaId,
                        bookTitle = "Suç ve Ceza",
                        bookCoverColorHex = 0xFF7E3535L,
                        genre = BookGenre.ROMAN.name,
                        durationMinutes = 60,
                        durationSeconds = 60 * 60,
                        pagesRead = 42,
                        isWithered = false,
                        createdAt = now - 3 * dayMs
                    ),
                    ReadingSessionEntity(
                        bookId = duneId,
                        bookTitle = "Dune",
                        bookCoverColorHex = 0xFFBC872BL,
                        genre = BookGenre.BILIM_KURGU.name,
                        durationMinutes = 25,
                        durationSeconds = 25 * 60,
                        pagesRead = 21,
                        isWithered = false,
                        createdAt = now - 2 * dayMs
                    ),
                    ReadingSessionEntity(
                        bookId = cileId,
                        bookTitle = "Çile",
                        bookCoverColorHex = 0xFF684785L,
                        genre = BookGenre.SIIR.name,
                        durationMinutes = 45,
                        durationSeconds = 45 * 60,
                        pagesRead = 26,
                        isWithered = false,
                        createdAt = now - 1 * dayMs
                    )
                )
            )
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: BookForestDatabase? = null

        fun getInstance(context: Context): BookForestDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BookForestDatabase::class.java,
                    "book_forest.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
