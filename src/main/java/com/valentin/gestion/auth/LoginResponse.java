package com.valentin.gestion.auth;

import com.valentin.gestion.usuario.Rol;

public record LoginResponse(String token, String tipo, String username, Rol rol) {
}