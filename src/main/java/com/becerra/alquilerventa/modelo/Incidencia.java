package com.becerra.alquilerventa.modelo;

import com.becerra.alquilerventa.servicio.ReglasNegocioServicio;
import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Incidencia")
public class Incidencia implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Incidencia_ID")
    private int incidenciaId;

    @Column(name = "Detalle_Alquiler_ID", nullable = false)
    private int detalleAlquilerId;

    @Column(name = "Trabajador_ID", nullable = false)
    private int trabajadorId;

    @Column(name = "Gravedad_ID", nullable = false)
    private int gravedadId;

    @Column(name = "Estado_Pago_ID", nullable = false)
    private int estadoPagoId;

    @Column(name = "Descripcion", nullable = false)
    private String descripcion;

    @Column(name = "Evidencia_URL", length = 500)
    private String evidenciaUrl;

    @Column(name = "Costo_Penalidad", precision = 10, scale = 2, nullable = false)
    private BigDecimal costoPenalidad;

    // ===== Campos @Transient (provienen de JOINs en los SP) =====
    @Transient private int reservaId;
    @Transient private int vehiculoId;
    @Transient private BigDecimal subtotalVehiculo;
    @Transient private String nombreCliente;
    @Transient private String placaVehiculo;
    @Transient private String identificadorVehiculo;
    @Transient private String vehiculoDescripcion;
    @Transient private String nombreTrabajador;
    @Transient private String nombreGravedad;
    @Transient private String nombreEstadoPago;
    @Transient private int totalEvidencias;
    @Transient private String codigoReserva;
    @Transient private List<IncidenciaEvidencia> evidencias = new ArrayList<>();

    public Incidencia() {}

    public boolean isPagada() {
        return ReglasNegocioServicio.esIncidenciaPagada(nombreEstadoPago);
    }

    public int getIncidenciaId() { return incidenciaId; }
    public void setIncidenciaId(int incidenciaId) { this.incidenciaId = incidenciaId; }

    public int getDetalleAlquilerId() { return detalleAlquilerId; }
    public void setDetalleAlquilerId(int detalleAlquilerId) { this.detalleAlquilerId = detalleAlquilerId; }

    public int getTrabajadorId() { return trabajadorId; }
    public void setTrabajadorId(int trabajadorId) { this.trabajadorId = trabajadorId; }

    public int getGravedadId() { return gravedadId; }
    public void setGravedadId(int gravedadId) { this.gravedadId = gravedadId; }

    public int getEstadoPagoId() { return estadoPagoId; }
    public void setEstadoPagoId(int estadoPagoId) { this.estadoPagoId = estadoPagoId; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getEvidenciaUrl() { return evidenciaUrl; }
    public void setEvidenciaUrl(String evidenciaUrl) { this.evidenciaUrl = evidenciaUrl; }

    public BigDecimal getCostoPenalidad() { return costoPenalidad; }
    public void setCostoPenalidad(BigDecimal costoPenalidad) { this.costoPenalidad = costoPenalidad; }

    public int getReservaId() { return reservaId; }
    public void setReservaId(int reservaId) { this.reservaId = reservaId; }

    public int getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(int vehiculoId) { this.vehiculoId = vehiculoId; }

    public BigDecimal getSubtotalVehiculo() { return subtotalVehiculo; }
    public void setSubtotalVehiculo(BigDecimal subtotalVehiculo) { this.subtotalVehiculo = subtotalVehiculo; }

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

    public String getNombreGravedad() { return nombreGravedad; }
    public void setNombreGravedad(String nombreGravedad) { this.nombreGravedad = nombreGravedad; }

    public String getNombreEstadoPago() { return nombreEstadoPago; }
    public void setNombreEstadoPago(String nombreEstadoPago) { this.nombreEstadoPago = nombreEstadoPago; }

    public int getTotalEvidencias() { return totalEvidencias; }
    public void setTotalEvidencias(int totalEvidencias) { this.totalEvidencias = totalEvidencias; }

    public String getCodigoReserva() { return codigoReserva; }
    public void setCodigoReserva(String codigoReserva) { this.codigoReserva = codigoReserva; }

    public List<IncidenciaEvidencia> getEvidencias() { return evidencias; }
    public void setEvidencias(List<IncidenciaEvidencia> evidencias) {
        this.evidencias = (evidencias == null) ? new ArrayList<>() : evidencias;
    }
}
