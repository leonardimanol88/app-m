package com.example.proyect0.repository

import com.example.proyect0.data.Carga
import com.example.proyect0.data.CargaDao
import com.example.proyect0.data.Usuario
import kotlinx.coroutines.flow.Flow
import com.example.proyect0.data.SesionManager
import com.example.proyect0.data.UsuarioDao
import java.util.Calendar


class CargaRepository(private val cargaDao: CargaDao, private val sessionManager: SesionManager) {


    fun obtenerIdUsuario(): Int = sessionManager.obtenerIdUsuario()

    fun obtenerCargasDelUsuario(): Flow<List<Carga>> =
        cargaDao.obtenerCargasPorUsuario(sessionManager.obtenerIdUsuario())

    suspend fun insertar(carga: Carga) {
        cargaDao.insertarCarga(carga.copy(usuarioId = sessionManager.obtenerIdUsuario()))
    }
    suspend fun borrar(carga: Carga) = cargaDao.borrar(carga)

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

    suspend fun contarCargasDelMes(): Int {
        val (desde, hasta) = rangoDelMes()
        return cargaDao.contarCargasEntre(
            sessionManager.obtenerIdUsuario(),
            desde,
            hasta
        )
    }

    suspend fun obtenerCargasDelMes(): List<Carga> {
        val (desde, hasta) = rangoDelMes()
        return cargaDao.obtenerCargasEntre(sessionManager.obtenerIdUsuario(), desde, hasta)
    }


}