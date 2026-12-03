package com.mercadolibre.restock_reservation.modulo_reservas.service;

import com.mercadolibre.restock_reservation.infra.messaging.EventPublisher;
import com.mercadolibre.restock_reservation.shared.event.EventoRestock;
import com.mercadolibre.restock_reservation.shared.model.AsignacionReserva;
import com.mercadolibre.restock_reservation.shared.model.EstadoReserva;
import com.mercadolibre.restock_reservation.shared.model.Reserva;
import com.mercadolibre.restock_reservation.shared.repository.AsignacionReservaRepository;
import com.mercadolibre.restock_reservation.shared.repository.ProductoRepository;
import com.mercadolibre.restock_reservation.shared.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

/**
 * Asignación FIFO con entrega parcial.
 *
 * Recorre las reservas pagadas del producto (la que pagó primero, primero)
 * y les entrega lo que haya disponible. Si no alcanza, la reserva queda
 * PARCIALMENTE_ASIGNADA y espera la próxima reposición.
 *
 * Es idempotente: si no hay stock o no hay pendientes, no hace nada.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AsignacionService {

    private final ReservaRepository reservaRepository;
    private final ProductoRepository productoRepository;
    private final AsignacionReservaRepository asignacionRepository;
    private final EventPublisher eventPublisher;
    private final Clock clock;

    @Transactional
    public void asignarPendientes(Long productoId) {
        List<Reserva> cola = reservaRepository.findColaFifo(
                productoId,
                EstadoReserva.asignables()
        );

        if (cola.isEmpty()) {
            log.info("No hay reservas pagadas para el producto {}", productoId);
            return;
        }

        int stockRestante = productoRepository.obtenerStockDisponible(productoId).orElse(0);
        if (stockRestante <= 0) {
            log.info("No hay stock disponible para el producto {}", productoId);
            return;
        }

        for (Reserva reserva : cola) {
            if (stockRestante <= 0) {
                break;
            }

            int pendiente = reserva.getCantidadPendiente();
            if (pendiente <= 0) {
                continue;
            }

            int cantidad = Math.min(stockRestante, pendiente);

            int filas = productoRepository.descontarStock(productoId, cantidad);
            if (filas == 0) {
                log.warn("El stock del producto {} cambió durante la asignación", productoId);
                break;
            }

            stockRestante -= cantidad;

            reserva.asignar(cantidad);
            reservaRepository.save(reserva);
            asignacionRepository.save(new AsignacionReserva(
                    reserva.getId(),
                    productoId,
                    cantidad,
                    clock.instant()
            ));

            eventPublisher.publicarDespuesDelCommit(
                    EventoRestock.RESERVA_ASIGNADA,
                    EventoRestock.reservaAsignada(reserva, cantidad)
            );

            log.info("Asignadas {} unidades del producto {} a la reserva {} "
                            + "(pendientes: {})",
                    cantidad, productoId, reserva.getId(), reserva.getCantidadPendiente());
        }
    }
}
