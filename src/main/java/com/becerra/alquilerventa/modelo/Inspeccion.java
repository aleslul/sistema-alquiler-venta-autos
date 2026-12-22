package com.becerra.alquilerventa.modelo;

import com.becerra.alquilerventa.servicio.ReglasNegocioServicio;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "Inspeccion")
public class Inspeccion implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Inspeccion_ID")
    private int inspeccionId;

    @Column(name = "Reserva_ID", nullable = false)
    private int reservaId;

    @Column(name = "Vehiculo_ID", nullable = false)
    private int vehiculoId;

    @Column(name = "Trabajador_ID", nullable = false)
    private int trabajadorId;

    @Column(name = "Tipo_Inspeccion_ID", nullable = false)
    private int tipoInspeccionId;

    @Column(name = "Nivel_Combustible_ID", nullable = false)
    private int nivelCombustibleId;

    @Column(name = "Resultado_Inspeccion_ID", nullable = false)
    private int resultadoInspeccionId;

    @Column(name = "Kilometraje", nullable = false)
    private int kilometraje;

    @Column(name = "Fecha_Hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "Observaciones")
    private String observaciones;

    // ===== Campos @Transient (provienen de JOINs en los SP) =====
    @Transient private String tipoReserva;
    @Transient private String nombreCliente;
    @Transient private String placaVehiculo;
    @Transient private String identificadorVehiculo;
    @Transient private String vehiculoDescripcion;
    @Transient private String nombreTrabajador;
    @Transient private String nombreTipo;
    @Transient private String nombreNivelCombustible;
    @Transient private String nombreResultado;
    @Transient private Integer detalleAlquilerId;
    @Transient private String nombreSucursal;
    @Transient private String codigoReserva;

    public Inspeccion() {}

    public String getFechaHoraFormateada() {
        return fechaHora == null ? "—" : fechaHora.format(FMT_FECHA);
    }

    /**
     * Indica si conviene mostrar el acceso directo "+ Reportar Incidencia"
     * (devoluciones de alquiler con observaciones o rechazadas).
     */
    public boolean isSugiereIncidencia() {
        return ReglasNegocioServicio.sugiereIncidencia(detalleAlquilerId, nombreTipo, nombreResultado);
    }

    public int getInspeccionId() { return inspeccionId; }
    public void setInspeccionId(int inspeccionId) { this.inspeccionId = inspeccionId; }

    public int getReservaId() { return reservaId; }
    public void setReservaId(int reservaId) { this.reservaId = reservaId; }

    public int getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(int vehiculoId) { this.vehiculoId = vehiculoId; }

    public int getTrabajadorId() { return trabajadorId; }
    public void setTrabajadorId(int trabajadorId) { this.trabajadorId = trabajadorId; }

    public int getTipoInspeccionId() { return tipoInspeccionId; }
    public void setTipoInspeccionId(int tipoInspeccionId) { this.tipoInspeccionId = tipoInspeccionId; }

    public int getNivelCombustibleId() { return nivelCombustibleId; }
    public void setNivelCombustibleId(int nivelCombustibleId) { this.nivelCombustibleId = nivelCombustibleId; }

    public int getResultadoInspeccionId() { return resultadoInspeccionId; }
    public void setResultadoInspeccionId(int resultadoInspeccionId) { this.resultadoInspeccionId = resultadoInspeccionId; }

    public int getKilometraje() { return kilometraje; }
    public void setKilometraje(int kilometraje) { this.kilometraje = kilometraje; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getTipoReserva() { return tipoReserva; }
    public void setTipoReserva(String tipoReserva) { this.tipoReserva = tipoReserva; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public String getPlacaVehiculo() { return placaVehiculo; }
    public void setPlacaVehiculo(String placaVehiculo) { this.placaVehiculo = placaVehiculo; }

    public String getIdentificadorVehiculo() { return identificadorVehiculo; }
    public void setIdentificadorVehiculo(String identificadorVehiculo) { this.identificadorVehiculo = identificadorVehiculo; }

    public String getVehiculoDescripcion() { return vehiculoDescripcion; }
    public void setVehiculoDescripcion(String vehiculoDescripcion) { this.vehiculoDescripcion = vehiculoDescripcion; }

    public String getNombreTrabajador() { return nombreTrabajador; }
    public void setNombreTrabajador(String nombreTrabajador) { this.nombreTrabajador = nombreTrabajador; }

    public String getNombreTipo() { return nombreTipo; }
    public void setNombreTipo(String nombreTipo) { this.nombreTipo = nombreTipo; }

    public String getNombreNivelCombustible() { return nombreNivelCombustible; }
    public void setNombreNivelCombustible(String nombreNivelCombustible) { this.nombreNivelCombustible = nombreNivelCombustible; }

    public String getNombreResultado() { return nombreResultado; }
    public void setNombreResultado(String nombreResultado) { this.nombreResultado = nombreResultado; }

    public Integer getDetalleAlquilerId() { return detalleAlquilerId; }
    public void setDetalleAlquilerId(Integer detalleAlquilerId) { this.detalleAlquilerId = detalleAlquilerId; }

    public String getNombreSucursal() { return nombreSucursal; }
    public void setNombreSucursal(String nombreSucursal) { this.nombreSucursal = nombreSucursal; }

    public String getCodigoReserva() { return codigoReserva; }
    public void setCodigoReserva(String codigoReserva) { this.codigoReserva = codigoReserva; }
}
