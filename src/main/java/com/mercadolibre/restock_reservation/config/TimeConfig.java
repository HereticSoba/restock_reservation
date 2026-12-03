package com.mercadolibre.restock_reservation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Un único reloj para todo el sistema.
 * Facilita los tests y evita usar Instant.now() disperso por el código.
 */
@Configuration
public class TimeConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
