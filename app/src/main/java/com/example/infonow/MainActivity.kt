package com.example.infonow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.infonow.auth.LoginScreen
import com.example.infonow.auth.RegisterScreen
import com.example.infonow.data.Article
import com.example.infonow.onboarding.OnboardingScreen
import com.example.infonow.profile.ProfileScreen
import com.example.infonow.splash.SplashScreen
import com.example.infonow.ui.theme.InfoNowTheme
import com.example.infonow.ui.viewmodel.NewsViewModel
import com.example.infonow.util.SessionManager

class MainActivity : ComponentActivity() {
    private val newsViewModel: NewsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            InfoNowTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val context = LocalContext.current
                    val sessionManager = SessionManager(context)
                    val navController = rememberNavController()
                    
                    val startDestination = if (sessionManager.isLoggedIn()) "home" else "splash"

                    NavHost(navController = navController, startDestination = startDestination) {
                        composable("splash") {
                            SplashScreen(onTimeout = {
                                navController.navigate("onboarding") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            })
                        }
                        composable("onboarding") {
                            OnboardingScreen(onOnboardingFinished = {
                                navController.navigate("login")
                            })
                        }
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onNavigateToRegister = {
                                    navController.navigate("register")
                                }
                            )
                        }
                        composable("register") {
                            RegisterScreen(
                                onRegisterSuccess = {
                                    navController.navigate("login") { 
                                        popUpTo("register") { inclusive = true }
                                    }
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("home") {
                            HomeScreenRoute(
                                newsViewModel = newsViewModel,
                                onArticleClick = {
                                    navController.currentBackStackEntry?.savedStateHandle?.set("article", it)
                                    navController.navigate("detail")
                                },
                                onProfileClick = {
                                    navController.navigate("profile")
                                }
                            )
                        }
                        composable("detail") {
                            val article = navController.previousBackStackEntry?.savedStateHandle?.get<Article>("article")
                            if (article != null) {
                                DetailScreen(article = article)
                            }
                        }
                        composable("profile") {
                            ProfileScreen(
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onLogoutClick = {
                                    sessionManager.logoutUser()
                                    navController.navigate("splash") { 
                                        popUpTo(navController.graph.id) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
