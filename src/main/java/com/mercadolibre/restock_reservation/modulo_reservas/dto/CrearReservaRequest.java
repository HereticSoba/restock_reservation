package com.mercadolibre.restock_reservation.modulo_reservas.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * El comprador se anota. Todavía no hace falta stock: la reserva queda
 * PENDIENTE_PAGO hasta que pague.
 */
@Getter
@Setter
@NoArgsConstructor
public class CrearReservaRequest {

    @NotNull
    private Long usuarioId;

    @NotNull
    private Long productoId;

    @NotNull
    @Positive
    private Integer cantidad;
}
