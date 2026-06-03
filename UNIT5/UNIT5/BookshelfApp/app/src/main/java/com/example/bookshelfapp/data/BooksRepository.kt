package com.example.bookshelfapp.data

import com.example.bookshelfapp.network.BooksApiService

/**
 * Our Domain Model.
 * This is a clean, simple representation of a Book for our UI to use.
 * Notice there are no Gson annotations here!
 */
data class Book(
    val id: String,
    val title: String,
    val imageUrl: String?
)

/**
 * The Contract (Interface).
 * Any class that wants to be a "BooksRepository" MUST implement this function.
 * This makes faking the data for testing incredibly easy later on!
 */
interface BooksRepository {
    suspend fun getBooks(query: String): List<Book>
}

/**
 * The Concrete Implementation.
 * This class takes our Retrofit service as a constructor parameter.
 */
class NetworkBooksRepository(
    private val booksApiService: BooksApiService
) : BooksRepository {

    override suspend fun getBooks(query: String): List<Book> {
        val searchResponse = booksApiService.searchBooks(query)

        // FIX 1: Only take the first 5 items from the search results
        val items = searchResponse.items?.take(5) ?: emptyList()

        val bookList = mutableListOf<Book>()

        for (item in items) {
            try {
                // FIX 2: Pause the coroutine for 500 milliseconds (half a second)
                // This tells Android to wait before firing the next request.
                kotlinx.coroutines.delay(500)

                val detailResponse = booksApiService.getBookDetails(item.id)

                val book = Book(
                    id = detailResponse.id,
                    title = detailResponse.volumeInfo.title ?: "Unknown Title",
                    imageUrl = detailResponse.volumeInfo.imageLinks?.httpsThumbnail
                )

                bookList.add(book)
            } catch (e: Exception) {
                // If a specific book fails (even with 429), just skip it and don't crash
                e.printStackTrace()
            }
        }

        // Return whatever books we successfully managed to download
        // If it's empty, an Exception will be thrown to the ViewModel
        if (bookList.isEmpty()) throw Exception("No books loaded")

        return bookList
    }
}

/**
 * A Fake implementation of our Repository.
 * This does not need Retrofit or the Internet!
 * It perfectly simulates a successful network response.
 */
class FakeBooksRepository : BooksRepository {
    override suspend fun getBooks(query: String): List<Book> {
        // Simulate network delay
        kotlinx.coroutines.delay(1000)

        return listOf(
            Book(
                id = "1",
                title = "The History of Jazz",
                imageUrl = "https://books.google.com/books/content?id=EPUTEAAAQBAJ&printsec=frontcover&img=1&zoom=1&edge=curl&source=gbs_api"
            ),
            Book(
                id = "2",
                title = "Jazz: A History of America's Music",
                imageUrl = "https://books.google.com/books/content?id=123456789&printsec=frontcover&img=1&zoom=1&edge=curl&source=gbs_api" // Random placeholder
            ),
            Book(
                id = "3",
                title = "Playing Changes: Jazz for the New Century",
                imageUrl = "https://books.google.com/books/content?id=987654321&printsec=frontcover&img=1&zoom=1&edge=curl&source=gbs_api" // Random placeholder
            )
        )
    }
}