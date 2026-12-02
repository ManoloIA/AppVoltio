package com.example.appvoltio.viewmodel

import com.example.appvoltio.MainDispatcherRule
import com.example.appvoltio.model.Clima
import com.example.appvoltio.model.Equipo
import com.example.appvoltio.model.Prueba
import com.example.appvoltio.repository.ClimaRepository
import com.example.appvoltio.repository.EquipoRepository
import com.example.appvoltio.repository.PruebaRepository
import com.example.appvoltio.repository.Resultado
import com.example.appvoltio.repository.TipoError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class FichaEquipoViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val equipoRepository = mockk<EquipoRepository>()
    private val pruebaRepository = mockk<PruebaRepository>()
    private val climaRepository = mockk<ClimaRepository>()

    private val equipoConGps = Equipo(
        id = 1, codigo = "TR-001", tipo = "Transformador", ubicacion = "Norte",
        latitud = -33.4, longitud = -70.6
    )
    private val equipoSinGps = equipoConGps.copy(latitud = null, longitud = null)

    private val p1 = Prueba(1, 1, "2026-11-01", "10:00", 250.0, "MΩ")
    private val p2 = Prueba(2, 1, "2026-11-02", "10:00", 270.0, "MΩ")

    private val equipoFlow = MutableStateFlow<Equipo?>(equipoConGps)
    private val pruebasFlow = MutableStateFlow(listOf(p1))

    private fun crearViewModel(
        refresco: Resultado<Unit> = Resultado.Exito(Unit)
    ): FichaEquipoViewModel {
        every { equipoRepository.equipoPorId(1) } returns equipoFlow
        every { pruebaRepository.pruebasDeEquipo(1) } returns pruebasFlow
        coEvery { pruebaRepository.refrescarDeEquipo(1) } returns refresco
        coEvery { climaRepository.obtener(-33.4, -70.6) } returns Resultado.Exito(Clima(18.0, 55))
        return FichaEquipoViewModel(1, equipoRepository, pruebaRepository, climaRepository)
    }

    @Test
    fun exponeElEquipoYSusPruebas() {
        val viewModel = crearViewModel()

        assertEquals(equipoConGps, viewModel.equipo.value)
        assertEquals(listOf(p1), viewModel.pruebas.value)
        coVerify { pruebaRepository.refrescarDeEquipo(1) }
    }

    @Test
    fun conUnaSolaPruebaNoHayComparacion() {
        val viewModel = crearViewModel()

        assertNull(viewModel.comparacion.value)
    }

    @Test
    fun conDosPruebasCalculaLaDiferencia() {
        val viewModel = crearViewModel()

        pruebasFlow.value = listOf(p2, p1)

        assertEquals(20.0, viewModel.comparacion.value?.diferencia ?: 0.0, 0.0001)
    }

    @Test
    fun laComparacionSeRecalculaSiSeEliminaLaUltimaPrueba() {
        pruebasFlow.value = listOf(p2, p1)
        val viewModel = crearViewModel()

        pruebasFlow.value = listOf(p1)

        assertNull(viewModel.comparacion.value)
    }

    @Test
    fun muestraElClimaDelLugarDelEquipo() {
        val viewModel = crearViewModel()

        assertEquals(ClimaUiState.Disponible(18.0, 55), viewModel.clima.value)
    }

    @Test
    fun sinGpsElClimaNoSeConsulta() {
        equipoFlow.value = equipoSinGps
        val viewModel = crearViewModel()

        assertEquals(ClimaUiState.SinUbicacion, viewModel.clima.value)
        coVerify(exactly = 0) { climaRepository.obtener(any(), any()) }
    }

    @Test
    fun siLaApiDeClimaFallaMuestraQueNoEstaDisponible() {
        val viewModel = crearViewModel()
        coEvery { climaRepository.obtener(-33.4, -70.6) } returns
            Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión")

        viewModel.refrescar()

        assertEquals(
            ClimaUiState.NoDisponible("Clima no disponible por ahora"),
            viewModel.clima.value
        )
    }

    @Test
    fun siFallaElRefrescoMuestraElError() {
        val viewModel = crearViewModel(
            refresco = Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión con el servidor")
        )

        assertEquals("No hay conexión con el servidor", viewModel.error.value)
    }

    @Test
    fun unRefrescoExitosoLimpiaElError() {
        val viewModel = crearViewModel(
            refresco = Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión con el servidor")
        )
        coEvery { pruebaRepository.refrescarDeEquipo(1) } returns Resultado.Exito(Unit)

        viewModel.refrescar()

        assertNull(viewModel.error.value)
    }

    @Test
    fun eliminarElEquipoAvisaCuandoSeBorra() {
        val viewModel = crearViewModel()
        coEvery { equipoRepository.eliminar(equipoConGps) } returns Resultado.Exito(Unit)
        var eliminado = false

        viewModel.eliminar { eliminado = true }

        assertEquals(true, eliminado)
    }

    @Test
    fun siNoSePuedeEliminarElEquipoMuestraElError() {
        val viewModel = crearViewModel()
        coEvery { equipoRepository.eliminar(equipoConGps) } returns
            Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión con el servidor")
        var eliminado = false

        viewModel.eliminar { eliminado = true }

        assertEquals(false, eliminado)
        assertEquals("No hay conexión con el servidor", viewModel.error.value)
    }

    @Test
    fun eliminarUnaPruebaLaBorraEnElRepositorio() {
        val viewModel = crearViewModel()
        coEvery { pruebaRepository.eliminar(p1) } returns Resultado.Exito(Unit)

        viewModel.eliminarPrueba(p1)

        coVerify { pruebaRepository.eliminar(p1) }
        assertNull(viewModel.error.value)
    }

    @Test
    fun siNoSePuedeEliminarLaPruebaMuestraElError() {
        val viewModel = crearViewModel()
        coEvery { pruebaRepository.eliminar(p1) } returns
            Resultado.Error(TipoError.NO_ENCONTRADO, "No se encontró el registro en el servidor")

        viewModel.eliminarPrueba(p1)

        assertEquals("No se encontró el registro en el servidor", viewModel.error.value)
    }
}
