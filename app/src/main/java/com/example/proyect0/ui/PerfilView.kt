package com.example.proyect0.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.proyect0.BuildConfig

@Composable
fun PerfilView(
    viewModel: PerfilViewModel,
    onVolverClick: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()

    var mostrarDialogoPresupuesto by remember { mutableStateOf(false) }
    var montoInput by remember { mutableStateOf("") }
    var errorMonto by remember { mutableStateOf<String?>(null) }
    val mensajeError = estado.error

    LaunchedEffect(Unit) {
        viewModel.cargarPerfil()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onVolverClick,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant))
            { Text("← Volver") }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (estado.cargando) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (mensajeError != null) {
            Column(
                modifier = Modifier.padding(vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = mensajeError,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = { viewModel.cargarPerfil() }) { Text("Reintentar") }
            }
        } else {
            //avatar
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = estado.nombreUsuario.firstOrNull()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSecondary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = estado.nombreUsuario,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Miembro desde ${estado.fechaRegistro}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 2 tarjetas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Default.LocalGasStation,
                    titulo = "Cargas este mes",
                    valor = estado.cargasDelMes.toString()
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Default.AttachMoney,
                    titulo = "Gasto este mes",
                    valor = "$${"%.2f".format(estado.gastoDelMes)}"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            //
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(16.dp)) {

                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Savings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Presupuesto mensual",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        TextButton(onClick = {
                            montoInput = if (estado.presupuestoMensual > 0)
                                "%.2f".format(estado.presupuestoMensual)
                            else ""
                            errorMonto = null
                            mostrarDialogoPresupuesto = true
                        }) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Editar")
                        }
                    }

                    // Monto
                    Text(
                        text = if (estado.presupuestoMensual > 0)
                            "$${"%.2f".format(estado.presupuestoMensual)}"
                        else
                            "No configurado",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (estado.presupuestoMensual > 0)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Mini barra de progreso
                    if (estado.presupuestoMensual > 0) {
                        val porcentaje = (estado.gastoDelMes / estado.presupuestoMensual)
                            .toFloat()
                            .coerceIn(0f, 1f)
                        val colorBarra = when {
                            porcentaje < 0.8f -> MaterialTheme.colorScheme.primary
                            porcentaje <= 1f   -> MaterialTheme.colorScheme.tertiary
                            else               -> MaterialTheme.colorScheme.error
                        }
                        val restante = estado.presupuestoMensual - estado.gastoDelMes

                        Spacer(Modifier.height(12.dp))

                        LinearProgressIndicator(
                            progress = { porcentaje },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = colorBarra,
                            trackColor = MaterialTheme.colorScheme.surface
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = if (restante >= 0)
                                "Te quedan $${"%.2f".format(restante)}"
                            else
                                "Te pasaste por $${"%.2f".format(-restante)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (restante >= 0)
                                MaterialTheme.colorScheme.onSurfaceVariant
                            else
                                MaterialTheme.colorScheme.error,
                            fontWeight = if (restante < 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        //
        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Versión ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                viewModel.cerrarSesion()
                onCerrarSesion()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Cerrar sesión")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // dialogo editar pre
    if (mostrarDialogoPresupuesto) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoPresupuesto = false },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("Presupuesto mensual") },
            text = {
                Column {
                    Text(
                        "Define cuánto quieres gastar en gasolina este mes. La barra de Home lo compara con tu gasto real.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = montoInput,
                        onValueChange = {
                            montoInput = it
                            errorMonto = null
                        },
                        label = { Text("Monto en MXN") },
                        leadingIcon = { Text("$") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = errorMonto != null,
                        supportingText = errorMonto?.let {
                            { Text(it, color = MaterialTheme.colorScheme.error) }
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val monto = montoInput.toDoubleOrNull()
                    errorMonto = when {
                        montoInput.isBlank() -> "Ingresa un monto"
                        monto == null -> "Monto inválido"
                        monto < 0 -> "El monto no puede ser negativo"
                        else -> null
                    }
                    if (errorMonto == null && monto != null) {
                        viewModel.actualizarPresupuesto(monto) { exito ->
                            if (exito) {
                                mostrarDialogoPresupuesto = false
                            } else {
                                errorMonto = "No se pudo guardar. Revisa tu conexión."
                            }
                        }
                    }
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoPresupuesto = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// StatCard: tarjeta pequeña reutilizable con ícono
@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    icono: ImageVector,
    titulo: String,
    valor: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = valor,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}