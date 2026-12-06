package com.valentin.gestion.venta;

import com.valentin.gestion.cliente.Cliente;
import com.valentin.gestion.cliente.ClienteNoEncontradoException;
import com.valentin.gestion.cliente.ClienteRepository;
import com.valentin.gestion.producto.Producto;
import com.valentin.gestion.producto.ProductoNoEncontradoException;
import com.valentin.gestion.producto.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de la lógica de ventas. Los repositorios son "mocks" (simulados):
 * no se usa base de datos, se prueba solo el comportamiento del servicio.
 */
@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VentaService service;

    private Cliente cliente;

    @BeforeEach
    void preparar() {
        cliente = new Cliente("Estudio Ríos", "contacto@rios.com");
    }

    @Test
    void registrar_descuentaElStockYCalculaElTotal() {
        Producto resma = new Producto("Resma A4", new BigDecimal("4500"), 100);
        Producto toner = new Producto("Toner HP 85A", new BigDecimal("32000"), 5);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(resma));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(toner));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        VentaRequest request = new VentaRequest(1L, List.of(
                new ItemVentaRequest(1L, 10),
                new ItemVentaRequest(2L, 2)));

        VentaResponse respuesta = service.registrar(request);

        assertThat(resma.getStock()).isEqualTo(90);
        assertThat(toner.getStock()).isEqualTo(3);
        assertThat(respuesta.items()).hasSize(2);
        // 10 x 4500 + 2 x 32000 = 109000
        assertThat(respuesta.total()).isEqualByComparingTo("109000");
    }

    @Test
    void registrar_conStockInsuficiente_lanzaExcepcionYNoGuardaLaVenta() {
        Producto toner = new Producto("Toner HP 85A", new BigDecimal("32000"), 5);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(toner));

        VentaRequest request = new VentaRequest(1L, List.of(new ItemVentaRequest(2L, 10)));

        assertThatThrownBy(() -> service.registrar(request))
                .isInstanceOf(StockInsuficienteException.class)
                .hasMessageContaining("Toner HP 85A");

        assertThat(toner.getStock()).isEqualTo(5);
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void registrar_conProductoInexistente_lanzaExcepcion() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        VentaRequest request = new VentaRequest(1L, List.of(new ItemVentaRequest(99L, 1)));

        assertThatThrownBy(() -> service.registrar(request))
                .isInstanceOf(ProductoNoEncontradoException.class);
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void registrar_conClienteInexistente_lanzaExcepcionSinTocarProductos() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        VentaRequest request = new VentaRequest(99L, List.of(new ItemVentaRequest(1L, 1)));

        assertThatThrownBy(() -> service.registrar(request))
                .isInstanceOf(ClienteNoEncontradoException.class);
        verifyNoInteractions(productoRepository);
    }
}