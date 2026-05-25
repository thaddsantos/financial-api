package com.financialapi.bff.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * CONFIGURACIÓN: OpenApiConfig
 * 
 * Configura Swagger UI + OpenAPI 3.0
 * 
 * ¿Qué es OpenAPI?
 * - Especificación que describe tu API REST en formato JSON/YAML
 * - Swagger UI genera UI interactiva basada en OpenAPI
 * 
 * URL después de ejecutar:
 * http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Financial API - BFF")
                        .version("1.0.0")
                        .description("""
                                API Backend For Frontend que orquesta:
                                - Microservicio de Clientes
                                - Microservicio de Productos Financieros
                                
                                Características:
                                - Autenticación con JWT
                                - Encriptación AES-256 de codigoUnico
                                - Comunicación reactiva entre microservicios
                                - Tracking de requests con Correlation ID
                                """)
                        .contact(new Contact()
                                .name("Financial API Team")
                                .email("info@financialapi.com")
                                .url("https://financialapi.com")
                        )
                )
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT token para autenticación")
                        )
                );
    }
}
