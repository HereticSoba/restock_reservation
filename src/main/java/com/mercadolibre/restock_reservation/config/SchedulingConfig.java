package com.mercadolibre.restock_reservation.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Habilita los jobs del ReservaTimer.
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
