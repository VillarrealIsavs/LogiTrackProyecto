package com.isabella.proyectoLogiTrack.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI logiTrackOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LogiTrack")
                        .description("API REST para la gestión de una tienda de ropa, productos, clientes, inventario y ventas.")
                        .version("1.0.0"));
    }
}
