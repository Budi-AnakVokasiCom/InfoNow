package com.example.infonow.data

import com.example.infonow.NewsApi

class NewsRepository {

    // Fungsi ini sekarang langsung mengambil data dari API
    suspend fun getTopHeadlines(): List<Article> {
        return try {
            NewsApi.retrofitService.getTopHeadlines().articles
        } catch (e: Exception) {
            // Jika ada error, kembalikan daftar kosong
            e.printStackTrace()
            emptyList()
        }
    }
}
