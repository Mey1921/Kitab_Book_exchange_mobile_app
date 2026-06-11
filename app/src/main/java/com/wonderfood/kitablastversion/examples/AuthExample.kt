package com.wonderfood.kitablastversion.examples

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.utils.AuthHelper
import kotlinx.coroutines.launch

/**
 * ViewModel for Authentication
 */
class AuthViewModel : ViewModel() {
    
    var isLoggedIn by mutableStateOf(AuthHelper.isUserLoggedIn())
        private set
    
    var currentUserEmail by mutableStateOf(AuthHelper.getUserEmail())
        private set
    
    var errorMessage by mutableStateOf<String?>(null)
        private set
    
    var successMessage by mutableStateOf<String?>(null)
        private set
    
    /**
     * Sign up with email and password
     */
    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            val (user, error) = AuthHelper.signUpWithEmail(email, password, displayName)
            if (user != null) {
                isLoggedIn = true
                currentUserEmail = user.email
                successMessage = "Sign up successful! Welcome ${user.displayName}"
                errorMessage = null
            } else {
                errorMessage = error ?: "Sign up failed. Please try again."
                successMessage = null
            }
        }
    }
    
    /**
     * Sign in with email and password
     */
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            val (user, error) = AuthHelper.signInWithEmail(email, password)
            if (user != null) {
                isLoggedIn = true
                currentUserEmail = user.email
                successMessage = "Welcome back!"
                errorMessage = null
            } else {
                errorMessage = error ?: "Login failed. Check your credentials."
                successMessage = null
            }
        }
    }
    
    /**
     * Sign out
     */
    fun signOut() {
        AuthHelper.signOut()
        isLoggedIn = false
        currentUserEmail = null
        successMessage = "Signed out successfully"
        errorMessage = null
    }
    
    /**
     * Send password reset email
     */
    fun resetPassword(email: String) {
        viewModelScope.launch {
            val success = AuthHelper.sendPasswordResetEmail(email)
            if (success) {
                successMessage = "Password reset email sent to $email"
                errorMessage = null
            } else {
                errorMessage = "Failed to send reset email"
                successMessage = null
            }
        }
    }
    
    /**
     * Clear messages
     */
    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }
}

/**
 * Example Login Screen
 */
@Composable
fun LoginScreen(
    viewModel: AuthViewModel = viewModel(),
    onLoginSuccess: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    // Check if login was successful
    LaunchedEffect(viewModel.isLoggedIn) {
        if (viewModel.isLoggedIn) {
            onLoginSuccess()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Login to Kitab",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Email field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Login button
        Button(
            onClick = { viewModel.signIn(email, password) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Error message
        viewModel.errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        
        // Success message
        viewModel.successMessage?.let { success ->
            Text(
                text = success,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Example Sign Up Screen
 */
@Composable
fun SignUpScreen(
    viewModel: AuthViewModel = viewModel(),
    onSignUpSuccess: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    
    // Check if signup was successful
    LaunchedEffect(viewModel.isLoggedIn) {
        if (viewModel.isLoggedIn) {
            onSignUpSuccess()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Display name field
        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Display Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Email field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Sign up button
        Button(
            onClick = { viewModel.signUp(email, password, displayName) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign Up")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Error message
        viewModel.errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        
        // Success message
        viewModel.successMessage?.let { success ->
            Text(
                text = success,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Example Profile Screen (for logged in users)
 */
@Composable
fun ProfileScreen(viewModel: AuthViewModel = viewModel()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome!",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Email: ${viewModel.currentUserEmail ?: "Not available"}",
            style = MaterialTheme.typography.bodyLarge
        )
        
        Text(
            text = "Name: ${AuthHelper.getUserDisplayName() ?: "Not set"}",
            style = MaterialTheme.typography.bodyLarge
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = { viewModel.signOut() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign Out")
        }
    }
}
