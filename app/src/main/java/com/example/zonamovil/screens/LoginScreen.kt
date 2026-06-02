package com.example.zonamovil.screens

import android.widget.Toast
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zonamovil.network.LoginRequest
import com.example.zonamovil.network.RetrofitInstance
import kotlinx.coroutines.launch
import java.util.Random

@Composable
fun LoginScreen(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val infiniteTransition = rememberInfiniteTransition(label = "master")

    // --- 1. FONDO ANIMADO ORIGINAL (BRILLANTE) ---
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(tween(15000, easing = LinearEasing), RepeatMode.Reverse),
        label = "offset"
    )

    // El fondo mantiene tus colores originales del Dashboard
    val backgroundGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF6A11CB), Color(0xFF2575FC), Color(0xFF8E2DE2)),
        start = Offset(0f, 0f),
        end = Offset(offset, offset)
    )

    // --- 2. ANIMACIÓN REBOTE ---
    val titleScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale"
    )

    // --- 3. COLORES MÁS OSCUROS PARA EL TÍTULO (Para que resalte sobre el fondo claro) ---
    val colorOscuro1 by infiniteTransition.animateColor(
        initialValue = Color(0xFF12005E), // Azul Medianoche profundo
        targetValue = Color(0xFF4A0072), // Morado Real oscuro
        animationSpec = infiniteRepeatable(tween(2500), RepeatMode.Reverse), label = ""
    )
    val colorOscuro2 by infiniteTransition.animateColor(
        initialValue = Color(0xFF003366), // Azul Navy
        targetValue = Color(0xFF12005E), // Azul Medianoche
        animationSpec = infiniteRepeatable(tween(2500), RepeatMode.Reverse), label = ""
    )

    Box(
        modifier = Modifier.fillMaxSize().background(backgroundGradient),
        contentAlignment = Alignment.Center
    ) {
        StarFieldAnimation(infiniteTransition)
        FloatingTechnologyRain(infiniteTransition)

        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth().padding(24.dp).border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(32.dp))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 45.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // --- TÍTULO CON COLORES OSCUROS PARA CONTRASTE ---
                Text(
                    text = "ZON@MOVIL",
                    style = TextStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(colorOscuro1, colorOscuro2, colorOscuro1)
                        ),
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    ),
                    modifier = Modifier.scale(titleScale)
                )

                Text(
                    text = "SISTEMA DE INVENTARIO",
                    color = Color(0xFF12005E).copy(alpha = 0.6f), // Texto pequeño también oscuro
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(45.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Usuario", color = Color.White.copy(0.7f)) },
                    leadingIcon = { Icon(Icons.Default.Email, null, tint = Color.White) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(0.3f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña", color = Color.White.copy(0.7f)) },
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color.White) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(0.3f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(35.dp))

                // BOTÓN GLASS CON BORDE OSCURO
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                val response = RetrofitInstance.api.login(LoginRequest(email, password))
                                if (response.isSuccessful) {
                                    val body = response.body()
                                    navController.navigate("dashboard/${body?.usuario?.nombre ?: "Admin"}/${body?.token ?: ""}")
                                } else {
                                    Toast.makeText(context, "Error de credenciales", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Verifica conexión", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("ENTRAR", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun FloatingTechnologyRain(transition: InfiniteTransition) {
    val floatAnim by transition.animateFloat(
        initialValue = 0f, targetValue = 55f,
        animationSpec = infiniteRepeatable(tween(4000), RepeatMode.Reverse), label = ""
    )
    val items = listOf("📱", "🔧", "📱", "💻", "⚡", "⚙️", "📱", "🔌", "🔋")
    val random = Random(99)
    Box(modifier = Modifier.fillMaxSize()) {
        repeat(25) { index ->
            val posX = random.nextInt(450).dp
            val posY = random.nextInt(900).dp
            val size = (20 + random.nextInt(35)).sp
            val alpha = 0.08f + random.nextFloat() * 0.1f
            Text(
                text = items[index % items.size],
                modifier = Modifier
                    .offset(x = posX, y = posY + (if (index % 2 == 0) floatAnim.dp else -floatAnim.dp))
                    .alpha(alpha),
                fontSize = size
            )
        }
    }
}

@Composable
fun StarFieldAnimation(transition: InfiniteTransition) {
    val alpha by transition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2500), RepeatMode.Reverse), label = ""
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val random = Random(42)
        repeat(110) {
            drawCircle(
                color = Color.White.copy(alpha = alpha * random.nextFloat()),
                radius = random.nextFloat() * 2.8f,
                center = Offset(random.nextFloat() * size.width, random.nextFloat() * size.height)
            )
        }
    }
}