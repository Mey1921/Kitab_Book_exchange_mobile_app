package com.wonderfood.kitablastversion.features.userProfile

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wonderfood.kitablastversion.features.booksmangement.Book
import com.wonderfood.kitablastversion.features.chat.ChatRepository
import com.wonderfood.kitablastversion.features.chat.Conversation
import com.wonderfood.kitablastversion.features.transaction.Transaction
import com.wonderfood.kitablastversion.utils.AuthHelper
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class UserProfileState(
    val userProfile: UserProfile = UserProfile(),
    val myBooks: List<Book> = emptyList(),
    val myTransactions: List<Transaction> = emptyList(),
    val myConversations: List<Conversation> = emptyList(),
    val searchAddressHost: String = "", // For caching reverse geocoding result if needed
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null
)

class UserProfileViewModel : ViewModel() {
    private val repository = UserProfileRepository()
    private val chatRepository = ChatRepository()
    
    var state by mutableStateOf(UserProfileState())
        private set

    init {
        loadData()
    }

    fun loadData() {
        val userId = AuthHelper.getUserId() ?: return
        state = state.copy(isLoading = true)
        
        viewModelScope.launch {
            // Load Profile
            var profile = repository.getUserProfile(userId)
            if (profile == null) {
                // Initialize default profile from Auth
                val user = AuthHelper.getCurrentUser()
                profile = UserProfile(
                    id = userId,
                    email = user?.email ?: "",
                    displayName = user?.displayName ?: "",
                    profileImageUrl = user?.photoUrl?.toString() ?: ""
                )
                // Save it so it exists
                repository.updateUserProfile(profile)
            }
            
            // Load Books
            val books = repository.getUserBooks(userId)
            
            // Load Transactions
            val transactions = repository.getUserTransactions(userId)
            
            state = state.copy(
                userProfile = profile ?: UserProfile(),
                myBooks = books,
                myTransactions = transactions,
                isLoading = false
            )
            
            // Load Chats (Flow)
            chatRepository.getConversations()
                .onEach { conversations ->
                    state = state.copy(myConversations = conversations)
                }
                .catch { e ->
                    state = state.copy(error = "Failed to load chats: ${e.message}")
                }
                .launchIn(this)
        }
    }

    fun refresh() {
        loadData()
    }

    fun updateProfile(displayName: String, bio: String) {
        val currentProfile = state.userProfile
        val updatedProfile = currentProfile.copy(
            displayName = displayName,
            bio = bio
        )
        
        state = state.copy(isLoading = true)
        viewModelScope.launch {
            val success = repository.updateUserProfile(updatedProfile)
            if (success) {
                state = state.copy(
                    userProfile = updatedProfile,
                    isLoading = false,
                    success = "Profile updated successfully"
                )
                // Also update Auth profile
                AuthHelper.updateUserProfile(displayName = displayName)
            } else {
                state = state.copy(isLoading = false, error = "Failed to update profile")
            }
        }
    }

    fun updateLocation(address: String) {
        val currentProfile = state.userProfile
        val updatedProfile = currentProfile.copy(
            address = address
        )
        
        viewModelScope.launch {
            val success = repository.updateUserProfile(updatedProfile)
            if (success) {
                state = state.copy(userProfile = updatedProfile)
            }
        }
    }

    fun uploadProfileImage(uri: Uri) {
        state = state.copy(isLoading = true)
        viewModelScope.launch {
            val downloadUrl = repository.uploadProfileImage(uri)
            if (downloadUrl != null) {
                val updatedProfile = state.userProfile.copy(profileImageUrl = downloadUrl)
                repository.updateUserProfile(updatedProfile)
                AuthHelper.updateUserProfile(photoUrl = downloadUrl)
                
                state = state.copy(
                    isLoading = false, 
                    userProfile = updatedProfile,
                    success = "Photo updated"
                )
            } else {
                state = state.copy(isLoading = false, error = "Failed to upload image")
            }
        }
    }
    
    fun clearMessages() {
        state = state.copy(error = null, success = null)
    }
}
