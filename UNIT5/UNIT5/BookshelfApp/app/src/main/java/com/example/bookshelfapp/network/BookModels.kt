package com.example.bookshelf.network // Make sure this matches your package name!

import com.google.gson.annotations.SerializedName

// --- 1. Models for the Search Request ---

/**
 * The top-level response for searching books.
 * Example JSON: { "items": [ { "id": "123" }, { "id": "456" } ] }
 */
data class BookSearchResponse(
    @SerializedName("items") val items: List<BookItem>?
)

/**
 * Represents a single book in the search results.
 * We only care about extracting the ID here.
 */
data class BookItem(
    @SerializedName("id") val id: String
)


// --- 2. Models for the Book Detail Request ---

/**
 * The response when querying a specific book by ID.
 * Contains the volume details.
 */
data class BookDetailResponse(
    @SerializedName("id") val id: String,
    @SerializedName("volumeInfo") val volumeInfo: VolumeInfo
)

/**
 * Holds the actual details of the book.
 * Notice we use `?` (nullable). APIs are unpredictable! Some books might not have a title or images.
 */
data class VolumeInfo(
    @SerializedName("title") val title: String?,
    @SerializedName("imageLinks") val imageLinks: ImageLinks?
)

/**
 * Holds the URL strings for the cover images.
 */
data class ImageLinks(
    @SerializedName("thumbnail") val thumbnail: String?
) {
    /**
     * The codelab explicitly states we must replace "http" with "https"
     * for the images to load properly on modern Android devices.
     */
    val httpsThumbnail: String?
        get() = thumbnail?.replace("http://", "https://")
}