package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Detalle_Reserva_Alquiler")
public class DetalleReservaAlquiler {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Detalle_Alquiler_ID")
    private int detalleAlquilerId;

    @Column(name = "Reserva_ID", nullable = false)
    private int reservaId;

    @Column(name = "Vehiculo_ID", nullable = false)
    private int vehiculoId;

    @Column(name = "Conductor_ID", nullable = false)
    private int conductorId;

    @Column(name = "Tarifa_Diaria_Aplicada", nullable = false)
    private BigDecimal tarifaDiariaAplicada;

    @Column(name = "Subtotal_Vehiculo", nullable = false)
    private BigDecimal subtotalVehiculo;

    public DetalleReservaAlquiler() {}

    public int getDetalleAlquilerId() { return detalleAlquilerId; }
    public void setDetalleAlquilerId(int v) { this.detalleAlquilerId = v; }
    public int getReservaId() { return reservaId; }
    public void setReservaId(int v) { this.reservaId = v; }
    public int getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(int v) { this.vehiculoId = v; }
    public int getConductorId() { return conductorId; }
    public void setConductorId(int v) { this.conductorId = v; }
    public BigDecimal getTarifaDiariaAplicada() { return tarifaDiariaAplicada; }
    public void setTarifaDiariaAplicada(BigDecimal v) { this.tarifaDiariaAplicada = v; }
    public BigDecimal getSubtotalVehiculo() { return subtotalVehiculo; }
    public void setSubtotalVehiculo(BigDecimal v) { this.subtotalVehiculo = v; }
} 