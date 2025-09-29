package com.example.moneymitra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.moneymitra.auth.AuthScreen
import com.example.moneymitra.auth.AuthViewModel
import com.example.moneymitra.ui.screens.AddExpenseScreen
import com.example.moneymitra.ui.screens.DashboardScreen
import com.example.moneymitra.ui.screens.ExpenseListScreen
import com.example.moneymitra.ui.screens.InputScreen
import com.example.moneymitra.ui.screens.WelcomeScreen
import com.example.moneymitra.ui.theme.MoneyMitraTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoneyMitraTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val authVm: AuthViewModel = hiltViewModel()
    val authState by authVm.state.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") {
            WelcomeScreen(navController)
        }

        composable("dashboard") {
            DashboardScreen(
                navController = navController,
                onLoginClicked = {
                    navController.navigate("auth")
                },
                isLoggedIn = authVm.isLoggedIn()
            )
        }

        composable("input") {
            InputScreen(navController)
        }

        composable("auth") {
            AuthScreen(
                state = authState,
                navController = navController
            )
        }

        composable("expense") {
            AddExpenseScreen(navController)
        }
        composable("expenseList") {
            ExpenseListScreen(navController)
        }
    }
}