package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Estado_Sucursal")
public class EstadoSucursal implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Estado_Sucursal_ID")
    private int estadoSucursalId;

    @Column(name = "Nombre", length = 30, nullable = false, unique = true)
    private String nombre;

    public EstadoSucursal() {}

    public EstadoSucursal(int estadoSucursalId, String nombre) {
        this.estadoSucursalId = estadoSucursalId;
        this.nombre = nombre;
    }

    public int getEstadoSucursalId() { return estadoSucursalId; }
    public void setEstadoSucursalId(int estadoSucursalId) { this.estadoSucursalId = estadoSucursalId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}