package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "Reserva_Venta")
@PrimaryKeyJoinColumn(name = "Reserva_ID")
public class ReservaVenta extends Reserva {

    @Transient
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    @Transient
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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
    private String documentoCliente;
    @Transient
    private String identificadorVehiculo;
    @Transient
    private String descripcionVehiculo;
    @Transient
    private String nombreModalidad;
    @Transient
    private String nombreSucursalEntrega;
    @Transient
    private String nombreEstado;
    @Transient
    private String token;
    @Transient
    private String tokenComprobante;
    @Transient
    private String codigoFormateado;

    public ReservaVenta() {
        setTipoReserva("Venta");
    }

    public BigDecimal getSaldoPendiente() {
        BigDecimal precio = precioAcordado != null ? precioAcordado : BigDecimal.ZERO;
        BigDecimal sep = montoSeparacion != null ? montoSeparacion : BigDecimal.ZERO;
        BigDecimal saldo = precio.subtract(sep);
        return saldo.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : saldo;
    }

    public String getCreacionTexto() {
        return getFechaCreacion() == null ? "—" : getFechaCreacion().format(FMT_FECHA_HORA);
    }

    public String getEntregaPactadaTexto() {
        return fechaEntregaPactada == null ? "—" : fechaEntregaPactada.format(FMT_FECHA);
    }

    public String getEntregaRealTexto() {
        return fechaHoraEntregaReal == null ? "—" : fechaHoraEntregaReal.format(FMT_FECHA_HORA);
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
    public String getDocumentoCliente() { return documentoCliente; }
    public void setDocumentoCliente(String documentoCliente) { this.documentoCliente = documentoCliente; }
    public String getIdentificadorVehiculo() { return identificadorVehiculo; }
    public void setIdentificadorVehiculo(String identificadorVehiculo) { this.identificadorVehiculo = identificadorVehiculo; }
    public String getDescripcionVehiculo() { return descripcionVehiculo; }
    public void setDescripcionVehiculo(String descripcionVehiculo) { this.descripcionVehiculo = descripcionVehiculo; }
    public String getNombreModalidad() { return nombreModalidad; }
    public void setNombreModalidad(String nombreModalidad) { this.nombreModalidad = nombreModalidad; }
    public String getNombreSucursalEntrega() { return nombreSucursalEntrega; }
    public void setNombreSucursalEntrega(String nombreSucursalEntrega) { this.nombreSucursalEntrega = nombreSucursalEntrega; }
    public String getNombreEstado() { return nombreEstado; }
    public void setNombreEstado(String nombreEstado) { this.nombreEstado = nombreEstado; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getTokenComprobante() { return tokenComprobante; }
    public void setTokenComprobante(String tokenComprobante) { this.tokenComprobante = tokenComprobante; }
    public String getCodigoFormateado() { return codigoFormateado; }
    public void setCodigoFormateado(String codigoFormateado) { this.codigoFormateado = codigoFormateado; }
}
