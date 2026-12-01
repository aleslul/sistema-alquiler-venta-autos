package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "Accesorio")
public class Accesorio implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Accesorio_ID")
    private int accesorioId;

    @Column(name = "Tipo_Cobro_ID", nullable = false)
    private int tipoCobroId;

    @Column(name = "Nombre", length = 100, nullable = false, unique = true)
    private String nombre;

    @Column(name = "Costo", precision = 10, scale = 2, nullable = false)
    private BigDecimal costo;

    @Transient
    private String nombreTipoCobro;

    public Accesorio() {}

    public int getAccesorioId() { return accesorioId; }
    public void setAccesorioId(int accesorioId) { this.accesorioId = accesorioId; }
    public int getTipoCobroId() { return tipoCobroId; }
    public void setTipoCobroId(int tipoCobroId) { this.tipoCobroId = tipoCobroId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal costo) { this.costo = costo; }
    public String getNombreTipoCobro() { return nombreTipoCobro; }
    public void setNombreTipoCobro(String nombreTipoCobro) { this.nombreTipoCobro = nombreTipoCobro; }
}