package com.example.bookshelfapp

import android.app.Application
import com.example.bookshelfapp.data.AppContainer
import com.example.bookshelfapp.data.DefaultAppContainer

class BookshelfApplication : Application() {

    // This container will be available globally in our app
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        // Initialize the container when the app starts
        container = DefaultAppContainer()
    }
}