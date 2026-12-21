package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Tipo_Cobro")
public class TipoCobro implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Tipo_Cobro_ID")
    private int tipoCobroId;

    @Column(name = "Nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    public TipoCobro() {}

    public TipoCobro(int tipoCobroId, String nombre) {
        this.tipoCobroId = tipoCobroId;
        this.nombre = nombre;
    }

    public int getTipoCobroId() { return tipoCobroId; }
    public void setTipoCobroId(int tipoCobroId) { this.tipoCobroId = tipoCobroId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}