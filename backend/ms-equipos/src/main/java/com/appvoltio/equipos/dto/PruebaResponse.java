package com.appvoltio.equipos.dto;

import com.appvoltio.equipos.model.Prueba;

public record PruebaResponse(
        Long id,
        Long equipoId,
        String fecha,
        String hora,
        Double valorMedicion,
        String unidad,
        String observaciones
) {

    public static PruebaResponse desde(Prueba prueba) {
        return new PruebaResponse(
                prueba.getId(),
                prueba.getEquipoId(),
                prueba.getFecha(),
                prueba.getHora(),
                prueba.getValorMedicion(),
                prueba.getUnidad(),
                prueba.getObservaciones() == null ? "" : prueba.getObservaciones()
        );
    }
}
