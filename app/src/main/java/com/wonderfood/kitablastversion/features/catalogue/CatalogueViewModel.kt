package com.wonderfood.kitablastversion.features.catalogue

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.wonderfood.kitablastversion.features.booksmangement.Book
import com.wonderfood.kitablastversion.features.community.Community
import com.wonderfood.kitablastversion.features.community.CommunityRepository
import com.wonderfood.kitablastversion.features.community.CommunityType
import com.wonderfood.kitablastversion.utils.AuthHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class CatalogueViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val communityRepository = CommunityRepository()
    private var searchJob: Job? = null

    var searchQuery by mutableStateOf("")
        private set

    var searchResults by mutableStateOf<List<Book>>(emptyList())
        private set

    var myCommunities by mutableStateOf<List<Community>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSearching by mutableStateOf(false)
        private set

    init {
        fetchMyCommunities()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        searchJob?.cancel()
        if (query.isBlank()) {
            searchResults = emptyList()
            isSearching = false
        } else {
            isSearching = true
            searchJob = viewModelScope.launch {
                delay(300) // Debounce
                searchBooks(query)
            }
        }
    }

    private suspend fun searchBooks(query: String) {
        isLoading = true
        try {
            val snapshot = db.collection("books")
                .whereEqualTo("isAvailable", true)
                .get()
                .await()

            val initialResults = snapshot.documents.mapNotNull { doc ->
                val title = doc.getString("title") ?: ""
                if (title.contains(query, ignoreCase = true)) {
                    val rawOwner = doc.get("ownerId")
                    val ownerId = when (rawOwner) {
                        is DocumentReference -> rawOwner.id
                        is String -> rawOwner
                        else -> ""
                    }
                    
                    Book(
                        id = doc.id,
                        title = title,
                        description = doc.getString("description") ?: "",
                        condition = doc.getString("condition") ?: "Good",
                        type = doc.getString("type") ?: "Exchange",
                        price = doc.getDouble("price") ?: 0.0,
                        ownerId = ownerId,
                        wilaya = doc.getString("wilaya") ?: "",
                        communityId = doc.getString("communityId") ?: "",
                        isAvailable = true
                    )
                } else null
            }

            // Fetch extra info and filter sequential to avoid suspension issues in map
            val processedResults = mutableListOf<Book>()
            val communityAccessCache = mutableMapOf<String, Boolean>()

            for (book in initialResults) {
                var updatedBook = book
                
                // Fetch owner name
                if (book.ownerId.isNotEmpty()) {
                    try {
                        val userDoc = db.collection("user").document(book.ownerId).get().await()
                        updatedBook = updatedBook.copy(ownerName = userDoc.getString("username") ?: "Unknown")
                    } catch (e: Exception) {
                        updatedBook = updatedBook.copy(ownerName = "Unknown")
                    }
                }

                // Fetch community name
                if (book.communityId.isNotEmpty()) {
                    try {
                        val communityDoc = db.collection("communities").document(book.communityId).get().await()
                        updatedBook = updatedBook.copy(communityName = communityDoc.getString("name") ?: "Unknown Community")
                    } catch (e: Exception) {
                        updatedBook = updatedBook.copy(communityName = "Unknown Community")
                    }
                }

                // Check access
                val hasAccess = if (book.communityId.isEmpty()) {
                    true
                } else {
                    communityAccessCache.getOrPut(book.communityId) {
                        communityRepository.hasAccessToCommunity(book.communityId)
                    }
                }

                if (hasAccess) {
                    processedResults.add(updatedBook)
                }
            }
            
            searchResults = processedResults
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoading = false
        }
    }

    fun fetchMyCommunities() {
        val userId = AuthHelper.getUserId() ?: return
        isLoading = true
        viewModelScope.launch {
            try {
                // Listen to all communities and filter by membership
                communityRepository.getAllCommunities().collect { communities ->
                    myCommunities = communities.filter { it.memberIds.contains(userId) }
                    isLoading = false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                isLoading = false
            }
        }
    }
}
