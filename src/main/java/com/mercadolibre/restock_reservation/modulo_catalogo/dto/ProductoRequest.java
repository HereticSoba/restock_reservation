package com.mercadolibre.restock_reservation.modulo_catalogo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Alta de producto. El vendedor define el máximo acumulado de unidades por
 * comprador y cuántos minutos tiene el comprador para pagar.
 */
@Getter
@Setter
@NoArgsConstructor
public class ProductoRequest {

    @NotNull
    private Long vendedorId;

    @NotNull
    private Long categoriaId;

    @NotBlank
    @Size(max = 150)
    private String titulo;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal precio;

    @NotNull
    @Min(1)
    private Integer limiteUnidades;

    @NotNull
    @Min(1)
    private Integer minutosParaPagar;
}
