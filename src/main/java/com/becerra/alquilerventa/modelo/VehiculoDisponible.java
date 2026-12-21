package com.becerra.alquilerventa.modelo;

import java.math.BigDecimal;

public class VehiculoDisponible {
    private int vehiculoId;
    private String identificador;
    private String marca;
    private String modelo;
    private int anio;
    private String categoria;
    private String transmision;
    private String combustible;
    private int numPasajeros;
    private int kilometraje;
    private BigDecimal tarifaDiaria;
    private BigDecimal depositoGarantia;
    private String token;

    public int getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(int v) { this.vehiculoId = v; }
    public String getIdentificador() { return identificador; }
    public void setIdentificador(String v) { this.identificador = v; }
    public String getMarca() { return marca; }
    public void setMarca(String v) { this.marca = v; }
    public String getModelo() { return modelo; }
    public void setModelo(String v) { this.modelo = v; }
    public int getAnio() { return anio; }
    public void setAnio(int v) { this.anio = v; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String v) { this.categoria = v; }
    public String getTransmision() { return transmision; }
    public void setTransmision(String v) { this.transmision = v; }
    public String getCombustible() { return combustible; }
    public void setCombustible(String v) { this.combustible = v; }
    public int getNumPasajeros() { return numPasajeros; }
    public void setNumPasajeros(int v) { this.numPasajeros = v; }
    public int getKilometraje() { return kilometraje; }
    public void setKilometraje(int v) { this.kilometraje = v; }
    public BigDecimal getTarifaDiaria() { return tarifaDiaria; }
    public void setTarifaDiaria(BigDecimal v) { this.tarifaDiaria = v; }
    public BigDecimal getDepositoGarantia() { return depositoGarantia; }
    public void setDepositoGarantia(BigDecimal v) { this.depositoGarantia = v; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
