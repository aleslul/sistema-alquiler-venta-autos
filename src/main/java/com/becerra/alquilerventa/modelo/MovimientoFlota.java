package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "Movimiento_Flota")
public class MovimientoFlota implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Movimiento_ID")
    private int movimientoId;

    @Column(name = "Vehiculo_ID", nullable = false)
    private int vehiculoId;

    @Column(name = "Sucursal_ID", nullable = false)
    private int sucursalId;

    @Column(name = "Reserva_ID")
    private Integer reservaId;

    @Column(name = "Trabajador_ID", nullable = false)
    private int trabajadorId;

    @Column(name = "Tipo_Movimiento_ID", nullable = false)
    private int tipoMovimientoId;

    @Column(name = "Motivo", length = 100, nullable = false)
    private String motivo;

    @Column(name = "Fecha_Hora_Movimiento", nullable = false)
    private LocalDateTime fechaHoraMovimiento;

    @Transient
    private String placaVehiculo;

    @Transient
    private String nombreSucursal;

    @Transient
    private String nombreTipoMovimiento;

    public MovimientoFlota() {}

    public int getMovimientoId() { return movimientoId; }
    public void setMovimientoId(int movimientoId) { this.movimientoId = movimientoId; }

    public int getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(int vehiculoId) { this.vehiculoId = vehiculoId; }

    public int getSucursalId() { return sucursalId; }
    public void setSucursalId(int sucursalId) { this.sucursalId = sucursalId; }

    public Integer getReservaId() { return reservaId; }
    public void setReservaId(Integer reservaId) { this.reservaId = reservaId; }

    public int getTrabajadorId() { return trabajadorId; }
    public void setTrabajadorId(int trabajadorId) { this.trabajadorId = trabajadorId; }

    public int getTipoMovimientoId() { return tipoMovimientoId; }
    public void setTipoMovimientoId(int tipoMovimientoId) { this.tipoMovimientoId = tipoMovimientoId; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public LocalDateTime getFechaHoraMovimiento() { return fechaHoraMovimiento; }
    public void setFechaHoraMovimiento(LocalDateTime fechaHoraMovimiento) { this.fechaHoraMovimiento = fechaHoraMovimiento; }

    public String getPlacaVehiculo() { return placaVehiculo; }
    public void setPlacaVehiculo(String placaVehiculo) { this.placaVehiculo = placaVehiculo; }

    public String getNombreSucursal() { return nombreSucursal; }
    public void setNombreSucursal(String nombreSucursal) { this.nombreSucursal = nombreSucursal; }

    public String getNombreTipoMovimiento() { return nombreTipoMovimiento; }
    public void setNombreTipoMovimiento(String nombreTipoMovimiento) { this.nombreTipoMovimiento = nombreTipoMovimiento; }
}