package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "Seguro")
public class Seguro implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Seguro_ID")
    private int seguroId;

    @Column(name = "Nombre", length = 100, nullable = false, unique = true)
    private String nombre;

    @Column(name = "Costo_Diario", precision = 10, scale = 2, nullable = false)
    private BigDecimal costoDiario;

    @Column(name = "Responsabilidad_Danios", precision = 10, scale = 2, nullable = false)
    private BigDecimal responsabilidadDanios;

    @Column(name = "Limite_Kilometraje", nullable = false)
    private int limiteKilometraje;

    @Column(name = "Costo_Km_Extra", precision = 10, scale = 2, nullable = false)
    private BigDecimal costoKmExtra;

    public Seguro() {}

    public Seguro(int seguroId, String nombre, BigDecimal costoDiario,
                  BigDecimal responsabilidadDanios, int limiteKilometraje,
                  BigDecimal costoKmExtra) {
        this.seguroId = seguroId;
        this.nombre = nombre;
        this.costoDiario = costoDiario;
        this.responsabilidadDanios = responsabilidadDanios;
        this.limiteKilometraje = limiteKilometraje;
        this.costoKmExtra = costoKmExtra;
    }

    public int getSeguroId() { return seguroId; }
    public void setSeguroId(int seguroId) { this.seguroId = seguroId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getCostoDiario() { return costoDiario; }
    public void setCostoDiario(BigDecimal costoDiario) { this.costoDiario = costoDiario; }

    public BigDecimal getResponsabilidadDanios() { return responsabilidadDanios; }
    public void setResponsabilidadDanios(BigDecimal responsabilidadDanios) { this.responsabilidadDanios = responsabilidadDanios; }

    public int getLimiteKilometraje() { return limiteKilometraje; }
    public void setLimiteKilometraje(int limiteKilometraje) { this.limiteKilometraje = limiteKilometraje; }

    public BigDecimal getCostoKmExtra() { return costoKmExtra; }
    public void setCostoKmExtra(BigDecimal costoKmExtra) { this.costoKmExtra = costoKmExtra; }
}