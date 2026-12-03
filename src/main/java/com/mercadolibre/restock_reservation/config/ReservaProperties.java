package com.mercadolibre.restock_reservation.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Plazos de negocio configurables. Por defecto: 7 días de entrega y 5 de gracia.
 */
@Component
@ConfigurationProperties(prefix = "reservas")
@Getter
@Setter
public class ReservaProperties {

    private int diasEntrega = 7;
    private int diasGracia = 5;
}
