package com.valentin.gestion.venta;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro y consulta de ventas. Disponible para ADMIN y VENDEDOR.")
public class VentaController {

    private final VentaService service;

    public VentaController(VentaService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Registra una venta y descuenta el stock",
            description = "Operación transaccional: si algún ítem falla (producto inexistente o stock insuficiente), "
                    + "se revierte toda la venta, incluido el stock ya descontado de los ítems anteriores.")
    @ApiResponse(responseCode = "201", description = "Venta registrada",
            content = @Content(schema = @Schema(implementation = VentaResponse.class)))
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "El cliente o alguno de los productos no existe")
    @ApiResponse(responseCode = "409", description = "Stock insuficiente")
    public ResponseEntity<VentaResponse> registrar(@Valid @RequestBody VentaRequest request) {
        VentaResponse creada = service.registrar(request);
        return ResponseEntity
                .created(URI.create("/api/ventas/" + creada.id()))
                .body(creada);
    }

    @GetMapping
    @Operation(summary = "Lista todas las ventas")
    public List<VentaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una venta con su detalle")
    @ApiResponse(responseCode = "404", description = "No existe una venta con ese id")
    public VentaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }
}