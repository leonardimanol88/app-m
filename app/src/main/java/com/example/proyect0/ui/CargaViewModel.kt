package com.example.proyect0.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyect0.data.Carga
import com.example.proyect0.repository.CargaRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

import androidx.lifecycle.viewModelScope
import com.example.proyect0.repository.FuelPriceRepository
import com.example.proyect0.repository.PrecioGasolina
import com.example.proyect0.data.esDelMesActual
import com.example.proyect0.repository.UsuarioRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Date

sealed interface FuelPriceUiState {
    data object Loading : FuelPriceUiState
    data class Success(val precio: PrecioGasolina) : FuelPriceUiState
    data class Error(val mensaje: String) : FuelPriceUiState
}

class CargaViewModel(private val repository: CargaRepository, private val fuelPriceRepository: FuelPriceRepository, private val usuarioRepository: UsuarioRepository) : ViewModel() {
//    val todasLasCargas = repository.obtenerCargasDelUsuario()
    private val _idUsuario = MutableStateFlow(-1)
    private val _fuelPriceState = MutableStateFlow<FuelPriceUiState>(FuelPriceUiState.Loading)
    val fuelPriceState: StateFlow<FuelPriceUiState> = _fuelPriceState.asStateFlow()

    private val _presupuesto = MutableStateFlow(0.0)
    val presupuesto: StateFlow<Double> = _presupuesto.asStateFlow()

    fun agregarCarga(kilometraje: Int, litros: Double, costo: Double) {

        val usuario = repository.obtenerIdUsuario()

        // viewModelScope asegura que esto se ejecute sin congelar la app
        viewModelScope.launch {

            val nuevaCarga = Carga(
                usuarioId = usuario,
                kilometraje = kilometraje,
                litros = litros,
                costo = costo
            )
            repository.insertar(nuevaCarga)
        }
    }

    fun borrarCarga(carga: Carga) { viewModelScope.launch { repository.borrar(carga) } }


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
    @OptIn(ExperimentalCoroutinesApi::class)
    val todasLasCargas: StateFlow<List<Carga>> = _idUsuario
        .flatMapLatest { repository.obtenerCargasDelUsuario() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun actualizarUsuario() {
        _idUsuario.value = repository.obtenerIdUsuario()
    }

    val cargasEsteMes: StateFlow<Int> = todasLasCargas
        .map { lista -> lista.count { it.esDelMesActual() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun generarReportePdf(directorio: File, onListo: (File?) -> Unit) {
        viewModelScope.launch {
            val archivo = withContext(Dispatchers.IO) {
                val cargas = repository.obtenerCargasDelMes()
                if (cargas.isEmpty()) return@withContext null

                val ahora = Date()
                val mes = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(ahora)
                val nombre = "reporte_cargas_${SimpleDateFormat("yyyy_MM", Locale.US).format(ahora)}.pdf"
                val destino = File(directorio, nombre)

                PdfGenerador.generar(cargas, "Reporte de cargas - $mes", destino)
                destino
            }
            onListo(archivo)
        }
    }

    val gastoEsteMes: StateFlow<Double> = todasLasCargas
        .map { lista -> lista.filter { it.esDelMesActual() }.sumOf { it.costo } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)


    fun cargarPresupuesto() {
        viewModelScope.launch {
            val usuario = usuarioRepository.obtenerUsuarioActual()
            _presupuesto.value = usuario?.presupuestoMensual ?: 0.0
        }
    }

    fun setPresupuesto(monto: Double) { _presupuesto.value = monto }

    fun clearSession() {
        _idUsuario.value = -1
        _presupuesto.value = 0.0
    }

}