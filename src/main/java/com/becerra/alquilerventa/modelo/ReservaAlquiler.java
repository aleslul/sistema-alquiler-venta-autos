package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "Reserva_Alquiler")
@PrimaryKeyJoinColumn(name = "Reserva_ID")
public class ReservaAlquiler extends Reserva {
    
    @Transient
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Column(name = "Sucursal_Recogida_ID", nullable = false)
    private int sucursalRecogidaId;

    @Column(name = "Sucursal_Devolucion_ID", nullable = false)
    private int sucursalDevolucionId;

    @Column(name = "Fecha_Hora_Recogida", nullable = false)
    private LocalDateTime fechaHoraRecogida;

    @Column(name = "Fecha_Hora_Dev_Prevista", nullable = false)
    private LocalDateTime fechaHoraDevPrevista;

    @Column(name = "Fecha_Hora_Dev_Real")
    private LocalDateTime fechaHoraDevReal;

    @Transient
    private String nombreEstado;
    @Transient
    private String nombreCliente;
    @Transient
    private String nombreSucursalRecogida;
    @Transient
    private String nombreSucursalDevolucion;
    @Transient
    private int cantidadVehiculos;
    @Transient
    private String identificadoresVehiculos;
    @Transient
    private BigDecimal depositoGarantia;
    @Transient
    private String token;
    @Transient
    private String tokenComprobante;
    @Transient
    private String codigoFormateado;

    public ReservaAlquiler() { 
        setTipoReserva("Alquiler"); 
    }

    public int getSucursalRecogidaId() { return sucursalRecogidaId; }
    public void setSucursalRecogidaId(int v) { this.sucursalRecogidaId = v; }
    public int getSucursalDevolucionId() { return sucursalDevolucionId; }
    public void setSucursalDevolucionId(int v) { this.sucursalDevolucionId = v; }
    public LocalDateTime getFechaHoraRecogida() { return fechaHoraRecogida; }
    public void setFechaHoraRecogida(LocalDateTime v) { this.fechaHoraRecogida = v; }
    public LocalDateTime getFechaHoraDevPrevista() { return fechaHoraDevPrevista; }
    public void setFechaHoraDevPrevista(LocalDateTime v) { this.fechaHoraDevPrevista = v; }
    public LocalDateTime getFechaHoraDevReal() { return fechaHoraDevReal; }
    public void setFechaHoraDevReal(LocalDateTime v) { this.fechaHoraDevReal = v; }

    public String getNombreEstado() { return nombreEstado; }
    public void setNombreEstado(String v) { this.nombreEstado = v; }
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String v) { this.nombreCliente = v; }
    public String getNombreSucursalRecogida() { return nombreSucursalRecogida; }
    public void setNombreSucursalRecogida(String v) { this.nombreSucursalRecogida = v; }
    public String getNombreSucursalDevolucion() { return nombreSucursalDevolucion; }
    public void setNombreSucursalDevolucion(String v) { this.nombreSucursalDevolucion = v; }
    public int getCantidadVehiculos() { return cantidadVehiculos; }
    public void setCantidadVehiculos(int v) { this.cantidadVehiculos = v; }
    public String getIdentificadoresVehiculos() { return identificadoresVehiculos; }
    public void setIdentificadoresVehiculos(String v) { this.identificadoresVehiculos = v; }
    public BigDecimal getDepositoGarantia() { return depositoGarantia; }
    public void setDepositoGarantia(BigDecimal v) { this.depositoGarantia = v; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getTokenComprobante() { return tokenComprobante; }
    public void setTokenComprobante(String tokenComprobante) { this.tokenComprobante = tokenComprobante; }
    public String getCodigoFormateado() { return codigoFormateado; }
    public void setCodigoFormateado(String codigoFormateado) { this.codigoFormateado = codigoFormateado; }
    
    public String getRecogidaTexto() { return fechaHoraRecogida == null ? "" : fechaHoraRecogida.format(FMT); }
    public String getDevPrevistaTexto() { return fechaHoraDevPrevista == null ? "" : fechaHoraDevPrevista.format(FMT); }
    public String getCreacionTexto() { return getFechaCreacion() == null ? "" : getFechaCreacion().format(FMT); }
}