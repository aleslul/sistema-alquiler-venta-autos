package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Condicion_Vehiculo")
public class CondicionVehiculo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Condicion_Vehiculo_ID")
    private int condicionVehiculoId;

    @Column(name = "Nombre", length = 30, nullable = false, unique = true)
    private String nombre;

    public CondicionVehiculo() {}

    public CondicionVehiculo(int condicionVehiculoId, String nombre) {
        this.condicionVehiculoId = condicionVehiculoId;
        this.nombre = nombre;
    }

    public int getCondicionVehiculoId() { return condicionVehiculoId; }
    public void setCondicionVehiculoId(int condicionVehiculoId) { this.condicionVehiculoId = condicionVehiculoId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}