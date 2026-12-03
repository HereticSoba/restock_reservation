package com.mercadolibre.restock_reservation.shared.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tbl_productos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pro_id")
    private Long id;

    @Column(name = "usu_id", nullable = false)
    private Long vendedorId;

    @Column(name = "cat_id")
    private Long categoriaId;

    @Column(name = "pro_titulo", nullable = false)
    private String titulo;

    @Column(name = "pro_precio", nullable = false)
    private BigDecimal precio;

    @Column(name = "pro_stock_fisico", nullable = false)
    private Integer stockFisico = 0;

    @Column(name = "pro_stock_disponible", nullable = false)
    private Integer stockDisponible = 0;

    /**
     * Máximo acumulado de unidades que un mismo comprador puede tener activas
     * en este producto. No es un tope total del producto: varios compradores
     * pueden reservarlo a la vez.
     */
    @Column(name = "pro_limite_unidades", nullable = false)
    private Integer limiteUnidades;

    @Column(name = "pro_minutos_para_pagar", nullable = false)
    private Integer minutosParaPagar;

    @Column(name = "pro_fecha_creacion", nullable = false)
    private Instant fechaCreacion;

    public Producto(Long vendedorId, Long categoriaId, String titulo, BigDecimal precio,
                    int limiteUnidades, int minutosParaPagar) {
        this.vendedorId = vendedorId;
        this.categoriaId = categoriaId;
        this.titulo = titulo;
        this.precio = precio;
        this.limiteUnidades = limiteUnidades;
        this.minutosParaPagar = minutosParaPagar;
    }

    @PrePersist
    void alCrear() {
        this.fechaCreacion = Instant.now();
    }
}
