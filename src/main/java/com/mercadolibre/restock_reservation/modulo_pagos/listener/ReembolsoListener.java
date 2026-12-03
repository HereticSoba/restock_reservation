package com.mercadolibre.restock_reservation.modulo_pagos.listener;

import com.mercadolibre.restock_reservation.config.RabbitMQConfig;
import com.mercadolibre.restock_reservation.modulo_pagos.service.PagoService;
import com.mercadolibre.restock_reservation.shared.event.EventoRestock;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor de la SAGA de reembolso.
 *
 * Si el reembolso falla, la excepción hace que el mensaje se reintente.
 * Después de varios intentos, RabbitMQ lo manda a la dead letter queue.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReembolsoListener {

    private final PagoService pagoService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_REEMBOLSO)
    public void onReembolsoSolicitado(EventoRestock evento) {
        log.info("Evento recibido [{}]: {}", evento.getTipo(), evento);
        pagoService.procesarReembolso(evento);
    }
}
