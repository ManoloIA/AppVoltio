package com.example.appvoltio.viewmodel

import com.example.appvoltio.MainDispatcherRule
import com.example.appvoltio.model.Prueba
import com.example.appvoltio.repository.PruebaRepository
import com.example.appvoltio.repository.Resultado
import com.example.appvoltio.repository.TipoError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NuevaPruebaViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repositorio = mockk<PruebaRepository>()

    private val pruebaExistente = Prueba(
        id = 3, equipoId = 1, fecha = "2026-11-10", hora = "09:30",
        valorMedicion = 250.0, unidad = "MΩ", observaciones = "ok"
    )

    private fun nueva() = NuevaPruebaViewModel(1, null, repositorio)

    private fun llenar(viewModel: NuevaPruebaViewModel, valor: String) {
        viewModel.onValorMedicionChange(valor)
        viewModel.onUnidadChange(" MΩ ")
        viewModel.onObservacionesChange(" Sin novedades ")
    }

    @Test
    fun conCamposVaciosMuestraErroresYNoGuarda() {
        val viewModel = nueva()

        viewModel.guardar()

        val errores = viewModel.uiState.value.errores
        assertEquals("Campo obligatorio", errores.valorMedicion)
        assertEquals("Campo obligatorio", errores.unidad)
        coVerify(exactly = 0) { repositorio.guardar(any()) }
    }

    @Test
    fun unValorQueNoEsNumeroSeRechaza() {
        val viewModel = nueva()
        llenar(viewModel, "abc")

        viewModel.guardar()

        assertEquals("Ingrese un número válido", viewModel.uiState.value.errores.valorMedicion)
        coVerify(exactly = 0) { repositorio.guardar(any()) }
    }

    @Test
    fun aceptaLaComaComoSeparadorDecimal() {
        val viewModel = nueva()
        val capturada = slot<Prueba>()
        coEvery { repositorio.guardar(capture(capturada)) } returns
            Resultado.Exito(pruebaExistente.copy(id = 7))
        llenar(viewModel, "12,5")

        viewModel.guardar()

        assertEquals(12.5, capturada.captured.valorMedicion, 0.0001)
    }

    @Test
    fun guardaUnaPruebaNuevaConFechaYHoraAutomaticas() {
        val viewModel = nueva()
        val capturada = slot<Prueba>()
        coEvery { repositorio.guardar(capture(capturada)) } returns
            Resultado.Exito(pruebaExistente.copy(id = 7))
        var idRecibido = -1
        llenar(viewModel, "250")

        viewModel.guardar { idRecibido = it }

        assertEquals(7, idRecibido)
        assertEquals(1, capturada.captured.equipoId)
        assertEquals("MΩ", capturada.captured.unidad)
        assertEquals("Sin novedades", capturada.captured.observaciones)
        assertTrue(capturada.captured.fecha.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
        assertTrue(capturada.captured.hora.matches(Regex("\\d{2}:\\d{2}")))
        assertEquals("", viewModel.uiState.value.valorMedicion)
    }

    @Test
    fun siFallaElServidorMuestraElErrorGeneral() {
        val viewModel = nueva()
        coEvery { repositorio.guardar(any()) } returns
            Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión con el servidor")
        var guardado = false
        llenar(viewModel, "250")

        viewModel.guardar { guardado = true }

        assertEquals("No hay conexión con el servidor", viewModel.uiState.value.errores.general)
        assertEquals(false, guardado)
    }

    @Test
    fun alEditarCargaLosDatosDeLaPrueba() {
        coEvery { repositorio.obtenerPorId(3) } returns pruebaExistente

        val viewModel = NuevaPruebaViewModel(1, 3, repositorio)

        val estado = viewModel.uiState.value
        assertEquals(3, estado.pruebaId)
        assertEquals("250.0", estado.valorMedicion)
        assertEquals("MΩ", estado.unidad)
        assertEquals("ok", estado.observaciones)
    }

    @Test
    fun alEditarActualizaConservandoFechaHoraEId() {
        coEvery { repositorio.obtenerPorId(3) } returns pruebaExistente
        val capturada = slot<Prueba>()
        coEvery { repositorio.actualizar(capture(capturada)) } returns
            Resultado.Exito(pruebaExistente.copy(valorMedicion = 300.0))
        val viewModel = NuevaPruebaViewModel(1, 3, repositorio)
        var idRecibido = -1
        viewModel.onValorMedicionChange("300")

        viewModel.guardar { idRecibido = it }

        assertEquals(3, capturada.captured.id)
        assertEquals("2026-11-10", capturada.captured.fecha)
        assertEquals("09:30", capturada.captured.hora)
        assertEquals(300.0, capturada.captured.valorMedicion, 0.0001)
        assertEquals(3, idRecibido)
        coVerify(exactly = 0) { repositorio.guardar(any()) }
    }

    @Test
    fun noGuardaUnaEdicionSiLaPruebaNoSePudoCargar() {
        coEvery { repositorio.obtenerPorId(3) } returns null
        val viewModel = NuevaPruebaViewModel(1, 3, repositorio)
        viewModel.onValorMedicionChange("300")
        viewModel.onUnidadChange("MΩ")

        viewModel.guardar()

        coVerify(exactly = 0) { repositorio.actualizar(any()) }
        coVerify(exactly = 0) { repositorio.guardar(any()) }
    }

    @Test
    fun cambiarUnCampoLimpiaSusErrores() {
        val viewModel = nueva()
        viewModel.guardar()

        viewModel.onValorMedicionChange("1")
        viewModel.onUnidadChange("V")

        assertEquals(null, viewModel.uiState.value.errores.valorMedicion)
        assertEquals(null, viewModel.uiState.value.errores.unidad)
    }
}
