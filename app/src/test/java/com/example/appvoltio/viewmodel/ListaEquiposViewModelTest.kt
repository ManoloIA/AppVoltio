package com.example.appvoltio.viewmodel

import com.example.appvoltio.MainDispatcherRule
import com.example.appvoltio.model.Equipo
import com.example.appvoltio.repository.EquipoRepository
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

class ListaEquiposViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repositorio = mockk<EquipoRepository>()

    private val tr001 = Equipo(1, "TR-001", "Transformador", "Subestación Norte")
    private val rl014 = Equipo(2, "RL-014", "Relé de protección", "Planta Quilicura")
    private val equipos = MutableStateFlow(listOf(tr001, rl014))

    private fun crearViewModel(): ListaEquiposViewModel {
        every { repositorio.observarTodos() } returns equipos
        return ListaEquiposViewModel(repositorio)
    }

    @Test
    fun muestraLosEquiposGuardadosEnRoom() {
        val viewModel = crearViewModel()

        assertEquals(listOf(tr001, rl014), viewModel.uiState.value.equipos)
    }

    @Test
    fun filtraPorCodigoSinDistinguirMayusculas() {
        val viewModel = crearViewModel()

        viewModel.onBusquedaChange("tr-")

        assertEquals(listOf(tr001), viewModel.uiState.value.equipos)
    }

    @Test
    fun filtraPorUbicacion() {
        val viewModel = crearViewModel()

        viewModel.onBusquedaChange("QUILICURA")

        assertEquals(listOf(rl014), viewModel.uiState.value.equipos)
    }

    @Test
    fun sinCoincidenciasLaListaQuedaVacia() {
        val viewModel = crearViewModel()

        viewModel.onBusquedaChange("zzz")

        assertEquals(emptyList<Equipo>(), viewModel.uiState.value.equipos)
    }

    @Test
    fun borrarLaBusquedaRecuperaTodosLosEquipos() {
        val viewModel = crearViewModel()
        viewModel.onBusquedaChange("zzz")

        viewModel.onBusquedaChange("  ")

        assertEquals(listOf(tr001, rl014), viewModel.uiState.value.equipos)
    }

    @Test
    fun cuandoRoomCambiaLaListaSeActualizaRespetandoElFiltro() {
        val viewModel = crearViewModel()
        viewModel.onBusquedaChange("TR")

        equipos.value = listOf(tr001, Equipo(3, "TR-002", "Transformador", "Sur"), rl014)

        assertEquals(2, viewModel.uiState.value.equipos.size)
        assertEquals("TR", viewModel.uiState.value.busqueda)
    }

    @Test
    fun cargarLimpiaElErrorCuandoElServidorResponde() {
        val viewModel = crearViewModel()
        coEvery { repositorio.refrescar() } returns Resultado.Exito(Unit)

        viewModel.cargar()

        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun cargarMuestraElErrorSiFallaLaConexion() {
        val viewModel = crearViewModel()
        coEvery { repositorio.refrescar() } returns
            Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión con el servidor")

        viewModel.cargar()

        assertEquals("No hay conexión con el servidor", viewModel.uiState.value.error)
    }
}
