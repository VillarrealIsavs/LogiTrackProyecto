package com.isabella.proyectoLogiTrack.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VentaDtoResponse(
        Long id,
        LocalDateTime fecha,
        Long clienteId,
        String clienteNombre,
        Long empleadoId,
        String empleadoNombre,
        BigDecimal total,
        List<DetalleVentaDtoResponse> detalles
) {}
