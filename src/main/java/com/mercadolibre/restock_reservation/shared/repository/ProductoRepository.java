package com.mercadolibre.restock_reservation.shared.repository;

import com.mercadolibre.restock_reservation.shared.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE Producto p SET p.stockDisponible = p.stockDisponible - :cantidad " +
            "WHERE p.id = :id AND p.stockDisponible >= :cantidad")
    int descontarStock(@Param("id") Long id, @Param("cantidad") Integer cantidad);

    // Reposición física: suma a ambos stocks de forma atómica
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE Producto p SET p.stockFisico = p.stockFisico + :cantidad, " +
            "p.stockDisponible = p.stockDisponible + :cantidad WHERE p.id = :id")
    int incrementarStock(@Param("id") Long id, @Param("cantidad") Integer cantidad);

    // Liberación de una reserva vencida: solo stock disponible
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE Producto p SET p.stockDisponible = p.stockDisponible + :cantidad WHERE p.id = :id")
    int liberarStock(@Param("id") Long id, @Param("cantidad") Integer cantidad);
}