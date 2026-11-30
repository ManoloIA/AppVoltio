package com.example.appvoltio.viewmodel

import com.example.appvoltio.model.Prueba
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ComparacionPruebaTest {

    private fun prueba(id: Int, valor: Double, unidad: String = "MΩ") = Prueba(
        id = id,
        equipoId = 1,
        fecha = "2026-11-0$id",
        hora = "10:00",
        valorMedicion = valor,
        unidad = unidad
    )

    @Test
    fun listaVaciaNoTieneComparacion() {
        assertNull(calcularComparacion(emptyList()))
    }

    @Test
    fun unaSolaPruebaNoTieneComparacion() {
        assertNull(calcularComparacion(listOf(prueba(1, 250.0))))
    }

    @Test
    fun comparaConLaPruebaAnteriorDeLaMismaUnidad() {
        val lista = listOf(prueba(2, 270.0), prueba(1, 250.0))

        val comparacion = calcularComparacion(lista)

        assertEquals(1, comparacion?.anterior?.id)
        assertEquals(2, comparacion?.actual?.id)
        assertEquals(20.0, comparacion?.diferencia ?: 0.0, 0.0001)
    }

    @Test
    fun laDiferenciaPuedeSerNegativa() {
        val lista = listOf(prueba(2, 240.5), prueba(1, 250.0))

        assertEquals(-9.5, calcularComparacion(lista)?.diferencia ?: 0.0, 0.0001)
    }

    @Test
    fun laDiferenciaSeRedondeaADosDecimales() {
        val lista = listOf(prueba(2, 100.3), prueba(1, 100.1))

        assertEquals(0.2, calcularComparacion(lista)?.diferencia ?: 0.0, 0.0001)
    }

    @Test
    fun ignoraLasPruebasConOtraUnidad() {
        val lista = listOf(prueba(3, 300.0), prueba(2, 12.0, "kV"), prueba(1, 250.0))

        val comparacion = calcularComparacion(lista)

        assertEquals(1, comparacion?.anterior?.id)
        assertEquals(50.0, comparacion?.diferencia ?: 0.0, 0.0001)
    }

    @Test
    fun sinPruebaAnteriorDeLaMismaUnidadNoHayComparacion() {
        val lista = listOf(prueba(2, 300.0), prueba(1, 12.0, "kV"))

        assertNull(calcularComparacion(lista))
    }

    @Test
    fun puedeCompararUnaPruebaAntiguaConSuAnterior() {
        val p3 = prueba(3, 300.0)
        val p2 = prueba(2, 270.0)
        val p1 = prueba(1, 250.0)

        val comparacion = calcularComparacion(listOf(p3, p2, p1), p2)

        assertEquals(1, comparacion?.anterior?.id)
        assertEquals(20.0, comparacion?.diferencia ?: 0.0, 0.0001)
    }

    @Test
    fun laPruebaMasAntiguaNoTieneComparacion() {
        val p2 = prueba(2, 270.0)
        val p1 = prueba(1, 250.0)

        assertNull(calcularComparacion(listOf(p2, p1), p1))
    }

    @Test
    fun siLaPruebaNoEstaEnLaListaNoHayComparacion() {
        val ajena = prueba(9, 1.0)

        assertNull(calcularComparacion(listOf(prueba(2, 270.0), prueba(1, 250.0)), ajena))
    }
}
