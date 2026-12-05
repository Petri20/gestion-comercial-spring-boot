package com.valentin.gestion.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Se ejecuta una vez por pedido. Si llega un header "Authorization: Bearer <token>"
 * con un token válido, le indica a Spring Security quién es el usuario y su rol.
 * Si no hay token o es inválido, no autentica nada: el pedido seguirá "anónimo" y
 * las reglas de SecurityConfig lo van a rechazar (401) si el endpoint lo exige.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIJO = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header != null && header.startsWith(PREFIJO)) {
            String token = header.substring(PREFIJO.length());

            jwtService.validar(token).ifPresent(datos -> {
                var autoridades = List.of(new SimpleGrantedAuthority("ROLE_" + datos.rol().name()));
                var autenticacion = new UsernamePasswordAuthenticationToken(datos.username(), null, autoridades);
                SecurityContextHolder.getContext().setAuthentication(autenticacion);
            });
        }

        chain.doFilter(request, response);
    }
}