package com.example.bookshelfapp.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bookshelfapp.BookshelfApplication
import com.example.bookshelfapp.data.Book
import com.example.bookshelfapp.data.BooksRepository
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * Our Finite State Machine for the UI.
 * The UI will observe this and change its layout based on the current state.
 */
sealed interface BooksUiState {
    data class Success(val books: List<Book>) : BooksUiState
    object Error : BooksUiState
    object Loading : BooksUiState
}

class BooksViewModel(private val booksRepository: BooksRepository) : ViewModel() {

    /**
     * The mutable state that the UI will observe.
     * We use Compose's `mutableStateOf`. It starts in the Loading state.
     * The 'private set' means only the ViewModel can change the state (Encapsulation!).
     */
    var booksUiState: BooksUiState by mutableStateOf(BooksUiState.Loading)
        private set

    init {
        // As soon as the ViewModel is created, we fetch the books
        getBooks("jazz history")
    }

    /**
     * Gets book information from the Google Books API Retrofit service and updates the
     * [BooksUiState].
     */
    fun getBooks(query: String) {
        // Launch a coroutine in the ViewModel's scope.
        // If the ViewModel gets destroyed, this coroutine is safely canceled to prevent memory leaks.
        viewModelScope.launch {
            booksUiState = BooksUiState.Loading
            booksUiState = try {
                // Ask the repository for the data
                val result = booksRepository.getBooks(query)
                BooksUiState.Success(result)
            } catch (e: java.io.IOException) {
                android.util.Log.e("BooksViewModel", "Network Error: ${e.message}", e)
                BooksUiState.Error
            } catch (e: Exception) {
                android.util.Log.e("BooksViewModel", "Unknown Error: ${e.message}", e)
                BooksUiState.Error
            }
        }
    }

    /**
     * Factory for BooksViewModel that takes the BooksRepository as a dependency.
     * Because our ViewModel requires the Repository in its constructor,
     * Android needs to know HOW to build it. This factory uses our global AppContainer!
     */
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                // Get the application object
                val application = (this[APPLICATION_KEY] as BookshelfApplication)
                // Extract our repository from the container we built in Season 2
                val booksRepository = application.container.booksRepository
                // Return the ViewModel
                BooksViewModel(booksRepository = booksRepository)
            }
        }
    }
}