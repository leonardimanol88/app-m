package com.example.proyect0.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun CargaView(viewModel: CargaViewModel,
              onVolverClick: () -> Unit)
    {
    var kilometraje by remember { mutableStateOf("") }
    var litros by remember { mutableStateOf("") }
    var costo by remember { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }

        val context = LocalContext.current
        //  tener una variable StateFlow en CargaViewModel que exponga la lista
        val historialCargas by viewModel.todasLasCargas.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Registrar Carga de Gasolina",
            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = kilometraje,
            onValueChange = { kilometraje = it },
            label = { Text("Kilometraje actual") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = litros,
            onValueChange = { litros = it },
            label = { Text("Litros cargados") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = costo,
            onValueChange = { costo = it },
            label = { Text("Costo total ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(32.dp))


        Button(enabled = !guardando, onClick = {

            val kilometrajeNum = kilometraje.toIntOrNull() ?: 0
            val litrosNum = litros.toDoubleOrNull() ?: 0.0
            val costoNum = costo.toDoubleOrNull() ?: 0.0

            if (kilometrajeNum > 0 && costoNum > 0) {
                guardando = true
                viewModel.agregarCarga(kilometrajeNum, litrosNum, costoNum) { exito ->
                    guardando = false
                    if (exito) {
                        kilometraje = ""
                        litros = ""
                        costo = ""
                        onVolverClick()
                    } else {
                        Toast.makeText(
                            context,
                            "No se pudo guardar. Revisa tu conexión e inténtalo de nuevo.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
        ) {
            Text(if (guardando) "Guardando..." else "Guardar Carga")
        }
    }
}