package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Gravedad_Incidencia")
public class GravedadIncidencia implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Gravedad_Incidencia_ID")
    private int gravedadIncidenciaId;

    @Column(name = "Nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    public GravedadIncidencia() {}

    public GravedadIncidencia(int gravedadIncidenciaId, String nombre) {
        this.gravedadIncidenciaId = gravedadIncidenciaId;
        this.nombre = nombre;
    }

    /**
     * Porcentaje de penalidad sobre el subtotal base del vehículo (RN-18 a RN-20).
     */
    public int getPorcentajePenalidad() {
        if (nombre == null) return 10;
        String n = nombre.toLowerCase();
        if (n.contains("grave")) return 60;
        if (n.contains("moder")) return 30;
        return 10;
    }

    public int getGravedadIncidenciaId() { return gravedadIncidenciaId; }
    public void setGravedadIncidenciaId(int gravedadIncidenciaId) { this.gravedadIncidenciaId = gravedadIncidenciaId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
