package com.example.zonamovil.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zonamovil.components.BottomMenu
import com.example.zonamovil.network.Reparacion // IMPORTANTE
import com.example.zonamovil.network.RetrofitInstance

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReparacionesScreen(navController: NavController, token: String) {
    var searchText by remember { mutableStateOf("") }
    var listaReparaciones by remember { mutableStateOf(listOf<Reparacion>()) }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitInstance.api.getReparaciones("Bearer $token")
            listaReparaciones = response
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            Toast.makeText(context, "Error al cargar", Toast.LENGTH_SHORT).show()
        }
    }

    val listaFiltrada = listaReparaciones.filter {
        it.cliente.contains(searchText, ignoreCase = true) || it.modelo.contains(searchText, ignoreCase = true)
    }

    val gradient = Brush.verticalGradient(listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0)))

    Scaffold(
        bottomBar = { BottomMenu(navController, token) },
        floatingActionButton = {
            FloatingActionButton(onClick = {}, containerColor = Color(0xFF10B981)) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().background(gradient).padding(paddingValues)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Reparaciones", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Buscar...", color = Color.White.copy(0.6f)) },
                    shape = RoundedCornerShape(15.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally), color = Color.White)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(listaFiltrada) { rep -> ReparacionCard(rep) }
                    }
                }
            }
        }
    }
}

@Composable
fun ReparacionCard(rep: Reparacion) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
        modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(0.2f), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(rep.cliente, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("${rep.marca} ${rep.modelo}", color = Color.White.copy(0.7f))
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(rep.estado, color = Color.Yellow, fontWeight = FontWeight.Medium)
                Text("$${rep.costo_estimado}", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}