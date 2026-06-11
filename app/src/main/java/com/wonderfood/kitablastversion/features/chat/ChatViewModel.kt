package com.wonderfood.kitablastversion.features.chat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Chat features
 */
class ChatViewModel(private val repository: ChatRepository = ChatRepository()) : ViewModel() {
    
    // Conversations for the chat list
    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()
    
    // Messages for the current chat
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()
    
    // Users for new chat
    private val _users = MutableStateFlow<List<ChatUser>>(emptyList())
    val users: StateFlow<List<ChatUser>> = _users.asStateFlow()

    var isLoading by mutableStateOf(false)
        private set
        
    var errorMessage by mutableStateOf<String?>(null)
        private set
    
    var isUploadingImage by mutableStateOf(false)
        private set

    init {
        loadConversations()
    }
    
    /**
     * Refresh conversations - call this when user logs in/out
     */
    fun refreshConversations() {
        android.util.Log.d("ChatViewModel", "refreshConversations: Forcing reload")
        // Cancel existing listener and reload
        _conversations.value = emptyList()
        loadConversations()
    }
    
    /**
     * Get current user ID
     */
    fun getUserId(): String? = repository.currentUserId

    /**
     * Start listening for conversation updates
     */
    private fun loadConversations() {
        val currentUser = repository.currentUserId
        android.util.Log.d("ChatViewModel", "loadConversations: currentUserId from ViewModel = $currentUser")
        
        viewModelScope.launch {
            repository.getConversations().collect { convos ->
                android.util.Log.d("ChatViewModel", "loadConversations: Received ${convos.size} conversations from repository")
                convos.forEach { convo ->
                    android.util.Log.d("ChatViewModel", "  - Conversation ${convo.id}: participantIds=${convo.participantIds}, lastMessage='${convo.lastMessage}'")
                }
                _conversations.value = convos
            }
        }
    }
    
    /**
     * Load all users to start a new chat
     * Excludes: current user and users with existing conversations
     */
    fun loadUsers() {
        viewModelScope.launch {
            isLoading = true
            val userMaps = repository.getAllUsers()
            
            // Get IDs of users we already have conversations with
            val existingParticipantIds = _conversations.value.flatMap { conversation ->
                conversation.participantIds
            }.toSet()
            
            _users.value = userMaps.map { map ->
                ChatUser(
                    id = map["id"] as? String ?: "",
                    displayName = map["username"] as? String ?: map["displayName"] as? String ?: "Unknown",
                    email = map["email"] as? String ?: ""
                )
            }.filter { user ->
                // Exclude current user and users with existing conversations
                user.id != repository.currentUserId && user.id !in existingParticipantIds
            }
            isLoading = false
        }
    }

    /**
     * Start listening for messages in a specific conversation
     */
    fun loadMessages(conversationId: String) {
        viewModelScope.launch {
            repository.getMessages(conversationId).collect { messageList ->
                _messages.value = messageList
            }
        }
    }

    /**
     * Send a message to another user
     * Returns the conversationId (useful for starting new chats)
     */
    fun sendMessage(receiverId: String, text: String, receiverName: String, onConversationCreated: (String) -> Unit = {}) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            try {
                val conversationId = repository.sendMessage(receiverId, text, receiverName)
                if (conversationId != null) {
                    onConversationCreated(conversationId)
                }
            } catch (e: Exception) {
                errorMessage = "Failed to send message: ${e.message}"
            }
        }
    }

    /**
     * Send an image message
     */
    fun sendImageMessage(
        receiverId: String, 
        imageUri: android.net.Uri, 
        receiverName: String, 
        context: android.content.Context,
        onConversationCreated: (String) -> Unit = {}
    ) {
        android.util.Log.d("ChatViewModel", "sendImageMessage triggered with URI: $imageUri")
        android.widget.Toast.makeText(context, "Uploading image...", android.widget.Toast.LENGTH_SHORT).show()
        
        viewModelScope.launch {
            try {
                isUploadingImage = true
                val conversationId = repository.sendImageMessage(receiverId, imageUri, receiverName)
                if (conversationId != null) {
                    onConversationCreated(conversationId)
                    android.widget.Toast.makeText(context, "Image sent!", android.widget.Toast.LENGTH_SHORT).show()
                } else {
                    android.widget.Toast.makeText(context, "Failed to upload image", android.widget.Toast.LENGTH_LONG).show()
                }
                isUploadingImage = false
            } catch (e: Exception) {
                android.util.Log.e("ChatViewModel", "sendImageMessage error", e)
                errorMessage = "Failed to send image: ${e.message}"
                android.widget.Toast.makeText(context, "Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                isUploadingImage = false
            }
        }
    }

    fun clearError() {
        errorMessage = null
    }
    
    /**
     * Clear messages when navigating away
     */
    fun clearMessages() {
        _messages.value = emptyList()
    }
}
