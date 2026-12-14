package com.isabella.proyectoLogiTrack.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DetalleVentaDtoRequest(

        @NotNull(message = "El producto es obligatorio")
        @Positive(message = "El ID debe ser positivo")
        Long productoId,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor que cero")
        Integer cantidad

) {}
