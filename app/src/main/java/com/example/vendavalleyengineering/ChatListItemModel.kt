package com.example.vendavalleyengineering

import java.util.Date

/**
 * Data class representing a simplified view of a chat document for the list screen.
 */
data class ChatListItemModel(
    val chatId: String,
    val otherUserId: String,
    val otherUserName: String,
    val lastMessage: String,
    val lastActivity: Date?
)