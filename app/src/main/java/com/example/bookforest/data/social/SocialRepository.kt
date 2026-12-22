package com.example.bookforest.data.social

import com.example.bookforest.data.local.BookEntity
import com.example.bookforest.data.local.ReadingSessionEntity
import com.example.bookforest.data.model.BookGenre
import com.example.bookforest.data.model.ReadingStatus
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class SocialRepository(
    private val nudgeNotificationHelper: NudgeNotificationHelper
) {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val usersCollection = firestore.collection("users")
    private val friendshipsCollection = firestore.collection("friendships")
    private val nudgesCollection = firestore.collection("nudges")

    fun isSignedIn(): Boolean = auth.currentUser != null

    fun currentUid(): String? = auth.currentUser?.uid

    suspend fun signIn(email: String, password: String): Result<Unit> {
        return runSafe {
            val cleanEmail = email.trim().lowercase()
            val result = auth.signInWithEmailAndPassword(cleanEmail, password).awaitTask()
            val user = result.user ?: error("Kullanıcı oturumu açılamadı.")

            val doc = usersCollection.document(user.uid).get().awaitTask()
            if (!doc.exists()) {
                val fallbackName = cleanEmail.substringBefore("@").ifBlank { "Okuyucu" }
                val profile = UserProfile(
                    uid = user.uid,
                    displayName = fallbackName,
                    email = cleanEmail,
                    friendCode = generateUniqueFriendCode()
                )
                usersCollection.document(user.uid).set(profile).awaitTask()
            }
        }
    }

    suspend fun signUp(displayName: String, email: String, password: String): Result<Unit> {
        return runSafe {
            val cleanName = displayName.trim().ifEmpty { "Okuyucu" }
            val cleanEmail = email.trim().lowercase()
            val result = auth.createUserWithEmailAndPassword(cleanEmail, password).awaitTask()
            val user = result.user ?: error("Hesap oluşturulamadı.")

            val profile = UserProfile(
                uid = user.uid,
                displayName = cleanName,
                email = cleanEmail,
                friendCode = generateUniqueFriendCode()
            )
            usersCollection.document(user.uid).set(profile).awaitTask()
        }
    }

    fun signOut() {
        auth.signOut()
    }

    fun observeSocialData(
        uid: String
    ): Flow<Triple<UserProfile?, List<FriendCardItem>, List<IncomingFriendRequest>>> = callbackFlow {
        var myProfile: UserProfile? = null
        var friendshipDocs: List<DocumentSnapshot> = emptyList()
        val peerProfiles = mutableMapOf<String, UserProfile>()
        val peerListeners = mutableMapOf<String, ListenerRegistration>()
        val processedNudgeIds = mutableSetOf<String>()

        fun emitCurrentState() {
            val today = todayKey()
            val yesterday = yesterdayKey()
            val acceptedFriends = mutableListOf<FriendCardItem>()
            val incoming = mutableListOf<IncomingFriendRequest>()

            friendshipDocs.forEach { doc ->
                val members = (doc.get("memberUids") as? List<*>)
                    ?.mapNotNull { it as? String }
                    ?: return@forEach
                val otherUid = members.firstOrNull { it != uid } ?: return@forEach
                val peer = peerProfiles[otherUid] ?: return@forEach
                val status = doc.getString("status") ?: "PENDING"
                val requesterUid = doc.getString("requesterUid") ?: ""

                if (status == "PENDING" && requesterUid != uid) {
                    incoming.add(
                        IncomingFriendRequest(
                            pairId = doc.id,
                            fromUid = peer.uid,
                            fromName = peer.displayName,
                            fromCode = peer.friendCode
                        )
                    )
                } else if (status == "ACCEPTED") {
                    val lastBothReadDate = doc.getString("lastBothReadDate") ?: ""
                    val storedStreak = (doc.getLong("sharedStreakDays") ?: 0L).toInt()
                    val effectiveStreak = if (lastBothReadDate == today || lastBothReadDate == yesterday) {
                        storedStreak
                    } else {
                        0
                    }
                    val lastNudgedBy = doc.getString("lastNudgedBy") ?: ""
                    val lastNudgedDate = doc.getString("lastNudgedDate") ?: ""

                    acceptedFriends.add(
                        FriendCardItem(
                            pairId = doc.id,
                            friendUid = peer.uid,
                            displayName = peer.displayName,
                            friendCode = peer.friendCode,
                            healthyTreeCount = peer.healthyTreeCount,
                            forestLevelTitle = peer.forestLevelTitle,
                            sharedStreakDays = effectiveStreak,
                            friendReadToday = peer.lastReadDate == today,
                            alreadyNudgedToday = lastNudgedBy == uid && lastNudgedDate == today
                        )
                    )
                }
            }

            trySend(
                Triple(
                    myProfile,
                    acceptedFriends.sortedBy { it.displayName.lowercase() },
                    incoming.sortedBy { it.fromName.lowercase() }
                )
            )
        }

        val userListener = usersCollection.document(uid)
            .addSnapshotListener { snapshot, _ ->
                myProfile = snapshot?.toObject(UserProfile::class.java)
                emitCurrentState()
            }

        val friendshipListener = friendshipsCollection
            .whereArrayContains("memberUids", uid)
            .addSnapshotListener { snapshot, _ ->
                friendshipDocs = snapshot?.documents.orEmpty()
                val activeOtherUids = friendshipDocs.mapNotNull { doc ->
                    val members = (doc.get("memberUids") as? List<*>)
                        ?.mapNotNull { it as? String }
                        ?: emptyList()
                    members.firstOrNull { it != uid }
                }.toSet()

                val removedUids = peerListeners.keys.filter { it !in activeOtherUids }
                removedUids.forEach { removed ->
                    peerListeners.remove(removed)?.remove()
                    peerProfiles.remove(removed)
                }

                activeOtherUids.forEach { otherUid ->
                    if (!peerListeners.containsKey(otherUid)) {
                        val listener = usersCollection.document(otherUid)
                            .addSnapshotListener { peerSnap, _ ->
                                val profile = peerSnap?.toObject(UserProfile::class.java)
                                if (profile != null) {
                                    peerProfiles[otherUid] = profile
                                }
                                emitCurrentState()
                            }
                        peerListeners[otherUid] = listener
                    }
                }

                emitCurrentState()
            }

        val nudgeListener = nudgesCollection
            .whereEqualTo("toUid", uid)
            .addSnapshotListener { snapshot, _ ->
                snapshot?.documents.orEmpty().forEach { doc ->
                    val seen = doc.getBoolean("seen") ?: false
                    if (!seen && processedNudgeIds.add(doc.id)) {
                        val fromName = doc.getString("fromName") ?: "Bir arkadaşın"
                        val message = doc.getString("message")
                            ?: "Bugünkü okuma serini tamamlamayı unutma!"
                        nudgeNotificationHelper.showNudgeNotification(fromName, message)
                        doc.reference.update("seen", true)
                    }
                }
            }

        awaitClose {
            userListener.remove()
            friendshipListener.remove()
            nudgeListener.remove()
            peerListeners.values.forEach { it.remove() }
            peerListeners.clear()
        }
    }

    suspend fun sendFriendRequest(codeOrEmail: String): Result<String> {
        return runSafe {
            val myUid = currentUid() ?: error("Önce giriş yapmalısın.")
            val trimmed = codeOrEmail.trim()
            if (trimmed.isEmpty()) error("Lütfen arkadaş kodu veya e-posta gir.")

            val byCode = usersCollection
                .whereEqualTo("friendCode", trimmed.uppercase(Locale.US))
                .get()
                .awaitTask()
                .documents
                .firstOrNull()

            val targetDoc = byCode ?: usersCollection
                .whereEqualTo("email", trimmed.lowercase(Locale.US))
                .get()
                .awaitTask()
                .documents
                .firstOrNull()
                ?: error("Bu kod veya e-posta ile eşleşen kullanıcı bulunamadı.")

            val targetProfile = targetDoc.toObject(UserProfile::class.java)
                ?: error("Kullanıcı profili okunamadı.")

            if (targetProfile.uid == myUid) {
                error("Kendini arkadaş olarak ekleyemezsin.")
            }

            val members = listOf(myUid, targetProfile.uid).sorted()
            val pairId = members.joinToString("_")
            val existing = friendshipsCollection.document(pairId).get().awaitTask()

            if (existing.exists()) {
                val status = existing.getString("status") ?: "PENDING"
                if (status == "ACCEPTED") {
                    error("${targetProfile.displayName} zaten arkadaşın.")
                } else {
                    error("Bu kişiyle zaten bekleyen bir istek var.")
                }
            }

            val data = hashMapOf(
                "memberUids" to members,
                "requesterUid" to myUid,
                "status" to "PENDING",
                "sharedStreakDays" to 0,
                "lastBothReadDate" to "",
                "lastNudgedBy" to "",
                "lastNudgedDate" to ""
            )
            friendshipsCollection.document(pairId).set(data).awaitTask()
            "${targetProfile.displayName} kullanıcısına istek gönderildi."
        }
    }

    suspend fun acceptFriendRequest(pairId: String): Result<Unit> {
        return runSafe {
            val friendshipDoc = friendshipsCollection.document(pairId).get().awaitTask()
            if (!friendshipDoc.exists()) return@runSafe

            val members = (friendshipDoc.get("memberUids") as? List<*>)
                ?.mapNotNull { it as? String }
                ?: emptyList()
            val today = todayKey()
            val allReadToday = members.size == 2 && members.all { memberUid ->
                usersCollection.document(memberUid).get().awaitTask()
                    .getString("lastReadDate") == today
            }

            val updates = if (allReadToday) {
                mapOf(
                    "status" to "ACCEPTED",
                    "sharedStreakDays" to 1,
                    "lastBothReadDate" to today
                )
            } else {
                mapOf("status" to "ACCEPTED")
            }
            friendshipsCollection.document(pairId).update(updates).awaitTask()
        }
    }

    suspend fun removeFriendship(pairId: String): Result<Unit> {
        return runSafe {
            friendshipsCollection.document(pairId).delete().awaitTask()
        }
    }

    suspend fun sendNudge(friend: FriendCardItem, senderName: String): Result<Unit> {
        return runSafe {
            val myUid = currentUid() ?: error("Önce giriş yapmalısın.")
            val cleanSender = senderName.ifBlank { "Arkadaşın" }

            val nudgeData = hashMapOf(
                "toUid" to friend.friendUid,
                "fromUid" to myUid,
                "fromName" to cleanSender,
                "message" to "$cleanSender seni dürttü! Bugünkü okuma serini kaybetme.",
                "seen" to false,
                "createdAt" to System.currentTimeMillis()
            )
            nudgesCollection.add(nudgeData).awaitTask()

            friendshipsCollection.document(friend.pairId).update(
                mapOf(
                    "lastNudgedBy" to myUid,
                    "lastNudgedDate" to todayKey()
                )
            ).awaitTask()
        }
    }

    suspend fun syncMyReadingProgress(
        healthyTreeCount: Int,
        currentStreakDays: Int,
        forestLevelTitle: String,
        completedSessionToday: Boolean
    ) {
        val myUid = currentUid() ?: return
        runCatching {
            val today = todayKey()
            val yesterday = yesterdayKey()

            val userUpdates = mutableMapOf<String, Any>(
                "healthyTreeCount" to healthyTreeCount,
                "currentStreakDays" to currentStreakDays,
                "forestLevelTitle" to forestLevelTitle
            )
            if (completedSessionToday) {
                userUpdates["lastReadDate"] = today
            }
            usersCollection.document(myUid).set(userUpdates, SetOptions.merge()).awaitTask()

            if (!completedSessionToday) return@runCatching

            val friendships = friendshipsCollection
                .whereArrayContains("memberUids", myUid)
                .get()
                .awaitTask()

            friendships.documents.forEach { doc ->
                if (doc.getString("status") != "ACCEPTED") return@forEach
                val members = (doc.get("memberUids") as? List<*>)
                    ?.mapNotNull { it as? String }
                    ?: return@forEach
                val otherUid = members.firstOrNull { it != myUid } ?: return@forEach
                val lastBothReadDate = doc.getString("lastBothReadDate") ?: ""
                if (lastBothReadDate == today) return@forEach

                val peerReadDate = usersCollection.document(otherUid).get().awaitTask()
                    .getString("lastReadDate") ?: ""
                if (peerReadDate == today) {
                    val stored = (doc.getLong("sharedStreakDays") ?: 0L).toInt()
                    val nextStreak = if (lastBothReadDate == yesterday) stored + 1 else 1
                    doc.reference.update(
                        mapOf(
                            "sharedStreakDays" to nextStreak,
                            "lastBothReadDate" to today
                        )
                    ).awaitTask()
                }
            }
        }
    }

    suspend fun pullCloudLibrary(
        uid: String
    ): Pair<List<Pair<BookEntity, Boolean>>, List<ReadingSessionEntity>>? {
        return runCatching {
            val userDoc = usersCollection.document(uid)
            val bookDocs = userDoc.collection("books").get().awaitTask().documents
            val sessionDocs = userDoc.collection("sessions").get().awaitTask().documents

            val cloudBooks = bookDocs.mapNotNull { doc ->
                val createdAt = doc.getLong("createdAt") ?: doc.id.toLongOrNull() ?: return@mapNotNull null
                val isDeleted = doc.getBoolean("isDeleted") ?: false
                val title = doc.getString("title").orEmpty()
                if (!isDeleted && title.isBlank()) return@mapNotNull null
                BookEntity(
                    ownerUid = uid,
                    title = title,
                    author = doc.getString("author") ?: "Bilinmeyen Yazar",
                    totalPages = (doc.getLong("totalPages") ?: 1L).toInt(),
                    currentPage = (doc.getLong("currentPage") ?: 0L).toInt(),
                    genre = doc.getString("genre") ?: BookGenre.ROMAN.name,
                    status = doc.getString("status") ?: ReadingStatus.READING.name,
                    coverColorHex = doc.getLong("coverColorHex") ?: 0xFF7E3535L,
                    createdAt = createdAt
                ) to isDeleted
            }

            val cloudSessions = sessionDocs.mapNotNull { doc ->
                val createdAt = doc.getLong("createdAt") ?: doc.id.toLongOrNull() ?: return@mapNotNull null
                val bookTitle = doc.getString("bookTitle") ?: return@mapNotNull null
                ReadingSessionEntity(
                    ownerUid = uid,
                    bookId = null,
                    bookTitle = bookTitle,
                    bookCoverColorHex = doc.getLong("bookCoverColorHex") ?: 0xFF7E3535L,
                    genre = doc.getString("genre") ?: BookGenre.ROMAN.name,
                    durationMinutes = (doc.getLong("durationMinutes") ?: 0L).toInt(),
                    durationSeconds = (doc.getLong("durationSeconds") ?: 0L).toInt(),
                    pagesRead = (doc.getLong("pagesRead") ?: 0L).toInt(),
                    isWithered = doc.getBoolean("isWithered") ?: false,
                    createdAt = createdAt
                )
            }

            cloudBooks to cloudSessions
        }.onFailure { e ->
            if (e is CancellationException) throw e
        }.getOrNull()
    }

    fun upsertCloudBook(book: BookEntity) {
        val uid = book.ownerUid.ifBlank { currentUid().orEmpty() }
        if (uid.isBlank()) return
        val data = mapOf(
            "ownerUid" to uid,
            "title" to book.title,
            "author" to book.author,
            "totalPages" to book.totalPages,
            "currentPage" to book.currentPage,
            "genre" to book.genre,
            "status" to book.status,
            "coverColorHex" to book.coverColorHex,
            "createdAt" to book.createdAt,
            "isDeleted" to false
        )
        usersCollection.document(uid)
            .collection("books")
            .document(book.createdAt.toString())
            .set(data)
    }

    fun deleteCloudBook(book: BookEntity) {
        val uid = book.ownerUid.ifBlank { currentUid().orEmpty() }
        if (uid.isBlank()) return
        usersCollection.document(uid)
            .collection("books")
            .document(book.createdAt.toString())
            .set(mapOf("createdAt" to book.createdAt, "isDeleted" to true), SetOptions.merge())
    }

    fun upsertCloudSession(session: ReadingSessionEntity) {
        val uid = session.ownerUid.ifBlank { currentUid().orEmpty() }
        if (uid.isBlank()) return
        val data = mapOf(
            "ownerUid" to uid,
            "bookTitle" to session.bookTitle,
            "bookCoverColorHex" to session.bookCoverColorHex,
            "genre" to session.genre,
            "durationMinutes" to session.durationMinutes,
            "durationSeconds" to session.durationSeconds,
            "pagesRead" to session.pagesRead,
            "isWithered" to session.isWithered,
            "createdAt" to session.createdAt
        )
        usersCollection.document(uid)
            .collection("sessions")
            .document(session.createdAt.toString())
            .set(data)
    }

    private suspend fun generateUniqueFriendCode(): String {
        repeat(5) {
            val candidate = "BF-${(1000..9999).random()}"
            val exists = usersCollection
                .whereEqualTo("friendCode", candidate)
                .limit(1)
                .get()
                .awaitTask()
                .documents
                .isNotEmpty()
            if (!exists) return candidate
        }
        return "BF-${(10000..99999).random()}"
    }

    private fun todayKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
    }

    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private suspend fun <T> runSafe(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(toTurkishError(e), e))
        }
    }

    private fun toTurkishError(error: Exception): String {
        return when (error) {
            is FirebaseAuthWeakPasswordException -> "Şifre en az 6 karakter olmalı."
            is FirebaseAuthInvalidCredentialsException -> "E-posta veya şifre hatalı."
            is FirebaseAuthInvalidUserException -> "Bu e-posta ile kayıtlı hesap bulunamadı."
            is FirebaseAuthUserCollisionException -> "Bu e-posta adresi zaten kayıtlı."
            else -> error.localizedMessage ?: "İşlem sırasında bir hata oluştu."
        }
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { result ->
            if (continuation.isActive) continuation.resume(result)
        }
        addOnFailureListener { exception ->
            if (continuation.isActive) continuation.resumeWithException(exception)
        }
        addOnCanceledListener {
            continuation.cancel()
        }
    }
}
