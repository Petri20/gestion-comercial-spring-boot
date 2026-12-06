package com.valentin.gestion.seguridad;

import com.valentin.gestion.usuario.Rol;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "clave-de-prueba-con-mas-de-treinta-y-dos-caracteres";

    private final JwtService jwt = new JwtService(SECRET, 60);

    @Test
    void tokenGeneradoEsValidoYConservaUsuarioYRol() {
        String token = jwt.generarToken("vendedor1", Rol.VENDEDOR);

        Optional<JwtService.DatosToken> datos = jwt.validar(token);

        assertThat(datos).isPresent();
        assertThat(datos.get().username()).isEqualTo("vendedor1");
        assertThat(datos.get().rol()).isEqualTo(Rol.VENDEDOR);
    }

    @Test
    void tokenConFirmaAlteradaSeRechaza() {
        String[] partes = jwt.generarToken("admin", Rol.ADMIN).split("\\.");
        char primero = partes[2].charAt(0);
        String firmaFalsa = (primero == 'A' ? "B" : "A") + partes[2].substring(1);

        String alterado = partes[0] + "." + partes[1] + "." + firmaFalsa;

        assertThat(jwt.validar(alterado)).isEmpty();
    }

    @Test
    void tokenConPayloadAlteradoSeRechaza_noSePuedeSubirDeRol() {
        String[] partes = jwt.generarToken("vendedor1", Rol.VENDEDOR).split("\\.");
        String payload = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8);

        // Un atacante intenta cambiar su rol a ADMIN conservando la firma original
        String payloadFalso = payload.replace("VENDEDOR", "ADMIN");
        String payloadFalsoCodificado = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payloadFalso.getBytes(StandardCharsets.UTF_8));

        String alterado = partes[0] + "." + payloadFalsoCodificado + "." + partes[2];

        assertThat(jwt.validar(alterado)).isEmpty();
    }

    @Test
    void tokenFirmadoConOtraClaveSeRechaza() {
        JwtService otro = new JwtService("otra-clave-de-prueba-distinta-de-treinta-y-dos-o-mas", 60);

        String token = otro.generarToken("admin", Rol.ADMIN);

        assertThat(jwt.validar(token)).isEmpty();
    }

    @Test
    void tokenVencidoSeRechaza() {
        // Expiración negativa: el token nace ya vencido
        JwtService conExpiracionNegativa = new JwtService(SECRET, -1);

        String token = conExpiracionNegativa.generarToken("admin", Rol.ADMIN);

        assertThat(jwt.validar(token)).isEmpty();
    }

    @Test
    void textoQueNoEsUnTokenSeRechazaSinLanzarExcepciones() {
        assertThat(jwt.validar("esto-no-es-un-token")).isEmpty();
        assertThat(jwt.validar("a.b.c")).isEmpty();
        assertThat(jwt.validar("")).isEmpty();
    }

    @Test
    void claveDemasiadoCortaNoSePermite() {
        assertThatThrownBy(() -> new JwtService("corta", 60))
                .isInstanceOf(IllegalStateException.class);
    }
}