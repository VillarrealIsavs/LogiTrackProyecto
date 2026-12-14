package com.isabella.proyectoLogiTrack.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record VentaDtoRequest(

        @NotNull(message = "El cliente es obligatorio")
        @Positive
        Long clienteId,

        @NotNull(message = "El empleado es obligatorio")
        @Positive
        Long empleadoId,

        @NotEmpty(message = "La venta debe tener productos")
        @Valid
        List<DetalleVentaDtoRequest> detalles

) {}
