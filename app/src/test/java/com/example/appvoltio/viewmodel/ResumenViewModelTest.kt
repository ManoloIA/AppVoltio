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
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class ResumenViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val equipoRepository = mockk<EquipoRepository>()
    private val pruebaRepository = mockk<PruebaRepository>()
    private val climaRepository = mockk<ClimaRepository>()

    private val equipo = Equipo(
        id = 1, codigo = "TR-001", tipo = "Transformador", ubicacion = "Norte",
        latitud = -33.4, longitud = -70.6
    )
    private val p1 = Prueba(1, 1, "2026-11-01", "10:00", 250.0, "MΩ")
    private val p2 = Prueba(2, 1, "2026-11-02", "10:00", 270.0, "MΩ")

    private fun crearViewModel(pruebaId: Int): ResumenViewModel {
        every { equipoRepository.equipoPorId(1) } returns MutableStateFlow<Equipo?>(equipo)
        every { pruebaRepository.pruebasDeEquipo(1) } returns MutableStateFlow(listOf(p2, p1))
        coEvery { climaRepository.obtener(-33.4, -70.6) } returns Resultado.Exito(Clima(21.0, 40))
        return ResumenViewModel(1, pruebaId, equipoRepository, pruebaRepository, climaRepository)
    }

    @Test
    fun exponeElEquipoYLaPruebaGuardada() {
        val viewModel = crearViewModel(2)

        assertEquals(equipo, viewModel.equipo.value)
        assertEquals(p2, viewModel.prueba.value)
    }

    @Test
    fun comparaLaPruebaConLaAnterior() {
        val viewModel = crearViewModel(2)

        assertEquals(1, viewModel.comparacion.value?.anterior?.id)
        assertEquals(20.0, viewModel.comparacion.value?.diferencia ?: 0.0, 0.0001)
    }

    @Test
    fun laPrimeraPruebaNoTieneComparacion() {
        val viewModel = crearViewModel(1)

        assertEquals(p1, viewModel.prueba.value)
        assertNull(viewModel.comparacion.value)
    }

    @Test
    fun siLaPruebaNoExisteNoHayDatos() {
        val viewModel = crearViewModel(99)

        assertNull(viewModel.prueba.value)
        assertNull(viewModel.comparacion.value)
    }

    @Test
    fun muestraElClimaDelLugarDelEquipo() {
        val viewModel = crearViewModel(2)

        assertEquals(ClimaUiState.Disponible(21.0, 40), viewModel.clima.value)
    }

    @Test
    fun siFallaLaApiDeClimaLoIndica() {
        every { equipoRepository.equipoPorId(1) } returns MutableStateFlow<Equipo?>(equipo)
        every { pruebaRepository.pruebasDeEquipo(1) } returns MutableStateFlow(listOf(p2, p1))
        coEvery { climaRepository.obtener(-33.4, -70.6) } returns
            Resultado.Error(TipoError.SERVIDOR, "Error")

        val viewModel =
            ResumenViewModel(1, 2, equipoRepository, pruebaRepository, climaRepository)

        assertEquals(
            ClimaUiState.NoDisponible("Clima no disponible por ahora"),
            viewModel.clima.value
        )
    }
}
