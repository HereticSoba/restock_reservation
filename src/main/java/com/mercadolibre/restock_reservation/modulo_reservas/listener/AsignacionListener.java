package com.mercadolibre.restock_reservation.modulo_reservas.listener;

import com.mercadolibre.restock_reservation.config.RabbitMQConfig;
import com.mercadolibre.restock_reservation.modulo_reservas.service.AsignacionService;
import com.mercadolibre.restock_reservation.shared.event.EventoRestock;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor que dispara la asignación FIFO.
 *
 * Tres situaciones pueden darle stock a una reserva pagada:
 *  - el comprador paga y el producto ya tenía stock (pago.aprobado);
 *  - el vendedor repone mercadería (stock.repuesto);
 *  - se cancela una reserva y sus unidades vuelven al disponible (stock.liberado).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AsignacionListener {

    private final AsignacionService asignacionService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_ASIGNACION)
    public void onEvento(EventoRestock evento) {
        log.info("Evento recibido [{}]: {}", evento.getTipo(), evento);
        asignacionService.asignarPendientes(evento.getProductoId());
    }
}
