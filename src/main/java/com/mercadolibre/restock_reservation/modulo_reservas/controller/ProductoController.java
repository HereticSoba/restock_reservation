package com.mercadolibre.restock_reservation.modulo_reservas.controller;

import com.mercadolibre.restock_reservation.modulo_reservas.dto.ReponerStockRequest;
import com.mercadolibre.restock_reservation.modulo_reservas.dto.ReservaResponse;
import com.mercadolibre.restock_reservation.modulo_reservas.service.StockService;
import com.mercadolibre.restock_reservation.shared.event.EventoRestock;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final StockService stockService;

    /**
     * El vendedor repone stock. Se responde 202 porque la asignación
     * a las reservas pagadas se hace de forma asíncrona por RabbitMQ.
     */
    @PostMapping("/{id}/reponer")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> reponer(@PathVariable Long id,
                                       @Valid @RequestBody ReponerStockRequest request) {
        EventoRestock evento = stockService.reponerStock(id, request.getCantidad());

        return Map.of(
                "mensaje", "Stock repuesto. La asignación FIFO se procesará por mensajería.",
                "productoId", evento.getProductoId(),
                "cantidad", evento.getCantidad(),
                "stockDisponible", evento.getStockDisponible()
        );
    }

    /**
     * Cola FIFO de reservas ya pagadas que todavía esperan stock.
     */
    @GetMapping("/{id}/cola")
    public List<ReservaResponse> cola(@PathVariable Long id) {
        return stockService.colaFifo(id).stream()
                .map(ReservaResponse::from)
                .toList();
    }

    /**
     * Unidades que los compradores pagados todavía esperan.
     */
    @GetMapping("/{id}/demanda")
    public Map<String, Object> demanda(@PathVariable Long id) {
        return Map.of(
                "productoId", id,
                "unidadesPendientes", stockService.demandaPendiente(id)
        );
    }
}
