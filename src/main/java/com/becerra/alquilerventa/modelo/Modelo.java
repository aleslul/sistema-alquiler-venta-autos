package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Modelo")
public class Modelo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Modelo_ID")
    private int modeloId;

    @Column(name = "Marca_ID", nullable = false)
    private int marcaId;

    @Column(name = "Nombre", length = 50, nullable = false)
    private String nombre;

    @Column(name = "Activo", nullable = false)
    private boolean activo = true;

    @Transient
    private String nombreMarca;

    @Transient
    private int totalVehiculos;

    public Modelo() {}

    public Modelo(int modeloId, int marcaId, String nombre, boolean activo) {
        this.modeloId = modeloId;
        this.marcaId = marcaId;
        this.nombre = nombre;
        this.activo = activo;
    }

    public int getModeloId() { return modeloId; }
    public void setModeloId(int modeloId) { this.modeloId = modeloId; }

    public int getMarcaId() { return marcaId; }
    public void setMarcaId(int marcaId) { this.marcaId = marcaId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getNombreMarca() { return nombreMarca; }
    public void setNombreMarca(String nombreMarca) { this.nombreMarca = nombreMarca; }

    public int getTotalVehiculos() { return totalVehiculos; }
    public void setTotalVehiculos(int totalVehiculos) { this.totalVehiculos = totalVehiculos; }
}