package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Tipo_Area")
public class TipoArea implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Tipo_Area_ID")
    private int tipoAreaId;

    @Column(name = "Nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    public TipoArea() {}

    public TipoArea(int tipoAreaId, String nombre) {
        this.tipoAreaId = tipoAreaId;
        this.nombre = nombre;
    }

    public int getTipoAreaId() { return tipoAreaId; }
    public void setTipoAreaId(int tipoAreaId) { this.tipoAreaId = tipoAreaId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}