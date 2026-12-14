package com.isabella.proyectoLogiTrack.dto.response;

import com.isabella.proyectoLogiTrack.model.EstadoSolicitud;
import java.time.LocalDateTime;

public record SolicitudRegistroDtoResponse(
        Long id,
        String nombre,
        String apellido,
        String documento,
        String username,
        LocalDateTime fechaSolicitud,
        EstadoSolicitud estado
) {}
