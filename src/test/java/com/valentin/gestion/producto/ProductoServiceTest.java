package com.valentin.gestion.producto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository repository;

    @InjectMocks
    private ProductoService service;

    @Test
    void crear_guardaElProductoYDevuelveSusDatos() {
        when(repository.save(any(Producto.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        ProductoResponse respuesta = service.crear(
                new ProductoRequest("Resma A4", new BigDecimal("4500"), 100));

        assertThat(respuesta.nombre()).isEqualTo("Resma A4");
        assertThat(respuesta.precio()).isEqualByComparingTo("4500");
        assertThat(respuesta.stock()).isEqualTo(100);
        verify(repository).save(any(Producto.class));
    }

    @Test
    void actualizar_modificaLosDatosDelProducto() {
        Producto existente = new Producto("Viejo", new BigDecimal("100"), 1);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Producto.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        ProductoResponse respuesta = service.actualizar(1L,
                new ProductoRequest("Nuevo", new BigDecimal("250"), 8));

        assertThat(respuesta.nombre()).isEqualTo("Nuevo");
        assertThat(respuesta.precio()).isEqualByComparingTo("250");
        assertThat(respuesta.stock()).isEqualTo(8);
    }

    @Test
    void obtener_conIdInexistente_lanzaExcepcion() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(99L))
                .isInstanceOf(ProductoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    void eliminar_conIdInexistente_lanzaExcepcionYNoBorraNada() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.eliminar(99L))
                .isInstanceOf(ProductoNoEncontradoException.class);
        verify(repository, never()).deleteById(anyLong());
    }
}