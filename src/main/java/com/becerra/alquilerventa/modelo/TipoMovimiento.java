package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Tipo_Movimiento")
public class TipoMovimiento implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Tipo_Movimiento_ID")
    private int tipoMovimientoId;

    @Column(name = "Nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    public TipoMovimiento() {}

    public TipoMovimiento(int tipoMovimientoId, String nombre) {
        this.tipoMovimientoId = tipoMovimientoId;
        this.nombre = nombre;
    }

    public int getTipoMovimientoId() { return tipoMovimientoId; }
    public void setTipoMovimientoId(int tipoMovimientoId) { this.tipoMovimientoId = tipoMovimientoId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}