package com.example.appvoltio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appvoltio.ui.components.TarjetaClima
import com.example.appvoltio.ui.components.TarjetaComparacion
import com.example.appvoltio.viewmodel.ResumenViewModel

@Composable
fun ResumenScreen(
    viewModel: ResumenViewModel,
    onVolverFicha: () -> Unit,
    onIrLista: () -> Unit
) {
    val equipo by viewModel.equipo.collectAsState()
    val prueba by viewModel.prueba.collectAsState()
    val comparacion by viewModel.comparacion.collectAsState()
    val clima by viewModel.clima.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Resumen del protocolo",
            style = MaterialTheme.typography.headlineSmall
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = "Éxito",
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Prueba guardada",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        equipo?.let { e ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Equipo",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = e.codigo,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(text = e.tipo)
                    Text(text = e.ubicacion)
                }
            }
        }

        prueba?.let { p ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Prueba",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(text = "Fecha y hora: ${p.fecha} ${p.hora}")
                    Text(
                        text = "Medición: ${p.valorMedicion} ${p.unidad}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (p.observaciones.isNotBlank()) {
                        Text(text = "Observaciones: ${p.observaciones}")
                    }
                }
            }
        }

        comparacion?.let { c -> TarjetaComparacion(c) }

        TarjetaClima(clima)

        Button(
            onClick = onVolverFicha,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver a la ficha")
        }

        OutlinedButton(
            onClick = onIrLista,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ir a la lista de equipos")
        }
    }
}
