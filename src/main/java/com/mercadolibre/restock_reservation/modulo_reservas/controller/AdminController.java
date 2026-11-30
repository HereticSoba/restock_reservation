package com.mercadolibre.restock_reservation.modulo_reservas.controller;

import com.mercadolibre.restock_reservation.shared.dto.ProductoRequestDTO;
import com.mercadolibre.restock_reservation.shared.dto.UsuarioRequestDTO;
import com.mercadolibre.restock_reservation.shared.model.Producto;
import com.mercadolibre.restock_reservation.shared.model.Usuario;
import com.mercadolibre.restock_reservation.shared.repository.ProductoRepository;
import com.mercadolibre.restock_reservation.shared.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    public AdminController(UsuarioRepository usuarioRepository, ProductoRepository productoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
    }

    @PostMapping("/usuarios")
    public ResponseEntity<?> crearUsuario(@RequestBody UsuarioRequestDTO request) {
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setEmail(request.getEmail());
        usuario.setRol(request.getRol());
        return ResponseEntity.ok(usuarioRepository.save(usuario));
    }

    @PostMapping("/productos")
    public ResponseEntity<?> crearProducto(@RequestBody ProductoRequestDTO request) {
        Producto producto = new Producto();
        producto.setVendedorId(request.getVendedorId());
        producto.setCategoriaId(request.getCategoriaId());
        producto.setTitulo(request.getTitulo());
        producto.setPrecio(request.getPrecio());
        producto.setTiempoReservaMinutos(request.getTiempoReservaMinutos());
        producto.setStockFisico(0);
        producto.setStockDisponible(0);
        return ResponseEntity.ok(productoRepository.save(producto));
    }
}