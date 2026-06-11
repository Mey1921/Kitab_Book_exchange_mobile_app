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
import com.wonderfood.kitablastversion.features.community.CommunityViewModel

/**
 * Add Book Screen
 * Form to add a new book to the catalog
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookScreen(
    onDone: () -> Unit,
    onBack: () -> Unit,
    viewModel: BooksViewModel = viewModel(),
    communityViewModel: CommunityViewModel = viewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("Good") }
    var type by remember { mutableStateOf("Exchange") }
    var price by remember { mutableStateOf("") }
    var wilaya by remember { mutableStateOf("") }
    var selectedCommunityId by remember { mutableStateOf("") }
    var selectedCommunityName by remember { mutableStateOf("") }
    
    var showConditionMenu by remember { mutableStateOf(false) }
    var showTypeMenu by remember { mutableStateOf(false) }
    var showCommunityMenu by remember { mutableStateOf(false) }
    
    var titleError by remember { mutableStateOf<String?>(null) }
    var descriptionError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var wilayaError by remember { mutableStateOf<String?>(null) }
    var communityError by remember { mutableStateOf<String?>(null) }
    
    val conditions = listOf("New", "Good", "Used")
    val types = listOf("Exchange", "Sale", "Donation")
    
    // Reset price when type changes
    LaunchedEffect(type) {
        if (type != "Sale") {
            price = "0"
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
        if (selectedCommunityId.isBlank()) {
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
            viewModel.addBook(
                title = title.trim(),
                description = description.trim(),
                condition = condition,
                type = type,
                price = priceValue,
                wilaya = wilaya.trim(),
                communityId = selectedCommunityId,
                onSuccess = onDone
            )
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Book") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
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
                        .menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors()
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
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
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
                        .menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors()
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
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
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
            
            // Community Dropdown
            ExposedDropdownMenuBox(
                expanded = showCommunityMenu,
                onExpandedChange = { showCommunityMenu = it }
            ) {
                OutlinedTextField(
                    value = selectedCommunityName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Community *") },
                    placeholder = { Text("Select a community") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCommunityMenu) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    isError = communityError != null,
                    supportingText = communityError?.let { { Text(it) } },
                    colors = OutlinedTextFieldDefaults.colors()
                )
                ExposedDropdownMenu(
                    expanded = showCommunityMenu,
                    onDismissRequest = { showCommunityMenu = false }
                ) {
                    if (communityViewModel.communities.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No communities available") },
                            onClick = { },
                            enabled = false
                        )
                    } else {
                        communityViewModel.communities.forEach { community ->
                            DropdownMenuItem(
                                text = { 
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(if (community.type.name == "PRIVATE") "🔒" else "🌍")
                                        Text(community.name)
                                    }
                                },
                                onClick = {
                                    selectedCommunityId = community.id
                                    selectedCommunityName = community.name
                                    communityError = null
                                    showCommunityMenu = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Save Button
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
                    Text("Save Book")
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
            
            // Success Message
            viewModel.successMessage?.let { success ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = success,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
