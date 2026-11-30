package com.appvoltio.equipos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.appvoltio.equipos.dto.PruebaRequest;
import com.appvoltio.equipos.dto.PruebaResponse;
import com.appvoltio.equipos.exception.RecursoNoEncontradoException;
import com.appvoltio.equipos.model.Prueba;
import com.appvoltio.equipos.repository.EquipoRepository;
import com.appvoltio.equipos.repository.PruebaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PruebaServiceTest {

    @Mock
    private PruebaRepository pruebaRepository;

    @Mock
    private EquipoRepository equipoRepository;

    @InjectMocks
    private PruebaService pruebaService;

    private Prueba prueba(Long id, Long equipoId, double valor) {
        Prueba p = new Prueba();
        p.setId(id);
        p.setEquipoId(equipoId);
        p.setFecha("2026-11-20");
        p.setHora("10:30");
        p.setValorMedicion(valor);
        p.setUnidad("MΩ");
        p.setObservaciones(null);
        return p;
    }

    private PruebaRequest request(double valor) {
        return new PruebaRequest("2026-11-20", "10:30", valor, "MΩ", "Sin novedades");
    }

    @Test
    void crearGuardaLaPruebaDeUnEquipoExistente() {
        when(equipoRepository.existsById(1L)).thenReturn(true);
        when(pruebaRepository.save(any(Prueba.class))).thenAnswer(invocation -> {
            Prueba p = invocation.getArgument(0);
            p.setId(10L);
            return p;
        });

        PruebaResponse respuesta = pruebaService.crear(1L, request(250.0));

        assertEquals(10L, respuesta.id());
        assertEquals(1L, respuesta.equipoId());
        assertEquals(250.0, respuesta.valorMedicion());
        assertEquals("Sin novedades", respuesta.observaciones());
    }

    @Test
    void crearFallaSiElEquipoNoExiste() {
        when(equipoRepository.existsById(99L)).thenReturn(false);

        assertThrows(RecursoNoEncontradoException.class, () -> pruebaService.crear(99L, request(1.0)));
        verify(pruebaRepository, never()).save(any(Prueba.class));
    }

    @Test
    void listarDevuelveLasPruebasDelEquipo() {
        when(equipoRepository.existsById(1L)).thenReturn(true);
        when(pruebaRepository.findByEquipoIdOrderByFechaDescHoraDescIdDesc(1L))
                .thenReturn(List.of(prueba(2L, 1L, 300.0), prueba(1L, 1L, 250.0)));

        List<PruebaResponse> pruebas = pruebaService.listarPorEquipo(1L);

        assertEquals(2, pruebas.size());
        assertEquals(300.0, pruebas.get(0).valorMedicion());
        assertEquals("", pruebas.get(0).observaciones());
    }

    @Test
    void listarFallaSiElEquipoNoExiste() {
        when(equipoRepository.existsById(5L)).thenReturn(false);

        assertThrows(RecursoNoEncontradoException.class, () -> pruebaService.listarPorEquipo(5L));
    }

    @Test
    void actualizarModificaLosDatosDeLaPrueba() {
        when(pruebaRepository.findById(1L)).thenReturn(Optional.of(prueba(1L, 1L, 250.0)));
        when(pruebaRepository.save(any(Prueba.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PruebaResponse respuesta = pruebaService.actualizar(1L, request(275.5));

        assertEquals(275.5, respuesta.valorMedicion());
        assertEquals(1L, respuesta.equipoId());
    }

    @Test
    void actualizarFallaSiLaPruebaNoExiste() {
        when(pruebaRepository.findById(8L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> pruebaService.actualizar(8L, request(1.0)));
    }

    @Test
    void obtenerDevuelveLaPrueba() {
        when(pruebaRepository.findById(1L)).thenReturn(Optional.of(prueba(1L, 1L, 250.0)));

        assertEquals(250.0, pruebaService.obtener(1L).valorMedicion());
    }

    @Test
    void eliminarBorraLaPrueba() {
        Prueba existente = prueba(1L, 1L, 250.0);
        when(pruebaRepository.findById(1L)).thenReturn(Optional.of(existente));

        pruebaService.eliminar(1L);

        verify(pruebaRepository).delete(existente);
    }

    @Test
    void eliminarFallaSiNoExiste() {
        when(pruebaRepository.findById(3L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> pruebaService.eliminar(3L));
        verify(pruebaRepository, never()).delete(any(Prueba.class));
    }
}
