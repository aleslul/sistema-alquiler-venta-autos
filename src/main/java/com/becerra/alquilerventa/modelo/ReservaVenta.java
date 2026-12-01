package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Reserva_Venta")
@PrimaryKeyJoinColumn(name = "Reserva_ID")
public class ReservaVenta extends Reserva {
    
    @Column(name = "Vehiculo_ID", nullable = false)
    private int vehiculoId;
    
    @Column(name = "Sucursal_Entrega_ID", nullable = false)
    private int sucursalEntregaId;
    
    @Column(name = "Modalidad_Compra_ID", nullable = false)
    private int modalidadCompraId;
    
    @Column(name = "Precio_Acordado", nullable = false)
    private BigDecimal precioAcordado;
    
    @Column(name = "Monto_Separacion", nullable = false)
    private BigDecimal montoSeparacion;
    
    @Column(name = "Fecha_Entrega_Pactada")
    private LocalDate fechaEntregaPactada;
    
    @Column(name = "Fecha_Hora_Entrega_Real")
    private LocalDateTime fechaHoraEntregaReal;

    @Transient
    private String nombreCliente;
    @Transient
    private String placaVehiculo;
    @Transient
    private String nombreModalidad;
    @Transient
    private String nombreSucursalEntrega;

    public ReservaVenta() {
        setTipoReserva("Venta");
    }

    
    public int getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(int vehiculoId) { this.vehiculoId = vehiculoId; }
    public int getSucursalEntregaId() { return sucursalEntregaId; }
    public void setSucursalEntregaId(int sucursalEntregaId) { this.sucursalEntregaId = sucursalEntregaId; }
    public int getModalidadCompraId() { return modalidadCompraId; }
    public void setModalidadCompraId(int modalidadCompraId) { this.modalidadCompraId = modalidadCompraId; }
    public BigDecimal getPrecioAcordado() { return precioAcordado; }
    public void setPrecioAcordado(BigDecimal precioAcordado) { this.precioAcordado = precioAcordado; }
    public BigDecimal getMontoSeparacion() { return montoSeparacion; }
    public void setMontoSeparacion(BigDecimal montoSeparacion) { this.montoSeparacion = montoSeparacion; }
    public LocalDate getFechaEntregaPactada() { return fechaEntregaPactada; }
    public void setFechaEntregaPactada(LocalDate fechaEntregaPactada) { this.fechaEntregaPactada = fechaEntregaPactada; }
    public LocalDateTime getFechaHoraEntregaReal() { return fechaHoraEntregaReal; }
    public void setFechaHoraEntregaReal(LocalDateTime fechaHoraEntregaReal) { this.fechaHoraEntregaReal = fechaHoraEntregaReal; }
    
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    public String getPlacaVehiculo() { return placaVehiculo; }
    public void setPlacaVehiculo(String placaVehiculo) { this.placaVehiculo = placaVehiculo; }
    public String getNombreModalidad() { return nombreModalidad; }
    public void setNombreModalidad(String nombreModalidad) { this.nombreModalidad = nombreModalidad; }
    public String getNombreSucursalEntrega() { return nombreSucursalEntrega; }
    public void setNombreSucursalEntrega(String nombreSucursalEntrega) { this.nombreSucursalEntrega = nombreSucursalEntrega; }
}