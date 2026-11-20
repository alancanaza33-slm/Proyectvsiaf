package com.vsiaf.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI vsiafOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Sistema VSIAF - Activos Fijos")
                        .description("API REST con las funciones del Sistema de Información de Activos Fijos (VSIAF)")
                        .version("1.0.0"));
    }
}