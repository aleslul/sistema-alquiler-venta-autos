package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Tipo_Combustible")
public class TipoCombustible implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Tipo_Combustible_ID")
    private int tipoCombustibleId;

    @Column(name = "Nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    public TipoCombustible() {}

    public TipoCombustible(int tipoCombustibleId, String nombre) {
        this.tipoCombustibleId = tipoCombustibleId;
        this.nombre = nombre;
    }

    public int getTipoCombustibleId() { return tipoCombustibleId; }
    public void setTipoCombustibleId(int tipoCombustibleId) { this.tipoCombustibleId = tipoCombustibleId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}