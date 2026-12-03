package com.mercadolibre.restock_reservation.shared.repository;

import com.mercadolibre.restock_reservation.shared.model.EstadoPago;
import com.mercadolibre.restock_reservation.shared.model.Pago;
import com.mercadolibre.restock_reservation.shared.model.TipoPago;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {

    Optional<Pago> findByClaveIdempotencia(String claveIdempotencia);

    List<Pago> findByReservaIdOrderByFechaCreacionAsc(Long reservaId);

    Optional<Pago> findFirstByReservaIdAndTipoAndEstadoOrderByFechaCreacionDesc(
            Long reservaId, TipoPago tipo, EstadoPago estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Pago p WHERE p.id = :id")
    Optional<Pago> findByIdForUpdate(@Param("id") Long id);
}
