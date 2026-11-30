package com.example.proyect0.repository

import com.example.proyect0.data.ApiService
import com.example.proyect0.data.CredencialesRequest
import com.example.proyect0.data.PerfilResponse
import com.example.proyect0.data.PresupuestoRequest
import com.example.proyect0.data.SesionManager

class UsuarioRepository(
    private val api: ApiService,
    private val sesionManager: SesionManager
) {

    suspend fun login(usuario: String, contrasena: String): Result<PerfilResponse> = runCatching {
        val respuesta = api.login(CredencialesRequest(usuario, contrasena))
        sesionManager.guardarSesion(respuesta.token, respuesta.usuario.id)
        respuesta.usuario
    }

    suspend fun registrar(usuario: String, contrasena: String): Result<Unit> = runCatching {
        api.registro(CredencialesRequest(usuario, contrasena))
        Unit
    }

    suspend fun obtenerUsuarioActual(): Result<PerfilResponse> = runCatching {
        api.perfil()
    }

    fun cerrarSesion() {
        sesionManager.cerrarSesion()
    }

    suspend fun actualizarPresupuesto(monto: Double): Result<Unit> = runCatching {
        api.actualizarPresupuesto(PresupuestoRequest(monto))
        Unit
    }
}