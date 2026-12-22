package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.InspeccionDAO;
import com.becerra.alquilerventa.modelo.Inspeccion;
import com.becerra.alquilerventa.modelo.NivelCombustible;
import com.becerra.alquilerventa.modelo.ResultadoInspeccion;
import com.becerra.alquilerventa.modelo.TipoInspeccion;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.Pagina;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.Query;
import jakarta.persistence.StoredProcedureQuery;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class InspeccionDAOImpl implements InspeccionDAO {

    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public List<Inspeccion> listar() {
        return listar(null);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Inspeccion> listar(Integer sucursalId) {
        EntityManager em = JPAUtil.getEntityManager();
        List<Inspeccion> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_inspecciones_completo");
            entrada(sp, 1, Integer.class, sucursalId);
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                lista.add(mapearInspeccion(r));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagina<Inspeccion> listarPaginado(String q, Integer tipoInspeccionId, Integer resultadoId,
                                             LocalDate desde, LocalDate hasta, Integer sucursalId,
                                             int pagina, int tamano) {
        int tam = Math.max(1, tamano);
        int pag = Math.max(1, pagina);
        String texto = q == null ? "" : q.trim();

        String exprSucursalOp = """
                COALESCE(
                    CASE
                        WHEN r.Tipo_Reserva = 'Venta' THEN rv.Sucursal_Entrega_ID
                        WHEN ti.Nombre LIKE N'%Devoluc%' THEN ra.Sucursal_Devolucion_ID
                        ELSE ra.Sucursal_Recogida_ID
                    END,
                    v.Sucursal_Actual_ID,
                    t.Sucursal_ID
                )
                """;

        String joins = """
                FROM dbo.Inspeccion i
                INNER JOIN dbo.Reserva r                  ON r.Reserva_ID = i.Reserva_ID
                INNER JOIN dbo.Vehiculo v                 ON v.Vehiculo_ID = i.Vehiculo_ID
                INNER JOIN dbo.Modelo mo                  ON mo.Modelo_ID = v.Modelo_ID
                INNER JOIN dbo.Marca m                    ON m.Marca_ID = mo.Marca_ID
                INNER JOIN dbo.Trabajador t               ON t.Trabajador_ID = i.Trabajador_ID
                INNER JOIN dbo.Tipo_Inspeccion ti         ON ti.Tipo_Inspeccion_ID = i.Tipo_Inspeccion_ID
                INNER JOIN dbo.Nivel_Combustible nc       ON nc.Nivel_Combustible_ID = i.Nivel_Combustible_ID
                INNER JOIN dbo.Resultado_Inspeccion ri    ON ri.Resultado_Inspeccion_ID = i.Resultado_Inspeccion_ID
                LEFT  JOIN dbo.Reserva_Alquiler ra        ON ra.Reserva_ID = r.Reserva_ID
                LEFT  JOIN dbo.Reserva_Venta rv           ON rv.Reserva_ID = r.Reserva_ID
                LEFT  JOIN dbo.Detalle_Reserva_Alquiler d ON d.Reserva_ID = i.Reserva_ID AND d.Vehiculo_ID = i.Vehiculo_ID
                LEFT  JOIN dbo.Cliente_Natural cn         ON cn.Cliente_ID = r.Cliente_ID
                LEFT  JOIN dbo.Cliente_Juridico cj        ON cj.Cliente_ID = r.Cliente_ID
                LEFT  JOIN dbo.Sucursal sOp               ON sOp.Sucursal_ID = %s
                """.formatted(exprSucursalOp);

        StringBuilder where = new StringBuilder(" WHERE 1 = 1 ");
        if (!texto.isEmpty()) {
            where.append("""
                      AND (
                            CONCAT(CASE WHEN r.Tipo_Reserva = 'Venta' THEN 'RV-' ELSE 'RA-' END,
                                   YEAR(r.Fecha_Creacion), '-',
                                   RIGHT('000000' + CAST(r.Reserva_ID AS VARCHAR(10)), 6)) LIKE :q
                         OR CAST(r.Reserva_ID AS VARCHAR(10)) LIKE :q
                         OR ISNULL(v.Placa, '') LIKE :q
                         OR ISNULL(v.Identificador, '') LIKE :q
                         OR COALESCE(cn.Nombres + ' ' + cn.Apellidos, cj.Razon_Social, '') LIKE :q
                         OR (m.Nombre + ' ' + mo.Nombre) LIKE :q
                         OR (t.Nombres + ' ' + t.Apellidos) LIKE :q
                      )
                    """);
        }
        if (tipoInspeccionId != null && tipoInspeccionId > 0) {
            where.append(" AND i.Tipo_Inspeccion_ID = :tipoId ");
        }
        if (resultadoId != null && resultadoId > 0) {
            where.append(" AND i.Resultado_Inspeccion_ID = :resultadoId ");
        }
        if (desde != null) {
            where.append(" AND i.Fecha_Hora >= :desde ");
        }
        if (hasta != null) {
            where.append(" AND i.Fecha_Hora < :hastaExclusivo ");
        }
        if (sucursalId != null && sucursalId > 0) {
            where.append(" AND (").append(exprSucursalOp).append(" = :sucursalId OR t.Sucursal_ID = :sucursalId) ");
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            Query countQ = em.createNativeQuery("SELECT COUNT(*) " + joins + where);
            aplicarFiltrosListado(countQ, texto, tipoInspeccionId, resultadoId, desde, hasta, sucursalId);
            long total = ((Number) countQ.getSingleResult()).longValue();

            int totalPags = total <= 0 ? 1 : (int) Math.ceil((double) total / tam);
            if (pag > totalPags) pag = totalPags;
            int offset = (pag - 1) * tam;

            String selectSql = """
                    SELECT
                        i.Inspeccion_ID,
                        i.Reserva_ID,
                        i.Vehiculo_ID,
                        i.Trabajador_ID,
                        i.Tipo_Inspeccion_ID,
                        i.Nivel_Combustible_ID,
                        i.Resultado_Inspeccion_ID,
                        i.Kilometraje,
                        i.Fecha_Hora,
                        i.Observaciones,
                        r.Tipo_Reserva,
                        COALESCE(cn.Nombres + ' ' + cn.Apellidos, cj.Razon_Social, 'Cliente') AS Nombre_Cliente,
                        v.Placa,
                        v.Identificador,
                        m.Nombre + ' ' + mo.Nombre + ' (' + CAST(v.Anio AS VARCHAR(4)) + ')' AS Vehiculo_Desc,
                        t.Nombres + ' ' + t.Apellidos AS Nombre_Trabajador,
                        ti.Nombre AS Nombre_Tipo,
                        nc.Nombre AS Nombre_Combustible,
                        ri.Nombre AS Nombre_Resultado,
                        d.Detalle_Alquiler_ID,
                        sOp.Nombre AS Nombre_Sucursal,
                        r.Fecha_Creacion
                    """ + joins + where + """
                    ORDER BY i.Fecha_Hora DESC, i.Inspeccion_ID DESC
                    OFFSET :offset ROWS FETCH NEXT :tamano ROWS ONLY
                    """;

            Query dataQ = em.createNativeQuery(selectSql);
            aplicarFiltrosListado(dataQ, texto, tipoInspeccionId, resultadoId, desde, hasta, sucursalId);
            dataQ.setParameter("offset", offset);
            dataQ.setParameter("tamano", tam);

            List<Object[]> filas = dataQ.getResultList();
            List<Inspeccion> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                lista.add(mapearInspeccion(r));
            }
            return Pagina.of(lista, pag, tam, total);
        } finally {
            em.close();
        }
    }

    private void aplicarFiltrosListado(Query query, String texto, Integer tipoId, Integer resultadoId,
                                       LocalDate desde, LocalDate hasta, Integer sucursalId) {
        if (!texto.isEmpty()) {
            query.setParameter("q", "%" + texto + "%");
        }
        if (tipoId != null && tipoId > 0) {
            query.setParameter("tipoId", tipoId);
        }
        if (resultadoId != null && resultadoId > 0) {
            query.setParameter("resultadoId", resultadoId);
        }
        if (desde != null) {
            query.setParameter("desde", Timestamp.valueOf(desde.atStartOfDay()));
        }
        if (hasta != null) {
            query.setParameter("hastaExclusivo", Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
        }
        if (sucursalId != null && sucursalId > 0) {
            query.setParameter("sucursalId", sucursalId);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Inspeccion obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_obtener_inspeccion");
            entrada(sp, 1, Integer.class, id);
            List<Object[]> filas = sp.getResultList();
            return filas.isEmpty() ? null : mapearInspeccion(filas.get(0));
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Inspeccion ins) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_insertar_inspeccion");
            entrada(sp, 1, Integer.class, ins.getReservaId());
            entrada(sp, 2, Integer.class, ins.getVehiculoId());
            entrada(sp, 3, Integer.class, ins.getTrabajadorId());
            entrada(sp, 4, Integer.class, ins.getTipoInspeccionId());
            entrada(sp, 5, Integer.class, ins.getNivelCombustibleId());
            entrada(sp, 6, Integer.class, ins.getResultadoInspeccionId());
            entrada(sp, 7, Integer.class, ins.getKilometraje());
            entrada(sp, 8, String.class,  ins.getObservaciones());
            sp.registerStoredProcedureParameter(9, Integer.class, ParameterMode.OUT);
            sp.execute();
            ins.setInspeccionId(entero(sp.getOutputParameterValue(9)));
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TipoInspeccion> listarTiposInspeccion() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_tipos_inspeccion", TipoInspeccion.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<NivelCombustible> listarNivelesCombustible() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_niveles_combustible", NivelCombustible.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ResultadoInspeccion> listarResultadosInspeccion() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_resultados_inspeccion", ResultadoInspeccion.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TrabajadorOpcion> listarTrabajadoresActivos() {
        EntityManager em = JPAUtil.getEntityManager();
        List<TrabajadorOpcion> lista = new ArrayList<>();
        try {
            List<Object[]> filas = em.createStoredProcedureQuery("sp_listar_trabajadores_activos").getResultList();
            for (Object[] r : filas) {
                lista.add(new TrabajadorOpcion(
                        entero(r[0]), str(r[1]), str(r[2]), str(r[3]), str(r[4])
                ));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public List<ReservaVehiculoOpcion> listarReservasVehiculosElegibles() {
        return listarReservasVehiculosElegibles(null);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ReservaVehiculoOpcion> listarReservasVehiculosElegibles(Integer sucursalId) {
        EntityManager em = JPAUtil.getEntityManager();
        List<ReservaVehiculoOpcion> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_reservas_vehiculos_inspeccion");
            entrada(sp, 1, Integer.class, sucursalId);
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                boolean tieneEntrega = r.length > 10 && logico(r[10]);
                Integer kmEntrega    = (r.length > 11 && r[11] != null) ? entero(r[11]) : null;
                String combEntrega   = r.length > 12 ? str(r[12]) : null;
                LocalDateTime fEnt   = r.length > 13 ? fechaHora(r[13]) : null;
                LocalDateTime fPrev  = r.length > 14 ? fechaHora(r[14]) : null;
                boolean enRetraso    = r.length > 15 && logico(r[15]);

                lista.add(new ReservaVehiculoOpcion(
                        entero(r[0]), entero(r[1]), str(r[2]), str(r[3]),
                        str(r[4]), str(r[5]), str(r[6]), str(r[7]),
                        entero(r[8]), str(r[9]),
                        tieneEntrega, kmEntrega, combEntrega, fEnt, fPrev, enRetraso
                ));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public TrabajadorContexto obtenerContextoTrabajador(int trabajadorId) {
        if (trabajadorId <= 0) return null;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery("""
                    SELECT t.Trabajador_ID,
                           t.Codigo_Empleado,
                           t.Nombres + ' ' + t.Apellidos AS Nombre_Completo,
                           rt.Nombre AS Rol,
                           t.Sucursal_ID,
                           s.Nombre AS Sucursal
                    FROM dbo.Trabajador t
                    INNER JOIN dbo.Rol_Trabajador rt ON rt.Rol_Trabajador_ID = t.Rol_Trabajador_ID
                    INNER JOIN dbo.Sucursal s        ON s.Sucursal_ID = t.Sucursal_ID
                    WHERE t.Trabajador_ID = :id
                    """).setParameter("id", trabajadorId).getResultList();
            if (filas.isEmpty()) return null;
            Object[] r = filas.get(0);
            return new TrabajadorContexto(
                    entero(r[0]),
                    str(r[1]),
                    str(r[2]),
                    str(r[3]),
                    entero(r[4]),
                    str(r[5])
            );
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<InspeccionPendienteOpcion> buscarPendientes(String q, Integer sucursalId, int limite) {
        String termino = q == null ? "" : q.trim();
        if (termino.length() < 2) {
            return List.of();
        }
        int max = Math.max(1, Math.min(limite, 15));

        String filtroSucAlq = (sucursalId != null && sucursalId > 0)
                ? " AND ((ent.Inspeccion_ID IS NULL AND ra.Sucursal_Recogida_ID = :sucId) OR (ent.Inspeccion_ID IS NOT NULL AND ra.Sucursal_Devolucion_ID = :sucId)) "
                : "";
        String filtroSucVen = (sucursalId != null && sucursalId > 0)
                ? " AND rv.Sucursal_Entrega_ID = :sucId "
                : "";

        String sql = construirSqlPendientes(filtroSucAlq, filtroSucVen, """
                WHERE (
                      Codigo_Reserva LIKE :q
                   OR CAST(Reserva_ID AS VARCHAR(10)) LIKE :q
                   OR ISNULL(Placa, '') LIKE :q
                   OR ISNULL(Identificador, '') LIKE :q
                   OR ISNULL(Nombre_Cliente, '') LIKE :q
                   OR ISNULL(Vehiculo_Desc, '') LIKE :q
                )
                ORDER BY Reserva_ID DESC, Vehiculo_ID ASC
                OFFSET 0 ROWS FETCH NEXT :limite ROWS ONLY
                """);

        EntityManager em = JPAUtil.getEntityManager();
        try {
            Query query = em.createNativeQuery(sql)
                    .setParameter("q", "%" + termino + "%")
                    .setParameter("limite", max);
            if (sucursalId != null && sucursalId > 0) {
                query.setParameter("sucId", sucursalId);
            }
            List<Object[]> filas = query.getResultList();
            List<InspeccionPendienteOpcion> res = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                res.add(mapearPendiente(r));
            }
            return res;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public InspeccionPendienteOpcion obtenerPendientePorClave(int reservaId, int vehiculoId, Integer sucursalId) {
        if (reservaId <= 0 || vehiculoId <= 0) return null;

        String filtroSucAlq = (sucursalId != null && sucursalId > 0)
                ? " AND ((ent.Inspeccion_ID IS NULL AND ra.Sucursal_Recogida_ID = :sucId) OR (ent.Inspeccion_ID IS NOT NULL AND ra.Sucursal_Devolucion_ID = :sucId)) "
                : "";
        String filtroSucVen = (sucursalId != null && sucursalId > 0)
                ? " AND rv.Sucursal_Entrega_ID = :sucId "
                : "";

        String sql = construirSqlPendientes(filtroSucAlq, filtroSucVen,
                " WHERE Reserva_ID = :rid AND Vehiculo_ID = :vid ");

        EntityManager em = JPAUtil.getEntityManager();
        try {
            Query query = em.createNativeQuery(sql)
                    .setParameter("rid", reservaId)
                    .setParameter("vid", vehiculoId);
            if (sucursalId != null && sucursalId > 0) {
                query.setParameter("sucId", sucursalId);
            }
            List<Object[]> filas = query.getResultList();
            return filas.isEmpty() ? null : mapearPendiente(filas.get(0));
        } finally {
            em.close();
        }
    }

    private String construirSqlPendientes(String filtroSucAlq, String filtroSucVen, String clausulaFinal) {
        return """
                SELECT * FROM (
                    SELECT
                        r.Reserva_ID,
                        v.Vehiculo_ID,
                        CONCAT('RA-', YEAR(r.Fecha_Creacion), '-', RIGHT('000000' + CAST(r.Reserva_ID AS VARCHAR(10)), 6)) AS Codigo_Reserva,
                        r.Tipo_Reserva,
                        er.Nombre AS Estado_Reserva,
                        COALESCE(cn.Nombres + ' ' + cn.Apellidos, cj.Razon_Social, 'Cliente') AS Nombre_Cliente,
                        v.Placa,
                        v.Identificador,
                        m.Nombre + ' ' + mo.Nombre + ' (' + CAST(v.Anio AS VARCHAR(4)) + ')' AS Vehiculo_Desc,
                        v.Kilometraje_Actual,
                        ev.Nombre AS Estado_Vehiculo,
                        CAST(CASE WHEN ent.Inspeccion_ID IS NOT NULL THEN 1 ELSE 0 END AS BIT) AS Tiene_Entrega,
                        ent.Kilometraje AS Km_Entrega,
                        ent.Combustible_Entrega,
                        ent.Fecha_Hora AS Fecha_Entrega,
                        ra.Fecha_Hora_Dev_Prevista,
                        CAST(CASE
                            WHEN ent.Inspeccion_ID IS NOT NULL AND GETDATE() > ra.Fecha_Hora_Dev_Prevista
                            THEN 1 ELSE 0
                        END AS BIT) AS En_Retraso,
                        CASE WHEN ent.Inspeccion_ID IS NULL THEN sRec.Nombre ELSE sDev.Nombre END AS Sucursal_Nombre
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Reserva_Alquiler ra        ON ra.Reserva_ID = r.Reserva_ID
                    INNER JOIN dbo.Estado_Reserva er          ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    INNER JOIN dbo.Detalle_Reserva_Alquiler d ON d.Reserva_ID = r.Reserva_ID
                    INNER JOIN dbo.Vehiculo v                 ON v.Vehiculo_ID = d.Vehiculo_ID
                    INNER JOIN dbo.Modelo mo                  ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca m                    ON m.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Estado_Vehiculo ev         ON ev.Estado_Vehiculo_ID = v.Estado_Vehiculo_ID
                    INNER JOIN dbo.Sucursal sRec              ON sRec.Sucursal_ID = ra.Sucursal_Recogida_ID
                    INNER JOIN dbo.Sucursal sDev              ON sDev.Sucursal_ID = ra.Sucursal_Devolucion_ID
                    LEFT  JOIN dbo.Cliente_Natural cn         ON cn.Cliente_ID = r.Cliente_ID
                    LEFT  JOIN dbo.Cliente_Juridico cj        ON cj.Cliente_ID = r.Cliente_ID
                    OUTER APPLY (
                        SELECT TOP (1)
                            i.Inspeccion_ID,
                            i.Kilometraje,
                            nc.Nombre AS Combustible_Entrega,
                            i.Fecha_Hora
                        FROM dbo.Inspeccion i
                        INNER JOIN dbo.Tipo_Inspeccion ti      ON ti.Tipo_Inspeccion_ID = i.Tipo_Inspeccion_ID
                        INNER JOIN dbo.Resultado_Inspeccion ri ON ri.Resultado_Inspeccion_ID = i.Resultado_Inspeccion_ID
                        INNER JOIN dbo.Nivel_Combustible nc    ON nc.Nivel_Combustible_ID = i.Nivel_Combustible_ID
                        WHERE i.Reserva_ID = r.Reserva_ID
                          AND i.Vehiculo_ID = v.Vehiculo_ID
                          AND ti.Nombre LIKE N'%Entrega%'
                          AND ti.Nombre NOT LIKE N'%Pre%'
                          AND ti.Nombre NOT LIKE N'%Venta%'
                          AND ri.Nombre NOT LIKE N'%Rechaz%'
                        ORDER BY i.Fecha_Hora DESC
                    ) ent
                    WHERE r.Tipo_Reserva = 'Alquiler'
                      AND er.Nombre IN (N'Confirmada', N'Confirmado', N'En curso')
                      %s
                      AND NOT EXISTS (
                          SELECT 1
                          FROM dbo.Inspeccion iDev
                          INNER JOIN dbo.Tipo_Inspeccion tiDev ON tiDev.Tipo_Inspeccion_ID = iDev.Tipo_Inspeccion_ID
                          WHERE iDev.Reserva_ID = r.Reserva_ID
                            AND iDev.Vehiculo_ID = v.Vehiculo_ID
                            AND tiDev.Nombre LIKE N'%Devoluc%'
                      )

                    UNION ALL

                    SELECT
                        r.Reserva_ID,
                        v.Vehiculo_ID,
                        CONCAT('RV-', YEAR(r.Fecha_Creacion), '-', RIGHT('000000' + CAST(r.Reserva_ID AS VARCHAR(10)), 6)) AS Codigo_Reserva,
                        r.Tipo_Reserva,
                        er.Nombre AS Estado_Reserva,
                        COALESCE(cn.Nombres + ' ' + cn.Apellidos, cj.Razon_Social, 'Cliente') AS Nombre_Cliente,
                        v.Placa,
                        v.Identificador,
                        m.Nombre + ' ' + mo.Nombre + ' (' + CAST(v.Anio AS VARCHAR(4)) + ')' AS Vehiculo_Desc,
                        v.Kilometraje_Actual,
                        ev.Nombre AS Estado_Vehiculo,
                        CAST(0 AS BIT) AS Tiene_Entrega,
                        CAST(NULL AS INT) AS Km_Entrega,
                        CAST(NULL AS VARCHAR(30)) AS Combustible_Entrega,
                        CAST(NULL AS DATETIME) AS Fecha_Entrega,
                        CAST(NULL AS DATETIME) AS Fecha_Hora_Dev_Prevista,
                        CAST(0 AS BIT) AS En_Retraso,
                        sEnt.Nombre AS Sucursal_Nombre
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Estado_Reserva er   ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    INNER JOIN dbo.Reserva_Venta rv    ON rv.Reserva_ID = r.Reserva_ID
                    INNER JOIN dbo.Vehiculo v          ON v.Vehiculo_ID = rv.Vehiculo_ID
                    INNER JOIN dbo.Modelo mo           ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca m             ON m.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Estado_Vehiculo ev  ON ev.Estado_Vehiculo_ID = v.Estado_Vehiculo_ID
                    INNER JOIN dbo.Sucursal sEnt       ON sEnt.Sucursal_ID = rv.Sucursal_Entrega_ID
                    LEFT  JOIN dbo.Cliente_Natural cn  ON cn.Cliente_ID = r.Cliente_ID
                    LEFT  JOIN dbo.Cliente_Juridico cj ON cj.Cliente_ID = r.Cliente_ID
                    WHERE r.Tipo_Reserva = 'Venta'
                      AND er.Nombre IN (N'Confirmada', N'Confirmado', N'En curso')
                      %s
                      AND NOT EXISTS (
                          SELECT 1
                          FROM dbo.Inspeccion iPre
                          INNER JOIN dbo.Tipo_Inspeccion tiPre      ON tiPre.Tipo_Inspeccion_ID = iPre.Tipo_Inspeccion_ID
                          INNER JOIN dbo.Resultado_Inspeccion riPre ON riPre.Resultado_Inspeccion_ID = iPre.Resultado_Inspeccion_ID
                          WHERE iPre.Reserva_ID = r.Reserva_ID
                            AND iPre.Vehiculo_ID = v.Vehiculo_ID
                            AND (tiPre.Nombre LIKE N'%Pre%' OR tiPre.Nombre LIKE N'%Venta%')
                            AND riPre.Nombre LIKE N'%Aprobad%'
                      )
                ) AS pend
                """.formatted(filtroSucAlq, filtroSucVen) + clausulaFinal;
    }

    private InspeccionPendienteOpcion mapearPendiente(Object[] r) {
        int reservaId = entero(r[0]);
        int vehiculoId = entero(r[1]);
        String codigo = str(r[2]);
        String tipoRes = str(r[3]);
        String estadoRes = str(r[4]);
        String cliente = str(r[5]);
        String placa = str(r[6]);
        String identificador = str(r[7]);
        String vehDesc = str(r[8]);
        int kmActual = entero(r[9]);
        String estadoVeh = str(r[10]);
        boolean tieneEntrega = logico(r[11]);
        Integer kmEntrega = r[12] != null ? entero(r[12]) : null;
        String combEntrega = str(r[13]);
        LocalDateTime fEnt = fechaHora(r[14]);
        LocalDateTime fPrev = fechaHora(r[15]);
        boolean enRetraso = logico(r[16]);
        String sucursal = str(r[17]);

        String idVehiculoVisible = (placa != null && !placa.isBlank()) ? placa : identificador;
        String etapa = "Venta".equalsIgnoreCase(tipoRes)
                ? "Pendiente Pre-Entrega"
                : (tieneEntrega ? "Pendiente Devolución" : "Pendiente Entrega");

        String texto = codigo + " · " + vehDesc + " [" + idVehiculoVisible + "]";
        String detalle = etapa + " · " + cliente + (sucursal != null && !sucursal.isBlank() ? " · " + sucursal : "");

        return new InspeccionPendienteOpcion(
                reservaId + ":" + vehiculoId,
                texto,
                detalle,
                reservaId,
                vehiculoId,
                codigo,
                tipoRes,
                estadoRes,
                cliente,
                placa,
                identificador,
                vehDesc,
                kmActual,
                estadoVeh,
                tieneEntrega,
                kmEntrega,
                combEntrega,
                fEnt != null ? fEnt.format(FMT_FECHA_HORA) : "",
                fPrev != null ? fPrev.format(FMT_FECHA_HORA) : "",
                enRetraso,
                sucursal
        );
    }

    // ===================== MÉTODOS DE APOYO =====================

    private Inspeccion mapearInspeccion(Object[] r) {
        Inspeccion i = new Inspeccion();
        i.setInspeccionId(entero(r[0]));
        i.setReservaId(entero(r[1]));
        i.setVehiculoId(entero(r[2]));
        i.setTrabajadorId(entero(r[3]));
        i.setTipoInspeccionId(entero(r[4]));
        i.setNivelCombustibleId(entero(r[5]));
        i.setResultadoInspeccionId(entero(r[6]));
        i.setKilometraje(entero(r[7]));
        i.setFechaHora(fechaHora(r[8]));
        i.setObservaciones(str(r[9]));
        i.setTipoReserva(str(r[10]));
        i.setNombreCliente(str(r[11]));
        i.setPlacaVehiculo(str(r[12]));
        i.setIdentificadorVehiculo(str(r[13]));
        i.setVehiculoDescripcion(str(r[14]));
        i.setNombreTrabajador(str(r[15]));
        i.setNombreTipo(str(r[16]));
        i.setNombreNivelCombustible(str(r[17]));
        i.setNombreResultado(str(r[18]));
        if (r.length > 19 && r[19] != null) {
            i.setDetalleAlquilerId(entero(r[19]));
        }
        if (r.length > 20) {
            i.setNombreSucursal(str(r[20]));
        }
        LocalDateTime fechaCreacion = (r.length > 21) ? fechaHora(r[21]) : i.getFechaHora();
        if ("Venta".equalsIgnoreCase(i.getTipoReserva())) {
            i.setCodigoReserva(CodigoFormato.reservaVenta(i.getReservaId(), fechaCreacion));
        } else {
            i.setCodigoReserva(CodigoFormato.reservaAlquiler(i.getReservaId(), fechaCreacion));
        }
        return i;
    }

    private void entrada(StoredProcedureQuery sp, int pos, Class<?> tipo, Object valor) {
        sp.registerStoredProcedureParameter(pos, tipo, ParameterMode.IN);
        sp.setParameter(pos, valor);
    }

    private void enTransaccion(Consumer<EntityManager> op) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            op.accept(em);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    private String str(Object o) { return o == null ? null : o.toString(); }
    private int entero(Object o) { return o == null ? 0 : ((Number) o).intValue(); }

    private boolean logico(Object o) {
        if (o == null) return false;
        if (o instanceof Boolean b) return b;
        if (o instanceof Number n) return n.intValue() != 0;
        return Boolean.parseBoolean(o.toString());
    }

    private LocalDateTime fechaHora(Object o) {
        if (o == null) return null;
        if (o instanceof Timestamp ts) return ts.toLocalDateTime();
        if (o instanceof LocalDateTime ldt) return ldt;
        return null;
    }
}
