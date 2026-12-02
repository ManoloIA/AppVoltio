package com.example.appvoltio.data.remote

import com.example.appvoltio.model.Equipo
import com.example.appvoltio.model.Prueba
import com.example.appvoltio.model.Usuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MapeadoresTest {

    @Test
    fun equipoDtoSeConvierteEnEntidad() {
        val dto = EquipoDto(1, "TR-001", "Transformador", "Norte", "content://foto", -33.4, -70.6)

        val equipo = dto.aEntidad()

        assertEquals(Equipo(1, "TR-001", "Transformador", "Norte", "content://foto", -33.4, -70.6), equipo)
    }

    @Test
    fun equipoDtoIncompletoUsaValoresPorDefecto() {
        val equipo = EquipoDto().aEntidad()

        assertEquals(0, equipo.id)
        assertEquals("", equipo.codigo)
        assertNull(equipo.fotoUri)
    }

    @Test
    fun equipoNuevoSeEnviaSinId() {
        val dto = Equipo(codigo = "TR-001", tipo = "Transformador", ubicacion = "Norte").aDto()

        assertNull(dto.id)
        assertEquals("TR-001", dto.codigo)
    }

    @Test
    fun equipoExistenteSeEnviaConSuId() {
        val dto = Equipo(id = 4, codigo = "TR-001", tipo = "Transformador", ubicacion = "Norte").aDto()

        assertEquals(4, dto.id)
    }

    @Test
    fun pruebaDtoSeConvierteEnEntidad() {
        val dto = PruebaDto(2, 1, "2026-11-20", "10:30", 250.5, "MΩ", "Sin novedades")

        val prueba = dto.aEntidad()

        assertEquals(Prueba(2, 1, "2026-11-20", "10:30", 250.5, "MΩ", "Sin novedades"), prueba)
    }

    @Test
    fun pruebaDtoIncompletaUsaValoresPorDefecto() {
        val prueba = PruebaDto().aEntidad()

        assertEquals(0, prueba.id)
        assertEquals(0.0, prueba.valorMedicion, 0.0)
        assertEquals("", prueba.observaciones)
    }

    @Test
    fun pruebaNuevaSeEnviaSinId() {
        val dto = Prueba(equipoId = 1, fecha = "2026-11-20", hora = "10:30", valorMedicion = 1.0, unidad = "V").aDto()

        assertNull(dto.id)
        assertEquals(1, dto.equipoId)
    }

    @Test
    fun usuarioDtoSeConvierteEnModelo() {
        assertEquals(Usuario(1, "admin", true), UsuarioDto(1, "admin", true).aModelo())
    }

    @Test
    fun usuarioDtoIncompletoNoEsAdministrador() {
        assertEquals(Usuario(0, "", false), UsuarioDto().aModelo())
    }
}
