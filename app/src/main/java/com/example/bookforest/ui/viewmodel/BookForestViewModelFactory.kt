package com.example.bookforest.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bookforest.data.repository.BookForestRepository
import com.example.bookforest.data.social.SocialRepository

class BookForestViewModelFactory(
    private val repository: BookForestRepository,
    private val socialRepository: SocialRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookForestViewModel::class.java)) {
            return BookForestViewModel(repository, socialRepository) as T
        }
        throw IllegalArgumentException("Bilinmeyen ViewModel sınıfı: ${modelClass.name}")
    }
}
