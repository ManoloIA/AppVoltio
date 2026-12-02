package com.example.appvoltio.viewmodel

import com.example.appvoltio.MainDispatcherRule
import com.example.appvoltio.model.Equipo
import com.example.appvoltio.repository.EquipoRepository
import com.example.appvoltio.repository.Resultado
import com.example.appvoltio.repository.TipoError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class RegistroEquipoViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repositorio = mockk<EquipoRepository>()

    private val equipoGuardado = Equipo(
        id = 5, codigo = "TR-001", tipo = "Transformador", ubicacion = "Subestación Norte",
        fotoUri = "content://foto", latitud = -33.4, longitud = -70.6
    )

    private fun llenar(viewModel: RegistroEquipoViewModel) {
        viewModel.onCodigoChange(" TR-001 ")
        viewModel.onTipoChange("Transformador")
        viewModel.onUbicacionChange(" Subestación Norte ")
    }

    @Test
    fun conCamposVaciosMuestraErroresYNoGuarda() {
        val viewModel = RegistroEquipoViewModel(repositorio)

        viewModel.guardar()

        val errores = viewModel.uiState.value.errores
        assertEquals("Campo obligatorio", errores.codigo)
        assertEquals("Campo obligatorio", errores.tipo)
        assertEquals("Campo obligatorio", errores.ubicacion)
        coVerify(exactly = 0) { repositorio.guardar(any()) }
    }

    @Test
    fun escribirEnUnCampoLimpiaSuError() {
        val viewModel = RegistroEquipoViewModel(repositorio)
        viewModel.guardar()

        viewModel.onCodigoChange("T")
        viewModel.onTipoChange("Celda")
        viewModel.onUbicacionChange("U")

        val errores = viewModel.uiState.value.errores
        assertNull(errores.codigo)
        assertNull(errores.tipo)
        assertNull(errores.ubicacion)
    }

    @Test
    fun guardaUnEquipoNuevoConLosDatosLimpios() {
        val viewModel = RegistroEquipoViewModel(repositorio)
        val capturado = slot<Equipo>()
        coEvery { repositorio.guardar(capture(capturado)) } returns Resultado.Exito(equipoGuardado)
        var guardado = false
        llenar(viewModel)

        viewModel.guardar { guardado = true }

        assertEquals("TR-001", capturado.captured.codigo)
        assertEquals("Subestación Norte", capturado.captured.ubicacion)
        assertEquals(0, capturado.captured.id)
        assertEquals(true, guardado)
        assertEquals("", viewModel.uiState.value.codigo)
        coVerify(exactly = 0) { repositorio.actualizar(any()) }
    }

    @Test
    fun siElCodigoYaExisteLoMarcaEnElCampo() {
        val viewModel = RegistroEquipoViewModel(repositorio)
        coEvery { repositorio.guardar(any()) } returns
            Resultado.Error(TipoError.DUPLICADO, "Ya existe un equipo con ese código")
        var guardado = false
        llenar(viewModel)

        viewModel.guardar { guardado = true }

        assertEquals("Ya existe un equipo con ese código", viewModel.uiState.value.errores.codigo)
        assertEquals(false, guardado)
    }

    @Test
    fun otroErrorSeMuestraComoErrorGeneral() {
        val viewModel = RegistroEquipoViewModel(repositorio)
        coEvery { repositorio.guardar(any()) } returns
            Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión con el servidor")
        llenar(viewModel)

        viewModel.guardar()

        assertEquals("No hay conexión con el servidor", viewModel.uiState.value.errores.general)
    }

    @Test
    fun cargarParaEditarRellenaElFormularioConTodosLosDatos() {
        val viewModel = RegistroEquipoViewModel(repositorio)
        every { repositorio.equipoPorId(5) } returns flowOf<Equipo?>(equipoGuardado)

        viewModel.cargarParaEditar(5)

        val estado = viewModel.uiState.value
        assertEquals(5, estado.equipoId)
        assertEquals("TR-001", estado.codigo)
        assertEquals("Transformador", estado.tipo)
        assertEquals("Subestación Norte", estado.ubicacion)
        assertEquals("content://foto", estado.fotoUri)
        assertEquals(-33.4, estado.latitud)
        assertEquals(-70.6, estado.longitud)
    }

    @Test
    fun siElEquipoNoExisteQuedaSoloMarcadoComoEdicion() {
        val viewModel = RegistroEquipoViewModel(repositorio)
        every { repositorio.equipoPorId(9) } returns flowOf<Equipo?>(null)

        viewModel.cargarParaEditar(9)

        assertEquals(9, viewModel.uiState.value.equipoId)
        assertEquals("", viewModel.uiState.value.codigo)
    }

    @Test
    fun editarActualizaElEquipoConservandoSuIdYSusDatos() {
        val viewModel = RegistroEquipoViewModel(repositorio)
        every { repositorio.equipoPorId(5) } returns flowOf<Equipo?>(equipoGuardado)
        val capturado = slot<Equipo>()
        coEvery { repositorio.actualizar(capture(capturado)) } returns Resultado.Exito(equipoGuardado)
        var guardado = false
        viewModel.cargarParaEditar(5)
        viewModel.onUbicacionChange("Planta Quilicura")

        viewModel.guardar { guardado = true }

        assertEquals(5, capturado.captured.id)
        assertEquals("Planta Quilicura", capturado.captured.ubicacion)
        assertEquals("content://foto", capturado.captured.fotoUri)
        assertEquals(-33.4, capturado.captured.latitud)
        assertEquals(true, guardado)
        coVerify(exactly = 0) { repositorio.guardar(any()) }
    }

    @Test
    fun iniciarNuevoDejaElFormularioVacio() {
        val viewModel = RegistroEquipoViewModel(repositorio)
        llenar(viewModel)

        viewModel.iniciarNuevo()

        assertEquals(RegistroEquipoUiState(), viewModel.uiState.value)
    }

    @Test
    fun registraLaFotoYLimpiaSuError() {
        val viewModel = RegistroEquipoViewModel(repositorio)
        viewModel.onPermisoCamaraDenegado()

        viewModel.onFotoCapturada("content://nueva")

        assertEquals("content://nueva", viewModel.uiState.value.fotoUri)
        assertNull(viewModel.uiState.value.errores.foto)
    }

    @Test
    fun sinPermisoDeCamaraMuestraUnMensaje() {
        val viewModel = RegistroEquipoViewModel(repositorio)

        viewModel.onPermisoCamaraDenegado()

        assertEquals(
            "Se necesita el permiso de cámara para tomar la foto",
            viewModel.uiState.value.errores.foto
        )
    }

    @Test
    fun registraLasCoordenadasDelGps() {
        val viewModel = RegistroEquipoViewModel(repositorio)
        viewModel.onUbicacionGpsNoDisponible()

        viewModel.onUbicacionGpsObtenida(-33.4, -70.6)

        val estado = viewModel.uiState.value
        assertEquals(-33.4, estado.latitud)
        assertEquals(-70.6, estado.longitud)
        assertNull(estado.errores.gps)
    }

    @Test
    fun avisaCuandoElGpsNoEstaDisponibleONoHayPermiso() {
        val viewModel = RegistroEquipoViewModel(repositorio)

        viewModel.onUbicacionGpsNoDisponible()
        assertEquals(
            "No se pudo obtener la ubicación. Revisa que el GPS esté activado.",
            viewModel.uiState.value.errores.gps
        )

        viewModel.onPermisoUbicacionDenegado()
        assertEquals(
            "Se necesita el permiso de ubicación para registrar el GPS",
            viewModel.uiState.value.errores.gps
        )
    }
}
