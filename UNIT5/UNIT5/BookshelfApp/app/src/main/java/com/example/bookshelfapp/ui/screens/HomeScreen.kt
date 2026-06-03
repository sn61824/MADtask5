package com.example.bookshelfapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.bookshelfapp.data.Book

/**
 * The main router for our UI.
 * It looks at the state and decides which screen to draw.
 */
@Composable
fun HomeScreen(
    booksUiState: BooksUiState,
    retryAction: () -> Unit, // An event passed UP to the ViewModel
    modifier: Modifier = Modifier
) {
    when (booksUiState) {
        is BooksUiState.Loading -> LoadingScreen(modifier = modifier.fillMaxSize())
        is BooksUiState.Success -> BooksGridScreen(booksUiState.books, modifier)
        is BooksUiState.Error -> ErrorScreen(retryAction, modifier = modifier.fillMaxSize())
    }
}

/**
 * STATE 1: LOADING
 */
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator() // A standard Android loading spinner
    }
}

/**
 * STATE 2: ERROR
 */
@Composable
fun ErrorScreen(retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center, // <--- FIXED THIS LINE!
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Failed to load books. Check your internet.")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = retryAction) {
            Text("Retry")
        }
    }
}

/**
 * STATE 3: SUCCESS (The Grid)
 */
@Composable
fun BooksGridScreen(books: List<Book>, modifier: Modifier = Modifier) {
    // LazyVerticalGrid only renders items that are currently visible on screen.
    // It is highly efficient for memory!
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp), // Automatically fit as many 150dp items as possible
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(4.dp)
    ) {
        items(items = books, key = { book -> book.id }) { book ->
            BookCard(book = book)
        }
    }
}

/**
 * A single item in the Grid.
 */
@Composable
fun BookCard(book: Book, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .padding(4.dp)
            .fillMaxWidth()
            .aspectRatio(0.6f), // Makes it shaped like a book cover
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        // COIL MAGIC: Downloads and caches the image automatically!
        AsyncImage(
            model = ImageRequest.Builder(context = LocalContext.current)
                .data(book.imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = book.title,
            contentScale = ContentScale.Crop, // Crop to fit the aspect ratio
            modifier = Modifier.fillMaxSize()
        )
    }
}