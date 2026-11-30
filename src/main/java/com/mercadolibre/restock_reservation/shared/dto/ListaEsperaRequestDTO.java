package com.mercadolibre.restock_reservation.shared.dto;

import lombok.Data;

@Data
public class ListaEsperaRequestDTO {
    private Long compradorId;
    private Integer cantidad;
}