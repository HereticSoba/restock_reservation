package com.mercadolibre.restock_reservation.shared.repository;

import com.mercadolibre.restock_reservation.shared.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmail(String email);
}
