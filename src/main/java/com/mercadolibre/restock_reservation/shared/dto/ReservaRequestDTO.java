package com.mercadolibre.restock_reservation.shared.dto;
import lombok.Data;
@Data
public class ReservaRequestDTO {
    private Long productoId;
    private Integer cantidad;
}