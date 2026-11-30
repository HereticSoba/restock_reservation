package com.mercadolibre.restock_reservation.modulo_reservas.service;

import com.mercadolibre.restock_reservation.shared.model.Producto;
import com.mercadolibre.restock_reservation.shared.model.Reserva;
import com.mercadolibre.restock_reservation.shared.repository.ProductoRepository;
import com.mercadolibre.restock_reservation.shared.repository.ReservaRepository;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@EnableScheduling
public class ReservaTimer {

    private final ReservaRepository reservaRepository;
    private final ProductoRepository productoRepository;
    private final EventPublisher eventPublisher;
    private final ReservaService reservaService;

    public ReservaTimer(ReservaRepository reservaRepository,
                        ProductoRepository productoRepository,
                        EventPublisher eventPublisher,
                        ReservaService reservaService) {
        this.reservaRepository = reservaRepository;
        this.productoRepository = productoRepository;
        this.eventPublisher = eventPublisher;
        this.reservaService = reservaService;
    }

    @Scheduled(fixedRate = 60000)
    public void verificarReservasVencidas() {
        List<Reserva> vencidas = reservaRepository
                .findByEstadoAndFechaVencimientoBefore("PENDIENTE_PAGO", LocalDateTime.now());

        for (Reserva reserva : vencidas) {
            try {
                reservaService.expirarReserva(reserva.getId()); // una transacción por reserva
            } catch (Exception e) {
                System.out.println("Error al expirar reserva " + reserva.getId() + ": " + e.getMessage());
            }
        }
    }
}