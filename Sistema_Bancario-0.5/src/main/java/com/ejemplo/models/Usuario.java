package com.ejemplo.models;

import java.math.BigDecimal;

public class Usuario {
    private final int idCuenta;
    private final String nombre, numCuenta, estatus;
    private final BigDecimal saldo;

    public Usuario(int idCuenta, String nombre, String numCuenta, String estatus, BigDecimal saldo) {
        this.idCuenta = idCuenta;
        this.nombre = nombre;
        this.numCuenta = numCuenta;
        this.estatus = estatus;
        this.saldo = saldo;
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNumCuenta() {
        return numCuenta;
    }

    public String getEstatus() {
        return estatus;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }
}
