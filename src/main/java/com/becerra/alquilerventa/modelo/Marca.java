package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Marca")
public class Marca implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Marca_ID")
    private int marcaId;

    @Column(name = "Nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    @Column(name = "Activo", nullable = false)
    private boolean activo = true;

    @Transient
    private int totalModelos;

    public Marca() {}

    public Marca(int marcaId, String nombre) {
    this(marcaId, nombre, true);
    }

    public Marca(int marcaId, String nombre, boolean activo) {
        this.marcaId = marcaId;
        this.nombre = nombre;
        this.activo = activo;
    }

    public int getMarcaId() { return marcaId; }
    public void setMarcaId(int marcaId) { this.marcaId = marcaId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public int getTotalModelos() { return totalModelos; }
    public void setTotalModelos(int totalModelos) { this.totalModelos = totalModelos; }
}