package com.wonderfood.kitablastversion.features.chat

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository to handle Firestore operations for Chat
 */
class ChatRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()
    
    // Top-level collection is now "chat"
    private val chatCollection = firestore.collection("chat")
    
    val currentUserId: String?
        get() = auth.currentUser?.uid

    /**
     * Get real-time updates for conversations the current user is part of
     */
    fun getConversations(): Flow<List<Conversation>> {
        val userId = currentUserId
        if (userId == null) {
            android.util.Log.w("ChatRepository", "getConversations: userId is NULL")
            return kotlinx.coroutines.flow.flowOf(emptyList())
        }
        
        android.util.Log.d("ChatRepository", "getConversations: Querying for userId = $userId")
        
        return callbackFlow {
            val listener = chatCollection
                .whereArrayContains("participantIds", userId)
                .orderBy("lastMessageTimestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        android.util.Log.e("ChatRepository", "getConversations error", error)
                        close(error)
                        return@addSnapshotListener
                    }
                    
                    android.util.Log.d("ChatRepository", "getConversations: Received ${snapshot?.documents?.size ?: 0} conversations")
                    
                    val conversations = snapshot?.documents?.mapNotNull { doc ->
                        val conversation = doc.toObject(Conversation::class.java)?.copy(id = doc.id)
                        android.util.Log.d("ChatRepository", "Conversation ${doc.id}: participantIds = ${doc.get("participantIds")}")
                        conversation
                    } ?: emptyList()
                    
                    android.util.Log.d("ChatRepository", "getConversations: Sending ${conversations.size} conversations to UI")
                    trySend(conversations)
                }
                
            awaitClose { listener.remove() }
        }
    }

    /**
     * Get real-time updates for messages in a specific conversation
     * Messages are now in a subcollection: chat/{conversationId}/messages
     */
    fun getMessages(conversationId: String): Flow<List<Message>> {
        if (conversationId.isBlank()) {
            return kotlinx.coroutines.flow.flowOf(emptyList())
        }
        
        return callbackFlow {
        val listener = chatCollection.document(conversationId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val messages = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Message::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                
                trySend(messages)
            }
            
        awaitClose { listener.remove() }
    }
    }

    /**
     * Send a message
     * Returns the conversationId (useful for new chats)
     */
    suspend fun sendMessage(receiverId: String, text: String, receiverName: String): String? {
        val senderId = currentUserId ?: return null
        if (senderId == receiverId) return null // Prevent self-messaging
        val senderName = auth.currentUser?.displayName ?: "User"
        
        // Find or create conversation
        val conversationId = getOrCreateConversation(senderId, receiverId, senderName, receiverName)
        
        val message = Message(
            senderId = senderId,
            receiverId = receiverId,
            senderName = senderName,
            text = text,
            timestamp = com.google.firebase.Timestamp.now()
        )
        
        // Add message to Firestore subcollection
        val messageMap = hashMapOf(
            "senderId" to message.senderId,
            "receiverId" to message.receiverId,
            "senderName" to message.senderName,
            "text" to message.text,
            "imageUrl" to message.imageUrl,
            "messageType" to message.messageType,
            "timestamp" to message.timestamp,
            "isRead" to message.isRead
        )
        
        // Add to subcollection
        chatCollection.document(conversationId).collection("messages").add(messageMap).await()
        
        // Update conversation last message (Top level document)
        chatCollection.document(conversationId).update(
            mapOf(
                "lastMessage" to text,
                "lastMessageTimestamp" to message.timestamp,
                "lastMessageSenderId" to senderId
            )
        ).await()
        
        return conversationId
    }

    /**
     * Find existing conversation between two users or create a new one
     */
    private suspend fun getOrCreateConversation(
        senderId: String,
        receiverId: String,
        senderName: String,
        receiverName: String
    ): String {
        android.util.Log.d("ChatRepository", "getOrCreateConversation: sender=$senderId, receiver=$receiverId")
        
        // Find existing conversation - check BOTH ways to ensure we find it
        val existingQuery1 = chatCollection
            .whereArrayContains("participantIds", senderId)
            .get()
            .await()
        
        val existing = existingQuery1.documents.find { doc ->
            val ids = doc.get("participantIds") as? List<*>
            val hasReceiver = ids?.contains(receiverId) == true
            val hasSender = ids?.contains(senderId) == true
            val hasExactlyTwo = ids?.size == 2
            
            android.util.Log.d("ChatRepository", "Checking doc ${doc.id}: ids=$ids, hasReceiver=$hasReceiver, hasSender=$hasSender, size=${ids?.size}")
            
            // Conversation exists if it has both participants and ONLY 2 participants
            hasReceiver && hasSender && hasExactlyTwo
        }
        
        if (existing != null) {
            android.util.Log.d("ChatRepository", "Found existing conversation: ${existing.id}")
            return existing.id
        }
        
        // Create new conversation only if none exists
        android.util.Log.d("ChatRepository", "Creating NEW conversation")
        val newConversation = hashMapOf(
            "participantIds" to listOf(senderId, receiverId),
            "participantNames" to mapOf(senderId to senderName, receiverId to receiverName),
            "lastMessage" to "",
            "lastMessageTimestamp" to com.google.firebase.Timestamp.now(),
            "lastMessageSenderId" to ""
        )
        
        val docRef = chatCollection.add(newConversation).await()
        android.util.Log.d("ChatRepository", "Created conversation: ${docRef.id}")
        return docRef.id
    }

    /**
     * Upload an image to Firebase Storage
     * Returns the download URL or null if upload fails
     */
    suspend fun uploadImage(imageUri: Uri, conversationId: String): String? {
        return try {
            android.util.Log.d("ChatRepository", "Starting image upload for conversation: $conversationId")
            android.util.Log.d("ChatRepository", "Image URI: $imageUri")
            
            val timestamp = System.currentTimeMillis()
            val fileName = "${conversationId}_${timestamp}.jpg"
            val storageRef = storage.reference.child("chat_images/$conversationId/$fileName")
            
            android.util.Log.d("ChatRepository", "Uploading to path: chat_images/$conversationId/$fileName")
            val uploadTask = storageRef.putFile(imageUri).await()
            android.util.Log.d("ChatRepository", "Upload successful, getting download URL...")
            
            val downloadUrl = storageRef.downloadUrl.await().toString()
            android.util.Log.d("ChatRepository", "Download URL: $downloadUrl")
            downloadUrl
        } catch (e: Exception) {
            android.util.Log.e("ChatRepository", "Image upload failed", e)
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Send an image message
     * Returns the conversationId (useful for new chats)
     */
    suspend fun sendImageMessage(receiverId: String, imageUri: Uri, receiverName: String): String? {
        val senderId = currentUserId ?: return null
        if (senderId == receiverId) return null // Prevent self-messaging
        val senderName = auth.currentUser?.displayName ?: "User"
        
        android.util.Log.d("ChatRepository", "sendImageMessage called")
        android.util.Log.d("ChatRepository", "Receiver: $receiverId, Sender: $senderId")
        
        // Find or create conversation
        val conversationId = getOrCreateConversation(senderId, receiverId, senderName, receiverName)
        android.util.Log.d("ChatRepository", "Conversation ID: $conversationId")
        
        // Upload image first
        android.util.Log.d("ChatRepository", "Starting image upload...")
        val imageUrl = uploadImage(imageUri, conversationId)
        
        if (imageUrl == null) {
            android.util.Log.e("ChatRepository", "Image upload returned null!")
            return null
        }
        
        android.util.Log.d("ChatRepository", "Image upload successful, saving to Firestore...")
        
        val message = Message(
            senderId = senderId,
            receiverId = receiverId,
            senderName = senderName,
            text = "",
            imageUrl = imageUrl,
            messageType = "image",
            timestamp = com.google.firebase.Timestamp.now()
        )
        
        addMessageToFirestore(conversationId, message, "📷 Image", senderId)
        
        return conversationId
    }
    
    private suspend fun addMessageToFirestore(conversationId: String, message: Message, lastMessagePreview: String, senderId: String) {
        // Add message to Firestore subcollection
        val messageMap = hashMapOf(
            "senderId" to message.senderId,
            "receiverId" to message.receiverId,
            "senderName" to message.senderName,
            "text" to message.text,
            "imageUrl" to message.imageUrl,
            "messageType" to message.messageType,
            "timestamp" to message.timestamp,
            "isRead" to message.isRead
        )
        
        // Add to subcollection
        chatCollection.document(conversationId).collection("messages").add(messageMap).await()
        
        // Update conversation last message (Top level document)
        chatCollection.document(conversationId).update(
            mapOf(
                "lastMessage" to lastMessagePreview,
                "lastMessageTimestamp" to message.timestamp,
                "lastMessageSenderId" to senderId
            )
        ).await()
    }

    /**
     * Get all users (for finding friends to chat with)
     */
    suspend fun getAllUsers(): List<Map<String, Any>> {
        return try {
            val snapshot = firestore.collection("user").get().await()
            snapshot.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                data["id"] = doc.id
                data
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
