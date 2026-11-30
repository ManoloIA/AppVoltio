package com.appvoltio.equipos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EquipoRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 60, message = "El código no puede superar los 60 caracteres")
        String codigo,

        @NotBlank(message = "El tipo es obligatorio")
        String tipo,

        @NotBlank(message = "La ubicación es obligatoria")
        @Size(max = 200, message = "La ubicación no puede superar los 200 caracteres")
        String ubicacion,

        String fotoUri,
        Double latitud,
        Double longitud
) {
}
