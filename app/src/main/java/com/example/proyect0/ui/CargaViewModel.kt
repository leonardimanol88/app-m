package com.example.proyect0.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyect0.repository.CargaRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

import androidx.lifecycle.viewModelScope
import com.example.proyect0.data.CargaDto
import com.example.proyect0.repository.FuelPriceRepository
import com.example.proyect0.repository.PrecioGasolina
import com.example.proyect0.data.esDelMesActual
import com.example.proyect0.data.mensajeDeConexion
import com.example.proyect0.repository.UsuarioRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Date

sealed interface FuelPriceUiState {
    data object Loading : FuelPriceUiState
    data class Success(val precio: PrecioGasolina) : FuelPriceUiState
    data class Error(val mensaje: String) : FuelPriceUiState
}

class CargaViewModel(private val repository: CargaRepository, private val fuelPriceRepository: FuelPriceRepository, private val usuarioRepository: UsuarioRepository) : ViewModel() {

    private val _todasLasCargas = MutableStateFlow<List<CargaDto>>(emptyList())
    val todasLasCargas: StateFlow<List<CargaDto>> = _todasLasCargas.asStateFlow()
    private val _fuelPriceState = MutableStateFlow<FuelPriceUiState>(FuelPriceUiState.Loading)
    val fuelPriceState: StateFlow<FuelPriceUiState> = _fuelPriceState.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()


    fun cargarCargas() {
        viewModelScope.launch {
            repository.obtenerCargas().fold(
                onSuccess = {
                    _todasLasCargas.value = it
                    _error.value = null
                },
                onFailure = { _error.value = mensajeDeConexion(it) }
            )
        }
    }

    // se llama al cerrar sesion para que el siguiente usuario no vea datos del  anterior , en el main
    fun limpiarCargas() {
        _todasLasCargas.value = emptyList()
    }
    fun agregarCarga(kilometraje: Int, litros: Double, costo: Double, onResultado: (Boolean) -> Unit) {
        viewModelScope.launch {
            repository.agregar(kilometraje, litros, costo).fold(
                onSuccess = {
                    cargarCargas()
                    onResultado(true)
                },
                onFailure = {
                    Log.e("CargaViewModel", "No se pudo guardar la carga", it)
                    onResultado(false)
                }
            )
        }
    }

    fun borrarCarga(carga: CargaDto) {
        viewModelScope.launch {
            repository.borrar(carga.id).fold(
                onSuccess = { _todasLasCargas.value = _todasLasCargas.value.filter { it.id != carga.id } },
                onFailure = { Log.e("CargaViewModel", "No se pudo borrar la carga", it) }
            )
        }
    }

    fun cargarPrecioGasolina() {
        viewModelScope.launch {
            _fuelPriceState.value = FuelPriceUiState.Loading
            val resultado = fuelPriceRepository.obtenerPrecioGasolinaMexico()
            _fuelPriceState.value = resultado.fold(
                onSuccess = { FuelPriceUiState.Success(it) },
                onFailure = { FuelPriceUiState.Error(it.message ?: "Error desconocido") }
            )

        }

    }

    val gastoEsteMes: StateFlow<Double> = todasLasCargas
        .map { lista -> lista.filter { it.esDelMesActual() }.sumOf { it.costo } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun generarReportePdf(directorio: File, onListo: (File?) -> Unit) {
        viewModelScope.launch {
            val archivo = withContext(Dispatchers.IO) {
                val cargas = repository.obtenerCargasDelMes().getOrNull()
                if (cargas.isNullOrEmpty()) return@withContext null

                val ahora = Date()
                val mes = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(ahora)
                val nombre = "reporte_cargas_${SimpleDateFormat("yyyy_MM", Locale.US).format(ahora)}.pdf"
                val destino = File(directorio, nombre)

                // el servidor las manda de la más reciente a la más antigua; el PDF va en orden cronológico
                PdfGenerador.generar(cargas.sortedBy { it.fecha }, "Reporte de cargas - $mes", destino)
                destino
            }
            onListo(archivo)
        }
    }

}