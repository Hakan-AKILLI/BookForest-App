package com.example.bookforest.data.social

data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val friendCode: String = "",
    val lastReadDate: String = "",
    val healthyTreeCount: Int = 0,
    val currentStreakDays: Int = 0,
    val forestLevelTitle: String = "Seviye 1 · Tohum Bahçesi"
)

data class FriendCardItem(
    val pairId: String,
    val friendUid: String,
    val displayName: String,
    val friendCode: String,
    val healthyTreeCount: Int,
    val forestLevelTitle: String,
    val sharedStreakDays: Int,
    val friendReadToday: Boolean,
    val alreadyNudgedToday: Boolean
)

data class IncomingFriendRequest(
    val pairId: String,
    val fromUid: String,
    val fromName: String,
    val fromCode: String
)

data class SocialUiState(
    val isLoggedIn: Boolean = false,
    val isAuthLoading: Boolean = false,
    val authError: String? = null,
    val currentUser: UserProfile? = null,
    val friends: List<FriendCardItem> = emptyList(),
    val incomingRequests: List<IncomingFriendRequest> = emptyList(),
    val actionMessage: String? = null,
    val actionError: String? = null,
    val isActionLoading: Boolean = false
)
