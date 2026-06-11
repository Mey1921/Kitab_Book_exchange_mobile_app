package com.wonderfood.kitablastversion.features.authentification

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wonderfood.kitablastversion.utils.AuthHelper
import kotlinx.coroutines.launch

/**
 * ViewModel for Authentication
 * Manages authentication state and operations
 */
class AuthViewModel : ViewModel() {
    
    var isLoggedIn by mutableStateOf(AuthHelper.isUserLoggedIn())
        private set
    
    var currentUserEmail by mutableStateOf(AuthHelper.getUserEmail())
        private set
    
    var currentUserName by mutableStateOf(AuthHelper.getUserDisplayName())
        private set

    var currentUserId by mutableStateOf(AuthHelper.getUserId())
        private set
    
    var errorMessage by mutableStateOf<String?>(null)
        private set
    
    var successMessage by mutableStateOf<String?>(null)
        private set
    
    var isLoading by mutableStateOf(false)
        private set
    
    fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }
    
    fun signUp(email: String, password: String, displayName: String) {
        if (displayName.isBlank()) {
            errorMessage = "Please enter your name"
            return
        }
        if (!isValidEmail(email)) {
            errorMessage = "Please enter a valid email address"
            return
        }
        if (!isValidPassword(password)) {
            errorMessage = "Password must be at least 6 characters"
            return
        }
        
        isLoading = true
        viewModelScope.launch {
            val (user, error) = AuthHelper.signUpWithEmail(email, password, displayName)
            isLoading = false
            
            if (user != null) {
                isLoggedIn = true
                isLoggedIn = true
                currentUserEmail = user.email
                currentUserName = user.displayName
                currentUserId = user.uid
                successMessage = "Welcome to Kitab, ${user.displayName}!"
                errorMessage = null
                
                // Save user to Firestore for messaging/friend discovery
                saveUserToFirestore(user.uid, user.email ?: "", user.displayName ?: "")
            } else {
                errorMessage = error ?: "Sign up failed"
            }
        }
    }

    private fun saveUserToFirestore(userId: String, email: String, displayName: String) {
        val userMap = hashMapOf(
            "id" to userId,
            "email" to email,
            "username" to displayName, // Schema uses 'username'
            "profileImgUrl" to (AuthHelper.getCurrentUser()?.photoUrl?.toString() ?: ""),
            "createdAt" to com.google.firebase.Timestamp.now()
            // We don't overwrite School, wilaya, communities etc.
        )
        
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("user")
            .document(userId)
            .set(userMap, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {
                successMessage = "Chat profile synced!"
            }
            .addOnFailureListener { e ->
                // Log error but don't stop the flow
                errorMessage = "Failed to sync chat profile: ${e.message}"
                e.printStackTrace()
            }
    }
    
    fun syncCurrentProfileToFirestore() {
        val user = AuthHelper.getCurrentUser() ?: return
        saveUserToFirestore(user.uid, user.email ?: "", user.displayName ?: "")
    }
    
    fun signIn(email: String, password: String) {
        if (!isValidEmail(email)) {
            errorMessage = "Please enter a valid email address"
            return
        }
        if (password.isBlank()) {
            errorMessage = "Please enter your password"
            return
        }
        
        isLoading = true
        viewModelScope.launch {
            val (user, error) = AuthHelper.signInWithEmail(email, password)
            isLoading = false
            
            if (user != null) {
                isLoggedIn = true
                isLoggedIn = true
                currentUserEmail = user.email
                currentUserName = user.displayName
                currentUserId = user.uid
                successMessage = "Welcome back!"
                errorMessage = null
            } else {
                errorMessage = error ?: "Invalid email or password"
            }
        }
    }
    
    fun signOut() {
        AuthHelper.signOut()
        isLoggedIn = false
        isLoggedIn = false
        currentUserEmail = null
        currentUserName = null
        currentUserId = null
        successMessage = "Signed out successfully"
        errorMessage = null
    }
    
    fun resetPassword(email: String) {
        if (!isValidEmail(email)) {
            errorMessage = "Please enter a valid email address"
            return
        }
        
        isLoading = true
        viewModelScope.launch {
            val success = AuthHelper.sendPasswordResetEmail(email)
            isLoading = false
            
            if (success) {
                successMessage = "Password reset email sent to $email"
                errorMessage = null
            } else {
                errorMessage = "Failed to send reset email"
            }
        }
    }
    
    fun updateProfile(displayName: String) {
        if (displayName.isBlank()) {
            errorMessage = "Name cannot be empty"
            return
        }
        
        isLoading = true
        viewModelScope.launch {
            val success = AuthHelper.updateUserProfile(displayName)
            isLoading = false
            
            if (success) {
                currentUserName = displayName
                successMessage = "Profile updated successfully"
                errorMessage = null
            } else {
                errorMessage = "Failed to update profile"
            }
        }
    }
    
    fun changePassword(newPassword: String) {
        if (!isValidPassword(newPassword)) {
            errorMessage = "Password must be at least 6 characters"
            return
        }
        
        isLoading = true
        viewModelScope.launch {
            val success = AuthHelper.updatePassword(newPassword)
            isLoading = false
            
            if (success) {
                successMessage = "Password changed successfully"
                errorMessage = null
            } else {
                errorMessage = "Failed to change password. You may need to re-login."
            }
        }
    }
    
    fun sendVerificationEmail() {
        isLoading = true
        viewModelScope.launch {
            val success = AuthHelper.sendEmailVerification()
            isLoading = false
            
            if (success) {
                successMessage = "Verification email sent!"
                errorMessage = null
            } else {
                errorMessage = "Failed to send verification email"
            }
        }
    }
    
    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }
}
