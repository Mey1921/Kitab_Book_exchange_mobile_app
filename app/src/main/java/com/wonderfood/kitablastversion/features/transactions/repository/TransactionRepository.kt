package com.wonderfood.kitablastversion.features.transactions.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.wonderfood.kitablastversion.features.transactions.model.Transaction
import com.wonderfood.kitablastversion.features.transactions.model.TransactionStatus
import kotlinx.coroutines.tasks.await

class TransactionRepository {

    private val db = FirebaseFirestore.getInstance()
    private val transactionsCollection = db.collection("transactions")
    private val chatCollection = db.collection("chat")

    suspend fun createChatForTransaction(
        requesterId: String,
        ownerId: String,
        requesterName: String,
        ownerName: String
    ) {
        // For testing/development, we allow self-chat if needed, or simply log it.
        // if (requesterId == ownerId) return 
        
        // Check for existing conversation
        try {
            val existingQuery = chatCollection
                .whereArrayContains("participantIds", requesterId)
                .get()
                .await()
            
            val exists = existingQuery.documents.any { doc ->
                val ids = doc.get("participantIds") as? List<*>
                ids?.contains(ownerId) == true && ids?.size == 2
            }
            
            if (!exists) {
                // Create new conversation
                val newConversation = hashMapOf(
                    "participantIds" to listOf(requesterId, ownerId),
                    "participantNames" to mapOf(requesterId to requesterName, ownerId to ownerName),
                    "lastMessage" to "Request for book", // Initial context
                    "lastMessageTimestamp" to Timestamp.now(),
                    "lastMessageSenderId" to requesterId
                )
                chatCollection.add(newConversation).await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Don't fail the transaction if chat fails, just log it
        }
    }

    suspend fun createTransaction(transaction: Transaction) {
        transactionsCollection.document(transaction.id).set(transaction).await()
    }

    suspend fun getTransactionsForUser(userId: String): List<Transaction> {
        return transactionsCollection
            .whereEqualTo("requesterId", userId)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .get()
            .await()
            .toObjects(Transaction::class.java)
    }

    suspend fun getTransactionsForOwner(ownerId: String): List<Transaction> {
        return transactionsCollection
            .whereEqualTo("ownerId", ownerId)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .get()
            .await()
            .toObjects(Transaction::class.java)
    }

    suspend fun updateTransactionStatus(transactionId: String, status: TransactionStatus) {
        val updates = mapOf(
            "status" to status,
            "updatedAt" to Timestamp.now()
        )
        transactionsCollection.document(transactionId).update(updates).await()
    }
}
