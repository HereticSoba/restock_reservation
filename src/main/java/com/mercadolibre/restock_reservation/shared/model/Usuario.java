package com.mercadolibre.restock_reservation.shared.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "tbl_usuarios")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usu_id")
    private Long id;

    @Column(name = "usu_nombre", nullable = false)
    private String nombre;

    @Column(name = "usu_email", nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "usu_rol", nullable = false)
    private RolUsuario rol;

    @Column(name = "usu_fecha_registro", nullable = false)
    private Instant fechaRegistro;

    public Usuario(String nombre, String email, RolUsuario rol) {
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
    }

    @PrePersist
    void alCrear() {
        this.fechaRegistro = Instant.now();
    }
}
