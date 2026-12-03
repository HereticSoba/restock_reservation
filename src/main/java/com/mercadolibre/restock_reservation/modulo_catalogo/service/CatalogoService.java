package com.mercadolibre.restock_reservation.modulo_catalogo.service;

import com.mercadolibre.restock_reservation.modulo_catalogo.dto.ProductoRequest;
import com.mercadolibre.restock_reservation.modulo_catalogo.dto.ProductoResponse;
import com.mercadolibre.restock_reservation.modulo_catalogo.dto.UsuarioRequest;
import com.mercadolibre.restock_reservation.shared.model.Categoria;
import com.mercadolibre.restock_reservation.shared.model.Producto;
import com.mercadolibre.restock_reservation.shared.model.RolUsuario;
import com.mercadolibre.restock_reservation.shared.model.Usuario;
import com.mercadolibre.restock_reservation.shared.repository.CategoriaRepository;
import com.mercadolibre.restock_reservation.shared.repository.ProductoRepository;
import com.mercadolibre.restock_reservation.shared.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Alta de catálogo: categorías, usuarios y productos.
 *
 * Normalización: categoría, nombre de usuario y título de producto en
 * mayúsculas; email en minúsculas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CatalogoService {

    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    @Transactional
    public Categoria crearCategoria(String nombre) {
        String nombreNormalizado = nombre.trim().toUpperCase();

        if (categoriaRepository.existsByNombre(nombreNormalizado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoría ya existe");
        }

        return categoriaRepository.save(new Categoria(nombreNormalizado));
    }

    @Transactional
    public Usuario crearUsuario(UsuarioRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        if (usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con el email " + email);
        }

        Usuario usuario = new Usuario(
                request.getNombre().trim().toUpperCase(),
                email,
                request.getRol()
        );
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public ProductoResponse crearProducto(ProductoRequest request) {
        Usuario vendedor = usuarioRepository.findById(request.getVendedorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Vendedor no encontrado"));

        if (vendedor.getRol() != RolUsuario.VENDEDOR) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El producto debe pertenecer a un vendedor");
        }

        categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Categoría no encontrada"));

        Producto producto = productoRepository.save(new Producto(
                request.getVendedorId(),
                request.getCategoriaId(),
                request.getTitulo().trim().toUpperCase(),
                request.getPrecio(),
                request.getLimiteUnidades(),
                request.getMinutosParaPagar()
        ));

        log.info("Producto {} creado (límite {} unidades, {} minutos para pagar)",
                producto.getId(), producto.getLimiteUnidades(), producto.getMinutosParaPagar());

        return ProductoResponse.from(producto);
    }
}
