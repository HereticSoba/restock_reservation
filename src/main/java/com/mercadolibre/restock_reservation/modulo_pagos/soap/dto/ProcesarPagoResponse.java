package com.mercadolibre.restock_reservation.modulo_pagos.soap.dto;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlElement;

@XmlRootElement(name = "procesarPagoResponse", namespace = "http://mercadolibre.com/pagos")
public class ProcesarPagoResponse {
    private String codigoTransaccion;
    private String estado;
    private String mensaje;

    @XmlElement(namespace = "http://mercadolibre.com/pagos")
    public String getCodigoTransaccion() { return codigoTransaccion; }
    public void setCodigoTransaccion(String codigoTransaccion) { this.codigoTransaccion = codigoTransaccion; }

    @XmlElement(namespace = "http://mercadolibre.com/pagos")
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @XmlElement(namespace = "http://mercadolibre.com/pagos")
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}