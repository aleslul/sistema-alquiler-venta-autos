package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.EstadoPago;
import com.becerra.alquilerventa.modelo.GravedadIncidencia;
import com.becerra.alquilerventa.modelo.Incidencia;
import com.becerra.alquilerventa.modelo.IncidenciaEvidencia;
import com.becerra.alquilerventa.util.Pagina;

import java.math.BigDecimal;
import java.util.List;

public interface IncidenciaDAO {

    List<Incidencia> listar();
    Pagina<Incidencia> listarPaginado(String q, Integer gravedadId, Integer estadoPagoId, int pagina, int tamano);
    Incidencia obtenerPorId(int id);
    void insertar(Incidencia incidencia);
    void actualizar(Incidencia incidencia);
    void cambiarEstadoPago(int incidenciaId, int estadoPagoId);

    List<GravedadIncidencia> listarGravedades();
    List<EstadoPago> listarEstadosPago();
    List<DetalleAlquilerOpcion> listarDetallesAlquilerElegibles();

    List<IncidenciaEvidencia> listarEvidencias(int incidenciaId);
    IncidenciaEvidencia insertarEvidencia(IncidenciaEvidencia evidencia);
    String eliminarEvidencia(int incidenciaId, int evidenciaId);

    class DetalleAlquilerOpcion {
        private final int detalleAlquilerId;
        private final int reservaId;
        private final int vehiculoId;
        private final String estadoReserva;
        private final String nombreCliente;
        private final String placa;
        private final String identificador;
        private final String vehiculoDesc;
        private final BigDecimal subtotalVehiculo;

        public DetalleAlquilerOpcion(int detalleAlquilerId, int reservaId, int vehiculoId, String estadoReserva,
                                     String nombreCliente, String placa, String identificador, String vehiculoDesc,
                                     BigDecimal subtotalVehiculo) {
            this.detalleAlquilerId = detalleAlquilerId;
            this.reservaId = reservaId;
            this.vehiculoId = vehiculoId;
            this.estadoReserva = estadoReserva;
            this.nombreCliente = nombreCliente;
            this.placa = placa;
            this.identificador = identificador;
            this.vehiculoDesc = vehiculoDesc;
            this.subtotalVehiculo = subtotalVehiculo;
        }

        public int getDetalleAlquilerId() { return detalleAlquilerId; }
        public int getReservaId() { return reservaId; }
        public int getVehiculoId() { return vehiculoId; }
        public String getEstadoReserva() { return estadoReserva; }
        public String getNombreCliente() { return nombreCliente; }
        public String getPlaca() { return placa; }
        public String getIdentificador() { return identificador; }
        public String getVehiculoDesc() { return vehiculoDesc; }
        public BigDecimal getSubtotalVehiculo() { return subtotalVehiculo; }
    }
}
