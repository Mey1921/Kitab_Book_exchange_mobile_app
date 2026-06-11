package com.wonderfood.kitablastversion.features.userProfile

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.toObject
import com.google.firebase.storage.FirebaseStorage
import com.wonderfood.kitablastversion.features.booksmangement.Book
import com.wonderfood.kitablastversion.features.transaction.Transaction
import kotlinx.coroutines.tasks.await
import java.util.UUID

class UserProfileRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    suspend fun getUserProfile(userId: String): UserProfile? {
        return try {
            val document = firestore.collection("user").document(userId).get().await()
            if (document.exists()) {
                document.toObject<UserProfile>()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun updateUserProfile(profile: UserProfile): Boolean {
        return try {
            firestore.collection("user").document(profile.id).set(profile, com.google.firebase.firestore.SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun uploadProfileImage(imageUri: Uri): String? {
        return try {
            val userId = auth.currentUser?.uid ?: return null
            val ref = storage.reference.child("profile_images/$userId/${UUID.randomUUID()}")
            ref.putFile(imageUri).await()
            ref.downloadUrl.await().toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getUserBooks(userId: String): List<Book> {
        return try {
            // Query 1: ownerId is a String (New format)
            val stringQuery = firestore.collection("books")
                .whereEqualTo("ownerId", userId)
                .get()
            
            // Query 2: ownerId is a DocumentReference (Old format)
            val userRef = firestore.collection("user").document(userId)
            val refQuery = firestore.collection("books")
                .whereEqualTo("ownerId", userRef)
                .get()

            // Await both
            val stringSnapshot = stringQuery.await()
            val refSnapshot = refQuery.await()

            // Merge and map manually to ensure safety across mixed types
            (stringSnapshot.documents + refSnapshot.documents)
                .distinctBy { it.id }
                .mapNotNull { doc ->
                    try {
                        val rawOwner = doc.get("ownerId")
                        val ownerIdStr = when (rawOwner) {
                            is com.google.firebase.firestore.DocumentReference -> rawOwner.id
                            is String -> rawOwner
                            else -> ""
                        }
                        
                        Book(
                            id = doc.id, // Firestore ID
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            condition = doc.getString("condition") ?: "Good",
                            type = doc.getString("type") ?: "Exchange",
                            price = doc.getDouble("price") ?: 0.0,
                            ownerId = ownerIdStr,
                            wilaya = doc.getString("wilaya") ?: "",
                            communityId = doc.getString("communityId") ?: "",
                            isAvailable = doc.getBoolean("isAvailable") ?: true,
                            createdAt = doc.getTimestamp("createdAt")
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getUserTransactions(userId: String): List<Transaction> {
        return try {
            // Complex query might require index. implementing simple split queries or composite if index exists.
            // For now, let's fetch where requester is user, and where owner is user, and combine.
            // Or simplified: just requester for borrowed, owner for lending.
            
            // As per requirements: "Books currently involved in active transactions"
            // We want all transactions where user is involved.
            val asRequester = firestore.collection("transactions")
                .whereEqualTo("requesterId", userId)
                .get().await()
                .documents.mapNotNull { it.toObject<Transaction>() }
                
            val asOwner = firestore.collection("transactions")
                .whereEqualTo("bookOwnerId", userId)
                .get().await()
                .documents.mapNotNull { it.toObject<Transaction>() }
                
            (asRequester + asOwner).distinctBy { it.id }.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
