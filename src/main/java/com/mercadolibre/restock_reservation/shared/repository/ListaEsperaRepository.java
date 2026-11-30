package com.mercadolibre.restock_reservation.shared.repository;

import com.mercadolibre.restock_reservation.shared.model.ListaEspera;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ListaEsperaRepository extends JpaRepository<ListaEspera, Long> {

    List<ListaEspera> findByProductoIdOrderByFechaSolicitud(Long productoId);


    List<ListaEspera> findByProductoIdAndEstadoOrderByFechaSolicitud(Long productoId, String estado);

    long countByProductoIdAndEstado(Long productoId, String estado);
}