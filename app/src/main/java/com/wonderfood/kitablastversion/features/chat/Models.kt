package com.wonderfood.kitablastversion.features.chat

import com.google.firebase.Timestamp

/**
 * Data class representing a single message in a chat
 */
data class Message(
    val id: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val senderName: String = "",
    val text: String = "",
    val imageUrl: String? = null,  // URL to uploaded image in Firebase Storage
    val messageType: String = "text",  // "text" or "image"
    val timestamp: Timestamp = Timestamp.now(),
    val isRead: Boolean = false
)

/**
 * Data class representing a conversation summary for the chat list
 */
data class Conversation(
    val id: String = "",
    val participantIds: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastMessageTimestamp: Timestamp = Timestamp.now(),
    val lastMessageSenderId: String = ""
)

/**
 * Data class representing a user for chat purposes
 */
data class ChatUser(
    val id: String = "",
    val displayName: String = "",
    val email: String = ""
)
