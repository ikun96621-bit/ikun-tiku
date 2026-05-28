package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.DashboardScreen
import com.example.ui.FavoritesScreen
import com.example.ui.PracticeScreen
import com.example.ui.QuestionCreatorScreen
import com.example.ui.QuizViewModel
import com.example.ui.WrongBookScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    QuizAppNavigation()
                }
            }
        }
    }
}

@Composable
fun QuizAppNavigation() {
    val navController = rememberNavController()
    val viewModel: QuizViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {
        composable("dashboard") {
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToPractice = { navController.navigate("practice") },
                onNavigateToWrongBook = { navController.navigate("wrong_book") },
                onNavigateToFavorites = { navController.navigate("favorites") },
                onNavigateToCreator = { navController.navigate("creator") }
            )
        }
        composable("practice") {
            PracticeScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("wrong_book") {
            WrongBookScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onStartPractice = { navController.navigate("practice") }
            )
        }
        composable("favorites") {
            FavoritesScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onStartPractice = { navController.navigate("practice") }
            )
        }
        composable("creator") {
            QuestionCreatorScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
