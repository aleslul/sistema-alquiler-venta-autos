package com.becerra.alquilerventa.dao;

import java.math.BigDecimal;
import java.util.List;

public interface ReporteDAO {

    record ResumenGeneral(
            long totalSucursales,
            long totalVehiculos,
            long totalReservasAlquiler,
            long totalReservasVenta,
            BigDecimal ingresosTotales,
            long totalMovimientos
    ) {}

    record FilaRanking(
            String etiqueta,
            String subtitulo,
            long cantidad,
            BigDecimal monto
    ) {}

    record MetricasDashboard(
            long flotaTotal,
            long flotaDisponible,
            long flotaAlquilada,
            long flotaReservada,
            long flotaMantenimiento,
            long flotaVendida,
            long flotaAlquilerModalidad,
            long flotaVentaModalidad,
            long reservasAlquilerActivas,
            long reservasVentaActivas,
            long clientesActivos,
            long incidenciasPendientes,
            long totalSucursales,
            BigDecimal ingresosTotales,
            BigDecimal ingresosMesActual
    ) {}

    record SerieMensual(
            String mes,
            BigDecimal montoAlquiler,
            BigDecimal montoVenta
    ) {}

    record EstadoFlotaItem(
            String estado,
            long cantidad
    ) {}

    record ReservaReciente(
            String codigo,
            String token,
            String tipo,
            String cliente,
            String fecha,
            String estado,
            BigDecimal monto
    ) {}

    ResumenGeneral obtenerResumenGeneral();
    MetricasDashboard obtenerMetricasDashboard();
    List<EstadoFlotaItem> listarFlotaPorEstado();
    List<SerieMensual> listarIngresosUltimos6Meses();
    List<ReservaReciente> listarReservasRecientes(int limite);
    List<FilaRanking> listarIngresosPorSucursal();
    List<FilaRanking> listarAutosMasAlquilados();
    List<FilaRanking> listarAutosMasVendidos();
    List<FilaRanking> listarAccesoriosMasUsados();
    List<FilaRanking> listarSegurosMasUsados();
    List<FilaRanking> listarTrabajadoresMasOperaciones();
}
