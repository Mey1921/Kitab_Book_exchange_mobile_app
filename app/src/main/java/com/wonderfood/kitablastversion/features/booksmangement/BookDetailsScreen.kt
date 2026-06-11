package com.wonderfood.kitablastversion.features.booksmangement

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Book Details Screen
 * Displays full book information with owner-specific actions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsScreen(
    bookId: String,
    onEdit: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: BooksViewModel = viewModel()
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    // Fetch book details when screen loads
    LaunchedEffect(bookId) {
        viewModel.fetchBookById(bookId)
    }
    
    val book = viewModel.currentBook
    val isOwner = book?.let { viewModel.isCurrentUserOwner(it) } ?: false
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isOwner && book != null) {
                        IconButton(onClick = { onEdit(bookId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                viewModel.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                book == null -> {
                    Text(
                        text = "Book not found",
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Title
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        // Badges
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AssistChip(
                                onClick = { },
                                label = { Text(book.condition) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = when (book.condition) {
                                        "New" -> MaterialTheme.colorScheme.primaryContainer
                                        "Good" -> MaterialTheme.colorScheme.secondaryContainer
                                        else -> MaterialTheme.colorScheme.tertiaryContainer
                                    }
                                )
                            )
                            AssistChip(
                                onClick = { },
                                label = { Text(book.type) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = when (book.type) {
                                        "Exchange" -> MaterialTheme.colorScheme.primaryContainer
                                        "Sale" -> MaterialTheme.colorScheme.secondaryContainer
                                        else -> MaterialTheme.colorScheme.tertiaryContainer
                                    }
                                )
                            )
                            if (book.isAvailable) {
                                AssistChip(
                                    onClick = { },
                                    label = { Text("Available") },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                        
                        Divider()
                        
                        // Description
                        Column {
                            Text(
                                text = "Description",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = book.description,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        
                        Divider()
                        
                        // Price
                        if (book.type == "Sale") {
                            DetailRow(
                                label = "Price",
                                value = "${book.price} DZD"
                            )
                        } else {
                            DetailRow(
                                label = "Price",
                                value = "Free"
                            )
                        }
                        
                        // Location
                        DetailRow(
                            label = "Wilaya",
                            value = book.wilaya
                        )
                        
                        // Community
                        DetailRow(
                            label = "Community",
                            value = book.communityId
                        )
                        
                        // Owner
                        DetailRow(
                            label = "Owner",
                            value = book.ownerName.ifEmpty { "Unknown" }
                        )
                        
                        // Created Date
                        book.createdAt?.let { timestamp ->
                            val date = timestamp.toDate()
                            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                            DetailRow(
                                label = "Posted",
                                value = dateFormat.format(date)
                            )
                        }
                        
                        Spacer(modifier = Modifier.weight(1f))
                        
                        // Action Buttons for Non-Owners
                        if (!isOwner && book.isAvailable) {
                            when (book.type) {
                                "Exchange" -> {
                                    Button(
                                        onClick = { /* TODO: Create exchange request */ },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Request Exchange")
                                    }
                                }
                                "Sale" -> {
                                    Button(
                                        onClick = { /* TODO: Create purchase request */ },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Buy This Book")
                                    }
                                }
                                "Donation" -> {
                                    Button(
                                        onClick = { /* TODO: Create donation request */ },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Request Donation")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Delete Confirmation Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Book") },
            text = { Text("Are you sure you want to delete this book? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteBook(bookId) {
                            showDeleteDialog = false
                            onBack()
                        }
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Show error message
    viewModel.errorMessage?.let { error ->
        LaunchedEffect(error) {
            // In a real app, show a Snackbar
            viewModel.clearMessages()
        }
    }
}

/**
 * Detail Row Component
 * Displays a label-value pair
 */
@Composable
fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
    }
}
