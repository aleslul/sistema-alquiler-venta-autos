package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.ReporteDAO;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAOImpl implements ReporteDAO {

    @Override
    public ResumenGeneral obtenerResumenGeneral() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            long sucursales = contar(em, "SELECT COUNT(*) FROM dbo.Sucursal");
            long vehiculos = contar(em, "SELECT COUNT(*) FROM dbo.Vehiculo");
            long reservasAlquiler = contar(em, "SELECT COUNT(*) FROM dbo.Reserva_Alquiler");
            long reservasVenta = contar(em, "SELECT COUNT(*) FROM dbo.Reserva_Venta");
            long movimientos = contar(em, "SELECT COUNT(*) FROM dbo.Movimiento_Flota");

            Object sumaObj = em.createNativeQuery(
                    "SELECT COALESCE(SUM(Monto), 0) FROM dbo.Transaccion").getSingleResult();
            BigDecimal ingresos = sumaObj instanceof BigDecimal bd ? bd : new BigDecimal(sumaObj.toString());

            return new ResumenGeneral(
                    sucursales, vehiculos, reservasAlquiler, reservasVenta, ingresos, movimientos
            );
        } catch (Exception e) {
            throw new SQLException("Error al cargar resumen gerencial: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarIngresosPorSucursal() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery(
                    "SELECT s.Nombre, " +
                    "       e.Razon_Social, " +
                    "       COUNT(DISTINCT r.Reserva_ID) AS Total_Reservas, " +
                    "       COALESCE(SUM(t.Monto), 0) AS Total_Ingresos " +
                    "FROM dbo.Sucursal s " +
                    "INNER JOIN dbo.Empresa e ON e.Empresa_ID = s.Empresa_ID " +
                    "LEFT JOIN dbo.Reserva_Alquiler ra ON ra.Sucursal_Recogida_ID = s.Sucursal_ID " +
                    "LEFT JOIN dbo.Reserva_Venta rv ON rv.Sucursal_Entrega_ID = s.Sucursal_ID " +
                    "LEFT JOIN dbo.Reserva r ON r.Reserva_ID = COALESCE(ra.Reserva_ID, rv.Reserva_ID) " +
                    "LEFT JOIN dbo.Transaccion t ON t.Reserva_ID = r.Reserva_ID " +
                    "GROUP BY s.Sucursal_ID, s.Nombre, e.Razon_Social " +
                    "ORDER BY Total_Ingresos DESC, s.Nombre ASC").getResultList();
            return mapearFilas(filas, "reservas");
        } catch (Exception e) {
            throw new SQLException("Error al consultar ingresos por sucursal: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarAutosMasAlquilados() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery(
                    "SELECT TOP 10 v.Placa, " +
                    "       ma.Nombre + ' ' + mo.Nombre AS Vehiculo, " +
                    "       COUNT(dra.Detalle_Alquiler_ID) AS Veces_Alquilado, " +
                    "       COALESCE(SUM(dra.Subtotal_Vehiculo), 0) AS Subtotal " +
                    "FROM dbo.Detalle_Reserva_Alquiler dra " +
                    "INNER JOIN dbo.Vehiculo v ON v.Vehiculo_ID = dra.Vehiculo_ID " +
                    "INNER JOIN dbo.Modelo mo ON mo.Modelo_ID = v.Modelo_ID " +
                    "INNER JOIN dbo.Marca ma ON ma.Marca_ID = mo.Marca_ID " +
                    "GROUP BY v.Vehiculo_ID, v.Placa, ma.Nombre, mo.Nombre " +
                    "ORDER BY Veces_Alquilado DESC, Subtotal DESC").getResultList();
            return mapearFilas(filas, "alquileres");
        } catch (Exception e) {
            throw new SQLException("Error al consultar autos más alquilados: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarAutosMasVendidos() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery(
                    "SELECT TOP 10 v.Placa, " +
                    "       ma.Nombre + ' ' + mo.Nombre AS Vehiculo, " +
                    "       COUNT(rv.Reserva_ID) AS Total_Ventas, " +
                    "       COALESCE(SUM(rv.Precio_Acordado), 0) AS Monto_Ventas " +
                    "FROM dbo.Reserva_Venta rv " +
                    "INNER JOIN dbo.Reserva r ON r.Reserva_ID = rv.Reserva_ID " +
                    "INNER JOIN dbo.Estado_Reserva er ON er.Estado_Reserva_ID = r.Estado_Reserva_ID " +
                    "INNER JOIN dbo.Vehiculo v ON v.Vehiculo_ID = rv.Vehiculo_ID " +
                    "INNER JOIN dbo.Modelo mo ON mo.Modelo_ID = v.Modelo_ID " +
                    "INNER JOIN dbo.Marca ma ON ma.Marca_ID = mo.Marca_ID " +
                    "WHERE er.Nombre <> N'Cancelada' " +
                    "GROUP BY v.Vehiculo_ID, v.Placa, ma.Nombre, mo.Nombre " +
                    "ORDER BY Total_Ventas DESC, Monto_Ventas DESC").getResultList();
            return mapearFilas(filas, "ventas");
        } catch (Exception e) {
            throw new SQLException("Error al consultar autos más vendidos: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarAccesoriosMasUsados() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery(
                    "SELECT TOP 10 a.Nombre, " +
                    "       tc.Nombre AS Tipo_Cobro, " +
                    "       COALESCE(SUM(ra.Cantidad), 0) AS Unidades, " +
                    "       COALESCE(SUM(ra.Subtotal_Accesorio), 0) AS Total " +
                    "FROM dbo.Reserva_Accesorio ra " +
                    "INNER JOIN dbo.Accesorio a ON a.Accesorio_ID = ra.Accesorio_ID " +
                    "INNER JOIN dbo.Tipo_Cobro tc ON tc.Tipo_Cobro_ID = a.Tipo_Cobro_ID " +
                    "GROUP BY a.Accesorio_ID, a.Nombre, tc.Nombre " +
                    "ORDER BY Unidades DESC, Total DESC").getResultList();
            return mapearFilas(filas, "unidades");
        } catch (Exception e) {
            throw new SQLException("Error al consultar accesorios más usados: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarSegurosMasUsados() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery(
                    "SELECT TOP 10 s.Nombre, " +
                    "       'Límite ' + CAST(s.Limite_Kilometraje AS VARCHAR(20)) + ' km' AS Detalle, " +
                    "       COUNT(rs.Reserva_ID) AS Veces_Aplicado, " +
                    "       COALESCE(SUM(rs.Costo_Aplicado), 0) AS Total " +
                    "FROM dbo.Reserva_Seguro rs " +
                    "INNER JOIN dbo.Seguro s ON s.Seguro_ID = rs.Seguro_ID " +
                    "GROUP BY s.Seguro_ID, s.Nombre, s.Limite_Kilometraje " +
                    "ORDER BY Veces_Aplicado DESC, Total DESC").getResultList();
            return mapearFilas(filas, "reservas");
        } catch (Exception e) {
            throw new SQLException("Error al consultar seguros más usados: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarTrabajadoresMasOperaciones() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery(
                    "SELECT TOP 10 tr.Codigo_Empleado, " +
                    "       tr.Nombres + ' ' + tr.Apellidos AS Trabajador, " +
                    "       COUNT(t.Transaccion_ID) AS Operaciones, " +
                    "       COALESCE(SUM(t.Monto), 0) AS Monto_Gestionado " +
                    "FROM dbo.Transaccion t " +
                    "INNER JOIN dbo.Trabajador tr ON tr.Trabajador_ID = t.Trabajador_ID " +
                    "GROUP BY tr.Trabajador_ID, tr.Codigo_Empleado, tr.Nombres, tr.Apellidos " +
                    "ORDER BY Operaciones DESC, Monto_Gestionado DESC").getResultList();
            return mapearFilas(filas, "operaciones");
        } catch (Exception e) {
            throw new SQLException("Error al consultar trabajadores con más operaciones: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    private long contar(EntityManager em, String sql) {
        Object res = em.createNativeQuery(sql).getSingleResult();
        return res instanceof Number n ? n.longValue() : Long.parseLong(res.toString());
    }

    private List<FilaRanking> mapearFilas(List<Object[]> filas, String unidad) {
        List<FilaRanking> lista = new ArrayList<>();
        for (Object[] r : filas) {
            String etiqueta = r[0] != null ? r[0].toString() : "";
            String sub = r[1] != null ? r[1].toString() : "";
            long cant = r[2] instanceof Number n ? n.longValue() : 0L;
            BigDecimal monto = r[3] instanceof BigDecimal bd
                    ? bd
                    : (r[3] != null ? new BigDecimal(r[3].toString()) : BigDecimal.ZERO);
            lista.add(new FilaRanking(etiqueta, sub + " (" + unidad + ")", cant, monto));
        }
        return lista;
    }
}