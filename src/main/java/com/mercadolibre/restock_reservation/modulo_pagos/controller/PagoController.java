package com.mercadolibre.restock_reservation.modulo_pagos.controller;

import com.mercadolibre.restock_reservation.modulo_pagos.dto.PagoResponse;
import com.mercadolibre.restock_reservation.modulo_pagos.service.PagoService;
import com.mercadolibre.restock_reservation.modulo_reservas.dto.ReservaDetalleResponse;
import com.mercadolibre.restock_reservation.modulo_reservas.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;
    private final ReservaService reservaService;

    /**
     * Cobra la reserva indicada.
     *
     * El header Idempotency-Key es opcional: si no viene, el sistema genera
     * una clave nueva. Si el cliente reintenta con la misma clave, se devuelve
     * el mismo pago sin volver a cobrar.
     */
    @PostMapping("/{reservaId}")
    public PagoResponse procesarPago(
            @PathVariable Long reservaId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return PagoResponse.from(pagoService.procesarPago(reservaId, idempotencyKey));
    }

    /**
     * Detalle de la reserva con su historial de pagos y reembolsos.
     */
    @GetMapping("/reserva/{reservaId}")
    public ReservaDetalleResponse listarPorReserva(@PathVariable Long reservaId) {
        return reservaService.obtenerDetalle(reservaId);
    }
}
