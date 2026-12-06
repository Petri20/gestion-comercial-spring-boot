package com.valentin.gestion.integracion;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas de integración de punta a punta: se levanta la aplicación completa en un
 * puerto aleatorio (con su base H2 y su configuración de seguridad reales) y se le
 * hacen pedidos HTTP, igual que con Postman pero de forma automática.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "app.admin.password=admin1234",
                "app.jwt.secret=clave-de-prueba-con-mas-de-treinta-y-dos-caracteres"
        })
class ApiIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    private final HttpClient http = HttpClient.newHttpClient();

    // ---------------------------------------------------------------- seguridad

    @Test
    void sinToken_devuelve401() throws Exception {
        HttpResponse<String> respuesta = enviar("GET", "/api/productos", null, null);

        assertThat(respuesta.statusCode()).isEqualTo(401);
    }

    @Test
    void conTokenInvalido_devuelve401() throws Exception {
        HttpResponse<String> respuesta = enviar("GET", "/api/productos", "abc.def.ghi", null);

        assertThat(respuesta.statusCode()).isEqualTo(401);
    }

    @Test
    void loginConContrasenaIncorrecta_devuelve401() throws Exception {
        HttpResponse<String> respuesta = enviar("POST", "/api/auth/login", null,
                "{\"username\":\"admin\",\"password\":\"incorrecta\"}");

        assertThat(respuesta.statusCode()).isEqualTo(401);
    }

    @Test
    void vendedor_puedeConsultarProductosPeroNoCrearlosNiGestionarUsuarios() throws Exception {
        String tokenVendedor = crearVendedorYObtenerToken(tokenAdmin());

        HttpResponse<String> consulta = enviar("GET", "/api/productos", tokenVendedor, null);
        HttpResponse<String> altaProducto = enviar("POST", "/api/productos", tokenVendedor,
                "{\"nombre\":\"No permitido\",\"precio\":100,\"stock\":1}");
        HttpResponse<String> altaUsuario = enviar("POST", "/api/usuarios", tokenVendedor,
                "{\"username\":\"intruso1\",\"password\":\"intruso1234\",\"rol\":\"ADMIN\"}");

        assertThat(consulta.statusCode()).isEqualTo(200);
        assertThat(altaProducto.statusCode()).isEqualTo(403);
        assertThat(altaUsuario.statusCode()).isEqualTo(403);
    }

    @Test
    void admin_puedeCrearProductos() throws Exception {
        HttpResponse<String> respuesta = enviar("POST", "/api/productos", tokenAdmin(),
                "{\"nombre\":\"Resma-" + sufijo() + "\",\"precio\":4500,\"stock\":10}");

        assertThat(respuesta.statusCode()).isEqualTo(201);
    }

    @Test
    void documentacionOpenApi_esPublicaYDescribeLaApi() throws Exception {
        HttpResponse<String> respuesta = enviar("GET", "/v3/api-docs", null, null);

        assertThat(respuesta.statusCode()).isEqualTo(200);
        assertThat(respuesta.body()).contains("\"openapi\"");
        assertThat(respuesta.body()).contains("/api/ventas");
    }

    // ------------------------------------------------------------------- ventas

    @Test
    void venta_descuentaElStock() throws Exception {
        String token = tokenAdmin();
        long productoId = crearProducto(token, 10);
        long clienteId = crearCliente(token);

        HttpResponse<String> venta = enviar("POST", "/api/ventas", token,
                ventaJson(clienteId, item(productoId, 3)));

        assertThat(venta.statusCode()).isEqualTo(201);
        assertThat(stockDe(token, productoId)).isEqualTo(7);
    }

    @Test
    void venta_conStockInsuficiente_devuelve409YNoModificaElStock() throws Exception {
        String token = tokenAdmin();
        long productoId = crearProducto(token, 2);
        long clienteId = crearCliente(token);

        HttpResponse<String> venta = enviar("POST", "/api/ventas", token,
                ventaJson(clienteId, item(productoId, 5)));

        assertThat(venta.statusCode()).isEqualTo(409);
        assertThat(stockDe(token, productoId)).isEqualTo(2);
    }

    @Test
    void venta_conUnItemSinStock_revierteTodaLaOperacion() throws Exception {
        String token = tokenAdmin();
        long productoA = crearProducto(token, 10);
        long productoB = crearProducto(token, 1);
        long clienteId = crearCliente(token);

        // El primer ítem alcanza, el segundo no: la transacción completa debe revertirse
        HttpResponse<String> venta = enviar("POST", "/api/ventas", token,
                ventaJson(clienteId, item(productoA, 4) + "," + item(productoB, 5)));

        assertThat(venta.statusCode()).isEqualTo(409);
        assertThat(stockDe(token, productoA)).isEqualTo(10);
        assertThat(stockDe(token, productoB)).isEqualTo(1);
    }

    @Test
    void venta_conClienteInexistente_devuelve404() throws Exception {
        String token = tokenAdmin();
        long productoId = crearProducto(token, 10);

        HttpResponse<String> venta = enviar("POST", "/api/ventas", token,
                ventaJson(999999L, item(productoId, 1)));

        assertThat(venta.statusCode()).isEqualTo(404);
    }

    @Test
    void producto_conPrecioNegativo_devuelve400() throws Exception {
        HttpResponse<String> respuesta = enviar("POST", "/api/productos", tokenAdmin(),
                "{\"nombre\":\"Invalido\",\"precio\":-5,\"stock\":1}");

        assertThat(respuesta.statusCode()).isEqualTo(400);
    }

    // ------------------------------------------------------------------ ayudantes

    private HttpResponse<String> enviar(String metodo, String ruta, String token, String cuerpo) throws Exception {
        HttpRequest.Builder pedido = HttpRequest
                .newBuilder(URI.create("http://localhost:" + port + ruta))
                .header("Content-Type", "application/json");

        if (token != null) {
            pedido.header("Authorization", "Bearer " + token);
        }
        pedido.method(metodo, cuerpo == null ? BodyPublishers.noBody() : BodyPublishers.ofString(cuerpo));

        return http.send(pedido.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String login(String username, String password) throws Exception {
        HttpResponse<String> respuesta = enviar("POST", "/api/auth/login", null,
                "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}");
        assertThat(respuesta.statusCode()).isEqualTo(200);
        return extraerTexto(respuesta.body(), "token");
    }

    private String tokenAdmin() throws Exception {
        return login("admin", "admin1234");
    }

    private String crearVendedorYObtenerToken(String tokenAdmin) throws Exception {
        String username = "vendedor" + sufijo();
        HttpResponse<String> alta = enviar("POST", "/api/usuarios", tokenAdmin,
                "{\"username\":\"" + username + "\",\"password\":\"vendedor123\",\"rol\":\"VENDEDOR\"}");
        assertThat(alta.statusCode()).isEqualTo(201);
        return login(username, "vendedor123");
    }

    private long crearProducto(String token, int stock) throws Exception {
        HttpResponse<String> respuesta = enviar("POST", "/api/productos", token,
                "{\"nombre\":\"Producto-" + sufijo() + "\",\"precio\":1000,\"stock\":" + stock + "}");
        assertThat(respuesta.statusCode()).isEqualTo(201);
        return extraerNumero(respuesta.body(), "id");
    }

    private long crearCliente(String token) throws Exception {
        HttpResponse<String> respuesta = enviar("POST", "/api/clientes", token,
                "{\"nombre\":\"Cliente de prueba\",\"email\":\"cliente-" + sufijo() + "@test.com\"}");
        assertThat(respuesta.statusCode()).isEqualTo(201);
        return extraerNumero(respuesta.body(), "id");
    }

    private long stockDe(String token, long productoId) throws Exception {
        HttpResponse<String> respuesta = enviar("GET", "/api/productos/" + productoId, token, null);
        assertThat(respuesta.statusCode()).isEqualTo(200);
        return extraerNumero(respuesta.body(), "stock");
    }

    private static String item(long productoId, int cantidad) {
        return "{\"productoId\":" + productoId + ",\"cantidad\":" + cantidad + "}";
    }

    private static String ventaJson(long clienteId, String items) {
        return "{\"clienteId\":" + clienteId + ",\"items\":[" + items + "]}";
    }

    // Sufijo único para que las pruebas no choquen entre sí (la base se comparte)
    private static String sufijo() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private static String extraerTexto(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        if (!m.find()) {
            throw new IllegalStateException("No se encontró '" + campo + "' en: " + json);
        }
        return m.group(1);
    }

    private static long extraerNumero(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*(\\d+)").matcher(json);
        if (!m.find()) {
            throw new IllegalStateException("No se encontró '" + campo + "' en: " + json);
        }
        return Long.parseLong(m.group(1));
    }
}