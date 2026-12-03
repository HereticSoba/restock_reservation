package com.mercadolibre.restock_reservation.modulo_reservas.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ReponerStockRequest {

    @NotNull
    @Positive
    private Integer cantidad;
}
