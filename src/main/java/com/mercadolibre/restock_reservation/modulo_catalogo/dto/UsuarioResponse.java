package com.mercadolibre.restock_reservation.modulo_catalogo.dto;

import com.mercadolibre.restock_reservation.shared.model.RolUsuario;
import com.mercadolibre.restock_reservation.shared.model.Usuario;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UsuarioResponse {

    private Long id;
    private String nombre;
    private String email;
    private RolUsuario rol;

    public static UsuarioResponse from(Usuario usuario) {
        UsuarioResponse response = new UsuarioResponse();
        response.id = usuario.getId();
        response.nombre = usuario.getNombre();
        response.email = usuario.getEmail();
        response.rol = usuario.getRol();
        return response;
    }
}
