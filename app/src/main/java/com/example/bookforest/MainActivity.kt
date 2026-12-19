package com.example.bookforest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookforest.data.local.BookForestDatabase
import com.example.bookforest.data.remote.RetrofitClient
import com.example.bookforest.data.repository.BookForestRepository
import com.example.bookforest.data.social.NudgeNotificationHelper
import com.example.bookforest.data.social.SocialRepository
import com.example.bookforest.ui.navigation.BookForestApp
import com.example.bookforest.ui.theme.BookForestTheme
import com.example.bookforest.ui.viewmodel.BookForestViewModel
import com.example.bookforest.ui.viewmodel.BookForestViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = BookForestDatabase.getInstance(applicationContext)
        val repository = BookForestRepository(
            database = database,
            openLibraryApi = RetrofitClient.openLibraryApi
        )
        val notificationHelper = NudgeNotificationHelper(applicationContext)
        val socialRepository = SocialRepository(notificationHelper)

        setContent {
            BookForestTheme {
                val viewModel: BookForestViewModel = viewModel(
                    factory = BookForestViewModelFactory(repository, socialRepository)
                )
                BookForestApp(viewModel = viewModel)
            }
        }
    }
}
