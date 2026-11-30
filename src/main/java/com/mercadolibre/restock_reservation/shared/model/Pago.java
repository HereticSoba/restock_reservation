package com.mercadolibre.restock_reservation.shared.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_pagos")
@Data
public class Pago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reserva_id")
    private Long reservaId;

    @Column(name = "transaccion_externa_id", length = 100)
    private String transaccionExternaId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(length = 20)
    private String estado = "PENDIENTE";

    @Column(name = "fecha_pago")
    private LocalDateTime fechaPago = LocalDateTime.now();
}