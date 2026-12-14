package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Estado_Vehiculo")
public class EstadoVehiculo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Estado_Vehiculo_ID")
    private int estadoVehiculoId;

    @Column(name = "Nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    public EstadoVehiculo() {}

    public EstadoVehiculo(int estadoVehiculoId, String nombre) {
        this.estadoVehiculoId = estadoVehiculoId;
        this.nombre = nombre;
    }

    public int getEstadoVehiculoId() { return estadoVehiculoId; }
    public void setEstadoVehiculoId(int estadoVehiculoId) { this.estadoVehiculoId = estadoVehiculoId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}