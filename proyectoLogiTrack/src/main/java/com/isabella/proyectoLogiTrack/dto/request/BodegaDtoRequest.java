package com.isabella.proyectoLogiTrack.dto.request;

import jakarta.validation.constraints.*;

public record BodegaDtoRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100)
        String nombre,

        @NotBlank(message = "La ubicación es obligatoria")
        @Size(max = 150)
        String ubicacion,

        @NotBlank(message = "La ciudad es obligatoria")
        @Size(max = 80)
        String ciudad,

        @NotNull(message = "La capacidad es obligatoria")
        @Positive(message = "La capacidad debe ser mayor que cero")
        Integer capacidad,

        Long encargadoId

) {}
