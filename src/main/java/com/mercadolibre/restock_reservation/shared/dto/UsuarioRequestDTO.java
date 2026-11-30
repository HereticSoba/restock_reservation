package com.mercadolibre.restock_reservation.shared.dto;
import lombok.Data;
@Data
public class UsuarioRequestDTO {
    private String nombre;
    private String email;
    private String rol;
}