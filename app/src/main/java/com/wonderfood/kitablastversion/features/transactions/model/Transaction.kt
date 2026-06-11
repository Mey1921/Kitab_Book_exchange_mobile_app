package com.wonderfood.kitablastversion.features.transactions.model

import com.google.firebase.Timestamp

data class Transaction(
    val id: String = "",
    val bookId: String = "",
    val bookTitle: String = "", // Denormalized for simpler display
    val requesterId: String = "",
    val requesterName: String = "", // Denormalized for simpler display
    val ownerId: String = "",
    val status: TransactionStatus = TransactionStatus.PENDING,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)
