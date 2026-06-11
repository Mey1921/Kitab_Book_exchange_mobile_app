package com.wonderfood.kitablastversion.features.transactions.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.features.transactions.viewmodel.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestBookScreen(
    bookId: String, // These should be passed from navigation
    bookTitle: String,
    ownerId: String,
    ownerName: String, // Added ownerName
    requesterId: String, // Currently assuming logged-in user id passed here
    requesterName: String,
    onBack: () -> Unit,
    onRequestSent: () -> Unit,
    viewModel: TransactionViewModel = viewModel()
) {
    var isSending by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Request Book") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Requesting: $bookTitle",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            if (viewModel.isLoading || isSending) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        isSending = true
                        viewModel.requestBook(
                            bookId = bookId,
                            bookTitle = bookTitle,
                            requesterId = requesterId,
                            requesterName = requesterName,
                            ownerId = ownerId,
                            ownerName = ownerName,
                            onSuccess = {
                                isSending = false
                                onRequestSent()
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Confirm Request")
                }
            }
            
            viewModel.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = error, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
