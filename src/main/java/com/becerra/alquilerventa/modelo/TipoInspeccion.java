package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Tipo_Inspeccion")
public class TipoInspeccion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Tipo_Inspeccion_ID")
    private int tipoInspeccionId;

    @Column(name = "Nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    public TipoInspeccion() {}

    public TipoInspeccion(int tipoInspeccionId, String nombre) {
        this.tipoInspeccionId = tipoInspeccionId;
        this.nombre = nombre;
    }

    public int getTipoInspeccionId() { return tipoInspeccionId; }
    public void setTipoInspeccionId(int tipoInspeccionId) { this.tipoInspeccionId = tipoInspeccionId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
