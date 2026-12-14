package com.isabella.proyectoLogiTrack.dto.request;

import com.isabella.proyectoLogiTrack.model.Categoria;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductoDtoRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50)
        String nombre,

        @Size(max = 100)
        String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor que cero")
        @Digits(integer = 10, fraction = 2)
        BigDecimal precio,

        @NotNull(message = "La categoría es obligatoria")
        Categoria categoria,

        @Size(max = 50)
        String marca,

        @Size(max = 20)
        String talla,

        @Size(max = 30)
        String color

) {}
