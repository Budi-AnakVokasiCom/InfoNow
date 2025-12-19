package com.example.infonow

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.infonow.R
import com.example.infonow.data.Article
import com.example.infonow.data.Source
import com.example.infonow.ui.common.InfoNowAppBar
import com.example.infonow.ui.theme.InfoNowTheme
import com.example.infonow.ui.theme.MainTextColor
import com.example.infonow.ui.viewmodel.NewsViewModel

@Composable
fun HomeScreenRoute(
    newsViewModel: NewsViewModel,
    onArticleClick: (Article) -> Unit,
    onProfileClick: () -> Unit
) {
    val articles by newsViewModel.news.observeAsState(initial = emptyList())
    val isLoading by newsViewModel.isLoading.observeAsState(initial = true)

    HomeScreen(
        articles = articles,
        isLoading = isLoading,
        onRefresh = { newsViewModel.fetchTopHeadlines() },
        onArticleClick = onArticleClick,
        onProfileClick = onProfileClick
    )
}

@Composable
fun HomeScreen(
    articles: List<Article>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onArticleClick: (Article) -> Unit,
    onProfileClick: () -> Unit
) {
    InfoNowAppBar(
        title = {
            Image(
                painter = painterResource(id = R.drawable.logotopbar),
                contentDescription = "App Logo",
                modifier = Modifier.height(32.dp)
            )
        },
        onNavigateToHome = { /* Already on home screen */ },
        onNavigateToProfile = onProfileClick,
        actions = {
            IconButton(onClick = { /* TODO: Implement search */ }) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF0F0F0))
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (articles.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Berita Highlight",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MainTextColor
                        )
                    }
                    item {
                        HeadlineNewsItem(
                            article = articles.first(),
                            onClick = { onArticleClick(articles.first()) }
                        )
                    }
                    item {
                        Text(
                            text = "Berita Lainnya",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MainTextColor,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                    items(articles.drop(1)) { article ->
                        NewsListItem(
                            article = article,
                            onClick = { onArticleClick(article) }
                        )
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(text = "Tidak ada berita yang tersedia.")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRefresh) {
                        Text("Muat Ulang")
                    }
                }
            }
        }
    }
}

@Composable
fun HeadlineNewsItem(article: Article, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column {
            AsyncImage(
                model = article.urlToImage,
                contentDescription = "Headline Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = article.title ?: "Judul tidak tersedia",
                    color = MainTextColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = article.source.name ?: "Sumber tidak diketahui",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun NewsListItem(article: Article, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = article.urlToImage,
                contentDescription = "News thumbnail",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = article.title ?: "Judul tidak tersedia",
                    color = MainTextColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.description ?: "",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.source.name ?: "Sumber tidak diketahui",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val sampleArticle = Article(
        url = "",
        source = Source(id = "", name = "Contoh.com"),
        author = "John Doe",
        title = "Ini Adalah Contoh Judul Berita yang Cukup Panjang untuk Pratinjau",
        description = "Ini adalah deskripsi singkat dari artikel berita. Teks ini akan menjelaskan isi dari berita secara ringkas dan padat.",
        urlToImage = "https://via.placeholder.com/400x200",
        publishedAt = "",
        content = ""
    )
    InfoNowTheme {
        HomeScreen(
            articles = List(5) { sampleArticle },
            isLoading = false,
            onRefresh = {},
            onArticleClick = {},
            onProfileClick = {}
        )
    }
}

@Preview(showBackground = true, name = "No News State")
@Composable
fun HomeScreenNoNewsPreview() {
    InfoNowTheme {
        HomeScreen(
            articles = emptyList(),
            isLoading = false,
            onRefresh = {},
            onArticleClick = {},
            onProfileClick = {}
        )
    }
}
