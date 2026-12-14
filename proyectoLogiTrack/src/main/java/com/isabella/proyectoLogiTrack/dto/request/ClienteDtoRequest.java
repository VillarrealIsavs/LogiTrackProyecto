package com.isabella.proyectoLogiTrack.dto.request;

import jakarta.validation.constraints.*;

public record ClienteDtoRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80)
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 80)
        String apellido,

        @NotBlank(message = "El documento es obligatorio")
        @Size(max = 20)
        String documento,

        @Size(max = 20)
        String telefono,

        @Email(message = "El correo no es válido")
        @Size(max = 100)
        String correo

) {}

