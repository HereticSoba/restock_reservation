package com.mercadolibre.restock_reservation.modulo_catalogo.dto;

import com.mercadolibre.restock_reservation.shared.model.Categoria;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoriaResponse {

    private Long id;
    private String nombre;

    public static CategoriaResponse from(Categoria categoria) {
        CategoriaResponse response = new CategoriaResponse();
        response.id = categoria.getId();
        response.nombre = categoria.getNombre();
        return response;
    }
}
