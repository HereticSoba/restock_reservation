package com.mercadolibre.restock_reservation.modulo_reservas.service;

import com.mercadolibre.restock_reservation.infra.messaging.EventPublisher;
import com.mercadolibre.restock_reservation.shared.event.EventoRestock;
import com.mercadolibre.restock_reservation.shared.model.EstadoReserva;
import com.mercadolibre.restock_reservation.shared.model.Reserva;
import com.mercadolibre.restock_reservation.shared.repository.ProductoRepository;
import com.mercadolibre.restock_reservation.shared.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Reposición de stock y consultas del vendedor.
 *
 * Reponer stock solo publica un evento: la asignación real la hace
 * {@link AsignacionService} al consumirlo. Así el endpoint responde rápido.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StockService {

    private final ProductoRepository productoRepository;
    private final ReservaRepository reservaRepository;
    private final EventPublisher eventPublisher;

    @Transactional
    public EventoRestock reponerStock(Long productoId, int cantidad) {
        if (cantidad <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La cantidad debe ser mayor a 0");
        }

        int filas = productoRepository.incrementarStock(productoId, cantidad);
        if (filas == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }

        int stockDisponible = productoRepository.obtenerStockDisponible(productoId).orElse(0);

        EventoRestock evento = EventoRestock.stockRepuesto(productoId, cantidad, stockDisponible);
        eventPublisher.publicarDespuesDelCommit(EventoRestock.STOCK_REPUESTO, evento);

        log.info("Stock repuesto para producto {}: +{} (disponible: {})",
                productoId, cantidad, stockDisponible);

        return evento;
    }

    @Transactional(readOnly = true)
    public List<Reserva> colaFifo(Long productoId) {
        return reservaRepository.findColaFifoLectura(productoId, EstadoReserva.asignables());
    }

    @Transactional(readOnly = true)
    public long demandaPendiente(Long productoId) {
        return reservaRepository.sumCantidadPendiente(productoId, EstadoReserva.asignables());
    }
}
