package com.example.proyect0.repository

import com.example.proyect0.data.ApiService
import com.example.proyect0.data.CargaDto
import com.example.proyect0.data.CargaRequest
import kotlinx.coroutines.flow.Flow

import java.util.Calendar


class CargaRepository(private val api: ApiService) {


//    fun obtenerIdUsuario(): Int = sessionManager.obtenerIdUsuario()

    suspend fun obtenerCargas(): Result<List<CargaDto>> = runCatching {
        api.cargas()
    }

    suspend fun agregar(kilometraje: Int, litros: Double, costo: Double): Result<CargaDto> = runCatching {
        api.crearCarga(CargaRequest(kilometraje, litros, costo))
    }

    suspend fun borrar(id: Int): Result<Unit> = runCatching {
        api.borrarCarga(id)
    }

    private fun rangoDelMes(): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val inicio = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        return Pair(inicio, cal.timeInMillis)
    }

    suspend fun contarCargasDelMes(): Int =
        obtenerCargasDelMes().getOrNull()?.size ?: 0

    suspend fun obtenerCargasDelMes(): Result<List<CargaDto>> = runCatching {
        val (desde, hasta) = rangoDelMes()
        api.cargas(desde, hasta)
    }

//    suspend fun obtenerCargasDelMes(): List<Carga> {
//        val (desde, hasta) = rangoDelMes()
//        return cargaDao.obtenerCargasEntre(sessionManager.obtenerIdUsuario(), desde, hasta)
//    }


}