package com.appvoltio.equipos.service;

import com.appvoltio.equipos.dto.EquipoRequest;
import com.appvoltio.equipos.dto.EquipoResponse;
import com.appvoltio.equipos.exception.ConflictoException;
import com.appvoltio.equipos.exception.RecursoNoEncontradoException;
import com.appvoltio.equipos.model.Equipo;
import com.appvoltio.equipos.repository.EquipoRepository;
import com.appvoltio.equipos.repository.PruebaRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final PruebaRepository pruebaRepository;

    public EquipoService(EquipoRepository equipoRepository, PruebaRepository pruebaRepository) {
        this.equipoRepository = equipoRepository;
        this.pruebaRepository = pruebaRepository;
    }

    public List<EquipoResponse> listar() {
        return equipoRepository.findAll(Sort.by("codigo")).stream()
                .map(EquipoResponse::desde)
                .toList();
    }

    public EquipoResponse obtener(Long id) {
        return EquipoResponse.desde(buscar(id));
    }

    @Transactional
    public EquipoResponse crear(EquipoRequest request) {
        validarCodigoLibre(request.codigo(), null);
        Equipo equipo = new Equipo();
        aplicar(equipo, request);
        return EquipoResponse.desde(equipoRepository.save(equipo));
    }

    @Transactional
    public EquipoResponse actualizar(Long id, EquipoRequest request) {
        Equipo equipo = buscar(id);
        validarCodigoLibre(request.codigo(), id);
        aplicar(equipo, request);
        return EquipoResponse.desde(equipoRepository.save(equipo));
    }

    @Transactional
    public void eliminar(Long id) {
        Equipo equipo = buscar(id);
        pruebaRepository.deleteByEquipoId(id);
        equipoRepository.delete(equipo);
    }

    private Equipo buscar(Long id) {
        return equipoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Equipo no encontrado"));
    }

    private void validarCodigoLibre(String codigo, Long idActual) {
        equipoRepository.findByCodigoIgnoreCase(codigo.trim()).ifPresent(existente -> {
            if (idActual == null || !existente.getId().equals(idActual)) {
                throw new ConflictoException("Ya existe un equipo con ese código");
            }
        });
    }

    private void aplicar(Equipo equipo, EquipoRequest request) {
        equipo.setCodigo(request.codigo().trim());
        equipo.setTipo(request.tipo().trim());
        equipo.setUbicacion(request.ubicacion().trim());
        equipo.setFotoUri(request.fotoUri());
        equipo.setLatitud(request.latitud());
        equipo.setLongitud(request.longitud());
    }
}
