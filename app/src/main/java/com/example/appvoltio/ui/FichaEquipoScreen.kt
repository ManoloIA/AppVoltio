package com.example.appvoltio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appvoltio.model.Equipo
import com.example.appvoltio.model.Prueba
import com.example.appvoltio.ui.components.ImagenInteligente
import com.example.appvoltio.ui.components.MensajeError
import com.example.appvoltio.ui.components.TarjetaClima
import com.example.appvoltio.ui.components.TarjetaComparacion
import com.example.appvoltio.viewmodel.FichaEquipoViewModel

@Composable
fun FichaEquipoScreen(
    viewModel: FichaEquipoViewModel,
    onNuevaPrueba: () -> Unit,
    onEditarEquipo: () -> Unit,
    onEditarPrueba: (Int) -> Unit,
    onEliminado: () -> Unit
) {
    val equipo by viewModel.equipo.collectAsState()
    val pruebas by viewModel.pruebas.collectAsState()
    val comparacion by viewModel.comparacion.collectAsState()
    val clima by viewModel.clima.collectAsState()
    val error by viewModel.error.collectAsState()

    var confirmarEliminarEquipo by rememberSaveable { mutableStateOf(false) }
    var pruebaAEliminarId by rememberSaveable { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Ficha del equipo",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        equipo?.let { e ->
            item { TarjetaEquipo(e) }
        }

        item { TarjetaClima(clima) }

        comparacion?.let { c ->
            item { TarjetaComparacion(c) }
        }

        item { MensajeError(error) }

        item {
            Text(
                text = "Historial de pruebas",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (pruebas.isEmpty()) {
            item { Text("Este equipo aún no tiene pruebas registradas") }
        } else {
            items(pruebas, key = { it.id }) { prueba ->
                TarjetaPrueba(
                    prueba = prueba,
                    onEditar = { onEditarPrueba(prueba.id) },
                    onEliminar = { pruebaAEliminarId = prueba.id },
                    modifier = Modifier.animateItem()
                )
            }
        }

        item {
            Button(
                onClick = onNuevaPrueba,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Nueva prueba")
            }
        }

        item {
            OutlinedButton(
                onClick = onEditarEquipo,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Editar equipo")
            }
        }

        item {
            OutlinedButton(
                onClick = { confirmarEliminarEquipo = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Eliminar equipo", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (confirmarEliminarEquipo) {
        AlertDialog(
            onDismissRequest = { confirmarEliminarEquipo = false },
            title = { Text("Eliminar equipo") },
            text = {
                Text("Se eliminarán el equipo y todas sus pruebas. Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmarEliminarEquipo = false
                    viewModel.eliminar(onEliminado)
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminarEquipo = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    val pruebaAEliminar = pruebas.firstOrNull { it.id == pruebaAEliminarId }
    if (pruebaAEliminar != null) {
        AlertDialog(
            onDismissRequest = { pruebaAEliminarId = null },
            title = { Text("Eliminar prueba") },
            text = {
                Text("Se eliminará la prueba del ${pruebaAEliminar.fecha}. Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(onClick = {
                    pruebaAEliminarId = null
                    viewModel.eliminarPrueba(pruebaAEliminar)
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pruebaAEliminarId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaEquipo(equipo: Equipo) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (equipo.fotoUri != null) {
                ImagenInteligente(
                    fotoUri = equipo.fotoUri,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
            }
            Text(
                text = equipo.codigo,
                style = MaterialTheme.typography.titleLarge
            )
            Text(text = equipo.tipo)
            Text(text = equipo.ubicacion)
            if (equipo.latitud != null && equipo.longitud != null) {
                Text(
                    text = "GPS: ${equipo.latitud}, ${equipo.longitud}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun TarjetaPrueba(
    prueba: Prueba,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${prueba.fecha} ${prueba.hora}",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "${prueba.valorMedicion} ${prueba.unidad}",
                style = MaterialTheme.typography.titleMedium
            )
            if (prueba.observaciones.isNotBlank()) {
                Text(
                    text = prueba.observaciones,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Row {
                TextButton(onClick = onEditar) {
                    Text("Editar")
                }
                TextButton(onClick = onEliminar) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
