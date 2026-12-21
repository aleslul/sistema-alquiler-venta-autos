package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Nivel_Combustible")
public class NivelCombustible implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Nivel_Combustible_ID")
    private int nivelCombustibleId;

    @Column(name = "Nombre", length = 30, nullable = false, unique = true)
    private String nombre;

    public NivelCombustible() {}

    public NivelCombustible(int nivelCombustibleId, String nombre) {
        this.nivelCombustibleId = nivelCombustibleId;
        this.nombre = nombre;
    }

    public int getNivelCombustibleId() { return nivelCombustibleId; }
    public void setNivelCombustibleId(int nivelCombustibleId) { this.nivelCombustibleId = nivelCombustibleId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
