package com.mercadolibre.restock_reservation.modulo_catalogo.controller;

import com.mercadolibre.restock_reservation.modulo_catalogo.dto.CategoriaRequest;
import com.mercadolibre.restock_reservation.modulo_catalogo.dto.CategoriaResponse;
import com.mercadolibre.restock_reservation.modulo_catalogo.dto.ProductoRequest;
import com.mercadolibre.restock_reservation.modulo_catalogo.dto.ProductoResponse;
import com.mercadolibre.restock_reservation.modulo_catalogo.dto.UsuarioRequest;
import com.mercadolibre.restock_reservation.modulo_catalogo.dto.UsuarioResponse;
import com.mercadolibre.restock_reservation.modulo_catalogo.service.CatalogoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final CatalogoService catalogoService;

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse crearCategoria(@Valid @RequestBody CategoriaRequest request) {
        return CategoriaResponse.from(catalogoService.crearCategoria(request.getNombre()));
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crearUsuario(@Valid @RequestBody UsuarioRequest request) {
        return UsuarioResponse.from(catalogoService.crearUsuario(request));
    }

    @PostMapping("/productos")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crearProducto(@Valid @RequestBody ProductoRequest request) {
        return catalogoService.crearProducto(request);
    }
}
