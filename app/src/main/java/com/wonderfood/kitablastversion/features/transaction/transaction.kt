package com.wonderfood.kitablastversion.features.transaction

import com.google.firebase.Timestamp

enum class TransactionStatus {
    PENDING,    // En attente
    ACCEPTED,   // Acceptée
    IN_PROGRESS, // En cours
    COMPLETED,  // Complétée
    CANCELLED   // Annulée
}

data class Transaction(
    val id: String = "",
    val bookId: String = "",
    val bookTitle: String = "",
    val bookOwnerId: String = "",
    val requesterId: String = "",
    val requesterName: String = "",
    val ownerName: String = "",
    val status: TransactionStatus = TransactionStatus.PENDING,
    val createdAt: Timestamp = Timestamp.now(),
    val completedAt: Timestamp? = null
)
