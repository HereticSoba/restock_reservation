package com.mercadolibre.restock_reservation.modulo_pagos.soap.dto;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlElement;

@XmlRootElement(name = "procesarPagoRequest", namespace = "http://mercadolibre.com/pagos")
public class ProcesarPagoRequest {
    private Long reservaId;
    private Double monto;
    private String tarjeta;
    private String claveIdempotencia;

    @XmlElement(namespace = "http://mercadolibre.com/pagos")
    public Long getReservaId() { return reservaId; }
    public void setReservaId(Long reservaId) { this.reservaId = reservaId; }

    @XmlElement(namespace = "http://mercadolibre.com/pagos")
    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }

    @XmlElement(namespace = "http://mercadolibre.com/pagos")
    public String getTarjeta() { return tarjeta; }
    public void setTarjeta(String tarjeta) { this.tarjeta = tarjeta; }

    @XmlElement(namespace = "http://mercadolibre.com/pagos")
    public String getClaveIdempotencia() { return claveIdempotencia; }
    public void setClaveIdempotencia(String claveIdempotencia) { this.claveIdempotencia = claveIdempotencia; }
}
