package com.mercadolibre.restock_reservation.shared.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import java.util.UUID;

@Entity
@Table(name = "tbl_pagos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pag_id")
    private Long id;

    @Column(name = "res_id", nullable = false)
    private Long reservaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "pag_tipo", nullable = false)
    private TipoPago tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "pag_estado", nullable = false)
    private EstadoPago estado;

    @Column(name = "pag_monto", nullable = false)
    private BigDecimal monto;

    @Column(name = "pag_transaccion_externa_id")
    private String transaccionExternaId;

    @Column(name = "pag_clave_idempotencia", nullable = false)
    private String claveIdempotencia;

    @Column(name = "pag_fecha_creacion", nullable = false)
    private Instant fechaCreacion;

    @Column(name = "pag_fecha_confirmacion")
    private Instant fechaConfirmacion;

    private Pago(Long reservaId, TipoPago tipo, BigDecimal monto, String claveIdempotencia) {
        this.reservaId = reservaId;
        this.tipo = tipo;
        this.monto = monto;
        this.estado = EstadoPago.PENDIENTE;
        this.claveIdempotencia = (claveIdempotencia == null || claveIdempotencia.isBlank())
                ? UUID.randomUUID().toString()
                : claveIdempotencia;
    }

    public static Pago cobro(Long reservaId, BigDecimal monto, String claveIdempotencia) {
        return new Pago(reservaId, TipoPago.COBRO, monto, claveIdempotencia);
    }

    public static Pago reembolso(Long reservaId, BigDecimal monto, String claveIdempotencia) {
        return new Pago(reservaId, TipoPago.REEMBOLSO, monto, claveIdempotencia);
    }

    public void confirmar(String transaccionExternaId, Instant ahora) {
        this.transaccionExternaId = transaccionExternaId;
        this.estado = EstadoPago.CONFIRMADO;
        this.fechaConfirmacion = ahora;
    }

    public void fallar() {
        this.estado = EstadoPago.FALLIDO;
    }

    @PrePersist
    void alCrear() {
        this.fechaCreacion = Instant.now();
    }
}
