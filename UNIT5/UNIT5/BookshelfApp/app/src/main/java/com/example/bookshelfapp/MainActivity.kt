package com.example.bookshelfapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookshelfapp.ui.screens.BooksViewModel
import com.example.bookshelfapp.ui.screens.HomeScreen
import com.example.bookshelfapp.ui.theme.BookshelfAppTheme // If your theme name is different, use yours!

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Apply the default Material Design theme
            BookshelfAppTheme {
                Scaffold(
                    topBar = { TopAppBar(title = { Text("Bookshelf") }) }
                ) { paddingValues ->

                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        // 1. Get the ViewModel using our Custom Factory from Season 3
                        val booksViewModel: BooksViewModel = viewModel(factory = BooksViewModel.Factory)

                        // 2. Pass the State and the Retry Event to our HomeScreen
                        HomeScreen(
                            booksUiState = booksViewModel.booksUiState,
                            retryAction = { booksViewModel.getBooks("jazz history") }
                        )
                    }
                }
            }
        }
    }
}