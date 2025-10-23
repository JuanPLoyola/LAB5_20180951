package com.example.lab5.entity;

import java.io.Serializable;

public class Servicio implements Serializable {
    private String nombre;
    private double monto;
    private String fechaVencimiento; // en formato ISO (YYYY-MM-DD)
    private String periodicidad;
    private String importancia;
    private boolean pagado;

    public Servicio(String nombre, double monto, String fechaVencimiento, String periodicidad, String importancia, boolean pagado) {
        this.nombre = nombre;
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
        this.periodicidad = periodicidad;
        this.importancia = importancia;
        this.pagado = pagado;
    }

    // Getters y Setters


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(String fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getPeriodicidad() {
        return periodicidad;
    }

    public void setPeriodicidad(String periodicidad) {
        this.periodicidad = periodicidad;
    }

    public String getImportancia() {
        return importancia;
    }

    public void setImportancia(String importancia) {
        this.importancia = importancia;
    }

    public boolean isPagado() {
        return pagado;
    }

    public void setPagado(boolean pagado) {
        this.pagado = pagado;
    }
}
