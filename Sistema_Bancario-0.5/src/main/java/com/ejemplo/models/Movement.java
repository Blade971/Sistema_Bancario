package com.ejemplo.models;

import java.math.BigDecimal;

public class Movement {
    private final String destinario, fecha, metodoPago;
    private final BigDecimal pago;

    public Movement(String destinario, String fecha, String metodoPago, BigDecimal pago) {
        this.destinario = destinario;
        this.fecha = fecha;
        this.metodoPago = metodoPago;
        this.pago = pago;
    }

    public String getDestinario() {
        return destinario;
    }

    public String getFecha() {
        return fecha;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public BigDecimal getPago() {
        return pago;
    }
}
