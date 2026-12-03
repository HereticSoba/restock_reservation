package com.mercadolibre.restock_reservation.config;

import com.mercadolibre.restock_reservation.shared.event.EventoRestock;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Topología de RabbitMQ.
 *
 * <ul>
 *   <li>{@code asignacion.queue}: eventos que disparan la asignación FIFO.</li>
 *   <li>{@code reembolso.queue}: consumidor de la SAGA de reembolso.</li>
 *   <li>{@code notificaciones.queue}: copia de todos los eventos (log).</li>
 *   <li>{@code auditoria.queue}: copia de todos los eventos, sin consumidor.</li>
 *   <li>{@code restock.dlq}: destino final cuando se agotan los reintentos.</li>
 * </ul>
 */
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "restock.exchange";
    public static final String DLX = "restock.dlx";
    public static final String DLQ = "restock.dlq";

    public static final String QUEUE_ASIGNACION = "asignacion.queue";
    public static final String QUEUE_REEMBOLSO = "reembolso.queue";
    public static final String QUEUE_NOTIFICACIONES = "notificaciones.queue";
    public static final String QUEUE_AUDITORIA = "auditoria.queue";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX);
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    public Binding deadLetterBinding(@Qualifier("deadLetterQueue") Queue deadLetterQueue,
                                     DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(DLQ);
    }

    // ---------------------------------------------------------------
    // Colas de trabajo
    // ---------------------------------------------------------------

    @Bean
    public Queue asignacionQueue() {
        return colaConDeadLetter(QUEUE_ASIGNACION);
    }

    @Bean
    public Queue reembolsoQueue() {
        return colaConDeadLetter(QUEUE_REEMBOLSO);
    }

    @Bean
    public Queue notificacionesQueue() {
        return colaConDeadLetter(QUEUE_NOTIFICACIONES);
    }

    @Bean
    public Queue auditoriaQueue() {
        return colaConDeadLetter(QUEUE_AUDITORIA);
    }

    @Bean
    public Declarables asignacionBindings(@Qualifier("asignacionQueue") Queue asignacionQueue,
                                          TopicExchange exchange) {
        return new Declarables(
                BindingBuilder.bind(asignacionQueue).to(exchange).with(EventoRestock.PAGO_APROBADO),
                BindingBuilder.bind(asignacionQueue).to(exchange).with(EventoRestock.STOCK_REPUESTO),
                BindingBuilder.bind(asignacionQueue).to(exchange).with(EventoRestock.STOCK_LIBERADO)
        );
    }

    @Bean
    public Binding reembolsoBinding(@Qualifier("reembolsoQueue") Queue reembolsoQueue,
                                    TopicExchange exchange) {
        return BindingBuilder.bind(reembolsoQueue).to(exchange).with(EventoRestock.REEMBOLSO_SOLICITADO);
    }

    @Bean
    public Binding notificacionesBinding(@Qualifier("notificacionesQueue") Queue notificacionesQueue,
                                         TopicExchange exchange) {
        return BindingBuilder.bind(notificacionesQueue).to(exchange).with("#");
    }

    @Bean
    public Binding auditoriaBinding(@Qualifier("auditoriaQueue") Queue auditoriaQueue,
                                    TopicExchange exchange) {
        return BindingBuilder.bind(auditoriaQueue).to(exchange).with("#");
    }

    // ---------------------------------------------------------------
    // JSON
    // ---------------------------------------------------------------

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter(
                "com.mercadolibre.restock_reservation.shared.event");
    }

    private Queue colaConDeadLetter(String nombre) {
        return QueueBuilder.durable(nombre)
                .withArguments(Map.of(
                        "x-dead-letter-exchange", DLX,
                        "x-dead-letter-routing-key", DLQ
                ))
                .build();
    }
}
