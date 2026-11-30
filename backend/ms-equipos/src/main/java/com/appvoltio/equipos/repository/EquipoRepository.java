package com.appvoltio.equipos.repository;

import com.appvoltio.equipos.model.Equipo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {

    Optional<Equipo> findByCodigoIgnoreCase(String codigo);
}
