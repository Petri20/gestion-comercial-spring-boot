package com.valentin.gestion.seguridad;

import com.valentin.gestion.usuario.Rol;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

/**
 * Emite y valida JSON Web Tokens (algoritmo HS256), implementado a mano con las
 * clases estándar de Java para entender cómo funciona por dentro.
 *
 * Un JWT tiene 3 partes separadas por ".":
 *     base64url(header) . base64url(payload) . firma HMAC-SHA256
 *
 * En un proyecto de producción se usaría una librería (jjwt o el soporte JWT de
 * Spring Security). Como todo está aislado en esta clase, migrar implica cambiar
 * solamente este archivo.
 */
@Service
public class JwtService {

    public record DatosToken(String username, Rol rol) {
    }

    private static final Base64.Encoder CODIFICADOR = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODIFICADOR = Base64.getUrlDecoder();
    private static final String HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    private final byte[] clave;
    private final long expiracionSegundos;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiracion-minutos:60}") long expiracionMinutos) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret debe tener al menos 32 caracteres");
        }
        this.clave = bytes;
        this.expiracionSegundos = expiracionMinutos * 60;
    }

    public String generarToken(String username, Rol rol) {
        long ahora = Instant.now().getEpochSecond();
        // username está restringido a letras, números, punto, guion y guion bajo (ver UsuarioRequest)
        String payload = "{\"sub\":\"" + username + "\",\"rol\":\"" + rol.name()
                + "\",\"iat\":" + ahora + ",\"exp\":" + (ahora + expiracionSegundos) + "}";

        String datos = codificar(HEADER) + "." + codificar(payload);
        return datos + "." + CODIFICADOR.encodeToString(firmar(datos));
    }

    /** Devuelve los datos del token solo si la firma es correcta y no está vencido. */
    public Optional<DatosToken> validar(String token) {
        String[] partes = token.split("\\.");
        if (partes.length != 3) {
            return Optional.empty();
        }

        try {
            byte[] firmaRecibida = DECODIFICADOR.decode(partes[2]);
            byte[] firmaEsperada = firmar(partes[0] + "." + partes[1]);

            // Comparación en tiempo constante (evita ataques de timing)
            if (!MessageDigest.isEqual(firmaEsperada, firmaRecibida)) {
                return Optional.empty();
            }

            String payload = new String(DECODIFICADOR.decode(partes[1]), StandardCharsets.UTF_8);
            String username = extraerTexto(payload, "sub");
            String rol = extraerTexto(payload, "rol");
            Long expiracion = extraerNumero(payload, "exp");

            if (username == null || rol == null || expiracion == null) {
                return Optional.empty();
            }
            if (expiracion < Instant.now().getEpochSecond()) {
                return Optional.empty();
            }
            return Optional.of(new DatosToken(username, Rol.valueOf(rol)));

        } catch (IllegalArgumentException e) {
            // Base64 inválido o rol desconocido
            return Optional.empty();
        }
    }

    private static String codificar(String texto) {
        return CODIFICADOR.encodeToString(texto.getBytes(StandardCharsets.UTF_8));
    }

    private byte[] firmar(String datos) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(clave, "HmacSHA256"));
            return mac.doFinal(datos.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo calcular la firma del token", e);
        }
    }

    private static String extraerTexto(String json, String campo) {
        String patron = "\"" + campo + "\":\"";
        int inicio = json.indexOf(patron);
        if (inicio < 0) {
            return null;
        }
        inicio += patron.length();
        int fin = json.indexOf('"', inicio);
        return fin < 0 ? null : json.substring(inicio, fin);
    }

    private static Long extraerNumero(String json, String campo) {
        String patron = "\"" + campo + "\":";
        int inicio = json.indexOf(patron);
        if (inicio < 0) {
            return null;
        }
        inicio += patron.length();
        int fin = inicio;
        while (fin < json.length() && Character.isDigit(json.charAt(fin))) {
            fin++;
        }
        return fin == inicio ? null : Long.parseLong(json.substring(inicio, fin));
    }
}
