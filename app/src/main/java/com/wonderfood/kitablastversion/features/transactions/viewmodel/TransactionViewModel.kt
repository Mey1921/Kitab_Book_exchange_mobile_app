package com.wonderfood.kitablastversion.features.transactions.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wonderfood.kitablastversion.features.transactions.model.Transaction
import com.wonderfood.kitablastversion.features.transactions.model.TransactionStatus
import com.wonderfood.kitablastversion.features.transactions.repository.TransactionRepository
import kotlinx.coroutines.launch
import java.util.UUID

class TransactionViewModel(
    private val repository: TransactionRepository = TransactionRepository()
) : ViewModel() {

    var userTransactions by mutableStateOf<List<Transaction>>(emptyList())
        private set

    var ownerTransactions by mutableStateOf<List<Transaction>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set
    
    // For storing the selected transaction details
    var selectedTransaction by mutableStateOf<Transaction?>(null)
        private set

    fun requestBook(
        bookId: String,
        bookTitle: String,
        requesterId: String,
        requesterName: String, // Ideally, fetch this from profile but passed for simplicity
        ownerId: String,
        ownerName: String, // Added ownerName
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val newTransaction = Transaction(
                    id = UUID.randomUUID().toString(),
                    bookId = bookId,
                    bookTitle = bookTitle,
                    requesterId = requesterId,
                    requesterName = requesterName,
                    ownerId = ownerId,
                    status = TransactionStatus.PENDING
                )
                repository.createTransaction(newTransaction)
                
                // Create chat automatically
                repository.createChatForTransaction(requesterId, ownerId, requesterName, ownerName)
                
                onSuccess()
            } catch (e: Exception) {
                android.util.Log.e("TransactionVM", "Error creating transaction", e)
                errorMessage = "Failed to request book: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun loadUserTransactions(userId: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                userTransactions = repository.getTransactionsForUser(userId)
            } catch (e: Exception) {
                errorMessage = "Failed to load user transactions: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun loadOwnerTransactions(ownerId: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                ownerTransactions = repository.getTransactionsForOwner(ownerId)
            } catch (e: Exception) {
                errorMessage = "Failed to load requests: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun updateTransactionStatus(transaction: Transaction, newStatus: TransactionStatus, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                repository.updateTransactionStatus(transaction.id, newStatus)
                // Reflect change locally immediately to avoid full reload delay
                updateLocalStatus(transaction.id, newStatus)
                onComplete()
            } catch (e: Exception) {
                errorMessage = "Failed to update status: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    fun selectTransaction(transaction: Transaction) {
        selectedTransaction = transaction
    }
    
    fun clearSelection() {
        selectedTransaction = null
    }

    private fun updateLocalStatus(transactionId: String, newStatus: TransactionStatus) {
         userTransactions = userTransactions.map {
             if (it.id == transactionId) it.copy(status = newStatus) else it
         }
         ownerTransactions = ownerTransactions.map {
             if (it.id == transactionId) it.copy(status = newStatus) else it
         }
         if (selectedTransaction?.id == transactionId) {
             selectedTransaction = selectedTransaction?.copy(status = newStatus)
         }
    }
}
