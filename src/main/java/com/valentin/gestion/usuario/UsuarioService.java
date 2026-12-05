package com.valentin.gestion.usuario;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        if (repository.existsByUsername(request.username())) {
            throw new UsuarioYaExisteException(request.username());
        }
        Usuario usuario = new Usuario(
                request.username(),
                passwordEncoder.encode(request.password()),
                request.rol());
        return UsuarioResponse.desde(repository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repository.findAll().stream()
                .map(UsuarioResponse::desde)
                .toList();
    }
}