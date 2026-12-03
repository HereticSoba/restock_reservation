package com.mercadolibre.restock_reservation.modulo_reservas.service;

import com.mercadolibre.restock_reservation.shared.model.EstadoReserva;
import com.mercadolibre.restock_reservation.shared.model.Reserva;
import com.mercadolibre.restock_reservation.shared.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.List;

/**
 * Jobs que revisan vencimientos cada minuto.
 * Cada reserva se procesa en su propia transacción: si una falla,
 * las demás igual se procesan.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReservaTimer {

    private final ReservaRepository reservaRepository;
    private final ReservaService reservaService;
    private final Clock clock;

    /**
     * Job 1: reservas que no pagaron a tiempo.
     */
    @Scheduled(fixedDelayString = "${reservas.timer.intervalo-ms:60000}")
    public void expirarPagosVencidos() {
        List<Reserva> vencidas = reservaRepository.findByEstadoAndFechaLimitePagoBefore(
                EstadoReserva.PENDIENTE_PAGO, clock.instant());

        for (Reserva reserva : vencidas) {
            try {
                reservaService.expirar(reserva.getId());
            } catch (Exception e) {
                log.error("Error al expirar la reserva {}", reserva.getId(), e);
            }
        }
    }

    /**
     * Job 2: reservas pagadas cuyo plazo de entrega venció.
     */
    @Scheduled(fixedDelayString = "${reservas.timer.intervalo-ms:60000}")
    public void marcarEntregasVencidas() {
        List<Reserva> vencidas = reservaRepository.findEntregaVencida(
                List.of(EstadoReserva.PAGADA, EstadoReserva.PARCIALMENTE_ASIGNADA),
                clock.instant());

        for (Reserva reserva : vencidas) {
            try {
                reservaService.marcarEntregaVencida(reserva.getId());
            } catch (Exception e) {
                log.error("Error al marcar entrega vencida de la reserva {}", reserva.getId(), e);
            }
        }
    }

    /**
     * Job 3: reservas en período de gracia que ya vencieron.
     */
    @Scheduled(fixedDelayString = "${reservas.timer.intervalo-ms:60000}")
    public void cancelarGraciasVencidas() {
        List<Reserva> vencidas = reservaRepository.findByEstadoAndFechaLimiteGraciaBefore(
                EstadoReserva.EN_GRACIA, clock.instant());

        for (Reserva reserva : vencidas) {
            try {
                reservaService.cancelarPorDemora(reserva.getId());
            } catch (Exception e) {
                log.error("Error al cancelar por demora la reserva {}", reserva.getId(), e);
            }
        }
    }
}
