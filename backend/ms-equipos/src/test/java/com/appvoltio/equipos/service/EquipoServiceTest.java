package com.appvoltio.equipos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.appvoltio.equipos.dto.EquipoRequest;
import com.appvoltio.equipos.dto.EquipoResponse;
import com.appvoltio.equipos.exception.ConflictoException;
import com.appvoltio.equipos.exception.RecursoNoEncontradoException;
import com.appvoltio.equipos.model.Equipo;
import com.appvoltio.equipos.repository.EquipoRepository;
import com.appvoltio.equipos.repository.PruebaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class EquipoServiceTest {

    @Mock
    private EquipoRepository equipoRepository;

    @Mock
    private PruebaRepository pruebaRepository;

    @InjectMocks
    private EquipoService equipoService;

    private Equipo equipo(Long id, String codigo) {
        Equipo e = new Equipo();
        e.setId(id);
        e.setCodigo(codigo);
        e.setTipo("Transformador");
        e.setUbicacion("Subestación Norte");
        return e;
    }

    private EquipoRequest request(String codigo) {
        return new EquipoRequest(codigo, "Transformador", "Subestación Norte", null, -33.4, -70.6);
    }

    @Test
    void crearGuardaElEquipoCuandoElCodigoEstaLibre() {
        when(equipoRepository.findByCodigoIgnoreCase("TR-001")).thenReturn(Optional.empty());
        when(equipoRepository.save(any(Equipo.class))).thenAnswer(invocation -> {
            Equipo e = invocation.getArgument(0);
            e.setId(1L);
            return e;
        });

        EquipoResponse respuesta = equipoService.crear(request(" TR-001 "));

        assertEquals(1L, respuesta.id());
        assertEquals("TR-001", respuesta.codigo());
        assertEquals(-33.4, respuesta.latitud());
    }

    @Test
    void crearFallaSiElCodigoYaExiste() {
        when(equipoRepository.findByCodigoIgnoreCase("TR-001"))
                .thenReturn(Optional.of(equipo(1L, "TR-001")));

        assertThrows(ConflictoException.class, () -> equipoService.crear(request("TR-001")));
        verify(equipoRepository, never()).save(any(Equipo.class));
    }

    @Test
    void actualizarPermiteConservarSuPropioCodigo() {
        Equipo existente = equipo(1L, "TR-001");
        when(equipoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(equipoRepository.findByCodigoIgnoreCase("TR-001")).thenReturn(Optional.of(existente));
        when(equipoRepository.save(any(Equipo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EquipoRequest cambio = new EquipoRequest("TR-001", "Transformador", "Planta Quilicura", null, null, null);
        EquipoResponse respuesta = equipoService.actualizar(1L, cambio);

        assertEquals("Planta Quilicura", respuesta.ubicacion());
        assertEquals(1L, respuesta.id());
    }

    @Test
    void actualizarFallaSiElCodigoPerteneceAOtroEquipo() {
        when(equipoRepository.findById(2L)).thenReturn(Optional.of(equipo(2L, "TR-002")));
        when(equipoRepository.findByCodigoIgnoreCase("TR-001"))
                .thenReturn(Optional.of(equipo(1L, "TR-001")));

        assertThrows(ConflictoException.class, () -> equipoService.actualizar(2L, request("TR-001")));
    }

    @Test
    void actualizarFallaSiElEquipoNoExiste() {
        when(equipoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> equipoService.actualizar(9L, request("TR-009")));
    }

    @Test
    void listarDevuelveLosEquiposOrdenadosPorCodigo() {
        when(equipoRepository.findAll(Sort.by("codigo")))
                .thenReturn(List.of(equipo(1L, "CE-203"), equipo(2L, "TR-001")));

        List<EquipoResponse> equipos = equipoService.listar();

        assertEquals(2, equipos.size());
        assertEquals("CE-203", equipos.get(0).codigo());
    }

    @Test
    void obtenerDevuelveElEquipo() {
        when(equipoRepository.findById(1L)).thenReturn(Optional.of(equipo(1L, "TR-001")));

        assertEquals("TR-001", equipoService.obtener(1L).codigo());
    }

    @Test
    void obtenerFallaSiNoExiste() {
        when(equipoRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> equipoService.obtener(5L));
    }

    @Test
    void eliminarBorraLasPruebasYElEquipo() {
        Equipo existente = equipo(1L, "TR-001");
        when(equipoRepository.findById(1L)).thenReturn(Optional.of(existente));

        equipoService.eliminar(1L);

        verify(pruebaRepository).deleteByEquipoId(1L);
        verify(equipoRepository).delete(existente);
    }

    @Test
    void eliminarFallaSiNoExiste() {
        when(equipoRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> equipoService.eliminar(7L));
        verify(pruebaRepository, never()).deleteByEquipoId(any());
    }
}
