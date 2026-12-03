package com.mercadolibre.restock_reservation.shared.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "tbl_asignacion_reserva")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AsignacionReserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "asi_id")
    private Long id;

    @Column(name = "res_id", nullable = false)
    private Long reservaId;

    @Column(name = "pro_id", nullable = false)
    private Long productoId;

    @Column(name = "asi_cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "asi_fecha", nullable = false)
    private Instant fecha;

    public AsignacionReserva(Long reservaId, Long productoId, int cantidad, Instant fecha) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser > 0");
        }
        this.reservaId = reservaId;
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.fecha = fecha;
    }
}
