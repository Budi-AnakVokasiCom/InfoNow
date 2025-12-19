package com.example.infonow.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.infonow.R
import com.example.infonow.ui.theme.InfoNowTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1500) // Tunggu selama 1,5 detik
        onTimeout()   // Panggil callback setelah waktu tunggu selesai
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logoinfo),
            contentDescription = "App Logo",
            modifier = Modifier.size(200.dp) // Atur ukuran logo sesuai kebutuhan
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    InfoNowTheme {
        SplashScreen(onTimeout = {})
    }
}
