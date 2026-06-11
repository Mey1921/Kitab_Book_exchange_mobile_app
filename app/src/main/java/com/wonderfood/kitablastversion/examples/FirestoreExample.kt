package com.wonderfood.kitablastversion.examples

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.utils.FirestoreHelper
import kotlinx.coroutines.launch

/**
 * Example data class for a Book
 */
data class Book(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val isbn: String = "",
    val condition: String = "",
    val ownerId: String = "",
    val imageUrl: String = "",
    val isAvailable: Boolean = true
)

/**
 * Example ViewModel showing how to use Firestore
 */
class BookViewModel : ViewModel() {
    
    // Example: Add a book
    fun addBook(book: Book) {
        viewModelScope.launch {
            val documentId = FirestoreHelper.addDocument("books", book)
            if (documentId != null) {
                println("Book added with ID: $documentId")
            } else {
                println("Failed to add book")
            }
        }
    }
    
    // Example: Get all books
    fun getAllBooks(onSuccess: (List<Book>) -> Unit) {
        viewModelScope.launch {
            val books = FirestoreHelper.getAllDocuments("books", Book::class.java)
            onSuccess(books)
        }
    }
    
    // Example: Get a specific book
    fun getBook(bookId: String, onSuccess: (Book?) -> Unit) {
        viewModelScope.launch {
            val book = FirestoreHelper.getDocument("books", bookId, Book::class.java)
            onSuccess(book)
        }
    }
    
    // Example: Update a book
    fun updateBook(bookId: String, updates: Map<String, Any>) {
        viewModelScope.launch {
            val success = FirestoreHelper.updateDocument("books", bookId, updates)
            if (success) {
                println("Book updated successfully")
            } else {
                println("Failed to update book")
            }
        }
    }
    
    // Example: Delete a book
    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            val success = FirestoreHelper.deleteDocument("books", bookId)
            if (success) {
                println("Book deleted successfully")
            } else {
                println("Failed to delete book")
            }
        }
    }
    
    // Example: Query books by availability
    fun getAvailableBooks(onSuccess: (List<Book>) -> Unit) {
        viewModelScope.launch {
            val books = FirestoreHelper.queryDocuments(
                collection = "books",
                field = "isAvailable",
                value = true,
                clazz = Book::class.java
            )
            onSuccess(books)
        }
    }
}

/**
 * Example Composable showing how to use the ViewModel
 */
@Composable
fun BookListExample(viewModel: BookViewModel = viewModel()) {
    var books by remember { mutableStateOf<List<Book>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        viewModel.getAllBooks { fetchedBooks ->
            books = fetchedBooks
        }
    }
    
    // Example: Add a new book
    // viewModel.addBook(Book(
    //     title = "Clean Code",
    //     author = "Robert C. Martin",
    //     isbn = "9780132350884",
    //     condition = "Good",
    //     ownerId = "user123"
    // ))
}
