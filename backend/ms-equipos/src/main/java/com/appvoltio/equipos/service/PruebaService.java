package com.appvoltio.equipos.service;

import com.appvoltio.equipos.dto.PruebaRequest;
import com.appvoltio.equipos.dto.PruebaResponse;
import com.appvoltio.equipos.exception.RecursoNoEncontradoException;
import com.appvoltio.equipos.model.Prueba;
import com.appvoltio.equipos.repository.EquipoRepository;
import com.appvoltio.equipos.repository.PruebaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PruebaService {

    private final PruebaRepository pruebaRepository;
    private final EquipoRepository equipoRepository;

    public PruebaService(PruebaRepository pruebaRepository, EquipoRepository equipoRepository) {
        this.pruebaRepository = pruebaRepository;
        this.equipoRepository = equipoRepository;
    }

    public List<PruebaResponse> listarPorEquipo(Long equipoId) {
        verificarEquipo(equipoId);
        return pruebaRepository.findByEquipoIdOrderByFechaDescHoraDescIdDesc(equipoId).stream()
                .map(PruebaResponse::desde)
                .toList();
    }

    public PruebaResponse obtener(Long id) {
        return PruebaResponse.desde(buscar(id));
    }

    @Transactional
    public PruebaResponse crear(Long equipoId, PruebaRequest request) {
        verificarEquipo(equipoId);
        Prueba prueba = new Prueba();
        prueba.setEquipoId(equipoId);
        aplicar(prueba, request);
        return PruebaResponse.desde(pruebaRepository.save(prueba));
    }

    @Transactional
    public PruebaResponse actualizar(Long id, PruebaRequest request) {
        Prueba prueba = buscar(id);
        aplicar(prueba, request);
        return PruebaResponse.desde(pruebaRepository.save(prueba));
    }

    @Transactional
    public void eliminar(Long id) {
        Prueba prueba = buscar(id);
        pruebaRepository.delete(prueba);
    }

    private Prueba buscar(Long id) {
        return pruebaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Prueba no encontrada"));
    }

    private void verificarEquipo(Long equipoId) {
        if (!equipoRepository.existsById(equipoId)) {
            throw new RecursoNoEncontradoException("Equipo no encontrado");
        }
    }

    private void aplicar(Prueba prueba, PruebaRequest request) {
        prueba.setFecha(request.fecha().trim());
        prueba.setHora(request.hora().trim());
        prueba.setValorMedicion(request.valorMedicion());
        prueba.setUnidad(request.unidad().trim());
        prueba.setObservaciones(request.observaciones() == null ? "" : request.observaciones().trim());
    }
}
