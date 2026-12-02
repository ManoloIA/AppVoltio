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

class LoginViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repositorio = mockk<UsuarioRepository>()
    private val viewModel = LoginViewModel(repositorio)

    @Test
    fun conCamposVaciosMuestraErroresYNoConsultaAlServidor() {
        var llamado = false

        viewModel.ingresar { llamado = true }

        val errores = viewModel.uiState.value.errores
        assertEquals("Campo obligatorio", errores.usuario)
        assertEquals("Campo obligatorio", errores.clave)
        assertEquals(false, llamado)
        coVerify(exactly = 0) { repositorio.login(any(), any()) }
    }

    @Test
    fun escribirEnUnCampoLimpiaSuError() {
        viewModel.ingresar { }

        viewModel.onUsuarioChange("admin")
        viewModel.onClaveChange("1")

        val errores = viewModel.uiState.value.errores
        assertNull(errores.usuario)
        assertNull(errores.clave)
    }

    @Test
    fun loginDeAdministradorAvisaQueEsAdmin() {
        coEvery { repositorio.login("admin", "admin123") } returns
            Resultado.Exito(Usuario(1, "admin", true))
        var esAdmin: Boolean? = null

        viewModel.onUsuarioChange(" admin ")
        viewModel.onClaveChange("admin123")
        viewModel.ingresar { esAdmin = it }

        assertEquals(true, esAdmin)
        assertEquals("", viewModel.uiState.value.usuario)
    }

    @Test
    fun loginDeTecnicoAvisaQueNoEsAdmin() {
        coEvery { repositorio.login("tecnico1", "1234") } returns
            Resultado.Exito(Usuario(2, "tecnico1", false))
        var esAdmin: Boolean? = null

        viewModel.onUsuarioChange("tecnico1")
        viewModel.onClaveChange("1234")
        viewModel.ingresar { esAdmin = it }

        assertEquals(false, esAdmin)
    }

    @Test
    fun conCredencialesIncorrectasMuestraElMensajeDelServidor() {
        coEvery { repositorio.login("admin", "mala") } returns
            Resultado.Error(TipoError.CREDENCIALES, "Usuario o contraseña incorrectos")
        var llamado = false

        viewModel.onUsuarioChange("admin")
        viewModel.onClaveChange("mala")
        viewModel.ingresar { llamado = true }

        assertEquals("Usuario o contraseña incorrectos", viewModel.uiState.value.errores.general)
        assertEquals(false, llamado)
    }

    @Test
    fun sinConexionMuestraElErrorGeneral() {
        coEvery { repositorio.login("admin", "admin123") } returns
            Resultado.Error(TipoError.SIN_CONEXION, "No hay conexión con el servidor")

        viewModel.onUsuarioChange("admin")
        viewModel.onClaveChange("admin123")
        viewModel.ingresar { }

        assertEquals("No hay conexión con el servidor", viewModel.uiState.value.errores.general)
    }

    @Test
    fun cambiarUnCampoLimpiaElErrorGeneral() {
        coEvery { repositorio.login("admin", "mala") } returns
            Resultado.Error(TipoError.CREDENCIALES, "Usuario o contraseña incorrectos")
        viewModel.onUsuarioChange("admin")
        viewModel.onClaveChange("mala")
        viewModel.ingresar { }

        viewModel.onClaveChange("otra")

        assertNull(viewModel.uiState.value.errores.general)
    }
}
