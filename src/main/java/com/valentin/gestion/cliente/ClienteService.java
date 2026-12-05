package com.valentin.gestion.cliente;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return repository.findAll().stream()
                .map(ClienteResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return ClienteResponse.desde(buscarOFallar(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest request) {
        repository.findByEmail(request.email()).ifPresent(existente -> {
            throw new EmailYaRegistradoException(request.email());
        });
        Cliente cliente = new Cliente(request.nombre(), request.email());
        return ClienteResponse.desde(repository.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscarOFallar(id);

        // El email puede repetirse solo si pertenece al mismo cliente
        repository.findByEmail(request.email())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new EmailYaRegistradoException(request.email());
                });

        cliente.setNombre(request.nombre());
        cliente.setEmail(request.email());
        return ClienteResponse.desde(repository.save(cliente));
    }

    private Cliente buscarOFallar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ClienteNoEncontradoException(id));
    }
}