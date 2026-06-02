package com.example.zonamovil.network

data class LoginResponse(
    val token: String?,
    val usuario: Usuario?, // Mantiene lo que ya tienes
    val user: Usuario?    // Agregamos esto para que el LoginScreen no de error
)

data class Usuario(
    val id_usuario: Int?,
    val nombre: String,
    val email: String?
)