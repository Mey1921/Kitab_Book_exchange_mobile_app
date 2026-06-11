package com.wonderfood.kitablastversion.features.booksmangement

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Books List Screen
 * Displays all available books with filtering options
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksListScreen(
    onBookClick: (String) -> Unit,
    onRequest: (Book) -> Unit,
    onAddBook: () -> Unit,
    onBack: () -> Unit,
    viewModel: BooksViewModel = viewModel()
) {
    var showTypeMenu by remember { mutableStateOf(false) }
    var showWilayaMenu by remember { mutableStateOf(false) }
    var showCommunityMenu by remember { mutableStateOf(false) }
    
    // Get unique wilayas and communities from books
    val wilayas = remember(viewModel.books) {
        viewModel.books.map { it.wilaya }.distinct().sorted()
    }
    val communities = remember(viewModel.books) {
        viewModel.books.map { it.communityId }.distinct().sorted()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Books") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddBook) {
                Icon(Icons.Default.Add, contentDescription = "Add Book")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Filters Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Filters",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Type Filter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = viewModel.selectedType == null,
                            onClick = { viewModel.setTypeFilter(null) },
                            label = { Text("All") }
                        )
                        FilterChip(
                            selected = viewModel.selectedType == "Exchange",
                            onClick = { viewModel.setTypeFilter("Exchange") },
                            label = { Text("Exchange") }
                        )
                        FilterChip(
                            selected = viewModel.selectedType == "Sale",
                            onClick = { viewModel.setTypeFilter("Sale") },
                            label = { Text("Sale") }
                        )
                        FilterChip(
                            selected = viewModel.selectedType == "Donation",
                            onClick = { viewModel.setTypeFilter("Donation") },
                            label = { Text("Donation") }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Wilaya Filter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Wilaya:", style = MaterialTheme.typography.bodyMedium)
                        Box {
                            FilterChip(
                                selected = viewModel.selectedWilaya != null,
                                onClick = { showWilayaMenu = true },
                                label = { Text(viewModel.selectedWilaya ?: "All") }
                            )
                            DropdownMenu(
                                expanded = showWilayaMenu,
                                onDismissRequest = { showWilayaMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("All") },
                                    onClick = {
                                        viewModel.setWilayaFilter(null)
                                        showWilayaMenu = false
                                    }
                                )
                                wilayas.forEach { wilaya ->
                                    DropdownMenuItem(
                                        text = { Text(wilaya) },
                                        onClick = {
                                            viewModel.setWilayaFilter(wilaya)
                                            showWilayaMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Community Filter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Community:", style = MaterialTheme.typography.bodyMedium)
                        Box {
                            FilterChip(
                                selected = viewModel.selectedCommunityId != null,
                                onClick = { showCommunityMenu = true },
                                label = { Text(viewModel.selectedCommunityId ?: "All") }
                            )
                            DropdownMenu(
                                expanded = showCommunityMenu,
                                onDismissRequest = { showCommunityMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("All") },
                                    onClick = {
                                        viewModel.setCommunityFilter(null)
                                        showCommunityMenu = false
                                    }
                                )
                                communities.forEach { community ->
                                    DropdownMenuItem(
                                        text = { Text(community) },
                                        onClick = {
                                            viewModel.setCommunityFilter(community)
                                            showCommunityMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    
                    // Clear Filters Button
                    if (viewModel.selectedType != null || 
                        viewModel.selectedWilaya != null || 
                        viewModel.selectedCommunityId != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { viewModel.clearFilters() }) {
                            Text("Clear All Filters")
                        }
                    }
                }
            }
            
            // Books List
            if (viewModel.filteredBooks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No books found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(viewModel.filteredBooks) { book ->
                        BookCard(
                            book = book,
                            onClick = { onBookClick(book.id) },
                            onRequest = { onRequest(book) }
                        )
                    }
                }
            }
        }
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
 * Book Card Component
 * Displays a single book in the list
 */
@Composable
fun BookCard(
    book: Book,
    onClick: () -> Unit,
    onRequest: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Title
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Badges Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Condition Badge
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
                
                // Type Badge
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
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Price or Free
            if (book.type == "Sale" && book.price > 0) {
                Text(
                    text = "${book.price} DZD",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(
                    text = "Free",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Location
            Text(
                text = "📍 ${book.wilaya}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // Community
            if (book.communityName.isNotEmpty()) {
                Text(
                    text = "👥 ${book.communityName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onRequest,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Request Book")
            }
        }
    }
}
