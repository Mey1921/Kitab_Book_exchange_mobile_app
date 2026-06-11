package com.wonderfood.kitablastversion.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

/**
 * Helper class for Firebase Authentication operations
 * Provides easy-to-use methods for user authentication
 */
object AuthHelper {
    private val auth = FirebaseAuth.getInstance()
    
    /**
     * Get currently logged in user
     * @return FirebaseUser if logged in, null otherwise
     */
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }
    
    /**
     * Check if user is logged in
     * @return true if user is authenticated, false otherwise
     */
    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }
    
    /**
     * Sign up with email and password
     * @param email User's email
     * @param password User's password
     * @param displayName Optional display name
     * @return Pair of FirebaseUser and error message (user is null if failed)
     */
    suspend fun signUpWithEmail(email: String, password: String, displayName: String? = null): Pair<FirebaseUser?, String?> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user
            
            // Update display name if provided
            if (user != null && !displayName.isNullOrEmpty()) {
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(displayName)
                    .build()
                user.updateProfile(profileUpdates).await()
            }
            
            Pair(user, null)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(null, e.localizedMessage ?: "Sign up failed")
        }
    }
    
    /**
     * Sign in with email and password
     * @param email User's email
     * @param password User's password
     * @return Pair of FirebaseUser and error message (user is null if failed)
     */
    suspend fun signInWithEmail(email: String, password: String): Pair<FirebaseUser?, String?> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Pair(result.user, null)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(null, e.localizedMessage ?: "Sign in failed")
        }
    }
    
    /**
     * Sign out current user
     */
    fun signOut() {
        auth.signOut()
    }
    
    /**
     * Send password reset email
     * @param email User's email
     * @return true on success, false on failure
     */
    suspend fun sendPasswordResetEmail(email: String): Boolean {
        return try {
            auth.sendPasswordResetEmail(email).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Update user profile
     * @param displayName New display name
     * @param photoUrl New photo URL (optional)
     * @return true on success, false on failure
     */
    suspend fun updateUserProfile(displayName: String? = null, photoUrl: String? = null): Boolean {
        return try {
            val user = auth.currentUser ?: return false
            val profileUpdates = UserProfileChangeRequest.Builder().apply {
                if (displayName != null) setDisplayName(displayName)
                if (photoUrl != null) setPhotoUri(android.net.Uri.parse(photoUrl))
            }.build()
            
            user.updateProfile(profileUpdates).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Update user email
     * @param newEmail New email address
     * @return true on success, false on failure
     */
    suspend fun updateEmail(newEmail: String): Boolean {
        return try {
            val user = auth.currentUser ?: return false
            user.updateEmail(newEmail).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Update user password
     * @param newPassword New password
     * @return true on success, false on failure
     */
    suspend fun updatePassword(newPassword: String): Boolean {
        return try {
            val user = auth.currentUser ?: return false
            user.updatePassword(newPassword).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Delete current user account
     * @return true on success, false on failure
     */
    suspend fun deleteAccount(): Boolean {
        return try {
            val user = auth.currentUser ?: return false
            user.delete().await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Send email verification
     * @return true on success, false on failure
     */
    suspend fun sendEmailVerification(): Boolean {
        return try {
            val user = auth.currentUser ?: return false
            user.sendEmailVerification().await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Check if current user's email is verified
     * @return true if verified, false otherwise
     */
    fun isEmailVerified(): Boolean {
        return auth.currentUser?.isEmailVerified ?: false
    }
    
    /**
     * Get user ID
     * @return User ID if logged in, null otherwise
     */
    fun getUserId(): String? {
        return auth.currentUser?.uid
    }
    
    /**
     * Get user email
     * @return User email if logged in, null otherwise
     */
    fun getUserEmail(): String? {
        return auth.currentUser?.email
    }
    
    /**
     * Get user display name
     * @return User display name if set, null otherwise
     */
    fun getUserDisplayName(): String? {
        return auth.currentUser?.displayName
    }
}
