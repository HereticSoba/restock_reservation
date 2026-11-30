package com.mercadolibre.restock_reservation.modulo_pagos.controller;

import com.mercadolibre.restock_reservation.modulo_pagos.service.PagoService;
import com.mercadolibre.restock_reservation.shared.model.Pago;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pagos")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @PostMapping("/{reservaId}")
    public ResponseEntity<?> procesarPago(@PathVariable Long reservaId) {
        try {
            Pago pago = pagoService.procesarPago(reservaId);
            return ResponseEntity.ok(pago);
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(e.getMessage());
        }
    }

    // Endpoint 4: Confirmar un pago (Callback)
    @PostMapping("/{id}/confirmar")
    public ResponseEntity<?> confirmarPago(@PathVariable Long id) {
        try {
            Pago pagoConfirmado = pagoService.confirmarPago(id);
            return ResponseEntity.ok(pagoConfirmado);
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).body(e.getMessage());
        }
    }
}