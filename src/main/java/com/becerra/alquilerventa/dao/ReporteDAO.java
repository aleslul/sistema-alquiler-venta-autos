package com.becerra.alquilerventa.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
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

    ResumenGeneral obtenerResumenGeneral() throws SQLException;
    List<FilaRanking> listarIngresosPorSucursal() throws SQLException;
    List<FilaRanking> listarAutosMasAlquilados() throws SQLException;
    List<FilaRanking> listarAutosMasVendidos() throws SQLException;
    List<FilaRanking> listarAccesoriosMasUsados() throws SQLException;
    List<FilaRanking> listarSegurosMasUsados() throws SQLException;
    List<FilaRanking> listarTrabajadoresMasOperaciones() throws SQLException;
}