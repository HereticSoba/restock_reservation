package com.mercadolibre.restock_reservation.modulo_pagos.service;

import com.mercadolibre.restock_reservation.modulo_reservas.service.EventPublisher;
import com.mercadolibre.restock_reservation.shared.model.Pago;
import com.mercadolibre.restock_reservation.shared.model.Reserva;
import com.mercadolibre.restock_reservation.shared.repository.PagoRepository;
import com.mercadolibre.restock_reservation.shared.repository.ReservaRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class PagoService {

    private final ReservaRepository reservaRepository;
    private final PagoRepository pagoRepository;
    private final EventPublisher eventPublisher;
    private final StripeService stripeService; // Inyectamos el servicio de Stripe

    public PagoService(ReservaRepository reservaRepository,
                       PagoRepository pagoRepository,
                       EventPublisher eventPublisher,
                       StripeService stripeService) {
        this.reservaRepository = reservaRepository;
        this.pagoRepository = pagoRepository;
        this.eventPublisher = eventPublisher;
        this.stripeService = stripeService;
    }

    public Pago procesarPago(Long reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        if (!"PENDIENTE_PAGO".equals(reserva.getEstado())) {
            throw new RuntimeException("La reserva ya no está pendiente de pago");
        }

        Pago pago = new Pago();
        pago.setReservaId(reservaId);
        pago.setMonto(reserva.getMonto());
        pago.setFechaPago(LocalDateTime.now());

        try {
            // Llamada REAL a Stripe (Test Mode)
            PaymentIntent intent = stripeService.crearPago(reservaId, reserva.getMonto(), "usd");

            pago.setTransaccionExternaId(intent.getId());

            // Si Stripe devuelve que el pago fue exitoso (o está en proceso de serlo)
            if ("succeeded".equals(intent.getStatus()) || "requires_capture".equals(intent.getStatus())) {
                pago.setEstado("APROBADO");
                reserva.setEstado("PAGADA");
                eventPublisher.publicarEvento("pago.aprobado", "Reserva ID: " + reservaId);
            } else {
                pago.setEstado("RECHAZADO");
                eventPublisher.publicarEvento("pago.rechazado", "Reserva ID: " + reservaId);
            }

        } catch (StripeException e) {
            // Manejo de riesgos: si Stripe falla o la tarjeta es rechazada
            pago.setEstado("RECHAZADO");
            pago.setTransaccionExternaId("ERROR-STRIPE");
            eventPublisher.publicarEvento("pago.rechazado", "Reserva ID: " + reservaId + " - Error: " + e.getMessage());
            System.out.println("Error con Stripe: " + e.getMessage());
        }

        reservaRepository.save(reserva);
        return pagoRepository.save(pago);
    }

    public Pago confirmarPago(Long id) {
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado"));

        if ("APROBADO".equals(pago.getEstado())) {
            return pago; // Ya estaba aprobado
        }

        pago.setEstado("APROBADO");

        // Actualizamos la reserva asociada
        Reserva reserva = reservaRepository.findById(pago.getReservaId())
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
        reserva.setEstado("PAGADA");
        reservaRepository.save(reserva);

        // Publicamos el evento (SAGA)
        eventPublisher.publicarEvento("pago.aprobado", "Reserva ID: " + reserva.getId() + " confirmada manualmente");

        return pagoRepository.save(pago);
    }
}