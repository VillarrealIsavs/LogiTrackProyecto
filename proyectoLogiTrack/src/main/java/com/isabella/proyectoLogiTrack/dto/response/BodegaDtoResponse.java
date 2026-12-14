package com.isabella.proyectoLogiTrack.dto.response;

public record BodegaDtoResponse(
        Long id,
        String nombre,
        String ubicacion,
        String ciudad,
        Integer capacidad,
        Long encargadoId,
        String encargado
) {}
