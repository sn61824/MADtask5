package com.example.bookshelfapp.data

import com.example.bookshelfapp.network.BooksApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Dependency Injection Container
 */
interface AppContainer {
    val booksRepository: BooksRepository
}

/**
 * Implementation of the App Container.
 * This holds all the "ingredients" for our app.
 */
class DefaultAppContainer : AppContainer {

    // The base URL for the Google Books API
    private val baseUrl = "https://www.googleapis.com/books/v1/"

    /**
     * Use 'by lazy' so Retrofit is only built when we actually need it,
     * saving memory when the app first launches.
     */
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create()) // Tells Retrofit to use Gson
            .baseUrl(baseUrl)
            .build()
    }

    /**
     * Create the API Service object using Retrofit.
     */
    private val retrofitService: BooksApiService by lazy {
        retrofit.create(BooksApiService::class.java)
    }

    /**
     * INJECTION: We pass the retrofitService into the Repository.
     * Now, the rest of our app only needs to ask for `booksRepository`!

    override val booksRepository: BooksRepository by lazy {
        NetworkBooksRepository(retrofitService)
    }


*/

    override val booksRepository: BooksRepository by lazy {
        // We simply swap out the concrete implementation!
        FakeBooksRepository()
    }
}