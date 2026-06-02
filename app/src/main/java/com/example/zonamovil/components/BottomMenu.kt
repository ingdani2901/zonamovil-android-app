package com.example.zonamovil.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun BottomMenu(navController: NavController, token: String) { // Asegúrate que reciba 'token'
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
            label = { Text("Inicio") },
            selected = false,
            onClick = { /* Ya estamos en Dashboard, o puedes volver con popBackStack */ }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.List, contentDescription = "Inventario") },
            label = { Text("Inventario") },
            selected = false,
            onClick = { navController.navigate("inventario/$token") } // Usa el token aquí
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Build, contentDescription = "Reparaciones") },
            label = { Text("Reparaciones") },
            selected = false,
            onClick = { navController.navigate("reparaciones/$token") } // Usa el token aquí
        )
    }
}