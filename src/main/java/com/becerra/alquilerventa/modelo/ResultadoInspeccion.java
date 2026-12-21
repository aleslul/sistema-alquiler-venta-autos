package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Resultado_Inspeccion")
public class ResultadoInspeccion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Resultado_Inspeccion_ID")
    private int resultadoInspeccionId;

    @Column(name = "Nombre", length = 30, nullable = false, unique = true)
    private String nombre;

    public ResultadoInspeccion() {}

    public ResultadoInspeccion(int resultadoInspeccionId, String nombre) {
        this.resultadoInspeccionId = resultadoInspeccionId;
        this.nombre = nombre;
    }

    public int getResultadoInspeccionId() { return resultadoInspeccionId; }
    public void setResultadoInspeccionId(int resultadoInspeccionId) { this.resultadoInspeccionId = resultadoInspeccionId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
