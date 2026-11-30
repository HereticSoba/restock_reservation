package com.mercadolibre.restock_reservation.shared.repository;

import com.mercadolibre.restock_reservation.shared.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    // Para el Timer de vencimiento
    List<Reserva> findByEstadoAndFechaVencimientoBefore(String estado, LocalDateTime fecha);
}