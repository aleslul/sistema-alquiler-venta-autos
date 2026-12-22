package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.IncidenciaDAO;
import com.becerra.alquilerventa.modelo.EstadoPago;
import com.becerra.alquilerventa.modelo.GravedadIncidencia;
import com.becerra.alquilerventa.modelo.Incidencia;
import com.becerra.alquilerventa.modelo.IncidenciaEvidencia;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.Pagina;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.Query;
import jakarta.persistence.StoredProcedureQuery;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class IncidenciaDAOImpl implements IncidenciaDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<Incidencia> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Incidencia> lista = new ArrayList<>();
        try {
            List<Object[]> filas = em.createStoredProcedureQuery("sp_listar_incidencias_completo").getResultList();
            for (Object[] r : filas) {
                lista.add(mapearIncidencia(r));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagina<Incidencia> listarPaginado(String q, Integer gravedadId, Integer estadoPagoId, int pagina, int tamano) {
        int tam = Math.max(1, tamano);
        int pag = Math.max(1, pagina);
        List<String> tokens = extraerTokensBusqueda(q);

        String joins = """
                FROM dbo.Incidencia inc
                INNER JOIN dbo.Detalle_Reserva_Alquiler d ON d.Detalle_Alquiler_ID = inc.Detalle_Alquiler_ID
                INNER JOIN dbo.Reserva r                  ON r.Reserva_ID = d.Reserva_ID
                INNER JOIN dbo.Vehiculo v                 ON v.Vehiculo_ID = d.Vehiculo_ID
                INNER JOIN dbo.Modelo mo                  ON mo.Modelo_ID = v.Modelo_ID
                INNER JOIN dbo.Marca m                    ON m.Marca_ID = mo.Marca_ID
                INNER JOIN dbo.Trabajador t               ON t.Trabajador_ID = inc.Trabajador_ID
                INNER JOIN dbo.Gravedad_Incidencia g      ON g.Gravedad_Incidencia_ID = inc.Gravedad_ID
                INNER JOIN dbo.Estado_Pago ep             ON ep.Estado_Pago_ID = inc.Estado_Pago_ID
                LEFT  JOIN dbo.Cliente_Natural cn         ON cn.Cliente_ID = r.Cliente_ID
                LEFT  JOIN dbo.Cliente_Juridico cj        ON cj.Cliente_ID = r.Cliente_ID
                """;

        String exprBusqueda = """
                CONCAT(
                    N'#', inc.Incidencia_ID,
                    N' Reserva #', d.Reserva_ID,
                    N' res-', d.Reserva_ID,
                    N' RA-', ISNULL(YEAR(r.Fecha_Creacion), YEAR(GETDATE())), N'-', RIGHT('000000' + CAST(d.Reserva_ID AS VARCHAR(10)), 6),
                    N' ', COALESCE(cn.Nombres + N' ' + cn.Apellidos, cj.Razon_Social, N''),
                    N' ', ISNULL(v.Placa, N''),
                    N' ', REPLACE(ISNULL(v.Placa, N''), N'-', N''),
                    N' ', ISNULL(v.Identificador, N''),
                    N' ', ISNULL(m.Nombre, N''), N' ', ISNULL(mo.Nombre, N''), N' ', ISNULL(CAST(v.Anio AS VARCHAR(4)), N''),
                    N' ', ISNULL(t.Nombres, N''), N' ', ISNULL(t.Apellidos, N''),
                    N' ', ISNULL(g.Nombre, N''),
                    N' ', ISNULL(ep.Nombre, N''),
                    N' ', ISNULL(inc.Descripcion, N'')
                ) COLLATE Latin1_General_CI_AI
                """;

        StringBuilder where = new StringBuilder(" WHERE 1 = 1 ");
        for (int idx = 0; idx < tokens.size(); idx++) {
            where.append(" AND ").append(exprBusqueda).append(" LIKE :q").append(idx).append(" ESCAPE '!' ");
        }
        if (gravedadId != null && gravedadId > 0) {
            where.append(" AND inc.Gravedad_ID = :gravedadId ");
        }
        if (estadoPagoId != null && estadoPagoId > 0) {
            where.append(" AND inc.Estado_Pago_ID = :estadoPagoId ");
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            Query countQ = em.createNativeQuery("SELECT COUNT(*) " + joins + where);
            aplicarFiltrosListado(countQ, tokens, gravedadId, estadoPagoId);
            long total = ((Number) countQ.getSingleResult()).longValue();

            int totalPags = total <= 0 ? 1 : (int) Math.ceil((double) total / tam);
            if (pag > totalPags) pag = totalPags;
            int offset = (pag - 1) * tam;

            String selectSql = """
                    SELECT
                        inc.Incidencia_ID,
                        inc.Detalle_Alquiler_ID,
                        d.Reserva_ID,
                        d.Vehiculo_ID,
                        inc.Trabajador_ID,
                        inc.Gravedad_ID,
                        inc.Estado_Pago_ID,
                        inc.Descripcion,
                        COALESCE(evImg.Url, inc.Evidencia_URL) AS Evidencia_URL,
                        inc.Costo_Penalidad,
                        d.Subtotal_Vehiculo,
                        COALESCE(cn.Nombres + ' ' + cn.Apellidos, cj.Razon_Social, 'Cliente') AS Nombre_Cliente,
                        v.Placa,
                        v.Identificador,
                        m.Nombre + ' ' + mo.Nombre + ' (' + CAST(v.Anio AS VARCHAR(4)) + ')' AS Vehiculo_Desc,
                        t.Nombres + ' ' + t.Apellidos AS Nombre_Trabajador,
                        g.Nombre  AS Nombre_Gravedad,
                        ep.Nombre AS Nombre_Estado_Pago,
                        (SELECT COUNT(*) FROM dbo.Incidencia_Evidencia ie WHERE ie.Incidencia_ID = inc.Incidencia_ID) AS Total_Evidencias,
                        r.Fecha_Creacion
                    """ + joins + """
                    OUTER APPLY (
                        SELECT TOP (1) ie.Url
                        FROM dbo.Incidencia_Evidencia ie
                        WHERE ie.Incidencia_ID = inc.Incidencia_ID
                        ORDER BY ie.Incidencia_Evidencia_ID ASC
                    ) evImg
                    """ + where + """
                    ORDER BY inc.Incidencia_ID DESC
                    OFFSET :offset ROWS FETCH NEXT :tamano ROWS ONLY
                    """;

            Query dataQ = em.createNativeQuery(selectSql);
            aplicarFiltrosListado(dataQ, tokens, gravedadId, estadoPagoId);
            dataQ.setParameter("offset", offset);
            dataQ.setParameter("tamano", tam);

            List<Object[]> filas = dataQ.getResultList();
            List<Incidencia> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                lista.add(mapearIncidencia(r));
            }
            return Pagina.of(lista, pag, tam, total);
        } finally {
            em.close();
        }
    }

    private void aplicarFiltrosListado(Query query, List<String> tokens, Integer gravedadId, Integer estadoPagoId) {
        for (int idx = 0; idx < tokens.size(); idx++) {
            query.setParameter("q" + idx, "%" + escaparLike(tokens.get(idx)) + "%");
        }
        if (gravedadId != null && gravedadId > 0) {
            query.setParameter("gravedadId", gravedadId);
        }
        if (estadoPagoId != null && estadoPagoId > 0) {
            query.setParameter("estadoPagoId", estadoPagoId);
        }
    }

    static List<String> extraerTokensBusqueda(String q) {
        if (q == null) return List.of();
        String limpio = q.trim();
        if (limpio.isEmpty()) return List.of();
        String[] partes = limpio.split("\\s+");
        List<String> tokens = new ArrayList<>();
        for (String p : partes) {
            if (!p.isEmpty()) {
                tokens.add(p);
                if (tokens.size() >= 5) break;
            }
        }
        return tokens;
    }

    static String escaparLike(String s) {
        if (s == null) return "";
        return s.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_")
                .replace("[", "![");
    }

    @Override
    @SuppressWarnings("unchecked")
    public Incidencia obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_obtener_incidencia");
            entrada(sp, 1, Integer.class, id);
            List<Object[]> filas = sp.getResultList();
            return filas.isEmpty() ? null : mapearIncidencia(filas.get(0));
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Incidencia inc) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_insertar_incidencia");
            entrada(sp, 1, Integer.class, inc.getDetalleAlquilerId());
            entrada(sp, 2, Integer.class, inc.getTrabajadorId());
            entrada(sp, 3, Integer.class, inc.getGravedadId());
            entrada(sp, 4, Integer.class, inc.getEstadoPagoId());
            entrada(sp, 5, String.class,  inc.getDescripcion());
            entrada(sp, 6, String.class,  inc.getEvidenciaUrl());
            sp.registerStoredProcedureParameter(7, Integer.class,    ParameterMode.OUT);
            sp.registerStoredProcedureParameter(8, BigDecimal.class, ParameterMode.OUT);
            entrada(sp, 9, BigDecimal.class, inc.getCostoPenalidad());
            sp.execute();

            inc.setIncidenciaId(entero(sp.getOutputParameterValue(7)));
            inc.setCostoPenalidad(decimal(sp.getOutputParameterValue(8)));
        });
    }

    @Override
    public void actualizar(Incidencia inc) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_actualizar_incidencia");
            entrada(sp, 1, Integer.class, inc.getIncidenciaId());
            entrada(sp, 2, Integer.class, inc.getDetalleAlquilerId());
            entrada(sp, 3, Integer.class, inc.getTrabajadorId());
            entrada(sp, 4, Integer.class, inc.getGravedadId());
            entrada(sp, 5, Integer.class, inc.getEstadoPagoId());
            entrada(sp, 6, String.class,  inc.getDescripcion());
            sp.registerStoredProcedureParameter(7, BigDecimal.class, ParameterMode.OUT);
            entrada(sp, 8, BigDecimal.class, inc.getCostoPenalidad());
            sp.execute();

            inc.setCostoPenalidad(decimal(sp.getOutputParameterValue(7)));
        });
    }

    @Override
    public void cambiarEstadoPago(int incidenciaId, int estadoPagoId) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_cambiar_estado_pago_incidencia");
            entrada(sp, 1, Integer.class, incidenciaId);
            entrada(sp, 2, Integer.class, estadoPagoId);
            sp.execute();
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<GravedadIncidencia> listarGravedades() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_gravedades_incidencia", GravedadIncidencia.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<EstadoPago> listarEstadosPago() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_estados_pago", EstadoPago.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<DetalleAlquilerOpcion> listarDetallesAlquilerElegibles() {
        EntityManager em = JPAUtil.getEntityManager();
        List<DetalleAlquilerOpcion> lista = new ArrayList<>();
        try {
            List<Object[]> filas = em.createStoredProcedureQuery("sp_listar_detalles_alquiler_incidencia").getResultList();
            for (Object[] r : filas) {
                lista.add(new DetalleAlquilerOpcion(
                        entero(r[0]), entero(r[1]), entero(r[2]), str(r[3]),
                        str(r[4]), str(r[5]), str(r[6]), str(r[7]), decimal(r[8])
                ));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<IncidenciaEvidencia> listarEvidencias(int incidenciaId) {
        EntityManager em = JPAUtil.getEntityManager();
        List<IncidenciaEvidencia> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_evidencias_incidencia");
            entrada(sp, 1, Integer.class, incidenciaId);
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                IncidenciaEvidencia ev = new IncidenciaEvidencia();
                ev.setIncidenciaEvidenciaId(entero(r[0]));
                ev.setIncidenciaId(entero(r[1]));
                ev.setUrl(str(r[2]));
                ev.setPublicId(str(r[3]));
                if (r.length > 4 && r[4] != null) {
                    if (r[4] instanceof Timestamp ts) ev.setFechaRegistro(ts.toLocalDateTime());
                    else if (r[4] instanceof LocalDateTime ldt) ev.setFechaRegistro(ldt);
                }
                lista.add(ev);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public IncidenciaEvidencia insertarEvidencia(IncidenciaEvidencia evidencia) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_insertar_incidencia_evidencia");
            entrada(sp, 1, Integer.class, evidencia.getIncidenciaId());
            entrada(sp, 2, String.class,  evidencia.getUrl());
            entrada(sp, 3, String.class,  evidencia.getPublicId());
            sp.registerStoredProcedureParameter(4, Integer.class, ParameterMode.OUT);
            sp.execute();
            evidencia.setIncidenciaEvidenciaId(entero(sp.getOutputParameterValue(4)));
        });
        return evidencia;
    }

    @Override
    public String eliminarEvidencia(int incidenciaId, int evidenciaId) {
        final String[] publicId = new String[1];
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_eliminar_incidencia_evidencia");
            entrada(sp, 1, Integer.class, evidenciaId);
            sp.registerStoredProcedureParameter(2, String.class, ParameterMode.OUT);
            entrada(sp, 3, Integer.class, incidenciaId > 0 ? incidenciaId : null);
            sp.execute();
            publicId[0] = str(sp.getOutputParameterValue(2));
        });
        return publicId[0];
    }

    // ===================== MÉTODOS DE APOYO =====================

    private Incidencia mapearIncidencia(Object[] r) {
        Incidencia i = new Incidencia();
        i.setIncidenciaId(entero(r[0]));
        i.setDetalleAlquilerId(entero(r[1]));
        i.setReservaId(entero(r[2]));
        i.setVehiculoId(entero(r[3]));
        i.setTrabajadorId(entero(r[4]));
        i.setGravedadId(entero(r[5]));
        i.setEstadoPagoId(entero(r[6]));
        i.setDescripcion(str(r[7]));
        i.setEvidenciaUrl(str(r[8]));
        i.setCostoPenalidad(decimal(r[9]));
        i.setSubtotalVehiculo(decimal(r[10]));
        i.setNombreCliente(str(r[11]));
        i.setPlacaVehiculo(str(r[12]));
        i.setIdentificadorVehiculo(str(r[13]));
        i.setVehiculoDescripcion(str(r[14]));
        i.setNombreTrabajador(str(r[15]));
        i.setNombreGravedad(str(r[16]));
        i.setNombreEstadoPago(str(r[17]));
        if (r.length > 18) {
            i.setTotalEvidencias(entero(r[18]));
        }
        if (r.length > 19) {
            i.setCodigoReserva(CodigoFormato.reservaAlquiler(i.getReservaId(), fechaHora(r[19])));
        }
        return i;
    }

    private LocalDateTime fechaHora(Object o) {
        if (o == null) return null;
        if (o instanceof Timestamp ts) return ts.toLocalDateTime();
        if (o instanceof LocalDateTime ldt) return ldt;
        return null;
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

    private BigDecimal decimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        return (o instanceof BigDecimal b) ? b : new BigDecimal(o.toString());
    }
}
