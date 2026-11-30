package com.example.proyect0.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyect0.data.CargaDto
import com.example.proyect0.data.mensajeDeConexion
import com.example.proyect0.repository.CargaRepository
import com.example.proyect0.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PerfilUiState(
    val nombreUsuario: String = "",
    val fechaRegistro: String = "",
    val cargasDelMes: Int = 0,
    val usuarioId: Int? = null,
    val gastoDelMes: Double = 0.0,
    val presupuestoMensual: Double = 0.0,
    val cargando: Boolean = true,
    val error: String? = null
)

class PerfilViewModel(private val repository: UsuarioRepository, private val cargaRepository: CargaRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    fun cargarPerfil() {
        viewModelScope.launch {
            _uiState.value = PerfilUiState(cargando = true)

            // si el perfil falla, no se intenta lo demas
            val usuario = repository.obtenerUsuarioActual().getOrElse {
                mostrarError(it)
                return@launch
            }
            val cargas = cargaRepository.obtenerCargasDelMes().getOrElse {
                mostrarError(it)
                return@launch
            }

            _uiState.value = PerfilUiState(
                nombreUsuario = usuario.nombreUsuario,
                fechaRegistro = formatearFecha(usuario.fechaRegistro),
                cargasDelMes = cargas.size,
                usuarioId = usuario.id,
                gastoDelMes = cargas.sumOf { it.costo },
                presupuestoMensual = usuario.presupuestoMensual,
                cargando = false
            )
        }
    }

    private fun mostrarError(error: Throwable) {
        _uiState.value = PerfilUiState(cargando = false, error = mensajeDeConexion(error))
    }

    fun cerrarSesion() {
        repository.cerrarSesion()
        _uiState.value = PerfilUiState()
    }

    private fun formatearFecha(millis: Long): String {
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return formato.format(Date(millis))
    }

    fun actualizarPresupuesto(monto: Double, onResultado: (Boolean) -> Unit) {
        if (monto < 0) {
            onResultado(false)
            return
        }
        viewModelScope.launch {
            repository.actualizarPresupuesto(monto).fold(
                onSuccess = {
                    cargarPerfil()
                    onResultado(true)
                },
                onFailure = { onResultado(false) }
            )
        }
    }


}