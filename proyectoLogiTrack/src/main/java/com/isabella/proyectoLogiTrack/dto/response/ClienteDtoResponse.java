package com.isabella.proyectoLogiTrack.dto.response;

public record ClienteDtoResponse(
        Long id,
        String nombre,
        String apellido,
        String documento,
        String telefono,
        String correo
) {}
