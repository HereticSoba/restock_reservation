package com.mercadolibre.restock_reservation.shared.model;

import java.util.List;

public enum EstadoReserva {
    PENDIENTE_PAGO,
    PAGADA,
    PARCIALMENTE_ASIGNADA,
    COMPLETADA,
    ESPERANDO_DECISION,
    EN_GRACIA,
    EXPIRADA,
    CANCELADA_POR_USUARIO,
    CANCELADA_POR_DEMORA;

    /**
     * Estados que ocupan cupo del producto. Mientras la reserva siga viva,
     * sus unidades cuentan contra el límite total aunque todavía no haya stock.
     */
    public static List<EstadoReserva> activos() {
        return List.of(PENDIENTE_PAGO, PAGADA, PARCIALMENTE_ASIGNADA, ESPERANDO_DECISION, EN_GRACIA);
    }

    /**
     * Estados que pueden recibir stock. Solo se asigna a reservas ya pagadas.
     */
    public static List<EstadoReserva> asignables() {
        return List.of(PAGADA, PARCIALMENTE_ASIGNADA, EN_GRACIA);
    }

    public boolean admiteAsignacion() {
        return this == PAGADA || this == PARCIALMENTE_ASIGNADA || this == EN_GRACIA;
    }

    public boolean admiteCancelacionUsuario() {
        return this == PENDIENTE_PAGO || this == PAGADA || this == PARCIALMENTE_ASIGNADA
                || this == ESPERANDO_DECISION || this == EN_GRACIA;
    }

    public boolean esFinal() {
        return this == COMPLETADA || this == EXPIRADA
                || this == CANCELADA_POR_USUARIO || this == CANCELADA_POR_DEMORA;
    }
}
