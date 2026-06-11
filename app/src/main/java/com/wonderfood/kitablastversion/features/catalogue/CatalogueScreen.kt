package com.wonderfood.kitablastversion.features.catalogue

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wonderfood.kitablastversion.features.booksmangement.Book
import com.wonderfood.kitablastversion.features.community.Community
import com.wonderfood.kitablastversion.ui.theme.PrimaryColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogueScreen(
    onCommunityClick: (String) -> Unit,
    onJoinCommunityClick: () -> Unit,
    onBookClick: (String) -> Unit,
    viewModel: CatalogueViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Search Bar
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search by title...") },
                    leadingIcon = {
                        if (viewModel.isSearching) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        } else {
                            Icon(Icons.Default.Search, contentDescription = null)
                        }
                    },
                    trailingIcon = {
                        if (viewModel.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        } else {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = PrimaryColor)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryColor,
                        unfocusedBorderColor = Color.LightGray
                    )
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (viewModel.isSearching) {
                if (viewModel.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryColor)
                    }
                } else if (viewModel.searchResults.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No books found matching \"${viewModel.searchQuery}\"", color = Color.Gray)
                    }
                } else {
                    SearchResultsList(
                        books = viewModel.searchResults,
                        onBookClick = onBookClick
                    )
                }
            } else {
                HomeContent(
                    myCommunities = viewModel.myCommunities,
                    isLoading = viewModel.isLoading,
                    onJoinCommunityClick = onJoinCommunityClick,
                    onCommunityClick = onCommunityClick
                )
            }
        }
    }
}

@Composable
fun HomeContent(
    myCommunities: List<Community>,
    isLoading: Boolean,
    onJoinCommunityClick: () -> Unit,
    onCommunityClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Join Community Section
        item {
            Text(
                "Join Community",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Button(
                onClick = onJoinCommunityClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Join Community", fontSize = 16.sp)
                    Spacer(Modifier.width(8.dp))
                    Text("👥", fontSize = 20.sp)
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // My Communities Section
        item {
            Text(
                "My Communities",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        if (myCommunities.isEmpty()) {
            item {
                Text(
                    "You haven't joined any communities yet.",
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        } else {
            item {
                // We use a non-scrollable grid or just items in LazyColumn
                // Since LazyColumn doesn't support nested LazyVerticalGrid easily without fixed height
                // We'll use chunked items to simulate a grid or just LazyVerticalGrid if we wrap it differently
            }
            
            items(myCommunities.chunked(2)) { rowItems ->
                Row(Modifier.fillMaxWidth()) {
                    rowItems.forEach { community ->
                        CommunityCard(
                            community = community,
                            modifier = Modifier
                                .weight(1f)
                                .padding(4.dp),
                            onClick = { onCommunityClick(community.id) }
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun CommunityCard(
    community: Community,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Placeholder for book grid in community
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                Text("📚", fontSize = 40.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                community.name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1
            )
            Text(
                "${community.memberIds.size} Members",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun SearchResultsList(
    books: List<Book>,
    onBookClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(books) { book ->
            BookResultCard(book = book, onClick = { onBookClick(book.id) })
        }
    }
}

@Composable
fun BookResultCard(
    book: Book,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Book Image Placeholder
            Box(
                modifier = Modifier
                    .size(80.dp, 110.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFEEEEEE)),
                contentAlignment = Alignment.Center
            ) {
                Text("📖", fontSize = 30.sp)
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    book.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    "Owner: ${book.ownerName}",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📍", fontSize = 12.sp)
                    Text(
                        book.wilaya,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
                
                Spacer(Modifier.height(4.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Type Badge
                    Surface(
                        color = when(book.type) {
                            "Exchange" -> Color(0xFF4CAF50)
                            "Sale" -> Color(0xFF2196F3)
                            else -> Color(0xFFFF9800)
                        },
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            book.type,
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (book.type == "Sale") {
                        Spacer(Modifier.width(8.dp))
                        Text("${book.price} DZD", fontWeight = FontWeight.Bold)
                    }
                }
                
                // Community name
                if (book.communityName.isNotEmpty()) {
                    Text(
                        "In: ${book.communityName}",
                        fontSize = 12.sp,
                        color = PrimaryColor,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = PrimaryColor),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryColor)
            ) {
                Text("View Details", fontSize = 12.sp)
            }
        }
    }
}
