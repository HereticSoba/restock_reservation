package com.mercadolibre.restock_reservation.shared.repository;

import com.mercadolibre.restock_reservation.shared.model.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /**
     * Bloquea el producto para serializar el cálculo de cupo de las reservas.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.id = :id")
    Optional<Producto> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT p.stockDisponible FROM Producto p WHERE p.id = :id")
    Optional<Integer> obtenerStockDisponible(@Param("id") Long id);

    /**
     * Descuenta stock de forma atómica. Devuelve 0 si ya no alcanzaba.
     */
    @Modifying(flushAutomatically = true)
    @Transactional
    @Query("UPDATE Producto p SET p.stockDisponible = p.stockDisponible - :cantidad " +
            "WHERE p.id = :id AND p.stockDisponible >= :cantidad")
    int descontarStock(@Param("id") Long id, @Param("cantidad") Integer cantidad);

    /**
     * Llega mercadería: sube el stock físico y el disponible.
     */
    @Modifying(flushAutomatically = true)
    @Transactional
    @Query("UPDATE Producto p SET p.stockFisico = p.stockFisico + :cantidad, " +
            "p.stockDisponible = p.stockDisponible + :cantidad WHERE p.id = :id")
    int incrementarStock(@Param("id") Long id, @Param("cantidad") Integer cantidad);

    /**
     * Devuelve al disponible las unidades asignadas a una reserva cancelada.
     */
    @Modifying(flushAutomatically = true)
    @Transactional
    @Query("UPDATE Producto p SET p.stockDisponible = p.stockDisponible + :cantidad WHERE p.id = :id")
    int liberarStock(@Param("id") Long id, @Param("cantidad") Integer cantidad);
}
