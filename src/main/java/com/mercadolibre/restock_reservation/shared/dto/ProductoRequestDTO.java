package com.mercadolibre.restock_reservation.shared.dto;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class ProductoRequestDTO {
    private Long vendedorId;
    private Long categoriaId;
    private String titulo;
    private BigDecimal precio;
    private Integer tiempoReservaMinutos;
}