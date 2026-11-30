package com.mercadolibre.restock_reservation.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Nombre del exchange principal
    public static final String EXCHANGE_NAME = "restock.exchange";

    // Nombres de las colas para los eventos del SAGA
    public static final String QUEUE_STOCK_REPUESTO = "stock.repuesto.queue";
    public static final String QUEUE_RESERVA_CREADA = "reserva.creada.queue";
    public static final String QUEUE_PAGO_APROBADO = "pago.aprobado.queue";
    public static final String QUEUE_PAGO_RECHAZADO = "pago.rechazado.queue";
    public static final String QUEUE_RESERVA_EXPIRADA = "reserva.expirada.queue";
    public static final String QUEUE_RESERVA_REASIGNADA = "reserva.reasignada.queue";

    // Declaración del Exchange (Topic Exchange permite enrutamiento por patrón)
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    // Declaración de las colas
    @Bean
    public Queue stockRepuestoQueue() {
        return new Queue(QUEUE_STOCK_REPUESTO, true); // true = durable (sobrevive a reinicios)
    }

    @Bean
    public Queue reservaCreadaQueue() {
        return new Queue(QUEUE_RESERVA_CREADA, true);
    }

    @Bean
    public Queue pagoAprobadoQueue() {
        return new Queue(QUEUE_PAGO_APROBADO, true);
    }

    @Bean
    public Queue pagoRechazadoQueue() {
        return new Queue(QUEUE_PAGO_RECHAZADO, true);
    }

    @Bean
    public Queue reservaExpiradaQueue() {
        return new Queue(QUEUE_RESERVA_EXPIRADA, true);
    }

    @Bean
    public Queue reservaReasignadaQueue() {
        return new Queue(QUEUE_RESERVA_REASIGNADA, true);
    }

    // Enlazar (bind) las colas al exchange con sus respectivas routing keys
    @Bean
    public Binding stockRepuestoBinding(Queue stockRepuestoQueue, TopicExchange exchange) {
        return BindingBuilder.bind(stockRepuestoQueue).to(exchange).with("stock.repuesto");
    }

    @Bean
    public Binding reservaCreadaBinding(Queue reservaCreadaQueue, TopicExchange exchange) {
        return BindingBuilder.bind(reservaCreadaQueue).to(exchange).with("reserva.creada");
    }

    @Bean
    public Binding pagoAprobadoBinding(Queue pagoAprobadoQueue, TopicExchange exchange) {
        return BindingBuilder.bind(pagoAprobadoQueue).to(exchange).with("pago.aprobado");
    }

    @Bean
    public Binding pagoRechazadoBinding(Queue pagoRechazadoQueue, TopicExchange exchange) {
        return BindingBuilder.bind(pagoRechazadoQueue).to(exchange).with("pago.rechazado");
    }

    @Bean
    public Binding reservaExpiradaBinding(Queue reservaExpiradaQueue, TopicExchange exchange) {
        return BindingBuilder.bind(reservaExpiradaQueue).to(exchange).with("reserva.expirada");
    }

    @Bean
    public Binding reservaReasignadaBinding(Queue reservaReasignadaQueue, TopicExchange exchange) {
        return BindingBuilder.bind(reservaReasignadaQueue).to(exchange).with("reserva.reasignada");
    }
}