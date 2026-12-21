package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Tipo_Telefono")
public class TipoTelefono implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Tipo_Telefono_ID")
    private int tipoTelefonoId;

    @Column(name = "Nombre", length = 30, nullable = false, unique = true)
    private String nombre;

    public TipoTelefono() {}

    public TipoTelefono(int tipoTelefonoId, String nombre) {
        this.tipoTelefonoId = tipoTelefonoId;
        this.nombre = nombre;
    }

    public int getTipoTelefonoId() { return tipoTelefonoId; }
    public void setTipoTelefonoId(int tipoTelefonoId) { this.tipoTelefonoId = tipoTelefonoId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}