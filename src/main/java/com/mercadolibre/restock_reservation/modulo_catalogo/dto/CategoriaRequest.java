package com.mercadolibre.restock_reservation.modulo_catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoriaRequest {

    @NotBlank
    @Size(max = 50)
    private String nombre;
}
