package com.example.vendavalleyengineering

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Data class representing a single message document in the /chats/{chatId}/messages collection.
 */
data class ChatMessageModel(
    var messageId: String = "", // Document ID
    val senderId: String = "",
    val messageText: String = "",
    val read: Boolean = false,
    @ServerTimestamp
    val timestamp: Date? = null
)