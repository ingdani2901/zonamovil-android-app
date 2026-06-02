package com.example.zonamovil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.zonamovil.screens.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "login") {
                composable("login") {
                    LoginScreen(navController)
                }

                composable(
                    route = "dashboard/{nombre}/{token}",
                    arguments = listOf(
                        navArgument("nombre") { type = NavType.StringType },
                        navArgument("token") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val nombre = backStackEntry.arguments?.getString("nombre") ?: "Usuario"
                    val token = backStackEntry.arguments?.getString("token") ?: ""
                    DashboardScreen(navController, nombre, token)
                }

                composable("inventario/{token}") { backStackEntry ->
                    val token = backStackEntry.arguments?.getString("token") ?: ""
                    InventarioScreen(navController, token)
                }

                composable("reparaciones/{token}") { backStackEntry ->
                    val token = backStackEntry.arguments?.getString("token") ?: ""
                    ReparacionesScreen(navController, token)
                }
            }
        }
    }
}