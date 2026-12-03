package com.mercadolibre.restock_reservation.modulo_catalogo.dto;

import com.mercadolibre.restock_reservation.shared.model.Producto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class ProductoResponse {

    private Long id;
    private Long vendedorId;
    private Long categoriaId;
    private String titulo;
    private BigDecimal precio;
    private Integer stockFisico;
    private Integer stockDisponible;
    private Integer limiteUnidades;
    private Integer minutosParaPagar;
    private Instant fechaCreacion;

    public static ProductoResponse from(Producto producto) {
        ProductoResponse response = new ProductoResponse();
        response.id = producto.getId();
        response.vendedorId = producto.getVendedorId();
        response.categoriaId = producto.getCategoriaId();
        response.titulo = producto.getTitulo();
        response.precio = producto.getPrecio();
        response.stockFisico = producto.getStockFisico();
        response.stockDisponible = producto.getStockDisponible();
        response.limiteUnidades = producto.getLimiteUnidades();
        response.minutosParaPagar = producto.getMinutosParaPagar();
        response.fechaCreacion = producto.getFechaCreacion();
        return response;
    }
}
