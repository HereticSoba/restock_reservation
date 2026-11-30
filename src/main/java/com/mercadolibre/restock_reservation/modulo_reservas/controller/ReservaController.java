package com.mercadolibre.restock_reservation.modulo_reservas.controller;

import com.mercadolibre.restock_reservation.modulo_reservas.service.ReservaService;
import com.mercadolibre.restock_reservation.shared.dto.ReservaRequestDTO;
import com.mercadolibre.restock_reservation.shared.model.Reserva;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }


    // CREAR RESERVA DIRECTA (Salta la lista de espera, va directo al FIFO)
    @PostMapping
    public ResponseEntity<?> crearReserva(@RequestBody ReservaRequestDTO request) {
        try {
            Reserva reserva = reservaService.crearReservaDirecta(request.getProductoId(), request.getCantidad());
            return ResponseEntity.ok(reserva);
        } catch (RuntimeException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> consultarReserva(@PathVariable Long id) {
        return reservaService.consultarReserva(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}