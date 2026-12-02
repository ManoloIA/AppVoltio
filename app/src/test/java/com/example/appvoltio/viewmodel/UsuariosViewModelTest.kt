package com.example.appvoltio.viewmodel

import com.example.appvoltio.MainDispatcherRule
import com.example.appvoltio.model.Usuario
import com.example.appvoltio.repository.Resultado
import com.example.appvoltio.repository.TipoError
import com.example.appvoltio.repository.UsuarioRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class UsuariosViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repositorio = mockk<UsuarioRepository>()

    private val admin = Usuario(1, "admin", true)
    private val tecnico = Usuario(2, "tecnico1", false)

    private fun crearViewModel(): UsuariosViewModel {
        coEvery { repositorio.listar() } returns Resultado.Exito(listOf(admin, tecnico))
        return UsuariosViewModel(repositorio)
    }

    @Test
    fun alCrearseCargaLosUsuarios() {
        val viewModel = crearViewModel()

        assertEquals(listOf(admin, tecnico), viewModel.uiState.value.usuarios)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun siFallaLaCargaMuestraElError() {
        coEvery { repositorio.listar() } returns
            Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión con el servidor")

        val viewModel = UsuariosViewModel(repositorio)

        assertEquals("No hay conexión con el servidor", viewModel.uiState.value.error)
    }

    @Test
    fun iniciarYCancelarLaEdicion() {
        val viewModel = crearViewModel()

        viewModel.iniciarEdicion(tecnico)
        assertEquals(EdicionUsuario(2, "tecnico1"), viewModel.uiState.value.edicion)

        viewModel.cancelarEdicion()
        assertNull(viewModel.uiState.value.edicion)
    }

    @Test
    fun cambiarCamposDeLaEdicionActualizaElEstado() {
        val viewModel = crearViewModel()
        viewModel.iniciarEdicion(tecnico)

        viewModel.onEdicionUsuarioChange("tecnico9")
        viewModel.onEdicionClaveChange("9999")

        val edicion = viewModel.uiState.value.edicion
        assertEquals("tecnico9", edicion?.usuario)
        assertEquals("9999", edicion?.clave)
    }

    @Test
    fun cambiarCamposSinEdicionNoHaceNada() {
        val viewModel = crearViewModel()

        viewModel.onEdicionUsuarioChange("x")
        viewModel.onEdicionClaveChange("y")

        assertNull(viewModel.uiState.value.edicion)
    }

    @Test
    fun guardarSinEdicionNoLlamaAlServidor() {
        val viewModel = crearViewModel()

        viewModel.guardarEdicion()

        coVerify(exactly = 0) { repositorio.actualizar(any(), any(), any()) }
    }

    @Test
    fun usuarioVacioOCortoSeRechaza() {
        val viewModel = crearViewModel()
        viewModel.iniciarEdicion(tecnico)

        viewModel.onEdicionUsuarioChange("")
        viewModel.guardarEdicion()
        assertEquals("Campo obligatorio", viewModel.uiState.value.edicion?.errorUsuario)

        viewModel.onEdicionUsuarioChange("ab")
        viewModel.guardarEdicion()
        assertEquals("Mínimo 3 caracteres", viewModel.uiState.value.edicion?.errorUsuario)
    }

    @Test
    fun claveNuevaMuyCortaSeRechaza() {
        val viewModel = crearViewModel()
        viewModel.iniciarEdicion(tecnico)

        viewModel.onEdicionClaveChange("12")
        viewModel.guardarEdicion()

        assertEquals("Mínimo 4 caracteres", viewModel.uiState.value.edicion?.errorClave)
        coVerify(exactly = 0) { repositorio.actualizar(any(), any(), any()) }
    }

    @Test
    fun guardarSinClaveNuevaConservaLaClave() {
        val viewModel = crearViewModel()
        coEvery { repositorio.actualizar(2, "tecnico5", null) } returns
            Resultado.Exito(Usuario(2, "tecnico5", false))
        viewModel.iniciarEdicion(tecnico)
        viewModel.onEdicionUsuarioChange(" tecnico5 ")

        viewModel.guardarEdicion()

        assertNull(viewModel.uiState.value.edicion)
        coVerify(exactly = 2) { repositorio.listar() }
    }

    @Test
    fun guardarConClaveNuevaLaEnviaAlServidor() {
        val viewModel = crearViewModel()
        coEvery { repositorio.actualizar(2, "tecnico1", "5678") } returns
            Resultado.Exito(Usuario(2, "tecnico1", false))
        viewModel.iniciarEdicion(tecnico)
        viewModel.onEdicionClaveChange("5678")

        viewModel.guardarEdicion()

        coVerify { repositorio.actualizar(2, "tecnico1", "5678") }
    }

    @Test
    fun siElNombreYaExisteLoMarcaEnElCampo() {
        val viewModel = crearViewModel()
        coEvery { repositorio.actualizar(2, "admin", null) } returns
            Resultado.Error(TipoError.DUPLICADO, "Ese usuario ya existe")
        viewModel.iniciarEdicion(tecnico)
        viewModel.onEdicionUsuarioChange("admin")

        viewModel.guardarEdicion()

        assertEquals("Ese usuario ya existe", viewModel.uiState.value.edicion?.errorUsuario)
    }

    @Test
    fun otroErrorCierraLaEdicionYMuestraElMensaje() {
        val viewModel = crearViewModel()
        coEvery { repositorio.actualizar(2, "tecnico1", null) } returns
            Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión con el servidor")
        viewModel.iniciarEdicion(tecnico)

        viewModel.guardarEdicion()

        assertNull(viewModel.uiState.value.edicion)
        assertEquals("No hay conexión con el servidor", viewModel.uiState.value.error)
    }

    @Test
    fun eliminarRecargaLaLista() {
        val viewModel = crearViewModel()
        coEvery { repositorio.eliminar(2) } returns Resultado.Exito(Unit)

        viewModel.eliminar(tecnico)

        coVerify { repositorio.eliminar(2) }
        coVerify(exactly = 2) { repositorio.listar() }
    }

    @Test
    fun siFallaEliminarMuestraElError() {
        val viewModel = crearViewModel()
        coEvery { repositorio.eliminar(1) } returns
            Resultado.Error(TipoError.DUPLICADO, "No se puede eliminar al administrador")

        viewModel.eliminar(admin)

        assertEquals("No se puede eliminar al administrador", viewModel.uiState.value.error)
    }
}
