package com.wonderfood.kitablastversion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.FirebaseApp
import com.wonderfood.kitablastversion.features.authentification.AuthViewModel
import com.wonderfood.kitablastversion.features.authentification.ForgotPasswordScreen
import com.wonderfood.kitablastversion.features.authentification.LoginScreen
import com.wonderfood.kitablastversion.features.authentification.SignUpScreen
import com.wonderfood.kitablastversion.features.booksmangement.*
import com.wonderfood.kitablastversion.features.chat.ChatListScreen
import com.wonderfood.kitablastversion.features.chat.ChatScreen
import com.wonderfood.kitablastversion.features.chat.ChatViewModel
import com.wonderfood.kitablastversion.features.catalogue.CatalogueScreen
import com.wonderfood.kitablastversion.features.catalogue.CatalogueViewModel
import com.wonderfood.kitablastversion.features.community.*
import com.wonderfood.kitablastversion.features.userProfile.EditProfileScreen
import com.wonderfood.kitablastversion.features.userProfile.ProfileScreen
import com.wonderfood.kitablastversion.features.userProfile.UserProfileViewModel
import com.wonderfood.kitablastversion.ui.theme.KitabLastVersionTheme
import com.wonderfood.kitablastversion.features.transactions.view.OwnerRequestsScreen
import com.wonderfood.kitablastversion.features.transactions.view.RequestBookScreen
import com.wonderfood.kitablastversion.features.transactions.view.TransactionDetailsScreen
import com.wonderfood.kitablastversion.features.transactions.viewmodel.TransactionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        enableEdgeToEdge()
        setContent {
            KitabLastVersionTheme {
                MainAppNavigation()
            }
        }
    }
}

