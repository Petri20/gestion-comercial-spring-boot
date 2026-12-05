package com.valentin.gestion.usuario;

// Nunca se devuelve la contraseña, ni siquiera hasheada
public record UsuarioResponse(Long id, String username, Rol rol) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getUsername(), usuario.getRol());
    }
}