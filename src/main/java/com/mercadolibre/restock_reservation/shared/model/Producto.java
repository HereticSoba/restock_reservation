package com.mercadolibre.restock_reservation.shared.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_productos")
@Data
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vendedor_id")
    private Long vendedorId;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "stock_fisico")
    private Integer stockFisico = 0;

    @Column(name = "stock_disponible")
    private Integer stockDisponible = 0;

    @Column(name = "tiempo_reserva_minutos")
    private Integer tiempoReservaMinutos = 15;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(name = "categoria_id")
    private Long categoriaId;
}