package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.ReporteDAO;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReporteDAOImpl implements ReporteDAO {

    @Override
    public ResumenGeneral obtenerResumenGeneral() {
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
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public MetricasDashboard obtenerMetricasDashboard() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            long totalSucursales = contar(em, "SELECT COUNT(*) FROM dbo.Sucursal");
            long flotaTotal = contar(em, "SELECT COUNT(*) FROM dbo.Vehiculo");
            long flotaDisponible = 0;
            long flotaAlquilada = 0;
            long flotaReservada = 0;
            long flotaMantenimiento = 0;
            long flotaVendida = 0;

            List<Object[]> porEstado = em.createNativeQuery("""
                    SELECT ev.Nombre, COUNT(*)
                    FROM dbo.Vehiculo v
                    INNER JOIN dbo.Estado_Vehiculo ev ON ev.Estado_Vehiculo_ID = v.Estado_Vehiculo_ID
                    GROUP BY ev.Nombre
                    """).getResultList();
            for (Object[] r : porEstado) {
                String est = r[0] == null ? "" : r[0].toString().trim().toLowerCase(Locale.ROOT);
                long c = r[1] instanceof Number n ? n.longValue() : 0L;
                if (est.equals("disponible")) flotaDisponible += c;
                else if (est.equals("alquilado")) flotaAlquilada += c;
                else if (est.equals("reservado")) flotaReservada += c;
                else if (est.equals("vendido")) flotaVendida += c;
                else if (est.contains("mantenimiento") || est.contains("revisi")) flotaMantenimiento += c;
            }

            long flotaAlqMod = contar(em, "SELECT COUNT(*) FROM dbo.Vehiculo WHERE Modalidad = N'Alquiler'");
            long flotaVenMod = contar(em, "SELECT COUNT(*) FROM dbo.Vehiculo WHERE Modalidad = N'Venta'");

            long alqActivas = contar(em, """
                    SELECT COUNT(*)
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Estado_Reserva er ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    WHERE r.Tipo_Reserva = N'Alquiler'
                      AND er.Nombre IN (N'Confirmada', N'En curso')
                    """);
            long venActivas = contar(em, """
                    SELECT COUNT(*)
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Estado_Reserva er ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    WHERE r.Tipo_Reserva = N'Venta'
                      AND er.Nombre IN (N'Confirmada', N'Pendiente')
                    """);
            long clientesActivos = contar(em, """
                    SELECT COUNT(*)
                    FROM dbo.Cliente c
                    INNER JOIN dbo.Persona p ON p.Persona_ID = c.Cliente_ID
                    INNER JOIN dbo.Estado_Usuario eu ON eu.Estado_Usuario_ID = p.Estado_Usuario_ID
                    WHERE eu.Nombre = N'Activo'
                    """);
            long incidenciasPendientes = contar(em, """
                    SELECT COUNT(*)
                    FROM dbo.Incidencia i
                    INNER JOIN dbo.Estado_Pago ep ON ep.Estado_Pago_ID = i.Estado_Pago_ID
                    WHERE ep.Nombre = N'Pendiente'
                    """);

            BigDecimal ingresosTotales = decimal(em.createNativeQuery(
                    "SELECT COALESCE(SUM(Monto), 0) FROM dbo.Transaccion").getSingleResult());
            LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
            BigDecimal ingresosMes = decimal(em.createNativeQuery(
                    "SELECT COALESCE(SUM(Monto), 0) FROM dbo.Transaccion WHERE Fecha >= :inicio")
                    .setParameter("inicio", Timestamp.valueOf(inicioMes.atStartOfDay()))
                    .getSingleResult());

            return new MetricasDashboard(
                    flotaTotal, flotaDisponible, flotaAlquilada, flotaReservada, flotaMantenimiento, flotaVendida,
                    flotaAlqMod, flotaVenMod, alqActivas, venActivas, clientesActivos, incidenciasPendientes,
                    totalSucursales, ingresosTotales, ingresosMes
            );
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<EstadoFlotaItem> listarFlotaPorEstado() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery("""
                    SELECT ev.Nombre, COUNT(v.Vehiculo_ID) AS Total
                    FROM dbo.Estado_Vehiculo ev
                    LEFT JOIN dbo.Vehiculo v ON v.Estado_Vehiculo_ID = ev.Estado_Vehiculo_ID
                    GROUP BY ev.Estado_Vehiculo_ID, ev.Nombre
                    ORDER BY Total DESC, ev.Nombre ASC
                    """).getResultList();
            List<EstadoFlotaItem> lista = new ArrayList<>();
            for (Object[] r : filas) {
                long cant = r[1] instanceof Number n ? n.longValue() : 0L;
                if (cant > 0) {
                    lista.add(new EstadoFlotaItem(r[0] != null ? r[0].toString() : "Otro", cant));
                }
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<SerieMensual> listarIngresosUltimos6Meses() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            YearMonth actual = YearMonth.now();
            YearMonth inicio = actual.minusMonths(5);
            DateTimeFormatter fmtMes = DateTimeFormatter.ofPattern("MMM yy", new Locale("es", "PE"));

            Map<YearMonth, BigDecimal[]> mapa = new LinkedHashMap<>();
            for (int i = 0; i < 6; i++) {
                mapa.put(inicio.plusMonths(i), new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            }

            List<Object[]> filas = em.createNativeQuery("""
                    SELECT YEAR(t.Fecha) AS Anio,
                           MONTH(t.Fecha) AS Mes,
                           r.Tipo_Reserva,
                           COALESCE(SUM(t.Monto), 0) AS Total
                    FROM dbo.Transaccion t
                    INNER JOIN dbo.Reserva r ON r.Reserva_ID = t.Reserva_ID
                    WHERE t.Fecha >= :desde
                    GROUP BY YEAR(t.Fecha), MONTH(t.Fecha), r.Tipo_Reserva
                    ORDER BY Anio ASC, Mes ASC
                    """)
                    .setParameter("desde", Timestamp.valueOf(inicio.atDay(1).atStartOfDay()))
                    .getResultList();

            for (Object[] r : filas) {
                int anio = ((Number) r[0]).intValue();
                int mes = ((Number) r[1]).intValue();
                String tipo = r[2] == null ? "" : r[2].toString();
                BigDecimal monto = decimal(r[3]);
                BigDecimal[] par = mapa.get(YearMonth.of(anio, mes));
                if (par != null) {
                    if ("Venta".equalsIgnoreCase(tipo)) {
                        par[1] = par[1].add(monto);
                    } else {
                        par[0] = par[0].add(monto);
                    }
                }
            }

            List<SerieMensual> resultado = new ArrayList<>(6);
            for (Map.Entry<YearMonth, BigDecimal[]> e : mapa.entrySet()) {
                String etiq = e.getKey().format(fmtMes);
                if (!etiq.isEmpty()) {
                    etiq = Character.toUpperCase(etiq.charAt(0)) + etiq.substring(1);
                }
                resultado.add(new SerieMensual(etiq, e.getValue()[0], e.getValue()[1]));
            }
            return resultado;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ReservaReciente> listarReservasRecientes(int limite) {
        int lim = Math.max(1, Math.min(limite, 20));
        EntityManager em = JPAUtil.getEntityManager();
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            List<Object[]> filas = em.createNativeQuery("""
                    SELECT TOP (:lim)
                           r.Reserva_ID,
                           r.Fecha_Creacion,
                           r.Tipo_Reserva,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social, 'Cliente') AS Cliente,
                           er.Nombre AS Estado,
                           r.Monto_Total
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Estado_Reserva er ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    LEFT JOIN dbo.Cliente_Natural cn  ON cn.Cliente_ID = r.Cliente_ID
                    LEFT JOIN dbo.Cliente_Juridico cj ON cj.Cliente_ID = r.Cliente_ID
                    ORDER BY r.Fecha_Creacion DESC, r.Reserva_ID DESC
                    """)
                    .setParameter("lim", lim)
                    .getResultList();

            List<ReservaReciente> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                int id = ((Number) r[0]).intValue();
                LocalDateTime fecha = aFechaHora(r[1]);
                String tipo = r[2] != null ? r[2].toString() : "Alquiler";
                boolean esVenta = "Venta".equalsIgnoreCase(tipo);
                String codigo = esVenta
                        ? CodigoFormato.reservaVenta(id, fecha)
                        : CodigoFormato.reservaAlquiler(id, fecha);
                String token = IdCodec.encode(
                        esVenta ? IdCodec.ENTIDAD_RESERVA_VENTA : IdCodec.ENTIDAD_RESERVA_ALQUILER, id);
                String cliente = r[3] != null ? r[3].toString() : "—";
                String estado = r[4] != null ? r[4].toString() : "—";
                BigDecimal monto = decimal(r[5]);
                lista.add(new ReservaReciente(
                        codigo, token, tipo, cliente,
                        fecha != null ? fecha.format(fmt) : "—", estado, monto
                ));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarIngresosPorSucursal() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // Unifica alquileres (Sucursal_Recogida_ID) y ventas (Sucursal_Entrega_ID) con UNION ALL
            // para evitar producto cartesiano (doble conteo) y pérdida de ventas por COALESCE.
            String sql = """
                    SELECT s.Nombre,
                           e.Razon_Social,
                           COUNT(DISTINCT rs.Reserva_ID) AS Total_Reservas,
                           COALESCE(SUM(t.Monto), 0) AS Total_Ingresos
                    FROM dbo.Sucursal s
                    INNER JOIN dbo.Empresa e ON e.Empresa_ID = s.Empresa_ID
                    LEFT JOIN (
                        SELECT ra.Sucursal_Recogida_ID AS Sucursal_ID, ra.Reserva_ID
                        FROM dbo.Reserva_Alquiler ra
                        UNION ALL
                        SELECT rv.Sucursal_Entrega_ID AS Sucursal_ID, rv.Reserva_ID
                        FROM dbo.Reserva_Venta rv
                    ) rs ON rs.Sucursal_ID = s.Sucursal_ID
                    LEFT JOIN dbo.Transaccion t ON t.Reserva_ID = rs.Reserva_ID
                    GROUP BY s.Sucursal_ID, s.Nombre, e.Razon_Social
                    ORDER BY Total_Ingresos DESC, s.Nombre ASC
                    """;
            List<Object[]> filas = em.createNativeQuery(sql).getResultList();
            return mapearFilas(filas, "reservas");
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarAutosMasAlquilados() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT TOP 10 %s AS Identificador,
                           ma.Nombre + ' ' + mo.Nombre + ' (' + CAST(v.Anio AS VARCHAR(4)) + ')' AS Vehiculo,
                           COUNT(dra.Detalle_Alquiler_ID) AS Veces_Alquilado,
                           COALESCE(SUM(dra.Subtotal_Vehiculo), 0) AS Subtotal
                    FROM dbo.Detalle_Reserva_Alquiler dra
                    INNER JOIN dbo.Vehiculo v ON v.Vehiculo_ID = dra.Vehiculo_ID
                    INNER JOIN dbo.Modelo mo  ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma   ON ma.Marca_ID = mo.Marca_ID
                    GROUP BY v.Vehiculo_ID, v.Placa, v.Identificador, ma.Nombre, mo.Nombre, v.Anio
                    ORDER BY Veces_Alquilado DESC, Subtotal DESC
                    """.formatted(VehiculoIdentificador.SQL_COLUMNA_INTERNA);
            List<Object[]> filas = em.createNativeQuery(sql).getResultList();
            return mapearFilas(filas, "alquileres");
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarAutosMasVendidos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT TOP 10 %s AS Identificador,
                           ma.Nombre + ' ' + mo.Nombre + ' (' + CAST(v.Anio AS VARCHAR(4)) + ')' AS Vehiculo,
                           COUNT(rv.Reserva_ID) AS Total_Ventas,
                           COALESCE(SUM(rv.Precio_Acordado), 0) AS Monto_Ventas
                    FROM dbo.Reserva_Venta rv
                    INNER JOIN dbo.Reserva r         ON r.Reserva_ID = rv.Reserva_ID
                    INNER JOIN dbo.Estado_Reserva er ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    INNER JOIN dbo.Vehiculo v        ON v.Vehiculo_ID = rv.Vehiculo_ID
                    INNER JOIN dbo.Modelo mo         ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma          ON ma.Marca_ID = mo.Marca_ID
                    WHERE er.Nombre <> N'Cancelada'
                    GROUP BY v.Vehiculo_ID, v.Placa, v.Identificador, ma.Nombre, mo.Nombre, v.Anio
                    ORDER BY Total_Ventas DESC, Monto_Ventas DESC
                    """.formatted(VehiculoIdentificador.SQL_COLUMNA_INTERNA);
            List<Object[]> filas = em.createNativeQuery(sql).getResultList();
            return mapearFilas(filas, "ventas");
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarAccesoriosMasUsados() {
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
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarSegurosMasUsados() {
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
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FilaRanking> listarTrabajadoresMasOperaciones() {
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
        } finally {
            em.close();
        }
    }

    private long contar(EntityManager em, String sql) {
        Object res = em.createNativeQuery(sql).getSingleResult();
        return res instanceof Number n ? n.longValue() : Long.parseLong(res.toString());
    }

    private BigDecimal decimal(Object obj) {
        if (obj == null) return BigDecimal.ZERO;
        return obj instanceof BigDecimal bd ? bd : new BigDecimal(obj.toString());
    }

    private LocalDateTime aFechaHora(Object obj) {
        if (obj == null) return null;
        if (obj instanceof LocalDateTime ldt) return ldt;
        if (obj instanceof Timestamp ts) return ts.toLocalDateTime();
        return null;
    }

    private List<FilaRanking> mapearFilas(List<Object[]> filas, String unidad) {
        List<FilaRanking> lista = new ArrayList<>();
        for (Object[] r : filas) {
            String etiqueta = VehiculoIdentificador.mostrar(r[0] != null ? r[0].toString() : null);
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
