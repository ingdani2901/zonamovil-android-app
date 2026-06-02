package com.example.zonamovil.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zonamovil.components.BottomMenu
import com.example.zonamovil.network.Equipo // IMPORTANTE: Usa el de network
import com.example.zonamovil.network.RetrofitInstance

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventarioScreen(navController: NavController, token: String) {
    var query by remember { mutableStateOf("") }
    var listaEquipos by remember { mutableStateOf(listOf<Equipo>()) }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitInstance.api.getInventario("Bearer $token")
            listaEquipos = response
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    val filtrados = listaEquipos.filter {
        it.modelo.contains(query, ignoreCase = true) || it.marca.contains(query, ignoreCase = true)
    }

    Scaffold(
        bottomBar = { BottomMenu(navController, token) },
        floatingActionButton = {
            FloatingActionButton(onClick = {}, containerColor = Color(0xFF8E2DE2)) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            }
        },
        containerColor = Color(0xFF0F172A)
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Inventario Real", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar...", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Cyan) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.Cyan)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filtrados) { equipo -> EquipoCard(equipo) }
                }
            }
        }
    }
}

@Composable
fun EquipoCard(equipo: Equipo) {
    Card(
        modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(0.1f), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.05f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(equipo.modelo, color = Color.White, fontWeight = FontWeight.Bold)
                Text(equipo.marca, color = Color.Gray, fontSize = 12.sp)
            }
            Text("$${equipo.precio_venta}", color = Color.Cyan, fontWeight = FontWeight.Black)
        }
    }
}