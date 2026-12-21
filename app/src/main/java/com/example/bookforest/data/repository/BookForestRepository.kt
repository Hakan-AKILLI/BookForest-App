package com.example.bookforest.data.repository

import com.example.bookforest.data.local.BookEntity
import com.example.bookforest.data.local.BookForestDatabase
import com.example.bookforest.data.local.ReadingSessionEntity
import com.example.bookforest.data.model.ReadingStatus
import com.example.bookforest.data.remote.BookSearchResult
import com.example.bookforest.data.remote.OpenLibraryApi
import com.example.bookforest.data.remote.toSearchResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

class BookForestRepository(
    private val database: BookForestDatabase,
    private val openLibraryApi: OpenLibraryApi
) {
    private val bookDao = database.bookDao()
    private val sessionDao = database.readingSessionDao()

    fun getBooksForUser(ownerUid: String): Flow<List<BookEntity>> {
        return bookDao.getBooksForUser(ownerUid)
    }

    fun getSessionsForUser(ownerUid: String): Flow<List<ReadingSessionEntity>> {
        return sessionDao.getSessionsForUser(ownerUid)
    }

    suspend fun addBook(book: BookEntity): Long {
        return bookDao.insertBook(book)
    }

    suspend fun updateBook(book: BookEntity) {
        bookDao.updateBook(book)
    }

    suspend fun deleteBook(book: BookEntity) {
        bookDao.deleteBook(book)
    }

    suspend fun recordCompletedSession(
        book: BookEntity,
        durationMinutes: Int,
        durationSeconds: Int,
        pagesRead: Int
    ) {
        val safePages = pagesRead.coerceAtLeast(0)
        val session = ReadingSessionEntity(
            ownerUid = book.ownerUid,
            bookId = book.id,
            bookTitle = book.title,
            bookCoverColorHex = book.coverColorHex,
            genre = book.genre,
            durationMinutes = durationMinutes,
            durationSeconds = durationSeconds,
            pagesRead = safePages,
            isWithered = false
        )
        sessionDao.insertSession(session)

        val newCurrentPage = if (book.totalPages > 0) {
            (book.currentPage + safePages).coerceAtMost(book.totalPages)
        } else {
            book.currentPage + safePages
        }
        val newStatus = when {
            book.totalPages > 0 && newCurrentPage >= book.totalPages -> ReadingStatus.FINISHED.name
            book.status == ReadingStatus.TO_READ.name -> ReadingStatus.READING.name
            else -> book.status
        }
        bookDao.updateBook(
            book.copy(
                currentPage = newCurrentPage,
                status = newStatus
            )
        )
    }

    suspend fun recordWitheredSession(
        book: BookEntity,
        elapsedSeconds: Int
    ) {
        val session = ReadingSessionEntity(
            ownerUid = book.ownerUid,
            bookId = book.id,
            bookTitle = book.title,
            bookCoverColorHex = book.coverColorHex,
            genre = book.genre,
            durationMinutes = (elapsedSeconds / 60).coerceAtLeast(0),
            durationSeconds = elapsedSeconds.coerceAtLeast(1),
            pagesRead = 0,
            isWithered = true
        )
        sessionDao.insertSession(session)
    }

    suspend fun searchRemoteBooks(query: String): Result<List<BookSearchResult>> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return Result.success(emptyList())

        return runCatching {
            val response = openLibraryApi.searchBooks(query = trimmed)
            response.docs.orEmpty().mapNotNull { it.toSearchResult() }
        }.onFailure { throwable ->
            if (throwable is CancellationException) throw throwable
        }
    }
}
