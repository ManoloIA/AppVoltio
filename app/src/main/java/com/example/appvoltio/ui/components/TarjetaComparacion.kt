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
import com.example.appvoltio.viewmodel.ComparacionPrueba

@Composable
fun TarjetaComparacion(comparacion: ComparacionPrueba, modifier: Modifier = Modifier) {
    val signo = if (comparacion.diferencia > 0) "+" else ""
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Comparación con la prueba anterior",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "Anterior (${comparacion.anterior.fecha}): " +
                    "${comparacion.anterior.valorMedicion} ${comparacion.anterior.unidad}"
            )
            Text(
                text = "Actual (${comparacion.actual.fecha}): " +
                    "${comparacion.actual.valorMedicion} ${comparacion.actual.unidad}"
            )
            Text(
                text = "Diferencia: $signo${comparacion.diferencia} ${comparacion.actual.unidad}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
