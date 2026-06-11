package com.wonderfood.kitablastversion.features.transactions.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.features.transactions.model.Transaction
import com.wonderfood.kitablastversion.features.transactions.viewmodel.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerRequestsScreen(
    ownerId: String,
    onBack: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    viewModel: TransactionViewModel = viewModel()
) {
    LaunchedEffect(ownerId) {
        viewModel.loadOwnerTransactions(ownerId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Incoming Requests") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(modifier = Modifier.fillMaxSize().wrapContentSize())
            } else if (viewModel.ownerTransactions.isEmpty()) {
                Text(
                    text = "No requests found.",
                    modifier = Modifier.fillMaxSize().wrapContentSize()
                )
            } else {
                LazyColumn {
                    items(viewModel.ownerTransactions) { transaction ->
                        TransactionItem(
                            transaction = transaction,
                            onClick = { onTransactionClick(transaction) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionItem(
    transaction: Transaction,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Book: ${transaction.bookTitle}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "From: ${transaction.requesterName}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Status: ${transaction.status}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