@Composable
fun MainAppNavigation(
    authViewModel: AuthViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel(),
    booksViewModel: BooksViewModel = viewModel(),
    userProfileViewModel: UserProfileViewModel = viewModel(),
    communityViewModel: CommunityViewModel = viewModel(),
    catalogueViewModel: CatalogueViewModel = viewModel(),
    transactionViewModel: TransactionViewModel = viewModel()
) {
    var currentScreen by remember { mutableStateOf("catalogue") }
    // Store chat arguments
    var selectedConversationId by remember { mutableStateOf<String?>(null) }
    var selectedOtherUserName by remember { mutableStateOf<String?>(null) }
    var selectedOtherUserId by remember { mutableStateOf<String?>(null) }
    // Store book arguments
    var selectedBookId by remember { mutableStateOf<String?>(null) }
    // Store community arguments
    var selectedCommunityId by remember { mutableStateOf<String?>(null) }
    // Store transaction arguments
    var selectedBookTitle by remember { mutableStateOf<String?>(null) }
    var selectedBookOwnerId by remember { mutableStateOf<String?>(null) }
    var selectedBookOwnerName by remember { mutableStateOf<String?>(null) }
    
    // Navigate to profile if user is already logged in
    LaunchedEffect(Unit) {
        if (authViewModel.isLoggedIn) {
            currentScreen = "catalogue"
        }
    }
    
    // Listen for login/logout state changes
    LaunchedEffect(authViewModel.isLoggedIn) {
        if (authViewModel.isLoggedIn && currentScreen in listOf("login", "signup")) {
            currentScreen = "catalogue"
        } else if (!authViewModel.isLoggedIn) {
            currentScreen = "login"
        }
    }
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (authViewModel.isLoggedIn && currentScreen !in listOf("chat_detail")) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentScreen == "catalogue",
                        onClick = { currentScreen = "catalogue" },
                        icon = { Text("🏠") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == "profile",
                        onClick = { currentScreen = "profile" },
                        icon = { Text("👤") },
                        label = { Text("Profile") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == "books",
                        onClick = { currentScreen = "books" },
                        icon = { Text("📚") },
                        label = { Text("Books") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == "chat_list",
                        onClick = { currentScreen = "chat_list" },
                        icon = { Text("💬") },
                        label = { Text("Chats") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == "communities",
                        onClick = { currentScreen = "communities" },
                        icon = { Text("👥") },
                        label = { Text("Communities") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                "login" -> LoginScreen(
                    viewModel = authViewModel,
                    onForgotPassword = { currentScreen = "forgotPassword" },
                    onSignUp = { currentScreen = "signup" }
                )
                
                "signup" -> SignUpScreen(
                    viewModel = authViewModel,
                    onLogin = { currentScreen = "login" }
                )
                
                "forgotPassword" -> ForgotPasswordScreen(
                    viewModel = authViewModel,
                    onBackToLogin = { currentScreen = "login" }
                )
                
                "catalogue" -> CatalogueScreen(
                    onCommunityClick = { communityId ->
                        selectedCommunityId = communityId
                        currentScreen = "community_details"
                    },
                    onJoinCommunityClick = { currentScreen = "communities" },
                    onBookClick = { bookId ->
                        selectedBookId = bookId
                        currentScreen = "book_details"
                    },
                    viewModel = catalogueViewModel
                )

                "profile" -> ProfileScreen(
                    viewModel = userProfileViewModel,
                    authViewModel = authViewModel,
                    onEditProfile = { currentScreen = "editProfile" },
                    onChatClick = { conversationId, otherUserId, otherUserName ->
                        selectedConversationId = conversationId
                        selectedOtherUserName = otherUserName
                        selectedOtherUserId = otherUserId
                        currentScreen = "chat_detail"
                    },
                    onBookClick = { bookId ->
                        selectedBookId = bookId
                        currentScreen = "book_details"
                    }
                )
                
                "editProfile" -> EditProfileScreen(
                    viewModel = userProfileViewModel,
                    authViewModel = authViewModel,
                    onBack = { currentScreen = "profile" }
                )

                "chat_list" -> ChatListScreen(
                    viewModel = chatViewModel,
                    onChatClick = { conversationId, otherUserId, otherUserName ->
                        selectedConversationId = conversationId
                        selectedOtherUserName = otherUserName
                        selectedOtherUserId = otherUserId
                        currentScreen = "chat_detail"
                    },
                    onBackClick = { currentScreen = "profile" }
                )

                "chat_detail" -> {
                    if (selectedConversationId != null && selectedOtherUserName != null) {
                        ChatScreen(
                            conversationId = selectedConversationId!!,
                            otherUserName = selectedOtherUserName!!,
                            otherUserId = selectedOtherUserId ?: "",
                            viewModel = chatViewModel,
                            onBackClick = { currentScreen = "chat_list" }
                        )
                    }
                }

                "books" -> BooksListScreen(
                    onBookClick = { bookId ->
                        selectedBookId = bookId
                        currentScreen = "book_details"
                    },
                    onRequest = { book ->
                        selectedBookId = book.id
                        selectedBookTitle = book.title
                        selectedBookOwnerId = book.ownerId
                        selectedBookOwnerName = book.ownerName
                        currentScreen = "request_transaction"
                    },
                    onAddBook = { currentScreen = "add_book" },
                    onBack = { currentScreen = "profile" },
                    viewModel = booksViewModel
                )

                "book_details" -> {
                    if (selectedBookId != null) {
                        BookDetailsScreen(
                            bookId = selectedBookId!!,
                            onEdit = { bookId ->
                                selectedBookId = bookId
                                currentScreen = "edit_book"
                            },
                            onBack = { currentScreen = "books" },
                            viewModel = booksViewModel
                        )
                    }
                }

                "add_book" -> AddBookScreen(
                    onDone = { currentScreen = "books" },
                    onBack = { currentScreen = "books" },
                    viewModel = booksViewModel,
                    communityViewModel = communityViewModel
                )
                
                "communities" -> CommunitiesScreen(
                    onCommunityClick = { communityId ->
                        selectedCommunityId = communityId
                        currentScreen = "community_details"
                    },
                    onCreateClick = { currentScreen = "create_community" },
                    viewModel = communityViewModel
                )
                
                "community_details" -> {
                    if (selectedCommunityId != null) {
                        CommunityDetailsScreen(
                            communityId = selectedCommunityId!!,
                            onBack = { currentScreen = "communities" },
                            onBookClick = { bookId ->
                                selectedBookId = bookId
                                currentScreen = "book_details"
                            },
                            viewModel = communityViewModel,
                            booksViewModel = booksViewModel
                        )
                    }
                }
                
                "create_community" -> CreateCommunityScreen(
                    onBack = { currentScreen = "communities" },
                    viewModel = communityViewModel
                )

                "edit_book" -> {
                    if (selectedBookId != null) {
                        EditBookScreen(
                            bookId = selectedBookId!!,
                            onDone = { currentScreen = "book_details" },
                            onBack = { currentScreen = "book_details" },
                            viewModel = booksViewModel
                        )
                    }
                }

                "request_transaction" -> {
                    if (selectedBookId != null && selectedBookTitle != null && selectedBookOwnerId != null) {
                        RequestBookScreen(
                            bookId = selectedBookId!!,
                            bookTitle = selectedBookTitle!!,
                            ownerId = selectedBookOwnerId!!,
                            ownerName = selectedBookOwnerName ?: "Unknown Owner",
                            requesterId = authViewModel.currentUserId ?: "",
                            requesterName = authViewModel.currentUserEmail ?: "Unknown User",
                            onBack = { currentScreen = "books" },
                            onRequestSent = { currentScreen = "books" },
                            viewModel = transactionViewModel
                        )
                    }
                }
                
                "owner_transactions" -> OwnerRequestsScreen(
                    ownerId = authViewModel.currentUserId ?: "",
                    onBack = { currentScreen = "profile" },
                    onTransactionClick = { transaction ->
                        transactionViewModel.selectTransaction(transaction)
                        currentScreen = "transaction_details"
                     },
                    viewModel = transactionViewModel
                )
                
                "transaction_details" -> TransactionDetailsScreen(
                    currentUserId = authViewModel.currentUserId ?: "",
                    onBack = { currentScreen = "owner_transactions" },
                    viewModel = transactionViewModel
                )
            }
        }
    }
}