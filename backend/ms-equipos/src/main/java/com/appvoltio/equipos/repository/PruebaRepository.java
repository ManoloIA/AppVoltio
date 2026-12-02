package com.appvoltio.equipos.repository;

import com.appvoltio.equipos.model.Prueba;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PruebaRepository extends JpaRepository<Prueba, Long> {

    List<Prueba> findByEquipoIdOrderByFechaDescHoraDescIdDesc(Long equipoId);

    void deleteByEquipoId(Long equipoId);
}
