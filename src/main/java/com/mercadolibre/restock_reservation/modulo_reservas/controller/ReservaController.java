package com.mercadolibre.restock_reservation.modulo_reservas.controller;

import com.mercadolibre.restock_reservation.modulo_reservas.dto.CrearReservaRequest;
import com.mercadolibre.restock_reservation.modulo_reservas.dto.ReservaDetalleResponse;
import com.mercadolibre.restock_reservation.modulo_reservas.dto.ReservaResponse;
import com.mercadolibre.restock_reservation.modulo_reservas.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse crear(@Valid @RequestBody CrearReservaRequest request) {
        return ReservaResponse.from(reservaService.crearReserva(request));
    }

    /**
     * Detalle completo: reserva + comprador + producto (categoría y vendedor) + pagos.
     */
    @GetMapping("/{id}")
    public ReservaDetalleResponse obtener(@PathVariable Long id) {
        return reservaService.obtenerDetalle(id);
    }

    @GetMapping
    public List<ReservaResponse> listar(@RequestParam Long usuarioId) {
        return reservaService.listarPorUsuario(usuarioId).stream()
                .map(ReservaResponse::from)
                .toList();
    }

    @PostMapping("/{id}/seguir-esperando")
    public ReservaResponse seguirEsperando(@PathVariable Long id) {
        return ReservaResponse.from(reservaService.seguirEsperando(id));
    }

    @PostMapping("/{id}/cancelar")
    public ReservaResponse cancelar(@PathVariable Long id) {
        return ReservaResponse.from(reservaService.cancelarPorUsuario(id));
    }
}
