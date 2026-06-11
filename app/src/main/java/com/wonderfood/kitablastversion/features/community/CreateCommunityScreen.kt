package com.wonderfood.kitablastversion.features.community

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCommunityScreen(
    onBack: () -> Unit,
    viewModel: CommunityViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(CommunityType.PUBLIC) }
    var emailDomain by remember { mutableStateOf("") }
    
    LaunchedEffect(viewModel.successMessage) {
        if (viewModel.successMessage != null) {
            onBack()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Community") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Community Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            
            Text("Community Type", style = MaterialTheme.typography.labelMedium)
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = type == CommunityType.PUBLIC,
                    onClick = { type = CommunityType.PUBLIC },
                    label = { Text("Public") }
                )
                FilterChip(
                    selected = type == CommunityType.PRIVATE,
                    onClick = { type = CommunityType.PRIVATE },
                    label = { Text("Private") }
                )
            }
            
            // Email domain field (only for PRIVATE communities)
            if (type == CommunityType.PRIVATE) {
                OutlinedTextField(
                    value = emailDomain,
                    onValueChange = { emailDomain = it },
                    label = { Text("Allowed Email Domain *") },
                    placeholder = { Text("e.g., univ-oran.dz") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = {
                        Text(
                            "Only users with email addresses from this domain can access this community",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                )
            }
            
            viewModel.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            Button(
                onClick = { 
                    viewModel.createCommunity(
                        name, 
                        description, 
                        type,
                        if (type == CommunityType.PRIVATE) emailDomain.trim() else null
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.isLoading
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Create")
                }
            }
        }
    }
}
