package com.wonderfood.kitablastversion.features.community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class CommunityViewModel : ViewModel() {
    private val repository = CommunityRepository()
    
    var communities by mutableStateOf<List<Community>>(emptyList())
        private set
    
    var selectedCommunity by mutableStateOf<Community?>(null)
        private set
    
    var isLoading by mutableStateOf(false)
        private set
    
    var errorMessage by mutableStateOf<String?>(null)
        private set
    
    var successMessage by mutableStateOf<String?>(null)
        private set
    
    init {
        loadCommunities()
    }
    
    private fun loadCommunities() {
        viewModelScope.launch {
            repository.getAllCommunities().collect { list ->
                communities = list
            }
        }
    }
    
    fun loadCommunity(communityId: String) {
        viewModelScope.launch {
            isLoading = true
            selectedCommunity = repository.getCommunity(communityId)
            isLoading = false
        }
    }
    
    fun createCommunity(name: String, description: String, type: CommunityType, allowedEmailDomain: String? = null) {
        if (name.isBlank()) {
            errorMessage = "Community name is required"
            return
        }
        
        if (type == CommunityType.PRIVATE && allowedEmailDomain.isNullOrBlank()) {
            errorMessage = "Email domain is required for private communities"
            return
        }
        
        viewModelScope.launch {
            isLoading = true
            val result = repository.createCommunity(name, description, type, allowedEmailDomain)
            isLoading = false
            
            result.onSuccess {
                successMessage = "Community created successfully!"
                errorMessage = null
            }.onFailure {
                errorMessage = it.message ?: "Failed to create community"
                successMessage = null
            }
        }
    }
    
    fun joinCommunity(communityId: String) {
        viewModelScope.launch {
            isLoading = true
            val result = repository.joinCommunity(communityId)
            isLoading = false
            
            result.onSuccess {
                successMessage = "Joined community!"
                errorMessage = null
                loadCommunity(communityId)
            }.onFailure {
                errorMessage = it.message ?: "Failed to join community"
                successMessage = null
            }
        }
    }
    
    fun leaveCommunity(communityId: String) {
        viewModelScope.launch {
            isLoading = true
            val result = repository.leaveCommunity(communityId)
            isLoading = false
            
            result.onSuccess {
                successMessage = "Left community"
                errorMessage = null
                loadCommunity(communityId)
            }.onFailure {
                errorMessage = it.message ?: "Failed to leave community"
                successMessage = null
            }
        }
    }
    
    fun isMember(community: Community): Boolean {
        return repository.isMember(community)
    }
    
    fun isAdmin(community: Community): Boolean {
        return repository.isAdmin(community)
    }
    
    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }
}
