package com.mercadolibre.restock_reservation.modulo_pagos.service;

import com.mercadolibre.restock_reservation.config.ReservaProperties;
import com.mercadolibre.restock_reservation.infra.messaging.EventPublisher;
import com.mercadolibre.restock_reservation.shared.event.EventoRestock;
import com.mercadolibre.restock_reservation.shared.model.EstadoPago;
import com.mercadolibre.restock_reservation.shared.model.EstadoReserva;
import com.mercadolibre.restock_reservation.shared.model.Pago;
import com.mercadolibre.restock_reservation.shared.model.Reserva;
import com.mercadolibre.restock_reservation.shared.model.TipoPago;
import com.mercadolibre.restock_reservation.shared.repository.PagoRepository;
import com.mercadolibre.restock_reservation.shared.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;

/**
 * Transacciones cortas del pago.
 *
 * Ninguna de estas operaciones llama a Stripe: la llamada externa la hace
 * {@link PagoService}. Así no dejamos locks de base de datos esperando
 * la respuesta de un servicio externo.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PagoTransaccionalService {

    private final PagoRepository pagoRepository;
    private final ReservaRepository reservaRepository;
    private final EventPublisher eventPublisher;
    private final ReservaProperties reservaProperties;
    private final Clock clock;

    @Transactional
    public Pago crearPendiente(Pago pago) {
        return pagoRepository.saveAndFlush(pago);
    }

    /**
     * Confirma el cobro y pasa la reserva a PAGADA.
     *
     * Si el cobro llegó tarde (reserva vencida o ya finalizada), se registra
     * igual porque Stripe ya cobró y se dispara el reembolso. Esa es la
     * compensación de la SAGA.
     */
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public Pago confirmarPago(Long pagoId, String transaccionId) {
        Pago pago = pagoRepository.findByIdForUpdate(pagoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Pago no encontrado"));

        if (pago.getEstado() == EstadoPago.CONFIRMADO) {
            return pago;
        }

        Reserva reserva = reservaRepository.findByIdForUpdate(pago.getReservaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Reserva no encontrada"));

        Instant ahora = clock.instant();

        if (reserva.getEstado() != EstadoReserva.PENDIENTE_PAGO) {
            pago.confirmar(transaccionId, ahora);
            pagoRepository.save(pago);

            solicitarReembolso(reserva, pago, "reembolso-tardio-" + reserva.getId());

            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La reserva ya no está pendiente de pago. Se reembolsará el cobro.");
        }

        if (ahora.isAfter(reserva.getFechaLimitePago())) {
            pago.confirmar(transaccionId, ahora);
            pagoRepository.save(pago);

            reserva.expirar();
            reservaRepository.save(reserva);

            eventPublisher.publicarDespuesDelCommit(
                    EventoRestock.RESERVA_EXPIRADA,
                    EventoRestock.reservaExpirada(reserva)
            );

            solicitarReembolso(reserva, pago, "reembolso-expirada-" + reserva.getId());

            throw new ResponseStatusException(HttpStatus.GONE,
                    "La reserva expiró. Se reembolsará el cobro.");
        }

        pago.confirmar(transaccionId, ahora);
        reserva.confirmarPago(
                pago.getMonto(),
                reservaProperties.getDiasEntrega(),
                reservaProperties.getDiasGracia(),
                ahora
        );

        pagoRepository.save(pago);
        reservaRepository.save(reserva);

        eventPublisher.publicarDespuesDelCommit(
                EventoRestock.PAGO_APROBADO,
                EventoRestock.pagoAprobado(reserva, pago)
        );

        log.info("Pago {} confirmado para la reserva {}", pago.getId(), reserva.getId());
        return pago;
    }

    @Transactional
    public void marcarFallido(Long pagoId, String motivo) {
        Pago pago = pagoRepository.findByIdForUpdate(pagoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Pago no encontrado"));

        if (pago.getEstado() != EstadoPago.PENDIENTE) {
            return;
        }

        pago.fallar();
        pagoRepository.save(pago);

        if (pago.getTipo() == TipoPago.COBRO) {
            eventPublisher.publicarDespuesDelCommit(
                    EventoRestock.PAGO_RECHAZADO,
                    EventoRestock.pagoRechazado(pago.getReservaId(), motivo)
            );
        }
    }

    @Transactional
    public Pago confirmarReembolso(Long pagoId, String transaccionId) {
        Pago pago = pagoRepository.findByIdForUpdate(pagoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Pago no encontrado"));

        if (pago.getEstado() == EstadoPago.CONFIRMADO) {
            return pago;
        }

        pago.confirmar(transaccionId, clock.instant());
        pagoRepository.save(pago);

        reservaRepository.findById(pago.getReservaId()).ifPresent(reserva ->
                eventPublisher.publicarDespuesDelCommit(
                        EventoRestock.REEMBOLSO_CONFIRMADO,
                        EventoRestock.reembolsoConfirmado(reserva, pago)
                )
        );

        log.info("Reembolso {} confirmado para la reserva {}", pago.getId(), pago.getReservaId());
        return pago;
    }

    private void solicitarReembolso(Reserva reserva, Pago pago, String claveIdempotencia) {
        eventPublisher.publicarDespuesDelCommit(
                EventoRestock.REEMBOLSO_SOLICITADO,
                EventoRestock.reembolsoSolicitado(reserva, pago.getMonto(), claveIdempotencia)
        );
    }
}
