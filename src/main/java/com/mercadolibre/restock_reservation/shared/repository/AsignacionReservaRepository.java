package com.mercadolibre.restock_reservation.shared.repository;

import com.mercadolibre.restock_reservation.shared.model.AsignacionReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AsignacionReservaRepository extends JpaRepository<AsignacionReserva, Long> {

    List<AsignacionReserva> findByReservaIdOrderByFechaAsc(Long reservaId);
}