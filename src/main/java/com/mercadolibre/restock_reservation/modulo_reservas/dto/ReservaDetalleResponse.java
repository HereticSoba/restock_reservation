package com.mercadolibre.restock_reservation.modulo_reservas.dto;

import com.mercadolibre.restock_reservation.modulo_catalogo.dto.ProductoDetalleResponse;
import com.mercadolibre.restock_reservation.modulo_catalogo.dto.UsuarioResponse;
import com.mercadolibre.restock_reservation.modulo_pagos.dto.PagoResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Respuesta completa de una reserva: reserva + comprador + producto
 * (con categoría y vendedor) + historial de pagos.
 */
@Getter
@Setter
@NoArgsConstructor
public class ReservaDetalleResponse {

    private ReservaResponse reserva;
    private UsuarioResponse usuario;
    private ProductoDetalleResponse producto;
    private List<PagoResponse> pagos;
}
