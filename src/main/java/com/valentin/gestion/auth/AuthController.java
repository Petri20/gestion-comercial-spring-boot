package com.valentin.gestion.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión. Es el único endpoint público de la API.")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    @SecurityRequirements // Sin requisitos de seguridad: se puede llamar sin token
    @Operation(summary = "Inicia sesión y devuelve un token JWT",
            description = "Copiá el token de la respuesta y usá el botón Authorize para probar el resto de los endpoints.")
    @ApiResponse(responseCode = "400", description = "Faltan datos")
    @ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }
}