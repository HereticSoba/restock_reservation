package com.mercadolibre.restock_reservation.modulo_notificaciones.listener;

import com.mercadolibre.restock_reservation.config.RabbitMQConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Este consumidor recibe una copia de TODOS los eventos.
 * En un sistema real acá se enviarían mails, push, etc.
 * Recibe el Message crudo porque no necesita convertirlo a un objeto.
 */
@Component
@Slf4j
public class NotificacionListener {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICACIONES)
    public void onNotificacion(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        String json = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("Notificación [{}]: {}", routingKey, json);
    }
}
