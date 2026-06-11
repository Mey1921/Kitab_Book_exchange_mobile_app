package com.wonderfood.kitablastversion.features.booksmangement

import com.google.firebase.Timestamp

/**
 * Data class representing a Book in the Kitab app
 * Matches the Firestore /books collection schema
 */
data class Book(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val condition: String = "Good", // New | Good | Used
    val type: String = "Exchange", // Exchange | Sale | Donation
    val price: Double = 0.0,
    val ownerId: String = "", // User ID (will be stored as Firestore reference)
    val ownerName: String = "", // For display purposes (not in Firestore)
    val wilaya: String = "",
    val communityId: String = "",
    val communityName: String = "", // For display purposes (not in Firestore)
    val isAvailable: Boolean = true,
    val createdAt: Timestamp? = null
)
