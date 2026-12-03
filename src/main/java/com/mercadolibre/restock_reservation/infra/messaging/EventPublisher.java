package com.mercadolibre.restock_reservation.infra.messaging;

import com.mercadolibre.restock_reservation.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Publica eventos en RabbitMQ.
 *
 * Importante: el evento se envía recién cuando la transacción de base de datos
 * hizo commit. Así evitamos avisar algo que después se revierte.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publicarDespuesDelCommit(String routingKey, Object evento) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publicar(routingKey, evento);
                }
            });
        } else {
            publicar(routingKey, evento);
        }
    }

    private void publicar(String routingKey, Object evento) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, routingKey, evento);
            log.info("Evento publicado: {} -> {}", routingKey, evento);
        } catch (Exception e) {
            // Si RabbitMQ está caído, la operación de negocio ya quedó guardada.
            // Se registra el error para poder reintentar más adelante.
            log.error("No se pudo publicar el evento {}: {}", routingKey, e.getMessage());
        }
    }
}
