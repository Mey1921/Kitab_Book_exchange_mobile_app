package com.wonderfood.kitablastversion.features.booksmangement

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.wonderfood.kitablastversion.utils.AuthHelper
import com.wonderfood.kitablastversion.features.community.CommunityRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * ViewModel for Book Management
 * Manages book state and Firestore operations
 */
class BooksViewModel : ViewModel() {
    
    private val db = FirebaseFirestore.getInstance()
    private val communityRepository = CommunityRepository()
    
    var books by mutableStateOf<List<Book>>(emptyList())
        private set
    
    var filteredBooks by mutableStateOf<List<Book>>(emptyList())
        private set
    
    var currentBook by mutableStateOf<Book?>(null)
        private set
    
    var isLoading by mutableStateOf(false)
        private set
    
    var errorMessage by mutableStateOf<String?>(null)
        private set
    
    var successMessage by mutableStateOf<String?>(null)
        private set
    
    // Filter states
    var selectedType by mutableStateOf<String?>(null)
        private set
    
    var selectedWilaya by mutableStateOf<String?>(null)
        private set
    
    var selectedCommunityId by mutableStateOf<String?>(null)
        private set
    
    init {
        fetchBooks()
    }
    
    /**
     * Fetch all books from Firestore with real-time updates
     * Only fetches books owned by the current user
     */
    fun fetchBooks() {
        val currentUserId = AuthHelper.getUserId()
        
        if (currentUserId == null) {
            errorMessage = "You must be logged in to view your books"
            books = emptyList()
            applyFilters()
            return
        }
        
        val userRef = db.collection("user").document(currentUserId)
        
        db.collection("books")
            .whereEqualTo("ownerId", userRef)
            .whereEqualTo("isAvailable", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    errorMessage = "Failed to load books: ${error.message}"
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    books = snapshot.documents.mapNotNull { doc ->
                        try {
                            val rawOwner = doc.get("ownerId")
                            val ownerId = when (rawOwner) {
                                is DocumentReference -> rawOwner.id
                                is String -> rawOwner
                                else -> ""
                            }
                            
                            Book(
                                id = doc.id,
                                title = doc.getString("title") ?: "",
                                description = doc.getString("description") ?: "",
                                condition = doc.getString("condition") ?: "Good",
                                type = doc.getString("type") ?: "Exchange",
                                price = doc.getDouble("price") ?: 0.0,
                                ownerId = ownerId,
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
                    applyFilters()
                    
                    // Fetch owner names for display
                    fetchOwnerNames()
                    
                    // Filter books based on community access
                    filterBooksByCommunityAccess()
                }
            }
    }
    
    /**
     * Filter books based on community access
     * Removes books from private communities where user doesn't have access
     */
    private fun filterBooksByCommunityAccess() {
        viewModelScope.launch {
            val accessibleBooks = books.filter { book ->
                if (book.communityId.isBlank()) {
                    // Books without community are accessible to all
                    true
                } else {
                    // Check if user has access to the community
                    try {
                        communityRepository.hasAccessToCommunity(book.communityId)
                    } catch (e: Exception) {
                        false
                    }
                }
            }
            books = accessibleBooks
            applyFilters()
        }
    }
    
    /**
     * Fetch owner names and community names for all books
     */
    private fun fetchOwnerNames() {
        viewModelScope.launch {
            val updatedBooks = books.map { book ->
                var updatedBook = book
                
                // Fetch owner name
                if (book.ownerId.isNotEmpty()) {
                    try {
                        val userDoc = db.collection("user").document(book.ownerId).get().await()
                        val ownerName = userDoc.getString("username") ?: "Unknown"
                        updatedBook = updatedBook.copy(ownerName = ownerName)
                    } catch (e: Exception) {
                        updatedBook = updatedBook.copy(ownerName = "Unknown")
                    }
                }
                
                // Fetch community name
                if (book.communityId.isNotEmpty()) {
                    try {
                        val communityDoc = db.collection("communities").document(book.communityId).get().await()
                        val communityName = communityDoc.getString("name") ?: "Unknown Community"
                        updatedBook = updatedBook.copy(communityName = communityName)
                    } catch (e: Exception) {
                        updatedBook = updatedBook.copy(communityName = "Unknown Community")
                    }
                }
                
                updatedBook
            }
            books = updatedBooks
            applyFilters()
        }
    }
    
    /**
     * Apply filters to books list
     */
    private fun applyFilters() {
        filteredBooks = books.filter { book ->
            val typeMatch = selectedType == null || book.type == selectedType
            val wilayaMatch = selectedWilaya == null || book.wilaya == selectedWilaya
            val communityMatch = selectedCommunityId == null || book.communityId == selectedCommunityId
            
            typeMatch && wilayaMatch && communityMatch
        }
    }
    
    /**
     * Set type filter
     */
    fun setTypeFilter(type: String?) {
        selectedType = type
        applyFilters()
    }
    
    /**
     * Set wilaya filter
     */
    fun setWilayaFilter(wilaya: String?) {
        selectedWilaya = wilaya
        applyFilters()
    }
    
    /**
     * Set community filter
     */
    fun setCommunityFilter(communityId: String?) {
        selectedCommunityId = communityId
        applyFilters()
    }
    
    /**
     * Clear all filters
     */
    fun clearFilters() {
        selectedType = null
        selectedWilaya = null
        selectedCommunityId = null
        applyFilters()
    }
    
    /**
     * Fetch books for a specific community
     * Shows all available books in the community
     */
    fun fetchBooksForCommunity(communityId: String) {
        isLoading = true
        
        db.collection("books")
            .whereEqualTo("communityId", communityId)
            .whereEqualTo("isAvailable", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    errorMessage = "Failed to load books: ${error.message}"
                    isLoading = false
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    books = snapshot.documents.mapNotNull { doc ->
                        try {
                            val rawOwner = doc.get("ownerId")
                            val ownerId = when (rawOwner) {
                                is DocumentReference -> rawOwner.id
                                is String -> rawOwner
                                else -> ""
                            }
                            
                            Book(
                                id = doc.id,
                                title = doc.getString("title") ?: "",
                                description = doc.getString("description") ?: "",
                                condition = doc.getString("condition") ?: "Good",
                                type = doc.getString("type") ?: "Exchange",
                                price = doc.getDouble("price") ?: 0.0,
                                ownerId = ownerId,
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
                    applyFilters()
                    isLoading = false
                    
                    // Fetch owner names for display
                    fetchOwnerNames()
                }
            }
    }
    
    /**
     * Fetch a single book by ID
     */
    fun fetchBookById(bookId: String) {
        isLoading = true
        viewModelScope.launch {
            try {
                val doc = db.collection("books").document(bookId).get().await()
                if (doc.exists()) {
                    val rawOwner = doc.get("ownerId")
                    val ownerId = when (rawOwner) {
                        is DocumentReference -> rawOwner.id
                        is String -> rawOwner
                        else -> ""
                    }
                    
                    currentBook = Book(
                        id = doc.id,
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        condition = doc.getString("condition") ?: "Good",
                        type = doc.getString("type") ?: "Exchange",
                        price = doc.getDouble("price") ?: 0.0,
                        ownerId = ownerId,
                        wilaya = doc.getString("wilaya") ?: "",
                        communityId = doc.getString("communityId") ?: "",
                        isAvailable = doc.getBoolean("isAvailable") ?: true,
                        createdAt = doc.getTimestamp("createdAt")
                    )
                    
                    // Fetch owner name
                    if (ownerId.isNotEmpty()) {
                        try {
                            val userDoc = db.collection("user").document(ownerId).get().await()
                            val ownerName = userDoc.getString("username") ?: "Unknown"
                            currentBook = currentBook?.copy(ownerName = ownerName)
                        } catch (e: Exception) {
                            currentBook = currentBook?.copy(ownerName = "Unknown")
                        }
                    }
                } else {
                    errorMessage = "Book not found"
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load book: ${e.message}"
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
    
    /**
     * Add a new book to Firestore
     */
    fun addBook(
        title: String,
        description: String,
        condition: String,
        type: String,
        price: Double,
        wilaya: String,
        communityId: String,
        onSuccess: () -> Unit
    ) {
        val userId = AuthHelper.getUserId()
        if (userId == null) {
            errorMessage = "You must be logged in to add a book"
            android.util.Log.e("BooksViewModel", "User not logged in")
            return
        }
        
        android.util.Log.d("BooksViewModel", "Adding book: title=$title, userId=$userId")
        
        isLoading = true
        viewModelScope.launch {
            try {

                
                val bookData = hashMapOf(
                    "title" to title,
                    "description" to description,
                    "condition" to condition,
                    "type" to type,
                    "price" to price,
                    "ownerId" to userId,
                    "wilaya" to wilaya,
                    "communityId" to communityId,
                    "isAvailable" to true,
                    "createdAt" to Timestamp.now()
                )
                
                android.util.Log.d("BooksViewModel", "Attempting to save book to Firestore...")
                val docRef = db.collection("books").add(bookData).await()
                android.util.Log.d("BooksViewModel", "Book saved successfully with ID: ${docRef.id}")
                
                successMessage = "Book added successfully"
                errorMessage = null
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "Failed to add book: ${e.message}"
                android.util.Log.e("BooksViewModel", "Error adding book", e)
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
    
    /**
     * Update an existing book
     */
    fun updateBook(
        bookId: String,
        title: String,
        description: String,
        condition: String,
        type: String,
        price: Double,
        wilaya: String,
        communityId: String,
        onSuccess: () -> Unit
    ) {
        isLoading = true
        viewModelScope.launch {
            try {
                val bookData = hashMapOf(
                    "title" to title,
                    "description" to description,
                    "condition" to condition,
                    "type" to type,
                    "price" to price,
                    "wilaya" to wilaya,
                    "communityId" to communityId
                )
                
                db.collection("books").document(bookId).update(bookData as Map<String, Any>).await()
                successMessage = "Book updated successfully"
                errorMessage = null
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "Failed to update book: ${e.message}"
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
    
    /**
     * Delete a book
     */
    fun deleteBook(bookId: String, onSuccess: () -> Unit) {
        isLoading = true
        viewModelScope.launch {
            try {
                db.collection("books").document(bookId).delete().await()
                successMessage = "Book deleted successfully"
                errorMessage = null
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "Failed to delete book: ${e.message}"
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
    
    /**
     * Check if current user is the owner of a book
     */
    fun isCurrentUserOwner(book: Book): Boolean {
        val currentUserId = AuthHelper.getUserId()
        return currentUserId != null && book.ownerId == currentUserId
    }
    
    /**
     * Clear messages
     */
    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }
}
