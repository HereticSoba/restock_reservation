package com.mercadolibre.restock_reservation.modulo_pagos.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class StripeService {

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @PostConstruct
    public void init() {
        // Inicializa la API de Stripe con tu clave secreta
        Stripe.apiKey = stripeApiKey;
    }

    public PaymentIntent crearPago(Long reservaId, java.math.BigDecimal monto, String moneda) throws StripeException {
        // Stripe maneja los montos en centavos (ej. $10.00 se envía como 1000)
        long montoEnCentavos = monto.multiply(new java.math.BigDecimal(100)).longValue();

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(montoEnCentavos)
                .setCurrency(moneda)
                .setDescription("Pago Reserva ID: " + reservaId)
                // ACÁ AGREGAMOS LA TARJETA DE PRUEBA DE STRIPE (Visa 4242)
                .setPaymentMethod("pm_card_visa")
                // Le decimos a Stripe que confirme el pago automáticamente
                .setConfirm(true)
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .setAllowRedirects(PaymentIntentCreateParams.AutomaticPaymentMethods.AllowRedirects.NEVER)
                                .build()
                )
                .build();

        // Llama a la API real de Stripe
        return PaymentIntent.create(params);
    }
}