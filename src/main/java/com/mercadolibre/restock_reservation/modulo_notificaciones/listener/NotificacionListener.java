package com.mercadolibre.restock_reservation.modulo_notificaciones.listener;

import com.mercadolibre.restock_reservation.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificacionListener {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_RESERVA_CREADA)
    public void onReservaCreada(String mensaje) {
        System.out.println("Notificacion: Reserva creada -> " + mensaje);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_PAGO_APROBADO)
    public void onPagoAprobado(String mensaje) {
        System.out.println("Notificacion: Pago aprobado -> " + mensaje);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_PAGO_RECHAZADO)
    public void onPagoRechazado(String mensaje) {
        System.out.println("Notificacion: Pago rechazado -> " + mensaje);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_RESERVA_EXPIRADA)
    public void onReservaExpirada(String mensaje) {
        System.out.println("Notificacion: Reserva expirada -> " + mensaje);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_RESERVA_REASIGNADA)
    public void onReservaReasignada(String mensaje) {
        System.out.println("Notificacion: Reserva reasignada -> " + mensaje);
    }
}