package com.valentin.gestion.cliente;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @InjectMocks
    private ClienteService service;

    @Test
    void crear_conEmailNuevo_guardaElCliente() {
        when(repository.findByEmail("ana@mail.com")).thenReturn(Optional.empty());
        when(repository.save(any(Cliente.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        ClienteResponse respuesta = service.crear(new ClienteRequest("Ana", "ana@mail.com"));

        assertThat(respuesta.nombre()).isEqualTo("Ana");
        assertThat(respuesta.email()).isEqualTo("ana@mail.com");
    }

    @Test
    void crear_conEmailYaRegistrado_lanzaExcepcionYNoGuarda() {
        when(repository.findByEmail("ana@mail.com"))
                .thenReturn(Optional.of(new Cliente("Otra Ana", "ana@mail.com")));

        assertThatThrownBy(() -> service.crear(new ClienteRequest("Ana", "ana@mail.com")))
                .isInstanceOf(EmailYaRegistradoException.class);
        verify(repository, never()).save(any(Cliente.class));
    }

    @Test
    void actualizar_conElEmailDeOtroCliente_lanzaExcepcion() {
        Cliente actual = new Cliente("Ana", "ana@mail.com");
        Cliente otro = new Cliente("Beto", "beto@mail.com");
        // El id lo genera la base; en el test lo asignamos a mano
        ReflectionTestUtils.setField(actual, "id", 1L);
        ReflectionTestUtils.setField(otro, "id", 2L);

        when(repository.findById(1L)).thenReturn(Optional.of(actual));
        when(repository.findByEmail("beto@mail.com")).thenReturn(Optional.of(otro));

        assertThatThrownBy(() -> service.actualizar(1L, new ClienteRequest("Ana", "beto@mail.com")))
                .isInstanceOf(EmailYaRegistradoException.class);
    }

    @Test
    void actualizar_conSuPropioEmail_esValido() {
        Cliente actual = new Cliente("Ana", "ana@mail.com");
        ReflectionTestUtils.setField(actual, "id", 1L);

        when(repository.findById(1L)).thenReturn(Optional.of(actual));
        when(repository.findByEmail("ana@mail.com")).thenReturn(Optional.of(actual));
        when(repository.save(any(Cliente.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        ClienteResponse respuesta = service.actualizar(1L, new ClienteRequest("Ana María", "ana@mail.com"));

        assertThat(respuesta.nombre()).isEqualTo("Ana María");
    }
}