package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.Inspeccion;
import com.becerra.alquilerventa.modelo.NivelCombustible;
import com.becerra.alquilerventa.modelo.ResultadoInspeccion;
import com.becerra.alquilerventa.modelo.TipoInspeccion;
import com.becerra.alquilerventa.util.Pagina;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public interface InspeccionDAO {

    List<Inspeccion> listar();
    List<Inspeccion> listar(Integer sucursalId);
    Pagina<Inspeccion> listarPaginado(String q, Integer tipoInspeccionId, Integer resultadoId,
                                      LocalDate desde, LocalDate hasta, Integer sucursalId,
                                      int pagina, int tamano);
    Inspeccion obtenerPorId(int id);
    void insertar(Inspeccion inspeccion);

    List<TipoInspeccion> listarTiposInspeccion();
    List<NivelCombustible> listarNivelesCombustible();
    List<ResultadoInspeccion> listarResultadosInspeccion();
    List<TrabajadorOpcion> listarTrabajadoresActivos();
    List<ReservaVehiculoOpcion> listarReservasVehiculosElegibles();
    List<ReservaVehiculoOpcion> listarReservasVehiculosElegibles(Integer sucursalId);

    TrabajadorContexto obtenerContextoTrabajador(int trabajadorId);
    List<InspeccionPendienteOpcion> buscarPendientes(String q, Integer sucursalId, int limite);
    InspeccionPendienteOpcion obtenerPendientePorClave(int reservaId, int vehiculoId, Integer sucursalId);

    record TrabajadorContexto(
            int trabajadorId,
            String codigoEmpleado,
            String nombreCompleto,
            String rol,
            int sucursalId,
            String nombreSucursal
    ) {}

    record InspeccionPendienteOpcion(
            String id,
            String texto,
            String detalle,
            int reservaId,
            int vehiculoId,
            String codigoReserva,
            String tipoReserva,
            String estadoReserva,
            String nombreCliente,
            String placa,
            String identificador,
            String vehiculoDesc,
            int kmActual,
            String estadoVehiculo,
            boolean tieneEntrega,
            Integer kmEntrega,
            String combustibleEntrega,
            String fechaEntrega,
            String fechaDevPrevista,
            boolean enRetraso,
            String sucursalNombre
    ) {}

    class TrabajadorOpcion {
        private final int trabajadorId;
        private final String codigoEmpleado;
        private final String nombreCompleto;
        private final String rol;
        private final String sucursal;

        public TrabajadorOpcion(int trabajadorId, String codigoEmpleado, String nombreCompleto, String rol, String sucursal) {
            this.trabajadorId = trabajadorId;
            this.codigoEmpleado = codigoEmpleado;
            this.nombreCompleto = nombreCompleto;
            this.rol = rol;
            this.sucursal = sucursal;
        }

        public int getTrabajadorId() { return trabajadorId; }
        public String getCodigoEmpleado() { return codigoEmpleado; }
        public String getNombreCompleto() { return nombreCompleto; }
        public String getRol() { return rol; }
        public String getSucursal() { return sucursal; }
    }

    class ReservaVehiculoOpcion {
        private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        private final int reservaId;
        private final int vehiculoId;
        private final String tipoReserva;
        private final String estadoReserva;
        private final String nombreCliente;
        private final String placa;
        private final String identificador;
        private final String vehiculoDesc;
        private final int kilometrajeActual;
        private final String estadoVehiculo;
        private final boolean tieneEntrega;
        private final Integer kmEntrega;
        private final String combustibleEntrega;
        private final LocalDateTime fechaEntrega;
        private final LocalDateTime fechaDevPrevista;
        private final boolean enRetraso;

        public ReservaVehiculoOpcion(int reservaId, int vehiculoId, String tipoReserva, String estadoReserva,
                                     String nombreCliente, String placa, String identificador, String vehiculoDesc,
                                     int kilometrajeActual, String estadoVehiculo,
                                     boolean tieneEntrega, Integer kmEntrega, String combustibleEntrega,
                                     LocalDateTime fechaEntrega, LocalDateTime fechaDevPrevista, boolean enRetraso) {
            this.reservaId = reservaId;
            this.vehiculoId = vehiculoId;
            this.tipoReserva = tipoReserva;
            this.estadoReserva = estadoReserva;
            this.nombreCliente = nombreCliente;
            this.placa = placa;
            this.identificador = identificador;
            this.vehiculoDesc = vehiculoDesc;
            this.kilometrajeActual = kilometrajeActual;
            this.estadoVehiculo = estadoVehiculo;
            this.tieneEntrega = tieneEntrega;
            this.kmEntrega = kmEntrega;
            this.combustibleEntrega = combustibleEntrega;
            this.fechaEntrega = fechaEntrega;
            this.fechaDevPrevista = fechaDevPrevista;
            this.enRetraso = enRetraso;
        }

        public String getClave() { return reservaId + ":" + vehiculoId; }
        public int getReservaId() { return reservaId; }
        public int getVehiculoId() { return vehiculoId; }
        public String getTipoReserva() { return tipoReserva; }
        public String getEstadoReserva() { return estadoReserva; }
        public String getNombreCliente() { return nombreCliente; }
        public String getPlaca() { return placa; }
        public String getIdentificador() { return identificador; }
        public String getVehiculoDesc() { return vehiculoDesc; }
        public int getKilometrajeActual() { return kilometrajeActual; }
        public String getEstadoVehiculo() { return estadoVehiculo; }
        public boolean isTieneEntrega() { return tieneEntrega; }
        public Integer getKmEntrega() { return kmEntrega; }
        public String getCombustibleEntrega() { return combustibleEntrega; }
        public String getFechaEntregaFormateada() { return fechaEntrega == null ? "" : fechaEntrega.format(FMT); }
        public String getFechaDevPrevistaFormateada() { return fechaDevPrevista == null ? "" : fechaDevPrevista.format(FMT); }
        public boolean isEnRetraso() { return enRetraso; }
    }
}
