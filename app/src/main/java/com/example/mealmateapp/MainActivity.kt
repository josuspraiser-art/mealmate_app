package com.example.mealmateapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mealmateapp.data.session.SessionManager
import com.example.mealmateapp.ui.screen.DashboardScreen
import com.example.mealmateapp.ui.screen.GroceryScreen
import com.example.mealmateapp.ui.screen.LoginScreen
import com.example.mealmateapp.ui.screen.MealScreen
import com.example.mealmateapp.ui.screen.RecipeScreen
import com.example.mealmateapp.ui.screen.SignUpScreen
import com.example.mealmateapp.ui.theme.MealMateAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MealMateAppTheme {
                val navController = rememberNavController()

                LaunchedEffect(Unit) {
                    sessionManager.sessionExpired.collectLatest {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }

                val startDestination = if (sessionManager.hasToken()) "dashboard" else "login"

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate("dashboard") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onNavigateToSignUp = {
                                    navController.navigate("signup")
                                }
                            )
                        }
                        composable("signup") {
                            SignUpScreen(
                                onSignUpSuccess = {
                                    navController.navigate("login") {
                                        popUpTo("signup") { inclusive = true }
                                    }
                                },
                                onNavigateToLogin = {
                                    navController.navigate("login") {
                                        popUpTo("signup") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("dashboard") {
                            DashboardScreen(
                                onNavigateToGroceries = {
                                    navController.navigate("groceries")
                                },
                                onNavigateToRecipes = {
                                    navController.navigate("recipes")
                                },
                                onNavigateToMeals = {
                                    navController.navigate("meals")
                                },
                                onLogout = {
                                    sessionManager.clearSession()
                                    navController.navigate("login") {
                                        popUpTo("dashboard") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("groceries") {
                            GroceryScreen(
                                onNavigateToDashboard = {
                                    navController.navigate("dashboard") {
                                        popUpTo("dashboard") { inclusive = true }
                                    }
                                },
                                onNavigateToRecipes = {
                                    navController.navigate("recipes")
                                },
                                onNavigateToMeals = {
                                    navController.navigate("meals")
                                },
                                onLogout = {
                                    sessionManager.clearSession()
                                    navController.navigate("login") {
                                        popUpTo("groceries") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("recipes") {
                            RecipeScreen(
                                onNavigateToDashboard = {
                                    navController.navigate("dashboard") {
                                        popUpTo("dashboard") { inclusive = true }
                                    }
                                },
                                onNavigateToGroceries = {
                                    navController.navigate("groceries")
                                },
                                onNavigateToMeals = {
                                    navController.navigate("meals")
                                },
                                onLogout = {
                                    sessionManager.clearSession()
                                    navController.navigate("login") {
                                        popUpTo("recipes") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("meals") {
                            MealScreen(
                                onNavigateToDashboard = {
                                    navController.navigate("dashboard") {
                                        popUpTo("dashboard") { inclusive = true }
                                    }
                                },
                                onNavigateToGroceries = {
                                    navController.navigate("groceries")
                                },
                                onNavigateToRecipes = {
                                    navController.navigate("recipes")
                                },
                                onLogout = {
                                    sessionManager.clearSession()
                                    navController.navigate("login") {
                                        popUpTo("meals") { inclusive = true }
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