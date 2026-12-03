package com.mercadolibre.restock_reservation.modulo_pagos.dto;

import com.mercadolibre.restock_reservation.shared.model.EstadoPago;
import com.mercadolibre.restock_reservation.shared.model.Pago;
import com.mercadolibre.restock_reservation.shared.model.TipoPago;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class PagoResponse {

    private Long id;
    private Long reservaId;
    private TipoPago tipo;
    private EstadoPago estado;
    private BigDecimal monto;
    private String transaccionExternaId;
    private String claveIdempotencia;
    private Instant fechaCreacion;
    private Instant fechaConfirmacion;

    public static PagoResponse from(Pago pago) {
        PagoResponse response = new PagoResponse();
        response.id = pago.getId();
        response.reservaId = pago.getReservaId();
        response.tipo = pago.getTipo();
        response.estado = pago.getEstado();
        response.monto = pago.getMonto();
        response.transaccionExternaId = pago.getTransaccionExternaId();
        response.claveIdempotencia = pago.getClaveIdempotencia();
        response.fechaCreacion = pago.getFechaCreacion();
        response.fechaConfirmacion = pago.getFechaConfirmacion();
        return response;
    }
}
