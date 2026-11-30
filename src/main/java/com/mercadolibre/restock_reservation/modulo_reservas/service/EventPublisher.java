package com.mercadolibre.restock_reservation.modulo_reservas.service;

import com.mercadolibre.restock_reservation.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public EventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // metodo generico para publicar cualquier evento
    public void publicarEvento(String routingKey, Object mensaje) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, routingKey, mensaje);
        System.out.println("Evento publicado: " + routingKey + " -> " + mensaje);
    }
}