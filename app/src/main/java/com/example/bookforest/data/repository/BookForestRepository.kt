package com.example.bookforest.data.repository

import com.example.bookforest.data.local.BookEntity
import com.example.bookforest.data.local.BookForestDatabase
import com.example.bookforest.data.local.ReadingSessionEntity
import com.example.bookforest.data.model.ReadingStatus
import com.example.bookforest.data.remote.BookSearchResult
import com.example.bookforest.data.remote.OpenLibraryApi
import com.example.bookforest.data.remote.toSearchResult
import com.example.bookforest.data.social.SocialRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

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
    ): Pair<ReadingSessionEntity, BookEntity> {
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
        val updatedBook = book.copy(
            currentPage = newCurrentPage,
            status = newStatus
        )
        bookDao.updateBook(updatedBook)
        return session to updatedBook
    }

    suspend fun recordWitheredSession(
        book: BookEntity,
        elapsedSeconds: Int
    ): ReadingSessionEntity {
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
        return session
    }

    suspend fun syncWithCloud(uid: String, socialRepository: SocialRepository) {
        val (cloudBooks, cloudSessions) = socialRepository.pullCloudLibrary(uid) ?: return
        val localBooksByKey = bookDao.getBooksForUser(uid).first().associateBy { it.createdAt }
        val cloudBookKeys = cloudBooks.map { (book, _) -> book.createdAt }.toSet()

        cloudBooks.forEach { (cloudBook, isDeleted) ->
            val local = localBooksByKey[cloudBook.createdAt]
            if (isDeleted) {
                if (local != null) bookDao.deleteBook(local)
            } else if (local == null) {
                bookDao.insertBook(cloudBook.copy(id = 0, ownerUid = uid))
            } else if (
                local.currentPage != cloudBook.currentPage ||
                local.status != cloudBook.status ||
                local.genre != cloudBook.genre
            ) {
                bookDao.updateBook(
                    local.copy(
                        currentPage = cloudBook.currentPage,
                        status = cloudBook.status,
                        genre = cloudBook.genre
                    )
                )
            }
        }
        localBooksByKey.values.forEach { local ->
            if (local.createdAt !in cloudBookKeys) {
                socialRepository.upsertCloudBook(local)
            }
        }

        val localSessionsByKey = sessionDao.getSessionsForUser(uid).first().associateBy { it.createdAt }
        val cloudSessionKeys = cloudSessions.map { it.createdAt }.toSet()

        cloudSessions.forEach { cloudSession ->
            if (cloudSession.createdAt !in localSessionsByKey) {
                sessionDao.insertSession(cloudSession.copy(id = 0, ownerUid = uid))
            }
        }
        localSessionsByKey.values.forEach { local ->
            if (local.createdAt !in cloudSessionKeys) {
                socialRepository.upsertCloudSession(local)
            }
        }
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
