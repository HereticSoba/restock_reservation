package com.mercadolibre.restock_reservation.shared.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tbl_reservas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "res_id")
    private Long id;

    @Column(name = "pro_id", nullable = false)
    private Long productoId;

    @Column(name = "usu_id", nullable = false)
    private Long usuarioId;

    @Column(name = "res_cantidad_solicitada", nullable = false)
    private Integer cantidadSolicitada;

    @Column(name = "res_cantidad_asignada", nullable = false)
    private Integer cantidadAsignada;

    @Column(name = "res_cantidad_pendiente", nullable = false)
    private Integer cantidadPendiente;

    @Column(name = "res_precio_unitario", nullable = false)
    private BigDecimal precioUnitario;

    @Column(name = "res_subtotal", nullable = false)
    private BigDecimal subtotal;

    @Column(name = "res_monto_pagado", nullable = false)
    private BigDecimal montoPagado;

    @Enumerated(EnumType.STRING)
    @Column(name = "res_estado", nullable = false)
    private EstadoReserva estado;

    @Column(name = "res_fecha_creacion", nullable = false)
    private Instant fechaCreacion;

    @Column(name = "res_fecha_limite_pago", nullable = false)
    private Instant fechaLimitePago;

    @Column(name = "res_fecha_pago")
    private Instant fechaPago;

    @Column(name = "res_fecha_limite_entrega")
    private Instant fechaLimiteEntrega;

    @Column(name = "res_fecha_limite_gracia")
    private Instant fechaLimiteGracia;

    @Column(name = "res_motivo_cancelacion")
    private String motivoCancelacion;

    // ---------- Creación ----------

    /**
     * La reserva nace con sus dos plazos ya calculados para que la respuesta
     * nunca tenga fechas nulas: entrega a {@code diasEntrega} y gracia
     * {@code diasGracia} después de la entrega. Al pagar se recalculan desde
     * la fecha de pago.
     */
    public static Reserva crear(Long productoId, Long usuarioId, int cantidad,
                                BigDecimal precioUnitario, int minutosParaPagar,
                                int diasEntrega, int diasGracia, Instant ahora) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }

        Reserva reserva = new Reserva();
        reserva.productoId = productoId;
        reserva.usuarioId = usuarioId;
        reserva.cantidadSolicitada = cantidad;
        reserva.cantidadAsignada = 0;
        reserva.cantidadPendiente = cantidad;
        reserva.precioUnitario = precioUnitario;
        reserva.subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        reserva.montoPagado = BigDecimal.ZERO;
        reserva.estado = EstadoReserva.PENDIENTE_PAGO;
        reserva.fechaCreacion = ahora;
        reserva.fechaLimitePago = ahora.plusSeconds(minutosParaPagar * 60L);
        reserva.fechaLimiteEntrega = ahora.plusSeconds(diasEntrega * 86_400L);
        reserva.fechaLimiteGracia = reserva.fechaLimiteEntrega.plusSeconds(diasGracia * 86_400L);
        return reserva;
    }

    // ---------- Transiciones ----------

    /**
     * Los plazos reales cuentan desde el pago: entrega a {@code diasEntrega}
     * y gracia {@code diasGracia} después de esa entrega.
     */
    public void confirmarPago(BigDecimal monto, int diasEntrega, int diasGracia, Instant ahora) {
        exigirEstado(EstadoReserva.PENDIENTE_PAGO);
        this.montoPagado = monto;
        this.fechaPago = ahora;
        this.fechaLimiteEntrega = ahora.plusSeconds(diasEntrega * 86_400L);
        this.fechaLimiteGracia = this.fechaLimiteEntrega.plusSeconds(diasGracia * 86_400L);
        this.estado = EstadoReserva.PAGADA;
    }

    public void expirar() {
        exigirEstado(EstadoReserva.PENDIENTE_PAGO);
        this.estado = EstadoReserva.EXPIRADA;
        this.motivoCancelacion = "Tiempo de pago vencido";
    }

    /**
     * Asigna hasta {@code disponible} unidades y devuelve cuántas asignó realmente.
     * Si todavía queda cantidad pendiente, la reserva sigue esperando stock.
     */
    public int asignar(int disponible) {
        if (!estado.admiteAsignacion()) {
            throw new IllegalStateException("La reserva no admite asignación en estado " + estado);
        }

        int asignable = Math.min(disponible, cantidadPendiente);
        this.cantidadAsignada += asignable;
        this.cantidadPendiente -= asignable;

        if (cantidadPendiente == 0) {
            this.estado = EstadoReserva.COMPLETADA;
        } else if (estado == EstadoReserva.PAGADA) {
            this.estado = EstadoReserva.PARCIALMENTE_ASIGNADA;
        }
        return asignable;
    }

    public void marcarPlazoVencido() {
        if (estado != EstadoReserva.PAGADA && estado != EstadoReserva.PARCIALMENTE_ASIGNADA) {
            throw new IllegalStateException("Estado inválido para vencer entrega: " + estado);
        }
        this.estado = EstadoReserva.ESPERANDO_DECISION;
    }

    public void seguirEsperando(int diasGracia, Instant ahora) {
        exigirEstado(EstadoReserva.ESPERANDO_DECISION);
        this.fechaLimiteGracia = ahora.plusSeconds(diasGracia * 86_400L);
        this.estado = EstadoReserva.EN_GRACIA;
    }

    public void cancelarPorUsuario() {
        if (!estado.admiteCancelacionUsuario()) {
            throw new IllegalStateException("No se puede cancelar en estado " + estado);
        }
        this.estado = EstadoReserva.CANCELADA_POR_USUARIO;
        this.motivoCancelacion = "Cancelada por el comprador";
    }

    public void cancelarPorDemora() {
        exigirEstado(EstadoReserva.EN_GRACIA);
        this.estado = EstadoReserva.CANCELADA_POR_DEMORA;
        this.motivoCancelacion = "No se recibió el stock dentro del plazo máximo";
    }

    /**
     * Libera todas las unidades ya asignadas para que vuelvan a estar disponibles.
     * Devuelve cuántas unidades se liberaron.
     */
    public int liberarAsignadas() {
        int liberadas = this.cantidadAsignada;
        this.cantidadAsignada = 0;
        return liberadas;
    }

    private void exigirEstado(EstadoReserva esperado) {
        if (this.estado != esperado) {
            throw new IllegalStateException("Se esperaba " + esperado + " pero está en " + estado);
        }
    }
}
