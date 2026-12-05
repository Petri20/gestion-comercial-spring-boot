package com.valentin.gestion.usuario;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea el usuario administrador inicial si la base está vacía.
 * Como la base H2 es en memoria, se ejecuta en cada arranque.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;

    public DataInitializer(UsuarioRepository repository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.admin.password}") String adminPassword) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(new Usuario("admin", passwordEncoder.encode(adminPassword), Rol.ADMIN));
            log.warn("Se creó el usuario inicial 'admin'. Cambiá su contraseña con la variable ADMIN_PASSWORD.");
        }
    }
}