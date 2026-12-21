package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.TransaccionDAO;
import com.becerra.alquilerventa.servicio.LiquidacionAlquilerCalculo;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.IntegracionModulos;
import com.becerra.alquilerventa.util.Pagina;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TransaccionDAOImpl implements TransaccionDAO {

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    @SuppressWarnings("unchecked")
    public Pagina<TransaccionFila> listarPaginado(
            String q, String tipo, String estado, LocalDate desde, LocalDate hasta, int pagina, int tamano) {
        int tam = Math.max(1, tamano);
        int pag = Math.max(1, pagina);

        String joins = """
                FROM dbo.Transaccion t
                INNER JOIN dbo.Tipo_Transaccion tt ON tt.Tipo_Transaccion_ID = t.Tipo_Transaccion_ID
                INNER JOIN dbo.Estado_Pago ep      ON ep.Estado_Pago_ID = t.Estado_Pago_ID
                INNER JOIN dbo.Reserva r           ON r.Reserva_ID = t.Reserva_ID
                INNER JOIN dbo.Persona p           ON p.Persona_ID = r.Cliente_ID
                LEFT JOIN dbo.Cliente_Natural cn   ON cn.Cliente_ID = r.Cliente_ID
                LEFT JOIN dbo.Cliente_Juridico cj  ON cj.Cliente_ID = r.Cliente_ID
                LEFT JOIN dbo.Trabajador tr        ON tr.Trabajador_ID = t.Trabajador_ID
                """;
        String where = construirWhere(q, tipo, estado, desde, hasta);

        EntityManager em = JPAUtil.getEntityManager();
        try {
            Query countQ = em.createNativeQuery("SELECT COUNT(*) " + joins + where);
            aplicarFiltros(countQ, q, tipo, estado, desde, hasta);
            long total = ((Number) countQ.getSingleResult()).longValue();

            int totalPags = total <= 0 ? 1 : (int) Math.ceil((double) total / tam);
            if (pag > totalPags) pag = totalPags;
            int offset = (pag - 1) * tam;

            String sql = """
                    SELECT t.Transaccion_ID,
                           t.Reserva_ID,
                           r.Fecha_Creacion,
                           r.Tipo_Reserva,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Nombre_Cliente,
                           p.Numero_Documento,
                           tt.Nombre AS Tipo_Transaccion,
                           t.Monto,
                           t.Fecha,
                           ep.Nombre AS Estado_Pago,
                           ISNULL(tr.Nombres + ' ' + tr.Apellidos, '—') AS Trabajador
                    """ + joins + where + """
                    ORDER BY t.Fecha DESC, t.Transaccion_ID DESC
                    OFFSET :offset ROWS FETCH NEXT :tamano ROWS ONLY
                    """;

            Query dataQ = em.createNativeQuery(sql);
            aplicarFiltros(dataQ, q, tipo, estado, desde, hasta);
            dataQ.setParameter("offset", offset);
            dataQ.setParameter("tamano", tam);

            List<Object[]> filas = dataQ.getResultList();
            List<TransaccionFila> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                int txId = entero(r[0]);
                int resId = entero(r[1]);
                LocalDateTime fechaCreacionRes = fechaHora(r[2]);
                String tipoRes = str(r[3]);
                boolean esVenta = "Venta".equalsIgnoreCase(tipoRes);
                String codigoRes = esVenta
                        ? CodigoFormato.reservaVenta(resId, fechaCreacionRes)
                        : CodigoFormato.reservaAlquiler(resId, fechaCreacionRes);
                String reservaTok = IdCodec.encode(
                        esVenta ? IdCodec.ENTIDAD_RESERVA_VENTA : IdCodec.ENTIDAD_RESERVA_ALQUILER, resId);
                LocalDateTime fechaTx = fechaHora(r[8]);
                String estPago = str(r[9]);

                lista.add(new TransaccionFila(
                        txId,
                        IdCodec.encode("transaccion", txId),
                        resId,
                        reservaTok,
                        codigoRes,
                        tipoRes,
                        str(r[4]),
                        str(r[5]),
                        str(r[6]),
                        decimal(r[7]),
                        fechaTx != null ? fechaTx.format(FMT_FECHA) : "—",
                        estPago,
                        str(r[10]),
                        IntegracionModulos.ESTADO_PAGO_PENDIENTE.equalsIgnoreCase(estPago)
                ));
            }
            return Pagina.of(lista, pag, tam, total);
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public ResumenCaja obtenerResumenCaja(String q, String tipo, String estado, LocalDate desde, LocalDate hasta) {
        String joins = """
                FROM dbo.Transaccion t
                INNER JOIN dbo.Tipo_Transaccion tt ON tt.Tipo_Transaccion_ID = t.Tipo_Transaccion_ID
                INNER JOIN dbo.Estado_Pago ep      ON ep.Estado_Pago_ID = t.Estado_Pago_ID
                INNER JOIN dbo.Reserva r           ON r.Reserva_ID = t.Reserva_ID
                INNER JOIN dbo.Persona p           ON p.Persona_ID = r.Cliente_ID
                LEFT JOIN dbo.Cliente_Natural cn   ON cn.Cliente_ID = r.Cliente_ID
                LEFT JOIN dbo.Cliente_Juridico cj  ON cj.Cliente_ID = r.Cliente_ID
                LEFT JOIN dbo.Trabajador tr        ON tr.Trabajador_ID = t.Trabajador_ID
                """;
        String where = construirWhere(q, tipo, estado, desde, hasta);

        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT
                        ISNULL(SUM(CASE
                            WHEN ep.Nombre IN (:pag1, :pag2)
                             AND tt.Nombre NOT IN (:devGar, :aplDep)
                            THEN t.Monto ELSE 0 END), 0) AS Total_Recaudado,
                        ISNULL(SUM(CASE
                            WHEN ep.Nombre = :pend
                            THEN t.Monto ELSE 0 END), 0) AS Total_Pendiente,
                        ISNULL(SUM(CASE
                            WHEN tt.Nombre = :devGar AND ep.Nombre IN (:pag1, :pag2)
                            THEN t.Monto ELSE 0 END), 0) AS Total_Devuelto,
                        COUNT(*) AS Cantidad
                    """ + joins + where;

            Query qry = em.createNativeQuery(sql);
            aplicarFiltros(qry, q, tipo, estado, desde, hasta);
            qry.setParameter("pag1", IntegracionModulos.ESTADO_PAGO_PAGADO_PRIMARIO);
            qry.setParameter("pag2", IntegracionModulos.ESTADO_PAGO_PAGADO_ALT);
            qry.setParameter("pend", IntegracionModulos.ESTADO_PAGO_PENDIENTE);
            qry.setParameter("devGar", IntegracionModulos.TIPO_TX_DEVOLUCION_GARANTIA);
            qry.setParameter("aplDep", IntegracionModulos.TIPO_TX_APLICACION_DEPOSITO);

            Object[] r = (Object[]) qry.getSingleResult();
            return new ResumenCaja(
                    decimal(r[0]),
                    decimal(r[1]),
                    decimal(r[2]),
                    ((Number) r[3]).longValue()
            );
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<CatalogoItem> listarTiposTransaccion() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery(
                    "SELECT Tipo_Transaccion_ID, Nombre FROM dbo.Tipo_Transaccion ORDER BY Nombre").getResultList();
            List<CatalogoItem> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                lista.add(new CatalogoItem(entero(r[0]), str(r[1])));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<CatalogoItem> listarEstadosPago() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery(
                    "SELECT Estado_Pago_ID, Nombre FROM dbo.Estado_Pago ORDER BY Nombre").getResultList();
            List<CatalogoItem> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                lista.add(new CatalogoItem(entero(r[0]), str(r[1])));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ReservaOpcion> buscarReservas(String q, int limite) {
        String termino = q == null ? "" : q.trim();
        if (termino.length() < 2) return List.of();
        int max = Math.max(1, Math.min(limite, 15));

        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT r.Reserva_ID,
                           r.Fecha_Creacion,
                           r.Tipo_Reserva,
                           er.Nombre AS Estado,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Cliente,
                           p.Numero_Documento,
                           r.Monto_Total
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Estado_Reserva er  ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    INNER JOIN dbo.Persona p          ON p.Persona_ID = r.Cliente_ID
                    LEFT JOIN dbo.Cliente_Natural cn  ON cn.Cliente_ID = r.Cliente_ID
                    LEFT JOIN dbo.Cliente_Juridico cj ON cj.Cliente_ID = r.Cliente_ID
                    WHERE (
                            COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) LIKE :q
                         OR p.Numero_Documento LIKE :q
                         OR CONCAT(CASE WHEN r.Tipo_Reserva = 'Venta' THEN 'RV-' ELSE 'RA-' END,
                                   YEAR(r.Fecha_Creacion), '-',
                                   RIGHT('000000' + CAST(r.Reserva_ID AS VARCHAR(10)), 6)) LIKE :q
                    )
                    ORDER BY r.Fecha_Creacion DESC
                    OFFSET 0 ROWS FETCH NEXT :limite ROWS ONLY
                    """;
            List<Object[]> filas = em.createNativeQuery(sql)
                    .setParameter("q", "%" + termino + "%")
                    .setParameter("limite", max)
                    .getResultList();

            List<ReservaOpcion> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                lista.add(mapearReservaOpcion(r));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public ReservaOpcion obtenerReservaOpcionPorId(int reservaId) {
        if (reservaId <= 0) return null;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT r.Reserva_ID,
                           r.Fecha_Creacion,
                           r.Tipo_Reserva,
                           er.Nombre AS Estado,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Cliente,
                           p.Numero_Documento,
                           r.Monto_Total
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Estado_Reserva er  ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    INNER JOIN dbo.Persona p          ON p.Persona_ID = r.Cliente_ID
                    LEFT JOIN dbo.Cliente_Natural cn  ON cn.Cliente_ID = r.Cliente_ID
                    LEFT JOIN dbo.Cliente_Juridico cj ON cj.Cliente_ID = r.Cliente_ID
                    WHERE r.Reserva_ID = :id
                    """;
            List<Object[]> filas = em.createNativeQuery(sql).setParameter("id", reservaId).getResultList();
            return filas.isEmpty() ? null : mapearReservaOpcion(filas.get(0));
        } finally {
            em.close();
        }
    }

    @Override
    public void registrarManual(int reservaId, int tipoTransaccionId, int estadoPagoId, BigDecimal monto, int trabajadorId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createNativeQuery("""
                    INSERT INTO dbo.Transaccion (Reserva_ID, Trabajador_ID, Tipo_Transaccion_ID, Estado_Pago_ID, Monto, Fecha)
                    VALUES (:resId, :trabId, :tipoId, :estId, :monto, GETDATE())
                    """)
                    .setParameter("resId", reservaId)
                    .setParameter("trabId", trabajadorId)
                    .setParameter("tipoId", tipoTransaccionId)
                    .setParameter("estId", estadoPagoId)
                    .setParameter("monto", monto)
                    .executeUpdate();
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void marcarComoPagada(int transaccionId, int trabajadorId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Integer estadoPagadoId = obtenerEstadoPagoPagado(em);
            if (estadoPagadoId == null) {
                throw new IllegalStateException("No existe un estado de pago pagado/cancelado en el catálogo.");
            }

            List<?> resIds = em.createNativeQuery("SELECT Reserva_ID FROM dbo.Transaccion WHERE Transaccion_ID = :id")
                    .setParameter("id", transaccionId)
                    .getResultList();
            if (resIds.isEmpty()) {
                throw new IllegalArgumentException("La transacción indicada no existe.");
            }
            int reservaId = entero(resIds.get(0));

            em.createNativeQuery("""
                    UPDATE dbo.Transaccion
                    SET Estado_Pago_ID = :estPagado,
                        Trabajador_ID = :trabId,
                        Fecha = GETDATE()
                    WHERE Transaccion_ID = :id
                    """)
                    .setParameter("estPagado", estadoPagadoId)
                    .setParameter("trabId", trabajadorId)
                    .setParameter("id", transaccionId)
                    .executeUpdate();

            // Si ya no quedan transacciones pendientes en esta reserva, marcar sus incidencias como pagadas
            Number pendientes = (Number) em.createNativeQuery("""
                    SELECT COUNT(*)
                    FROM dbo.Transaccion t
                    INNER JOIN dbo.Estado_Pago ep ON ep.Estado_Pago_ID = t.Estado_Pago_ID
                    WHERE t.Reserva_ID = :resId AND ep.Nombre = :pend
                    """)
                    .setParameter("resId", reservaId)
                    .setParameter("pend", IntegracionModulos.ESTADO_PAGO_PENDIENTE)
                    .getSingleResult();

            if (pendientes.intValue() == 0) {
                em.createNativeQuery("""
                        UPDATE i
                        SET i.Estado_Pago_ID = :estPagado
                        FROM dbo.Incidencia i
                        INNER JOIN dbo.Detalle_Reserva_Alquiler d ON d.Detalle_Alquiler_ID = i.Detalle_Alquiler_ID
                        WHERE d.Reserva_ID = :resId
                        """)
                        .setParameter("estPagado", estadoPagadoId)
                        .setParameter("resId", reservaId)
                        .executeUpdate();
            }

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<IncidenciaResumen> listarIncidenciasPorReserva(int reservaId) {
        EntityManager em = JPAUtil.getEntityManager();
        String colId = VehiculoIdentificador.SQL_COLUMNA;
        try {
            String sql = """
                    SELECT i.Incidencia_ID,
                           %s AS Identificador,
                           i.Descripcion,
                           g.Nombre AS Gravedad,
                           i.Costo_Penalidad,
                           ep.Nombre AS Estado_Pago,
                           i.Evidencia_URL
                    FROM dbo.Incidencia i
                    INNER JOIN dbo.Detalle_Reserva_Alquiler d ON d.Detalle_Alquiler_ID = i.Detalle_Alquiler_ID
                    INNER JOIN dbo.Vehiculo v                 ON v.Vehiculo_ID = d.Vehiculo_ID
                    INNER JOIN dbo.Gravedad_Incidencia g      ON g.Gravedad_Incidencia_ID = i.Gravedad_ID
                    INNER JOIN dbo.Estado_Pago ep             ON ep.Estado_Pago_ID = i.Estado_Pago_ID
                    WHERE d.Reserva_ID = :resId
                    ORDER BY i.Incidencia_ID ASC
                    """.formatted(colId);
            List<Object[]> filas = em.createNativeQuery(sql).setParameter("resId", reservaId).getResultList();
            List<IncidenciaResumen> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                lista.add(new IncidenciaResumen(
                        entero(r[0]),
                        VehiculoIdentificador.mostrar(str(r[1])),
                        str(r[2]),
                        str(r[3]),
                        decimal(r[4]),
                        str(r[5]),
                        str(r[6])
                ));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<InspeccionResumen> listarInspeccionesPorReserva(int reservaId) {
        EntityManager em = JPAUtil.getEntityManager();
        String colId = VehiculoIdentificador.SQL_COLUMNA;
        try {
            String sql = """
                    SELECT ins.Inspeccion_ID,
                           ti.Nombre AS Tipo_Inspeccion,
                           ri.Nombre AS Resultado,
                           ins.Kilometraje,
                           nc.Nombre AS Combustible,
                           ins.Fecha_Hora,
                           ins.Observaciones,
                           %s AS Identificador
                    FROM dbo.Inspeccion ins
                    INNER JOIN dbo.Tipo_Inspeccion ti      ON ti.Tipo_Inspeccion_ID = ins.Tipo_Inspeccion_ID
                    INNER JOIN dbo.Resultado_Inspeccion ri ON ri.Resultado_Inspeccion_ID = ins.Resultado_Inspeccion_ID
                    INNER JOIN dbo.Nivel_Combustible nc    ON nc.Nivel_Combustible_ID = ins.Nivel_Combustible_ID
                    INNER JOIN dbo.Vehiculo v              ON v.Vehiculo_ID = ins.Vehiculo_ID
                    WHERE ins.Reserva_ID = :resId
                    ORDER BY ins.Fecha_Hora DESC
                    """.formatted(colId);
            List<Object[]> filas = em.createNativeQuery(sql).setParameter("resId", reservaId).getResultList();
            List<InspeccionResumen> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                LocalDateTime fh = fechaHora(r[5]);
                lista.add(new InspeccionResumen(
                        entero(r[0]),
                        str(r[1]),
                        str(r[2]),
                        entero(r[3]),
                        str(r[4]),
                        fh != null ? fh.format(FMT_FECHA) : "—",
                        str(r[6]),
                        VehiculoIdentificador.mostrar(str(r[7]))
                ));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean tieneInspeccionAprobada(int reservaId, String tipoInspeccion) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Number n = (Number) em.createNativeQuery("""
                    SELECT COUNT(*)
                    FROM dbo.Inspeccion ins
                    INNER JOIN dbo.Tipo_Inspeccion ti      ON ti.Tipo_Inspeccion_ID = ins.Tipo_Inspeccion_ID
                    INNER JOIN dbo.Resultado_Inspeccion ri ON ri.Resultado_Inspeccion_ID = ins.Resultado_Inspeccion_ID
                    WHERE ins.Reserva_ID = :resId
                      AND ti.Nombre = :tipo
                      AND ri.Nombre = :res
                    """)
                    .setParameter("resId", reservaId)
                    .setParameter("tipo", tipoInspeccion)
                    .setParameter("res", IntegracionModulos.RESULTADO_INSPECCION_APROBADA)
                    .getSingleResult();
            return n.intValue() > 0;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean tieneInspeccionRegistrada(int reservaId, String tipoInspeccion) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Number n = (Number) em.createNativeQuery("""
                    SELECT COUNT(*)
                    FROM dbo.Inspeccion ins
                    INNER JOIN dbo.Tipo_Inspeccion ti ON ti.Tipo_Inspeccion_ID = ins.Tipo_Inspeccion_ID
                    WHERE ins.Reserva_ID = :resId AND ti.Nombre = :tipo
                    """)
                    .setParameter("resId", reservaId)
                    .setParameter("tipo", tipoInspeccion)
                    .getSingleResult();
            return n.intValue() > 0;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public LiquidacionAlquilerCalculo liquidarAlquiler(
            int reservaId,
            LocalDateTime fechaDevolucionReal,
            BigDecimal cargoAdicional,
            boolean cobrarSaldoAhora,
            boolean enviarAMantenimiento,
            String observacionesCierre,
            int trabajadorId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            // 1. Verificar reserva de alquiler activa (Confirmada o En curso)
            List<Object[]> resFilas = em.createNativeQuery("""
                    SELECT er.Nombre, ra.Sucursal_Devolucion_ID
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Reserva_Alquiler ra ON ra.Reserva_ID = r.Reserva_ID
                    INNER JOIN dbo.Estado_Reserva er   ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    WHERE r.Reserva_ID = :resId
                    """)
                    .setParameter("resId", reservaId)
                    .getResultList();
            if (resFilas.isEmpty()) {
                throw new IllegalArgumentException("La reserva de alquiler no existe.");
            }
            String estadoActual = str(resFilas.get(0)[0]);
            int sucursalDevId = entero(resFilas.get(0)[1]);
            if (!IntegracionModulos.ESTADO_RESERVA_CONFIRMADA.equalsIgnoreCase(estadoActual)
                    && !IntegracionModulos.ESTADO_RESERVA_EN_CURSO.equalsIgnoreCase(estadoActual)) {
                throw new IllegalStateException("Solo se pueden liquidar reservas en estado Confirmada o En curso.");
            }

            // 2. Validar inspección de devolución si el flag de integración está activo
            if (IntegracionModulos.EXIGIR_INSPECCION_DEVOLUCION_ALQUILER) {
                Number nIns = (Number) em.createNativeQuery("""
                        SELECT COUNT(*)
                        FROM dbo.Inspeccion ins
                        INNER JOIN dbo.Tipo_Inspeccion ti ON ti.Tipo_Inspeccion_ID = ins.Tipo_Inspeccion_ID
                        WHERE ins.Reserva_ID = :resId AND ti.Nombre = :tipo
                        """)
                        .setParameter("resId", reservaId)
                        .setParameter("tipo", IntegracionModulos.TIPO_INSPECCION_DEVOLUCION_ALQUILER)
                        .getSingleResult();
                if (nIns.intValue() == 0) {
                    throw new IllegalStateException("Debe registrar primero la inspección de 'Devolución de Alquiler' antes de liquidar (RN-08).");
                }
            }

            // 3. Calcular oficialmente desde BD: Depósito inicial vs. Incidencias registradas + cargo adicional
            BigDecimal deposito = decimal(em.createNativeQuery("""
                    SELECT ISNULL(SUM(t.Monto), 0)
                    FROM dbo.Transaccion t
                    INNER JOIN dbo.Tipo_Transaccion tt ON tt.Tipo_Transaccion_ID = t.Tipo_Transaccion_ID
                    WHERE t.Reserva_ID = :resId AND tt.Nombre = :tipoDep
                    """)
                    .setParameter("resId", reservaId)
                    .setParameter("tipoDep", IntegracionModulos.TIPO_TX_DEPOSITO_GARANTIA)
                    .getSingleResult());

            BigDecimal totalIncidencias = decimal(em.createNativeQuery("""
                    SELECT ISNULL(SUM(i.Costo_Penalidad), 0)
                    FROM dbo.Incidencia i
                    INNER JOIN dbo.Detalle_Reserva_Alquiler d ON d.Detalle_Alquiler_ID = i.Detalle_Alquiler_ID
                    WHERE d.Reserva_ID = :resId
                    """)
                    .setParameter("resId", reservaId)
                    .getSingleResult());

            LiquidacionAlquilerCalculo calc = LiquidacionAlquilerCalculo.calcular(deposito, totalIncidencias, cargoAdicional);

            // 4. Asegurar catálogos de transacción y estados
            Integer estPagadoId = obtenerEstadoPagoPagado(em);
            Integer estPendienteId = obtenerOCrearEstadoPago(em, IntegracionModulos.ESTADO_PAGO_PENDIENTE);
            Integer estResFinalizadaId = obtenerEstadoReserva(em, IntegracionModulos.ESTADO_RESERVA_FINALIZADA);
            String nombreEstadoVeh = enviarAMantenimiento
                    ? IntegracionModulos.ESTADO_VEHICULO_MANTENIMIENTO
                    : IntegracionModulos.ESTADO_VEHICULO_DISPONIBLE;
            Integer estVehiculoId = obtenerEstadoVehiculo(em, nombreEstadoVeh);
            Integer tipoMovIngresoId = obtenerOCrearTipoMovimiento(em, IntegracionModulos.TIPO_MOV_INGRESO_DEVOLUCION);

            // 5. Registrar transacciones de liquidación (respetando CK_Transaccion_Monto > 0)
            if (calc.depositoAplicado().compareTo(BigDecimal.ZERO) > 0) {
                Integer tipoAplicId = obtenerOCrearTipoTransaccion(em, IntegracionModulos.TIPO_TX_APLICACION_DEPOSITO);
                insertarTx(em, reservaId, trabajadorId, tipoAplicId, estPagadoId, calc.depositoAplicado());
            }

            if (calc.devolucionCliente().compareTo(BigDecimal.ZERO) > 0) {
                Integer tipoDevId = obtenerOCrearTipoTransaccion(em, IntegracionModulos.TIPO_TX_DEVOLUCION_GARANTIA);
                insertarTx(em, reservaId, trabajadorId, tipoDevId, estPagadoId, calc.devolucionCliente());
            }

            if (calc.saldoPendiente().compareTo(BigDecimal.ZERO) > 0) {
                Integer tipoPenId = obtenerOCrearTipoTransaccion(em, IntegracionModulos.TIPO_TX_PENALIDAD);
                Integer estadoSaldoId = cobrarSaldoAhora ? estPagadoId : estPendienteId;
                insertarTx(em, reservaId, trabajadorId, tipoPenId, estadoSaldoId, calc.saldoPendiente());
            }

            // 6. Actualizar estado de pago de incidencias si quedaron cubiertas por depósito o cobradas en caja
            if (calc.saldoPendiente().compareTo(BigDecimal.ZERO) == 0 || cobrarSaldoAhora) {
                em.createNativeQuery("""
                        UPDATE i
                        SET i.Estado_Pago_ID = :estPagado
                        FROM dbo.Incidencia i
                        INNER JOIN dbo.Detalle_Reserva_Alquiler d ON d.Detalle_Alquiler_ID = i.Detalle_Alquiler_ID
                        WHERE d.Reserva_ID = :resId
                        """)
                        .setParameter("estPagado", estPagadoId)
                        .setParameter("resId", reservaId)
                        .executeUpdate();
            }

            // 7. Sellar devolución real y finalizar reserva
            LocalDateTime devReal = fechaDevolucionReal != null ? fechaDevolucionReal : LocalDateTime.now();
            em.createNativeQuery("""
                    UPDATE dbo.Reserva_Alquiler
                    SET Fecha_Hora_Dev_Real = :devReal
                    WHERE Reserva_ID = :resId
                    """)
                    .setParameter("devReal", Timestamp.valueOf(devReal))
                    .setParameter("resId", reservaId)
                    .executeUpdate();

            em.createNativeQuery("""
                    UPDATE dbo.Reserva
                    SET Estado_Reserva_ID = :estFin
                    WHERE Reserva_ID = :resId
                    """)
                    .setParameter("estFin", estResFinalizadaId)
                    .setParameter("resId", reservaId)
                    .executeUpdate();

            // 8. Actualizar estado y sucursal actual de cada vehículo + Movimiento_Flota (RN-17, RF-12)
            List<Number> vehiculoIds = em.createNativeQuery("""
                    SELECT Vehiculo_ID FROM dbo.Detalle_Reserva_Alquiler WHERE Reserva_ID = :resId
                    """)
                    .setParameter("resId", reservaId)
                    .getResultList();

            String motivo = (observacionesCierre != null && !observacionesCierre.isBlank())
                    ? ("Devolución y liquidación: " + observacionesCierre.trim())
                    : "Ingreso por devolución y cierre de alquiler";
            if (motivo.length() > 100) {
                motivo = motivo.substring(0, 100);
            }

            for (Number vidNum : vehiculoIds) {
                int vid = vidNum.intValue();
                em.createNativeQuery("""
                        UPDATE dbo.Vehiculo
                        SET Estado_Vehiculo_ID = :estVeh,
                            Sucursal_Actual_ID = :sucId
                        WHERE Vehiculo_ID = :vid
                        """)
                        .setParameter("estVeh", estVehiculoId)
                        .setParameter("sucId", sucursalDevId)
                        .setParameter("vid", vid)
                        .executeUpdate();

                em.createNativeQuery("""
                        INSERT INTO dbo.Movimiento_Flota
                            (Vehiculo_ID, Sucursal_ID, Reserva_ID, Trabajador_ID, Tipo_Movimiento_ID, Motivo, Fecha_Hora_Movimiento)
                        VALUES (:vid, :sucId, :resId, :trabId, :tipoMov, :motivo, GETDATE())
                        """)
                        .setParameter("vid", vid)
                        .setParameter("sucId", sucursalDevId)
                        .setParameter("resId", reservaId)
                        .setParameter("trabId", trabajadorId)
                        .setParameter("tipoMov", tipoMovIngresoId)
                        .setParameter("motivo", motivo)
                        .executeUpdate();
            }

            tx.commit();
            return calc;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    private void insertarTx(EntityManager em, int reservaId, int trabajadorId, int tipoId, int estadoPagoId, BigDecimal monto) {
        em.createNativeQuery("""
                INSERT INTO dbo.Transaccion (Reserva_ID, Trabajador_ID, Tipo_Transaccion_ID, Estado_Pago_ID, Monto, Fecha)
                VALUES (:resId, :trabId, :tipoId, :estId, :monto, GETDATE())
                """)
                .setParameter("resId", reservaId)
                .setParameter("trabId", trabajadorId)
                .setParameter("tipoId", tipoId)
                .setParameter("estId", estadoPagoId)
                .setParameter("monto", monto)
                .executeUpdate();
    }

    private Integer obtenerEstadoPagoPagado(EntityManager em) {
        List<?> r = em.createNativeQuery("""
                SELECT TOP 1 Estado_Pago_ID
                FROM dbo.Estado_Pago
                WHERE Nombre IN (:p1, :p2)
                ORDER BY CASE WHEN Nombre = :p1 THEN 0 ELSE 1 END
                """)
                .setParameter("p1", IntegracionModulos.ESTADO_PAGO_PAGADO_PRIMARIO)
                .setParameter("p2", IntegracionModulos.ESTADO_PAGO_PAGADO_ALT)
                .getResultList();
        return r.isEmpty() ? null : entero(r.get(0));
    }

    private Integer obtenerOCrearEstadoPago(EntityManager em, String nombre) {
        List<?> r = em.createNativeQuery("SELECT TOP 1 Estado_Pago_ID FROM dbo.Estado_Pago WHERE Nombre = :n")
                .setParameter("n", nombre).getResultList();
        if (!r.isEmpty()) return entero(r.get(0));
        em.createNativeQuery("INSERT INTO dbo.Estado_Pago (Nombre) VALUES (:n)").setParameter("n", nombre).executeUpdate();
        return entero(em.createNativeQuery("SELECT TOP 1 Estado_Pago_ID FROM dbo.Estado_Pago WHERE Nombre = :n")
                .setParameter("n", nombre).getSingleResult());
    }

    private Integer obtenerOCrearTipoTransaccion(EntityManager em, String nombre) {
        List<?> r = em.createNativeQuery("SELECT TOP 1 Tipo_Transaccion_ID FROM dbo.Tipo_Transaccion WHERE Nombre = :n")
                .setParameter("n", nombre).getResultList();
        if (!r.isEmpty()) return entero(r.get(0));
        em.createNativeQuery("INSERT INTO dbo.Tipo_Transaccion (Nombre) VALUES (:n)").setParameter("n", nombre).executeUpdate();
        return entero(em.createNativeQuery("SELECT TOP 1 Tipo_Transaccion_ID FROM dbo.Tipo_Transaccion WHERE Nombre = :n")
                .setParameter("n", nombre).getSingleResult());
    }

    private Integer obtenerOCrearTipoMovimiento(EntityManager em, String nombre) {
        List<?> r = em.createNativeQuery("SELECT TOP 1 Tipo_Movimiento_ID FROM dbo.Tipo_Movimiento WHERE Nombre = :n")
                .setParameter("n", nombre).getResultList();
        if (!r.isEmpty()) return entero(r.get(0));
        em.createNativeQuery("INSERT INTO dbo.Tipo_Movimiento (Nombre) VALUES (:n)").setParameter("n", nombre).executeUpdate();
        return entero(em.createNativeQuery("SELECT TOP 1 Tipo_Movimiento_ID FROM dbo.Tipo_Movimiento WHERE Nombre = :n")
                .setParameter("n", nombre).getSingleResult());
    }

    private Integer obtenerEstadoReserva(EntityManager em, String nombre) {
        List<?> r = em.createNativeQuery("SELECT TOP 1 Estado_Reserva_ID FROM dbo.Estado_Reserva WHERE Nombre = :n")
                .setParameter("n", nombre).getResultList();
        if (r.isEmpty()) throw new IllegalStateException("No existe el estado de reserva '" + nombre + "' en el catálogo.");
        return entero(r.get(0));
    }

    private Integer obtenerEstadoVehiculo(EntityManager em, String nombre) {
        List<?> r = em.createNativeQuery("SELECT TOP 1 Estado_Vehiculo_ID FROM dbo.Estado_Vehiculo WHERE Nombre = :n")
                .setParameter("n", nombre).getResultList();
        if (r.isEmpty()) throw new IllegalStateException("No existe el estado de vehículo '" + nombre + "' en el catálogo.");
        return entero(r.get(0));
    }

    private ReservaOpcion mapearReservaOpcion(Object[] r) {
        int id = entero(r[0]);
        LocalDateTime fc = fechaHora(r[1]);
        String tipo = str(r[2]);
        String estado = str(r[3]);
        String cliente = str(r[4]);
        String doc = str(r[5]);
        BigDecimal total = decimal(r[6]);
        String codigo = "Venta".equalsIgnoreCase(tipo)
                ? CodigoFormato.reservaVenta(id, fc)
                : CodigoFormato.reservaAlquiler(id, fc);
        return new ReservaOpcion(
                IdCodec.encode("reserva_caja", id),
                codigo + " · " + cliente,
                tipo + " (" + estado + ") · Doc. " + doc + " · Total S/ " + total
        );
    }

    private String construirWhere(String q, String tipo, String estado, LocalDate desde, LocalDate hasta) {
        StringBuilder sb = new StringBuilder(" WHERE 1 = 1 ");
        if (q != null && !q.isBlank()) {
            sb.append("""
                      AND (
                            COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) LIKE :q
                         OR p.Numero_Documento LIKE :q
                         OR ISNULL(tr.Nombres + ' ' + tr.Apellidos, '') LIKE :q
                         OR CONCAT(CASE WHEN r.Tipo_Reserva = 'Venta' THEN 'RV-' ELSE 'RA-' END,
                                   YEAR(r.Fecha_Creacion), '-',
                                   RIGHT('000000' + CAST(r.Reserva_ID AS VARCHAR(10)), 6)) LIKE :q
                      )
                    """);
        }
        if (tipo != null && !tipo.isBlank() && !"TODOS".equalsIgnoreCase(tipo)) {
            sb.append(" AND tt.Nombre = :tipo ");
        }
        if (estado != null && !estado.isBlank() && !"TODOS".equalsIgnoreCase(estado)) {
            sb.append(" AND ep.Nombre = :estado ");
        }
        if (desde != null) {
            sb.append(" AND t.Fecha >= :desde ");
        }
        if (hasta != null) {
            sb.append(" AND t.Fecha < :hastaExcl ");
        }
        return sb.toString();
    }

    private void aplicarFiltros(Query qry, String q, String tipo, String estado, LocalDate desde, LocalDate hasta) {
        if (q != null && !q.isBlank()) qry.setParameter("q", "%" + q.trim() + "%");
        if (tipo != null && !tipo.isBlank() && !"TODOS".equalsIgnoreCase(tipo)) qry.setParameter("tipo", tipo.trim());
        if (estado != null && !estado.isBlank() && !"TODOS".equalsIgnoreCase(estado)) qry.setParameter("estado", estado.trim());
        if (desde != null) qry.setParameter("desde", Timestamp.valueOf(desde.atStartOfDay()));
        if (hasta != null) qry.setParameter("hastaExcl", Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
    }

    private static String str(Object o) { return o == null ? "" : o.toString().trim(); }

    private static int entero(Object o) { return o == null ? 0 : ((Number) o).intValue(); }

    private static BigDecimal decimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        return o instanceof BigDecimal b ? b : new BigDecimal(o.toString());
    }

    private static LocalDateTime fechaHora(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDateTime ldt) return ldt;
        if (o instanceof Timestamp ts) return ts.toLocalDateTime();
        return Timestamp.valueOf(o.toString()).toLocalDateTime();
    }
}
