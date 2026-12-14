package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Vehiculo_Venta")
@PrimaryKeyJoinColumn(name = "Vehiculo_ID")
public class VehiculoVenta extends Vehiculo {

    private static final long serialVersionUID = 1L;

    @Column(name = "Condicion_Vehiculo_ID", nullable = false)
    private Integer condicionVehiculoId;

    @Column(name = "Precio_Venta", precision = 12, scale = 2, nullable = false)
    private BigDecimal precioVenta;

    @Column(name = "Meses_Garantia", nullable = false)
    private Integer mesesGarantia = 12;

    @Transient
    private String nombreCondicion;

    public VehiculoVenta() {
        setModalidad(MODALIDAD_VENTA);
    }

    @Override
    public Integer getCondicionVehiculoId() { return condicionVehiculoId; }
    public void setCondicionVehiculoId(Integer condicionVehiculoId) {
        this.condicionVehiculoId = condicionVehiculoId;
    }

    @Override
    public String getNombreCondicion() { return nombreCondicion; }
    public void setNombreCondicion(String nombreCondicion) {
        this.nombreCondicion = nombreCondicion;
    }

    @Override
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    @Override
    public Integer getMesesGarantia() { return mesesGarantia; }
    public void setMesesGarantia(Integer mesesGarantia) {
        this.mesesGarantia = mesesGarantia;
    }
}