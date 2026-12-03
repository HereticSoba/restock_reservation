package com.mercadolibre.restock_reservation.shared.repository;

import com.mercadolibre.restock_reservation.shared.model.EstadoReserva;
import com.mercadolibre.restock_reservation.shared.model.Reserva;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /**
     * Bloquea la reserva para confirmar pagos, cancelar o tomar decisiones.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reserva r WHERE r.id = :id")
    Optional<Reserva> findByIdForUpdate(@Param("id") Long id);

    /**
     * Cola FIFO del backorder: el que pagó primero recibe primero.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reserva r " +
            "WHERE r.productoId = :productoId AND r.estado IN :estados " +
            "ORDER BY r.fechaPago ASC, r.id ASC")
    List<Reserva> findColaFifo(@Param("productoId") Long productoId,
                               @Param("estados") List<EstadoReserva> estados);

    /**
     * Misma cola, sin lock, para consultas de lectura desde la API.
     */
    @Query("SELECT r FROM Reserva r " +
            "WHERE r.productoId = :productoId AND r.estado IN :estados " +
            "ORDER BY r.fechaPago ASC, r.id ASC")
    List<Reserva> findColaFifoLectura(@Param("productoId") Long productoId,
                                      @Param("estados") List<EstadoReserva> estados);

    List<Reserva> findByEstadoAndFechaLimitePagoBefore(EstadoReserva estado, Instant ahora);

    @Query("SELECT r FROM Reserva r " +
            "WHERE r.estado IN :estados AND r.fechaLimiteEntrega < :ahora")
    List<Reserva> findEntregaVencida(@Param("estados") List<EstadoReserva> estados,
                                     @Param("ahora") Instant ahora);

    List<Reserva> findByEstadoAndFechaLimiteGraciaBefore(EstadoReserva estado, Instant ahora);

    List<Reserva> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);

    /**
     * Unidades activas que un comprador tiene comprometidas en un producto.
     * El límite de unidades es acumulado por comprador, no total del producto.
     */
    @Query("SELECT COALESCE(SUM(r.cantidadSolicitada), 0) FROM Reserva r " +
            "WHERE r.productoId = :productoId AND r.usuarioId = :usuarioId " +
            "AND r.estado IN :estados")
    long sumCantidadComprometidaPorUsuario(@Param("productoId") Long productoId,
                                           @Param("usuarioId") Long usuarioId,
                                           @Param("estados") List<EstadoReserva> estados);

    /**
     * Unidades que los compradores pagados todavía esperan recibir.
     */
    @Query("SELECT COALESCE(SUM(r.cantidadPendiente), 0) FROM Reserva r " +
            "WHERE r.productoId = :productoId AND r.estado IN :estados")
    long sumCantidadPendiente(@Param("productoId") Long productoId,
                              @Param("estados") List<EstadoReserva> estados);
}
