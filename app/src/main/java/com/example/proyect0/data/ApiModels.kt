package com.example.proyect0.data

import kotlinx.serialization.Serializable
import java.util.Calendar

@Serializable
data class CredencialesRequest(val nombreUsuario: String, val contrasena: String)

@Serializable
data class PerfilResponse(
    val id: Int,
    val nombreUsuario: String,
    val fechaRegistro: Long,
    val presupuestoMensual: Double
)

@Serializable
data class LoginResponse(val token: String, val usuario: PerfilResponse)

@Serializable
data class MensajeResponse(val mensaje: String)

@Serializable
data class PresupuestoRequest(val presupuestoMensual: Double)

@Serializable
data class CargaRequest(val kilometraje: Int, val litros: Double, val costo: Double)

@Serializable
data class CargaDto(
    val id: Int,
    val fecha: Long,
    val kilometraje: Int,
    val litros: Double,
    val costo: Double
)

fun CargaDto.esDelMesActual(): Boolean {
    val ahora = Calendar.getInstance()
    val fechaCarga = Calendar.getInstance().apply { timeInMillis = fecha }
    return ahora.get(Calendar.YEAR) == fechaCarga.get(Calendar.YEAR) &&
            ahora.get(Calendar.MONTH) == fechaCarga.get(Calendar.MONTH)
}