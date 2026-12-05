package com.valentin.gestion.venta;

import com.valentin.gestion.cliente.Cliente;
import com.valentin.gestion.cliente.ClienteNoEncontradoException;
import com.valentin.gestion.cliente.ClienteRepository;
import com.valentin.gestion.producto.Producto;
import com.valentin.gestion.producto.ProductoNoEncontradoException;
import com.valentin.gestion.producto.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VentaService {

    private final VentaRepository ventaRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;

    public VentaService(VentaRepository ventaRepository,
                        ClienteRepository clienteRepository,
                        ProductoRepository productoRepository) {
        this.ventaRepository = ventaRepository;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
    }

    /**
     * Registra una venta y descuenta el stock de cada producto.
     *
     * Es transaccional: si cualquier ítem falla (producto inexistente o stock
     * insuficiente), se lanza una excepción y se revierte TODO, incluido el stock
     * ya descontado de los ítems anteriores. O se guarda la venta completa, o nada.
     */
    @Transactional
    public VentaResponse registrar(VentaRequest request) {
        Cliente cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new ClienteNoEncontradoException(request.clienteId()));

        Venta venta = new Venta(cliente);

        for (ItemVentaRequest item : request.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new ProductoNoEncontradoException(item.productoId()));

            if (producto.getStock() < item.cantidad()) {
                throw new StockInsuficienteException(
                        producto.getNombre(), producto.getStock(), item.cantidad());
            }

            producto.setStock(producto.getStock() - item.cantidad());
            venta.agregarDetalle(new DetalleVenta(producto, item.cantidad()));
        }

        return VentaResponse.desde(ventaRepository.save(venta));
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listar() {
        return ventaRepository.findAll().stream()
                .map(VentaResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public VentaResponse obtener(Long id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new VentaNoEncontradaException(id));
        return VentaResponse.desde(venta);
    }
}