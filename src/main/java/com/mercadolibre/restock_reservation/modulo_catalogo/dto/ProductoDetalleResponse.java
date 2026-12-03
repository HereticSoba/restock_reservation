package com.mercadolibre.restock_reservation.modulo_catalogo.dto;

import com.mercadolibre.restock_reservation.shared.model.Categoria;
import com.mercadolibre.restock_reservation.shared.model.Producto;
import com.mercadolibre.restock_reservation.shared.model.Usuario;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Producto con su categoría y su vendedor, usado en las respuestas anidadas
 * de reservas y pagos.
 */
@Getter
@Setter
@NoArgsConstructor
public class ProductoDetalleResponse {

    private Long id;
    private String titulo;
    private BigDecimal precio;
    private Integer stockFisico;
    private Integer stockDisponible;
    private Integer limiteUnidades;
    private Integer minutosParaPagar;
    private CategoriaResponse categoria;
    private UsuarioResponse vendedor;

    public static ProductoDetalleResponse from(Producto producto, Categoria categoria, Usuario vendedor) {
        ProductoDetalleResponse response = new ProductoDetalleResponse();
        response.id = producto.getId();
        response.titulo = producto.getTitulo();
        response.precio = producto.getPrecio();
        response.stockFisico = producto.getStockFisico();
        response.stockDisponible = producto.getStockDisponible();
        response.limiteUnidades = producto.getLimiteUnidades();
        response.minutosParaPagar = producto.getMinutosParaPagar();
        response.categoria = categoria != null ? CategoriaResponse.from(categoria) : null;
        response.vendedor = vendedor != null ? UsuarioResponse.from(vendedor) : null;
        return response;
    }
}
