package com.example.demo.service;

import com.example.demo.dto.DetalleVentaDTO;
import com.example.demo.dto.VentaRequestDTO;
import com.example.demo.entity.Cliente;
import com.example.demo.entity.DetalleVenta;
import com.example.demo.entity.Producto;
import com.example.demo.entity.Usuario;
import com.example.demo.entity.Venta;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.repository.VentaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    /**
     * Registra una venta completa:
     * - Busca cliente y usuario
     * - Recorre los detalles del DTO
     * - Valida stock
     * - Resta stock de productos
     * - Calcula subtotal por detalle y el total de la venta
     * - Guarda venta y detalles
     */
    @Transactional
    public Venta registrarVenta(VentaRequestDTO dto) {

        // 1. Buscar cliente
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        // 2. Buscar usuario (vendedor)
        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // 3. Crear venta base (sin total ni detalles todavía)
        Venta venta = new Venta();
        venta.setCliente(cliente);
        venta.setUsuario(usuario);
        venta.setFecha(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;
        List<DetalleVenta> detalles = new ArrayList<>();

        // 4. Recorrer los detalles enviados desde el frontend
        for (DetalleVentaDTO d : dto.getDetalles()) {

            Producto producto = productoRepository.findById(d.getProductoId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            // Validar stock
            if (producto.getStock() < d.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para el producto: " + producto.getNombre());
            }

            // Restar stock
            producto.setStock(producto.getStock() - d.getCantidad());
            productoRepository.save(producto);

            // Crear detalle de venta
            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(d.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());

            BigDecimal subtotal = producto.getPrecio()
                    .multiply(BigDecimal.valueOf(d.getCantidad()));

            detalle.setSubtotal(subtotal);
            detalles.add(detalle);

            // Sumar al total de la venta
            total = total.add(subtotal);
        }

        // 5. Setear total y detalles en la venta
        venta.setTotal(total);
        venta.setDetalles(detalles);

        // 6. Guardar la venta (por cascade guarda también los detalles)
        return ventaRepository.save(venta);
    }

    /**
     * Lista todas las ventas registradas.
     * Lo usa tu frontend para la tabla de ventas.
     */
    public List<Venta> listar() {
        return ventaRepository.findAll();
    }

    /**
     * Obtener una venta por id (por si lo necesitas).
     */
    public Venta obtener(Long id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
    }
}
