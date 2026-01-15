package com.oriontek.customermanagement.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger configuration.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("OrionTek Customer Management API")
                        .version("1.0.0")
                        .description("""
                                API para la gestión de clientes de OrionTek.

                                ## Características principales:
                                - Gestión completa de clientes (CRUD)
                                - Soporte para múltiples direcciones por cliente
                                - Búsqueda y filtrado de clientes
                                - Paginación en listados

                                ## Arquitectura:
                                Esta API implementa el patrón CQRS (Command Query Responsibility Segregation)
                                para separar las operaciones de lectura y escritura.
                                """)
                        .contact(new Contact()
                                .name("OrionTek Development Team")
                                .email("dev@oriontek.do")
                                .url("https://www.oriontek.do"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080/api")
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.oriontek.do")
                                .description("Production Server")
                ));
    }
}
