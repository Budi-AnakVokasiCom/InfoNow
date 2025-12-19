package com.example.infonow.ui.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.infonow.data.Article
import com.example.infonow.data.NewsRepository
import kotlinx.coroutines.launch

class NewsViewModel : ViewModel() {

    private val repository = NewsRepository()

    private val _news = MutableLiveData<List<Article>>()
    val news: LiveData<List<Article>> = _news

    private val _isLoading = MutableLiveData<Boolean>(true)
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        fetchTopHeadlines()
    }

    fun fetchTopHeadlines() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val articles = repository.getTopHeadlines()
                _news.value = articles
                Log.d("NewsViewModel", "Successfully fetched ${articles.size} articles.")
            } catch (e: Exception) {
                Log.e("NewsViewModel", "Error fetching news: ", e)
                _news.value = emptyList() // Pastikan list tidak null saat error
            } finally {
                _isLoading.value = false
            }
        }
    }
}
