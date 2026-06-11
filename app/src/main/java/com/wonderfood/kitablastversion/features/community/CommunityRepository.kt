package com.wonderfood.kitablastversion.features.community

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.wonderfood.kitablastversion.utils.AuthHelper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CommunityRepository {
    private val db = FirebaseFirestore.getInstance()
    private val currentUserId: String? get() = AuthHelper.getCurrentUser()?.uid
    private val currentUserEmail: String? get() = AuthHelper.getCurrentUser()?.email

    /**
     * Check if user's email domain matches the required domain
     * Extracts domain from email and compares exactly
     */
    private fun hasMatchingEmailDomain(requiredDomain: String?): Boolean {
        if (requiredDomain == null) return true // No domain requirement
        val userEmail = currentUserEmail ?: return false
        
        // Extract domain from email (everything after @)
        val emailDomain = userEmail.substringAfterLast("@", "")
        if (emailDomain.isEmpty()) return false
        
        // Compare domains exactly (case-insensitive)
        return emailDomain.equals(requiredDomain, ignoreCase = true)
    }

    /**
     * Get all communities
     * For PRIVATE communities, only returns those matching user's email domain
     */
    fun getAllCommunities(): Flow<List<Community>> = callbackFlow {
        val listener = db.collection("communities")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                
                val communities = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val type = CommunityType.valueOf(doc.getString("type") ?: "PUBLIC")
                        val allowedDomain = doc.getString("allowedEmailDomain")
                        
                        // Filter PRIVATE communities by email domain
                        if (type == CommunityType.PRIVATE && !hasMatchingEmailDomain(allowedDomain)) {
                            return@mapNotNull null
                        }
                        
                        Community(
                            id = doc.id,
                            name = doc.getString("name") ?: "",
                            description = doc.getString("description") ?: "",
                            type = type,
                            adminId = doc.getString("adminId") ?: "",
                            memberIds = doc.get("memberIds") as? List<String> ?: emptyList(),
                            allowedEmailDomain = allowedDomain,
                            createdAt = doc.getTimestamp("createdAt") ?: Timestamp.now()
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                
                trySend(communities)
            }
        
        awaitClose { listener.remove() }
    }

    /**
     * Get a specific community
     * Returns null if user doesn't have access to PRIVATE community
     */
    suspend fun getCommunity(communityId: String): Community? {
        return try {
            val doc = db.collection("communities").document(communityId).get().await()
            if (doc.exists()) {
                val type = CommunityType.valueOf(doc.getString("type") ?: "PUBLIC")
                val allowedDomain = doc.getString("allowedEmailDomain")
                
                // Check access for PRIVATE communities
                if (type == CommunityType.PRIVATE && !hasMatchingEmailDomain(allowedDomain)) {
                    return null
                }
                
                Community(
                    id = doc.id,
                    name = doc.getString("name") ?: "",
                    description = doc.getString("description") ?: "",
                    type = type,
                    adminId = doc.getString("adminId") ?: "",
                    memberIds = doc.get("memberIds") as? List<String> ?: emptyList(),
                    allowedEmailDomain = allowedDomain,
                    createdAt = doc.getTimestamp("createdAt") ?: Timestamp.now()
                )
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Create a new community
     * For PRIVATE communities, validates user's email matches the required domain
     */
    suspend fun createCommunity(
        name: String,
        description: String,
        type: CommunityType,
        allowedEmailDomain: String? = null
    ): Result<String> {
        return try {
            val userId = currentUserId ?: return Result.failure(Exception("Not logged in"))
            
            // Validate email domain for PRIVATE communities
            if (type == CommunityType.PRIVATE) {
                if (allowedEmailDomain.isNullOrBlank()) {
                    return Result.failure(Exception("Email domain is required for private communities"))
                }
                if (!hasMatchingEmailDomain(allowedEmailDomain)) {
                    return Result.failure(Exception("Your email domain doesn't match the required domain: $allowedEmailDomain"))
                }
            }
            
            val communityData = hashMapOf(
                "name" to name,
                "description" to description,
                "type" to type.name,
                "adminId" to userId,
                "memberIds" to listOf(userId),
                "createdAt" to Timestamp.now()
            )
            
            // Add domain for PRIVATE communities
            if (type == CommunityType.PRIVATE && allowedEmailDomain != null) {
                communityData["allowedEmailDomain"] = allowedEmailDomain
            }
            
            val docRef = db.collection("communities").add(communityData).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Join a community
     * For PRIVATE communities, validates user's email matches the required domain
     */
    suspend fun joinCommunity(communityId: String): Result<Unit> {
        return try {
            val userId = currentUserId ?: return Result.failure(Exception("Not logged in"))
            
            // Fetch community to check domain
            val community = getCommunity(communityId)
                ?: return Result.failure(Exception("Community not found or access denied"))
            
            // Validate email domain for PRIVATE communities
            if (community.type == CommunityType.PRIVATE && !hasMatchingEmailDomain(community.allowedEmailDomain)) {
                return Result.failure(Exception("Your email domain doesn't match the required domain for this private community"))
            }
            
            db.collection("communities").document(communityId)
                .update("memberIds", com.google.firebase.firestore.FieldValue.arrayUnion(userId))
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Leave a community
     */
    suspend fun leaveCommunity(communityId: String): Result<Unit> {
        return try {
            val userId = currentUserId ?: return Result.failure(Exception("Not logged in"))
            
            db.collection("communities").document(communityId)
                .update("memberIds", com.google.firebase.firestore.FieldValue.arrayRemove(userId))
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Check if current user is member
     */
    fun isMember(community: Community): Boolean {
        return currentUserId?.let { community.memberIds.contains(it) } ?: false
    }

    /**
     * Check if current user is admin
     */
    fun isAdmin(community: Community): Boolean {
        return currentUserId == community.adminId
    }
    
    /**
     * Check if user has access to a community (for filtering books)
     * Returns true if community is PUBLIC or if user's email domain matches for PRIVATE communities
     */
    suspend fun hasAccessToCommunity(communityId: String): Boolean {
        val community = db.collection("communities").document(communityId).get().await()
        if (!community.exists()) return false
        
        val type = CommunityType.valueOf(community.getString("type") ?: "PUBLIC")
        if (type == CommunityType.PUBLIC) return true
        
        val allowedDomain = community.getString("allowedEmailDomain")
        return hasMatchingEmailDomain(allowedDomain)
    }
}
