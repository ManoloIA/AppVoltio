package com.example.appvoltio.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appvoltio.viewmodel.ClimaUiState

/** Muestra el clima del lugar del equipo, obtenido desde la API externa Open-Meteo. */
@Composable
fun TarjetaClima(estado: ClimaUiState, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Clima en la ubicación del equipo",
                style = MaterialTheme.typography.titleSmall
            )
            when (estado) {
                is ClimaUiState.Cargando -> Text("Consultando el clima...")
                is ClimaUiState.SinUbicacion ->
                    Text("Este equipo no tiene ubicación GPS registrada")
                is ClimaUiState.Disponible -> {
                    Text("Temperatura: ${estado.temperatura} °C")
                    Text("Humedad relativa: ${estado.humedad} %")
                }
                is ClimaUiState.NoDisponible -> Text(estado.mensaje)
            }
        }
    }
}
