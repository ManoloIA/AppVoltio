package com.example.appvoltio.viewmodel

import com.example.appvoltio.model.Prueba
import kotlin.math.round

data class ComparacionPrueba(
    val anterior: Prueba,
    val actual: Prueba,
    val diferencia: Double
)

/**
 * Compara una prueba con la anterior que tenga la misma unidad.
 * La lista debe venir ordenada de la más reciente a la más antigua.
 */
fun calcularComparacion(
    lista: List<Prueba>,
    actual: Prueba? = lista.firstOrNull()
): ComparacionPrueba? {
    if (actual == null) return null
    val indice = lista.indexOfFirst { it.id == actual.id }
    if (indice < 0) return null
    val anterior = lista.drop(indice + 1).firstOrNull { it.unidad == actual.unidad }
        ?: return null
    val diferencia = round((actual.valorMedicion - anterior.valorMedicion) * 100) / 100
    return ComparacionPrueba(anterior, actual, diferencia)
}
