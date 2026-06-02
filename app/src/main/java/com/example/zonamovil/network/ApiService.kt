package com.example.zonamovil.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

// --- MODELOS GLOBALES (Data Classes) ---
data class Equipo(
    val id_equipo: Int,
    val marca: String,
    val modelo: String,
    val precio_venta: Double,
    val estado: String,
    val tipo_sim: String,
    val capacidad: String? = null, // Agregados para compatibilidad
    val sucursal: String? = null
)

data class Reparacion(
    val id_nota: Int,
    val cliente: String,
    val marca: String,
    val modelo: String,
    val observaciones: String?,
    val costo_estimado: Double,
    val estado: String,
    val fecha_ingreso: String? = null
)

// --- INTERFAZ ---
interface ApiService {
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/dashboard")
    suspend fun getDashboard(@Header("Authorization") token: String): Response<DashboardResponse>

    @GET("api/inventario")
    suspend fun getInventario(@Header("Authorization") token: String): List<Equipo>

    @GET("api/reparaciones")
    suspend fun getReparaciones(@Header("Authorization") token: String): List<Reparacion>
}