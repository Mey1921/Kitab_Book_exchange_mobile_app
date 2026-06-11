package com.wonderfood.kitablastversion.features.transactions.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.features.transactions.model.TransactionStatus
import com.wonderfood.kitablastversion.features.transactions.viewmodel.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailsScreen(
    currentUserId: String, // To determine if viewer is owner or requester
    onBack: () -> Unit,
    viewModel: TransactionViewModel = viewModel()
) {
    val transaction = viewModel.selectedTransaction

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaction Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (transaction == null) {
            Text("Transaction not found", modifier = Modifier.padding(padding))
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                Text(text = "Book: ${transaction.bookTitle}", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Status: ${transaction.status}", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Requester: ${transaction.requesterName}")
                Spacer(modifier = Modifier.height(24.dp))

                // Actions for Owner
                if (currentUserId == transaction.ownerId) {
                    Text("Actions:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    when (transaction.status) {
                        TransactionStatus.PENDING -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { viewModel.updateTransactionStatus(transaction, TransactionStatus.ACCEPTED) }) {
                                    Text("Accept")
                                }
                                OutlinedButton(onClick = { viewModel.updateTransactionStatus(transaction, TransactionStatus.REFUSED) }) {
                                    Text("Refuse")
                                }
                            }
                        }
                        TransactionStatus.ACCEPTED -> {
                            Button(onClick = { viewModel.updateTransactionStatus(transaction, TransactionStatus.IN_PROGRESS) }) {
                                Text("Mark In Progress")
                            }
                        }
                        TransactionStatus.IN_PROGRESS -> {
                            Button(onClick = { viewModel.updateTransactionStatus(transaction, TransactionStatus.COMPLETED) }) {
                                Text("Complete Transaction")
                            }
                        }
                        else -> {
                            Text("No further actions available.")
                        }
                    }
                } else {
                    Text("You are waiting for the owner's response.")
                }
                
                if (viewModel.isLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator()
                }
            }
        }
    }
}
