package com.becerra.alquilerventa.modelo;

import java.math.BigDecimal;

public class AccesorioDisponible {
    private int accesorioId;
    private String nombre;
    private BigDecimal costo;
    private String tipoCobro;
    private int stockPeriodo;

    public int getAccesorioId() { return accesorioId; }
    public void setAccesorioId(int v) { this.accesorioId = v; }
    public String getNombre() { return nombre; }
    public void setNombre(String v) { this.nombre = v; }
    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal v) { this.costo = v; }
    public String getTipoCobro() { return tipoCobro; }
    public void setTipoCobro(String v) { this.tipoCobro = v; }
    public int getStockPeriodo() { return stockPeriodo; }
    public void setStockPeriodo(int v) { this.stockPeriodo = v; }
}
