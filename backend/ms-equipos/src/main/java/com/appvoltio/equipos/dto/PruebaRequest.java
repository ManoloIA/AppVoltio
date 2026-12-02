package com.appvoltio.equipos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PruebaRequest(
        @NotBlank(message = "La fecha es obligatoria")
        String fecha,

        @NotBlank(message = "La hora es obligatoria")
        String hora,

        @NotNull(message = "El valor de medición es obligatorio")
        Double valorMedicion,

        @NotBlank(message = "La unidad es obligatoria")
        String unidad,

        @Size(max = 500, message = "Las observaciones no pueden superar los 500 caracteres")
        String observaciones
) {
}
