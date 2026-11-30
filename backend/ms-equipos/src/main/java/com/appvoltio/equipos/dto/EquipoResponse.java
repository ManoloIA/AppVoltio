package com.appvoltio.equipos.dto;

import com.appvoltio.equipos.model.Equipo;

public record EquipoResponse(
        Long id,
        String codigo,
        String tipo,
        String ubicacion,
        String fotoUri,
        Double latitud,
        Double longitud
) {

    public static EquipoResponse desde(Equipo equipo) {
        return new EquipoResponse(
                equipo.getId(),
                equipo.getCodigo(),
                equipo.getTipo(),
                equipo.getUbicacion(),
                equipo.getFotoUri(),
                equipo.getLatitud(),
                equipo.getLongitud()
        );
    }
}
