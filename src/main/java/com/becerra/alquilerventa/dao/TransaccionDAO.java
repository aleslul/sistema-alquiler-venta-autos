package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.servicio.LiquidacionAlquilerCalculo;
import com.becerra.alquilerventa.util.Pagina;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface TransaccionDAO {

    record TransaccionFila(
            int transaccionId,
            String token,
            int reservaId,
            String reservaToken,
            String codigoReserva,
            String tipoReserva,
            String nombreCliente,
            String documentoCliente,
            String tipoTransaccion,
            BigDecimal monto,
            String fechaTexto,
            String estadoPago,
            String nombreTrabajador,
            boolean pendiente
    ) {}

    record ResumenCaja(
            BigDecimal totalRecaudado,
            BigDecimal totalPendiente,
            BigDecimal totalGarantiasDevueltas,
            long cantidadMovimientos
    ) {}

    record IncidenciaResumen(
            int incidenciaId,
            String identificadorVehiculo,
            String descripcion,
            String gravedad,
            BigDecimal costoPenalidad,
            String estadoPago,
            String evidenciaUrl
    ) {}

    record InspeccionResumen(
            int inspeccionId,
            String tipoInspeccion,
            String resultado,
            int kilometraje,
            String nivelCombustible,
            String fechaTexto,
            String observaciones,
            String identificadorVehiculo
    ) {}

    record ReservaOpcion(
            String id,
            String texto,
            String detalle
    ) {}

    record CatalogoItem(int id, String nombre) {}

    Pagina<TransaccionFila> listarPaginado(
            String q, String tipo, String estado, LocalDate desde, LocalDate hasta, int pagina, int tamano);

    ResumenCaja obtenerResumenCaja(
            String q, String tipo, String estado, LocalDate desde, LocalDate hasta);

    List<CatalogoItem> listarTiposTransaccion();
    List<CatalogoItem> listarEstadosPago();

    List<ReservaOpcion> buscarReservas(String q, int limite);
    ReservaOpcion obtenerReservaOpcionPorId(int reservaId);

    void registrarManual(int reservaId, int tipoTransaccionId, int estadoPagoId, BigDecimal monto, int trabajadorId);
    void marcarComoPagada(int transaccionId, int trabajadorId);

    List<IncidenciaResumen> listarIncidenciasPorReserva(int reservaId);
    List<InspeccionResumen> listarInspeccionesPorReserva(int reservaId);
    boolean tieneInspeccionAprobada(int reservaId, String tipoInspeccion);
    boolean tieneInspeccionRegistrada(int reservaId, String tipoInspeccion);

    LiquidacionAlquilerCalculo liquidarAlquiler(
            int reservaId,
            LocalDateTime fechaDevolucionReal,
            BigDecimal cargoAdicional,
            boolean cobrarSaldoAhora,
            boolean enviarAMantenimiento,
            String observacionesCierre,
            int trabajadorId);
}
