package com.mercadolibre.restock_reservation.modulo_reservas.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mercadolibre.restock_reservation.shared.model.EstadoReserva;
import com.mercadolibre.restock_reservation.shared.model.Reserva;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Los campos sin valor todavía (por ejemplo {@code fechaPago} antes de pagar
 * o {@code motivoCancelacion} antes de cancelar) no se incluyen en el JSON.
 */
@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReservaResponse {

    private Long id;
    private Long productoId;
    private Long usuarioId;
    private Integer cantidadSolicitada;
    private Integer cantidadAsignada;
    private Integer cantidadPendiente;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private BigDecimal montoPagado;
    private EstadoReserva estado;
    private Instant fechaCreacion;
    private Instant fechaLimitePago;
    private Instant fechaPago;
    private Instant fechaLimiteEntrega;
    private Instant fechaLimiteGracia;
    private String motivoCancelacion;

    public static ReservaResponse from(Reserva reserva) {
        ReservaResponse response = new ReservaResponse();
        response.id = reserva.getId();
        response.productoId = reserva.getProductoId();
        response.usuarioId = reserva.getUsuarioId();
        response.cantidadSolicitada = reserva.getCantidadSolicitada();
        response.cantidadAsignada = reserva.getCantidadAsignada();
        response.cantidadPendiente = reserva.getCantidadPendiente();
        response.precioUnitario = reserva.getPrecioUnitario();
        response.subtotal = reserva.getSubtotal();
        response.montoPagado = reserva.getMontoPagado();
        response.estado = reserva.getEstado();
        response.fechaCreacion = reserva.getFechaCreacion();
        response.fechaLimitePago = reserva.getFechaLimitePago();
        response.fechaPago = reserva.getFechaPago();
        response.fechaLimiteEntrega = reserva.getFechaLimiteEntrega();
        response.fechaLimiteGracia = reserva.getFechaLimiteGracia();
        response.motivoCancelacion = reserva.getMotivoCancelacion();
        return response;
    }
}
