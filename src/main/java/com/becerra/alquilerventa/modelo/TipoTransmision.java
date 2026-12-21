package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Tipo_Transmision")
public class TipoTransmision implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Tipo_Transmision_ID")
    private int tipoTransmisionId;

    @Column(name = "Nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    public TipoTransmision() {}

    public TipoTransmision(int tipoTransmisionId, String nombre) {
        this.tipoTransmisionId = tipoTransmisionId;
        this.nombre = nombre;
    }

    public int getTipoTransmisionId() { return tipoTransmisionId; }
    public void setTipoTransmisionId(int tipoTransmisionId) { this.tipoTransmisionId = tipoTransmisionId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}