package com.wonderfood.kitablastversion.features.booksmangement

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Edit Book Screen
 * Form to edit an existing book
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBookScreen(
    bookId: String,
    onDone: () -> Unit,
    onBack: () -> Unit,
    viewModel: BooksViewModel = viewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("Good") }
    var type by remember { mutableStateOf("Exchange") }
    var price by remember { mutableStateOf("") }
    var wilaya by remember { mutableStateOf("") }
    var communityId by remember { mutableStateOf("") }
    
    var showConditionMenu by remember { mutableStateOf(false) }
    var showTypeMenu by remember { mutableStateOf(false) }
    
    var titleError by remember { mutableStateOf<String?>(null) }
    var descriptionError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var wilayaError by remember { mutableStateOf<String?>(null) }
    var communityError by remember { mutableStateOf<String?>(null) }
    
    var isInitialized by remember { mutableStateOf(false) }
    
    val conditions = listOf("New", "Good", "Used")
    val types = listOf("Exchange", "Sale", "Donation")
    
    // Fetch book details and pre-fill form
    LaunchedEffect(bookId) {
        viewModel.fetchBookById(bookId)
    }
    
    // Pre-fill form when book is loaded
    LaunchedEffect(viewModel.currentBook) {
        viewModel.currentBook?.let { book ->
            if (!isInitialized) {
                title = book.title
                description = book.description
                condition = book.condition
                type = book.type
                price = if (book.type == "Sale") book.price.toString() else "0"
                wilaya = book.wilaya
                communityId = book.communityId
                isInitialized = true
            }
        }
    }
    
    fun validateAndSubmit() {
        // Reset errors
        titleError = null
        descriptionError = null
        priceError = null
        wilayaError = null
        communityError = null
        
        var isValid = true
        
        // Validate title
        if (title.isBlank()) {
            titleError = "Title is required"
            isValid = false
        }
        
        // Validate description
        if (description.isBlank()) {
            descriptionError = "Description is required"
            isValid = false
        }
        
        // Validate wilaya
        if (wilaya.isBlank()) {
            wilayaError = "Wilaya is required"
            isValid = false
        }
        
        // Validate community
        if (communityId.isBlank()) {
            communityError = "Community is required"
            isValid = false
        }
        
        // Validate price
        val priceValue = if (type == "Sale") {
            price.toDoubleOrNull()?.takeIf { it > 0 } ?: run {
                priceError = "Price must be greater than 0 for sale"
                isValid = false
                null
            }
        } else {
            0.0
        }
        
        if (isValid && priceValue != null) {
            viewModel.updateBook(
                bookId = bookId,
                title = title.trim(),
                description = description.trim(),
                condition = condition,
                type = type,
                price = priceValue,
                wilaya = wilaya.trim(),
                communityId = communityId.trim(),
                onSuccess = onDone
            )
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Book") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            if (viewModel.isLoading && !isInitialized) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Title Field
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleError = null
                        },
                        label = { Text("Title *") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = titleError != null,
                        supportingText = titleError?.let { { Text(it) } },
                        singleLine = true
                    )
                    
                    // Description Field
                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            descriptionError = null
                        },
                        label = { Text("Description *") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = descriptionError != null,
                        supportingText = descriptionError?.let { { Text(it) } },
                        minLines = 3,
                        maxLines = 5
                    )
                    
                    // Condition Dropdown
                    ExposedDropdownMenuBox(
                        expanded = showConditionMenu,
                        onExpandedChange = { showConditionMenu = it }
                    ) {
                        OutlinedTextField(
                            value = condition,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Condition") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showConditionMenu) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = showConditionMenu,
                            onDismissRequest = { showConditionMenu = false }
                        ) {
                            conditions.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        condition = item
                                        showConditionMenu = false
                                    }
                                )
                            }
                        }
                    }
                    
                    // Type Dropdown
                    ExposedDropdownMenuBox(
                        expanded = showTypeMenu,
                        onExpandedChange = { showTypeMenu = it }
                    ) {
                        OutlinedTextField(
                            value = type,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showTypeMenu) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = showTypeMenu,
                            onDismissRequest = { showTypeMenu = false }
                        ) {
                            types.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        type = item
                                        showTypeMenu = false
                                        // Reset price when changing type
                                        if (type != "Sale") {
                                            price = "0"
                                        }
                                    }
                                )
                            }
                        }
                    }
                    
                    // Price Field (only enabled for Sale)
                    OutlinedTextField(
                        value = price,
                        onValueChange = {
                            price = it
                            priceError = null
                        },
                        label = { Text("Price (DZD) ${if (type == "Sale") "*" else ""}") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = type == "Sale",
                        isError = priceError != null,
                        supportingText = priceError?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    
                    // Wilaya Field
                    OutlinedTextField(
                        value = wilaya,
                        onValueChange = {
                            wilaya = it
                            wilayaError = null
                        },
                        label = { Text("Wilaya *") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = wilayaError != null,
                        supportingText = wilayaError?.let { { Text(it) } },
                        singleLine = true
                    )
                    
                    // Community ID Field
                    OutlinedTextField(
                        value = communityId,
                        onValueChange = {
                            communityId = it
                            communityError = null
                        },
                        label = { Text("Community ID *") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = communityError != null,
                        supportingText = communityError?.let { { Text(it) } },
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Update Button
                    Button(
                        onClick = { validateAndSubmit() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !viewModel.isLoading
                    ) {
                        if (viewModel.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Update Book")
                        }
                    }
                    
                    // Error Message
                    viewModel.errorMessage?.let { error ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(
                                text = error,
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
