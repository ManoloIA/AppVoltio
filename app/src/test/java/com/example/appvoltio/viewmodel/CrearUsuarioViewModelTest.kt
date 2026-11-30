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

class CrearUsuarioViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repositorio = mockk<UsuarioRepository>()
    private val viewModel = CrearUsuarioViewModel(repositorio)

    private fun llenar(usuario: String, clave: String, confirmar: String) {
        viewModel.onUsuarioChange(usuario)
        viewModel.onClaveChange(clave)
        viewModel.onConfirmarClaveChange(confirmar)
    }

    @Test
    fun conCamposVaciosMuestraTresErrores() {
        viewModel.crear()

        val errores = viewModel.uiState.value.errores
        assertEquals("Campo obligatorio", errores.usuario)
        assertEquals("Campo obligatorio", errores.clave)
        assertEquals("Campo obligatorio", errores.confirmarClave)
        coVerify(exactly = 0) { repositorio.crear(any(), any()) }
    }

    @Test
    fun usuarioYClaveMuyCortosSeRechazan() {
        llenar("ab", "123", "123")

        viewModel.crear()

        val errores = viewModel.uiState.value.errores
        assertEquals("Mínimo 3 caracteres", errores.usuario)
        assertEquals("Mínimo 4 caracteres", errores.clave)
    }

    @Test
    fun lasContrasenasDebenCoincidir() {
        llenar("tecnico1", "1234", "4321")

        viewModel.crear()

        assertEquals("Las contraseñas no coinciden", viewModel.uiState.value.errores.confirmarClave)
        coVerify(exactly = 0) { repositorio.crear(any(), any()) }
    }

    @Test
    fun creaElUsuarioYLimpiaElFormulario() {
        coEvery { repositorio.crear("tecnico1", "1234") } returns
            Resultado.Exito(Usuario(2, "tecnico1", false))
        llenar(" tecnico1 ", "1234", "1234")

        viewModel.crear()

        val estado = viewModel.uiState.value
        assertEquals("tecnico1", estado.usuarioCreado)
        assertEquals("", estado.usuario)
        assertEquals("", estado.clave)
        assertEquals("", estado.confirmarClave)
    }

    @Test
    fun siElUsuarioYaExisteLoMarcaEnElCampo() {
        coEvery { repositorio.crear("admin", "1234") } returns
            Resultado.Error(TipoError.DUPLICADO, "Ese usuario ya existe")
        llenar("admin", "1234", "1234")

        viewModel.crear()

        assertEquals("Ese usuario ya existe", viewModel.uiState.value.errores.usuario)
        assertNull(viewModel.uiState.value.usuarioCreado)
    }

    @Test
    fun otroErrorDelServidorSeMuestraComoErrorGeneral() {
        coEvery { repositorio.crear("tecnico1", "1234") } returns
            Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión con el servidor")
        llenar("tecnico1", "1234", "1234")

        viewModel.crear()

        assertEquals("No hay conexión con el servidor", viewModel.uiState.value.errores.general)
    }

    @Test
    fun escribirDespuesDeCrearOcultaElMensajeDeExito() {
        coEvery { repositorio.crear("tecnico1", "1234") } returns
            Resultado.Exito(Usuario(2, "tecnico1", false))
        llenar("tecnico1", "1234", "1234")
        viewModel.crear()

        viewModel.onUsuarioChange("otro")

        assertNull(viewModel.uiState.value.usuarioCreado)
    }

    @Test
    fun cambiarLaClaveLimpiaLosErroresDeClave() {
        llenar("tecnico1", "1234", "4321")
        viewModel.crear()

        viewModel.onClaveChange("4321")

        val errores = viewModel.uiState.value.errores
        assertNull(errores.clave)
        assertNull(errores.confirmarClave)
    }
}
