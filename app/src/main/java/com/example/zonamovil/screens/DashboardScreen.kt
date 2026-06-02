package com.example.zonamovil.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.airbnb.lottie.compose.*
import com.example.zonamovil.R
import com.example.zonamovil.components.BottomMenu
import com.example.zonamovil.network.DashboardResponse
import com.example.zonamovil.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// VIEWMODEL DENTRO PARA EVITAR ERRORES DE REFERENCIA
class DashboardViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<DashboardResponse?>(null)
    val uiState = _uiState.asStateFlow()

    fun cargarDatos(token: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getDashboard("Bearer $token")
                if (response.isSuccessful) _uiState.value = response.body()
            } catch (e: Exception) { }
        }
    }
}

@Composable
fun DashboardScreen(
    navController: NavController,
    nombre: String,
    token: String,
    viewModel: DashboardViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.cargarDatos(token) }
    val datosApi by viewModel.uiState.collectAsState()

    // FONDO ANIMADO
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 2000f,
        animationSpec = infiniteRepeatable(tween(15000, easing = LinearEasing), RepeatMode.Reverse),
        label = "offset"
    )

    val animatedBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF6A11CB), Color(0xFF2575FC), Color(0xFF8E2DE2)),
        start = Offset(0f, 0f),
        end = Offset(offset, offset)
    )

    Scaffold(
        bottomBar = { BottomMenu(navController, token) },
        containerColor = Color.Transparent
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().background(animatedBrush).padding(padding).padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lottie_hello))
                LottieAnimation(composition, iterations = LottieConstants.IterateForever, modifier = Modifier.size(60.dp))
                Column {
                    Text("¡Qué tal, $nombre!", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("ZON@MOVIL está activo ✨", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { DashboardCard("Equipos", datosApi?.equipos ?: "0", R.raw.lottie_phone) }
                item { DashboardCard("Reparaciones", datosApi?.reparaciones ?: "0", R.raw.lottie_build) }
                item { DashboardCard("Ventas Hoy", datosApi?.ventas ?: "0", R.raw.lottie_cart) }
                item { DashboardCard("Clientes", datosApi?.clientes ?: "0", R.raw.lottie_users) }
            }
        }
    }
}

@Composable
fun DashboardCard(title: String, value: String, lottieRes: Int) {
    val valorFinal = value.filter { it.isDigit() }.toIntOrNull() ?: 0
    val animatedValue by animateIntAsState(targetValue = valorFinal, animationSpec = tween(2000), label = "count")

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.height(150.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            val comp by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieRes))
            LottieAnimation(comp, iterations = LottieConstants.IterateForever, modifier = Modifier.size(45.dp))
            Column {
                Text(animatedValue.toString(), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(title, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            }
        }
    }
}