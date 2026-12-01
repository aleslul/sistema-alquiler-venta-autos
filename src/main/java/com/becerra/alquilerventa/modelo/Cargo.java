package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Cargo")
public class Cargo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Cargo_ID")
    private int cargoId;

    @Column(name = "Nombre", length = 100, nullable = false, unique = true)
    private String nombre;

    public Cargo() {}

    public Cargo(int cargoId, String nombre) {
        this.cargoId = cargoId;
        this.nombre = nombre;
    }

    public int getCargoId() { return cargoId; }
    public void setCargoId(int cargoId) { this.cargoId = cargoId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}