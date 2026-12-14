package com.isabella.proyectoLogiTrack.dto.response;

import com.isabella.proyectoLogiTrack.model.Categoria;
import java.math.BigDecimal;

public record ProductoDtoResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        Categoria categoria,
        String marca,
        String talla,
        String color
) {}
