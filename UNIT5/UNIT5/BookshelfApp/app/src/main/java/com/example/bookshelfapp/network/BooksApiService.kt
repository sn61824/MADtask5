package com.example.bookshelfapp.network

import com.example.bookshelf.network.BookDetailResponse
import com.example.bookshelf.network.BookSearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * A public interface that exposes the two network requests we need.
 */
interface BooksApiService {

    /**
     * 1. Search for books.
     * The @GET annotation tells Retrofit this is an HTTP GET request.
     * The @Query annotation dynamically appends "?q=YOUR_SEARCH_TERM" to the URL.
     *
     * The 'suspend' keyword makes this a Coroutine, allowing it to run in the background.
     */
    @GET("volumes")
    suspend fun searchBooks(
        @Query("q") query: String
    ): BookSearchResponse

    /**
     * 2. Get specific book details.
     * The @Path annotation dynamically replaces "{volume_id}" in the URL with the actual ID.
     */
    @GET("volumes/{volume_id}")
    suspend fun getBookDetails(
        @Path("volume_id") volumeId: String
    ): BookDetailResponse
}