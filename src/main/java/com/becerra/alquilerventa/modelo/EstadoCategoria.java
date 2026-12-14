package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Estado_Categoria")
public class EstadoCategoria implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Estado_Categoria_ID")
    private int estadoCategoriaId;

    @Column(name = "Nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    public EstadoCategoria() {}

    public EstadoCategoria(int estadoCategoriaId, String nombre) {
        this.estadoCategoriaId = estadoCategoriaId;
        this.nombre = nombre;
    }

    public int getEstadoCategoriaId() { return estadoCategoriaId; }
    public void setEstadoCategoriaId(int estadoCategoriaId) { this.estadoCategoriaId = estadoCategoriaId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}