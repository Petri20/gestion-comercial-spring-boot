package com.valentin.gestion.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Gestión Comercial")
                        .version("1.0")
                        .description("""
                                API REST de gestión comercial: productos, clientes y ventas con descuento de \
                                stock transaccional, autenticación con JWT y control de acceso por roles \
                                (ADMIN y VENDEDOR).

                                **Cómo probarla:** ejecutá `POST /api/auth/login`, copiá el token de la respuesta, \
                                apretá el botón **Authorize** y pegalo. Después podés probar el resto de los endpoints.""")
                        .contact(new Contact()
                                .name("Valentín Petri")
                                .url("https://github.com/Petri20")))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                // Por defecto, todos los endpoints requieren el token (el login lo exceptúa con @SecurityRequirements)
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT));
    }
}