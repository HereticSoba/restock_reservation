package com.mercadolibre.restock_reservation.modulo_pagos.soap;

import com.mercadolibre.restock_reservation.modulo_pagos.service.PagoService;
import com.mercadolibre.restock_reservation.modulo_pagos.soap.dto.ProcesarPagoRequest;
import com.mercadolibre.restock_reservation.modulo_pagos.soap.dto.ProcesarPagoResponse;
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
            pagoService.procesarPago(request.getReservaId());
            response.setEstado("APROBADO");
            response.setCodigoTransaccion("TXN-SOAP-" + System.currentTimeMillis());
            response.setMensaje("Pago procesado exitosamente vía SOAP");
        } catch (Exception e) {
            response.setEstado("RECHAZADO");
            response.setCodigoTransaccion("TXN-ERROR");
            response.setMensaje("Error: " + e.getMessage());
        }

        return response;
    }
}