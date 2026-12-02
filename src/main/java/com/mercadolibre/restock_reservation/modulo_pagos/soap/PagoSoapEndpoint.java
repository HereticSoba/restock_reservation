package com.mercadolibre.restock_reservation.modulo_pagos.soap;

import com.mercadolibre.restock_reservation.modulo_pagos.service.PagoService;
import com.mercadolibre.restock_reservation.modulo_pagos.soap.dto.ProcesarPagoRequest;
import com.mercadolibre.restock_reservation.modulo_pagos.soap.dto.ProcesarPagoResponse;
import com.mercadolibre.restock_reservation.shared.model.Pago;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
public class PagoSoapEndpoint {

    private static final String NAMESPACE_URI = "http://mercadolibre.com/pagos";
    private final PagoService pagoService;

    public PagoSoapEndpoint(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "procesarPagoRequest")
    @ResponsePayload
    public ProcesarPagoResponse procesarPago(@RequestPayload ProcesarPagoRequest request) {
        ProcesarPagoResponse response = new ProcesarPagoResponse();

        try {
            Pago pago = pagoService.procesarPago(request.getReservaId());
            response.setEstado(pago.getEstado());
            response.setCodigoTransaccion(pago.getTransaccionExternaId());
            response.setMensaje("APROBADO".equals(pago.getEstado())
            ? "Pago procesado exitosamente."
            		: "El pago fue rechazado.");
        } catch (Exception e) {
            response.setEstado("RECHAZADO");
            response.setCodigoTransaccion("TXN-ERROR");
            response.setMensaje("Error: " + e.getMessage());
        }

        return response;
    }
}