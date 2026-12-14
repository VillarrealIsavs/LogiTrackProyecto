package com.isabella.proyectoLogiTrack.dto.response;

import java.math.BigDecimal;

public record DetalleVentaDtoResponse(
        Long id,
        Long productoId,
        String productoNombre,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {}
