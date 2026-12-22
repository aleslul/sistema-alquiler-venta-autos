package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.ReservaVentaDAO;
import com.becerra.alquilerventa.modelo.ReservaVenta;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.Pagina;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.Query;
import jakarta.persistence.StoredProcedureQuery;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservaVentaDAOImpl implements ReservaVentaDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<ReservaVenta> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        List<ReservaVenta> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_reservas_venta");
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                ReservaVenta rv = new ReservaVenta();
                int id = entero(r[0]);
                LocalDateTime creacion = fechaHora(r[1]);
                String estado = str(r[2]);

                rv.setReservaId(id);
                rv.setFechaCreacion(creacion);
                rv.setNombreEstado(estado);
                rv.setTipoReserva("Venta");
                rv.setPrecioAcordado(decimal(r[3]));
                rv.setMontoSeparacion(decimal(r[4]));
                rv.setFechaEntregaPactada(fecha(r[5]));
                rv.setNombreCliente(str(r[6]) != null ? str(r[6]).trim() : "");
                rv.setIdentificadorVehiculo(VehiculoIdentificador.mostrar(str(r[7])));
                rv.setNombreModalidad(str(r[8]));
                rv.setNombreSucursalEntrega(str(r[9]));
                rv.setCodigoFormateado(CodigoFormato.reservaVenta(id, creacion));
                rv.setToken(IdCodec.encode(IdCodec.ENTIDAD_RESERVA_VENTA, id));
                rv.setTokenComprobante(IdCodec.encode(IdCodec.ENTIDAD_COMPROBANTE_VENTA, id));

                lista.add(rv);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagina<ReservaVenta> listarPaginado(String q, String estado, int pagina, int tamano) {
        int tam = Math.max(1, tamano);
        int pag = Math.max(1, pagina);
        String texto = q == null ? "" : q.trim();
        String est = estado == null ? "" : estado.trim();
        String colId = VehiculoIdentificador.SQL_COLUMNA;

        String joins = """
                FROM dbo.Reserva_Venta rv
                INNER JOIN dbo.Reserva r           ON r.Reserva_ID = rv.Reserva_ID
                INNER JOIN dbo.Estado_Reserva er   ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                INNER JOIN dbo.Persona p           ON p.Persona_ID = r.Cliente_ID
                LEFT JOIN dbo.Cliente_Natural cn   ON cn.Cliente_ID = p.Persona_ID
                LEFT JOIN dbo.Cliente_Juridico cj  ON cj.Cliente_ID = p.Persona_ID
                INNER JOIN dbo.Vehiculo v          ON v.Vehiculo_ID = rv.Vehiculo_ID
                INNER JOIN dbo.Modelo mo           ON mo.Modelo_ID = v.Modelo_ID
                INNER JOIN dbo.Marca ma            ON ma.Marca_ID = mo.Marca_ID
                INNER JOIN dbo.Modalidad_Compra mc ON mc.Modalidad_Compra_ID = rv.Modalidad_Compra_ID
                INNER JOIN dbo.Sucursal s          ON s.Sucursal_ID = rv.Sucursal_Entrega_ID
                """;

        StringBuilder where = new StringBuilder(" WHERE 1 = 1 ");
        if (!texto.isEmpty()) {
            where.append("""
                      AND (
                            COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) LIKE :q
                         OR p.Numero_Documento LIKE :q
                         OR %s LIKE :q
                         OR (ma.Nombre + ' ' + mo.Nombre) LIKE :q
                         OR s.Nombre LIKE :q
                         OR CONCAT('RV-', YEAR(r.Fecha_Creacion), '-', RIGHT('000000' + CAST(r.Reserva_ID AS VARCHAR(10)), 6)) LIKE :q
                      )
                    """.formatted(colId));
        }
        if (!est.isEmpty() && !"TODOS".equalsIgnoreCase(est)) {
            where.append(" AND er.Nombre = :estado ");
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            Query countQ = em.createNativeQuery("SELECT COUNT(*) " + joins + where);
            aplicarFiltros(countQ, texto, est);
            long total = ((Number) countQ.getSingleResult()).longValue();

            int totalPags = total <= 0 ? 1 : (int) Math.ceil((double) total / tam);
            if (pag > totalPags) pag = totalPags;
            int offset = (pag - 1) * tam;

            String selectSql = """
                    SELECT r.Reserva_ID,
                           r.Fecha_Creacion,
                           er.Nombre AS Estado_Reserva,
                           rv.Precio_Acordado,
                           rv.Monto_Separacion,
                           rv.Fecha_Entrega_Pactada,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Nombre_Cliente,
                           %s AS Identificador_Vehiculo,
                           mc.Nombre AS Modalidad_Compra,
                           s.Nombre AS Sucursal_Entrega,
                           ma.Nombre + ' ' + mo.Nombre + ' (' + CAST(v.Anio AS VARCHAR(4)) + ')' AS Descripcion_Vehiculo
                    """.formatted(colId) + joins + where + """
                    ORDER BY r.Fecha_Creacion DESC
                    OFFSET :offset ROWS FETCH NEXT :tamano ROWS ONLY
                    """;

            Query dataQ = em.createNativeQuery(selectSql);
            aplicarFiltros(dataQ, texto, est);
            dataQ.setParameter("offset", offset);
            dataQ.setParameter("tamano", tam);

            List<Object[]> filas = dataQ.getResultList();
            List<ReservaVenta> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                ReservaVenta rv = new ReservaVenta();
                int id = entero(r[0]);
                LocalDateTime creacion = fechaHora(r[1]);

                rv.setReservaId(id);
                rv.setFechaCreacion(creacion);
                rv.setNombreEstado(str(r[2]));
                rv.setTipoReserva("Venta");
                rv.setPrecioAcordado(decimal(r[3]));
                rv.setMontoSeparacion(decimal(r[4]));
                rv.setFechaEntregaPactada(fecha(r[5]));
                rv.setNombreCliente(str(r[6]) != null ? str(r[6]).trim() : "");
                rv.setIdentificadorVehiculo(VehiculoIdentificador.mostrar(str(r[7])));
                rv.setNombreModalidad(str(r[8]));
                rv.setNombreSucursalEntrega(str(r[9]));
                rv.setDescripcionVehiculo(str(r[10]));
                rv.setCodigoFormateado(CodigoFormato.reservaVenta(id, creacion));
                rv.setToken(IdCodec.encode(IdCodec.ENTIDAD_RESERVA_VENTA, id));
                rv.setTokenComprobante(IdCodec.encode(IdCodec.ENTIDAD_COMPROBANTE_VENTA, id));
                lista.add(rv);
            }
            return Pagina.of(lista, pag, tam, total);
        } finally {
            em.close();
        }
    }

    private void aplicarFiltros(Query q, String texto, String est) {
        if (!texto.isEmpty()) q.setParameter("q", "%" + texto + "%");
        if (!est.isEmpty() && !"TODOS".equalsIgnoreCase(est)) q.setParameter("estado", est);
    }

    @Override
    @SuppressWarnings("unchecked")
    public ReservaVenta obtenerPorId(int reservaId) {
        EntityManager em = JPAUtil.getEntityManager();
        String colId = VehiculoIdentificador.SQL_COLUMNA;
        try {
            String sql = """
                    SELECT r.Reserva_ID,
                           r.Fecha_Creacion,
                           er.Nombre AS Estado_Reserva,
                           rv.Precio_Acordado,
                           rv.Monto_Separacion,
                           rv.Fecha_Entrega_Pactada,
                           rv.Fecha_Hora_Entrega_Real,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Nombre_Cliente,
                           td.Nombre + ' ' + p.Numero_Documento AS Documento_Cliente,
                           %s AS Identificador_Vehiculo,
                           ma.Nombre + ' ' + mo.Nombre + ' (' + CAST(v.Anio AS VARCHAR(4)) + ')' AS Descripcion_Vehiculo,
                           mc.Nombre AS Modalidad_Compra,
                           s.Nombre AS Sucursal_Entrega
                    FROM dbo.Reserva_Venta rv
                    INNER JOIN dbo.Reserva r           ON r.Reserva_ID = rv.Reserva_ID
                    INNER JOIN dbo.Estado_Reserva er   ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    INNER JOIN dbo.Persona p           ON p.Persona_ID = r.Cliente_ID
                    INNER JOIN dbo.Tipo_Documento td   ON td.Tipo_Documento_ID = p.Tipo_Documento_ID
                    LEFT JOIN dbo.Cliente_Natural cn   ON cn.Cliente_ID = p.Persona_ID
                    LEFT JOIN dbo.Cliente_Juridico cj  ON cj.Cliente_ID = p.Persona_ID
                    INNER JOIN dbo.Vehiculo v          ON v.Vehiculo_ID = rv.Vehiculo_ID
                    INNER JOIN dbo.Modelo mo           ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma            ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Modalidad_Compra mc ON mc.Modalidad_Compra_ID = rv.Modalidad_Compra_ID
                    INNER JOIN dbo.Sucursal s          ON s.Sucursal_ID = rv.Sucursal_Entrega_ID
                    WHERE rv.Reserva_ID = :id
                    """.formatted(colId);
            List<Object[]> filas = em.createNativeQuery(sql)
                    .setParameter("id", reservaId)
                    .getResultList();
            if (filas.isEmpty()) {
                return null;
            }
            Object[] r = filas.get(0);
            ReservaVenta rv = new ReservaVenta();
            int id = entero(r[0]);
            LocalDateTime creacion = fechaHora(r[1]);

            rv.setReservaId(id);
            rv.setFechaCreacion(creacion);
            rv.setNombreEstado(str(r[2]));
            rv.setPrecioAcordado(decimal(r[3]));
            rv.setMontoSeparacion(decimal(r[4]));
            rv.setFechaEntregaPactada(fecha(r[5]));
            rv.setFechaHoraEntregaReal(fechaHora(r[6]));
            rv.setNombreCliente(str(r[7]));
            rv.setDocumentoCliente(str(r[8]));
            rv.setIdentificadorVehiculo(VehiculoIdentificador.mostrar(str(r[9])));
            rv.setDescripcionVehiculo(str(r[10]));
            rv.setNombreModalidad(str(r[11]));
            rv.setNombreSucursalEntrega(str(r[12]));
            rv.setCodigoFormateado(CodigoFormato.reservaVenta(id, creacion));
            rv.setToken(IdCodec.encode(IdCodec.ENTIDAD_RESERVA_VENTA, id));
            rv.setTokenComprobante(IdCodec.encode(IdCodec.ENTIDAD_COMPROBANTE_VENTA, id));
            return rv;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object[]> detalleTransacciones(int reservaId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT tt.Nombre,
                           t.Monto,
                           CONVERT(VARCHAR(16), t.Fecha, 120),
                           ep.Nombre,
                           ISNULL(tr.Nombres + ' ' + tr.Apellidos, '—')
                    FROM dbo.Transaccion t
                    INNER JOIN dbo.Tipo_Transaccion tt ON tt.Tipo_Transaccion_ID = t.Tipo_Transaccion_ID
                    INNER JOIN dbo.Estado_Pago ep      ON ep.Estado_Pago_ID = t.Estado_Pago_ID
                    LEFT JOIN dbo.Trabajador tr        ON tr.Trabajador_ID = t.Trabajador_ID
                    WHERE t.Reserva_ID = :id
                    ORDER BY t.Transaccion_ID
                    """;
            return em.createNativeQuery(sql).setParameter("id", reservaId).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public void registrarReserva(ReservaVenta rv, int trabajadorId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_registrar_reserva_venta");
            sp.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(2, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(3, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(4, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(5, BigDecimal.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(6, BigDecimal.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(7, LocalDate.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(8, Integer.class, ParameterMode.IN);

            sp.setParameter(1, rv.getClienteId());
            sp.setParameter(2, rv.getVehiculoId());
            sp.setParameter(3, rv.getSucursalEntregaId());
            sp.setParameter(4, rv.getModalidadCompraId());
            sp.setParameter(5, rv.getPrecioAcordado());
            sp.setParameter(6, rv.getMontoSeparacion());
            sp.setParameter(7, rv.getFechaEntregaPactada());
            sp.setParameter(8, trabajadorId);

            sp.execute();
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void cancelarReserva(int reservaId, int trabajadorId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_cancelar_reserva");
            sp.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(2, Integer.class, ParameterMode.IN);
            sp.setParameter(1, reservaId);
            sp.setParameter(2, trabajadorId);
            sp.execute();
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void liquidarVenta(int reservaId, int trabajadorId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_liquidar_venta");
            sp.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(2, Integer.class, ParameterMode.IN);
            sp.setParameter(1, reservaId);
            sp.setParameter(2, trabajadorId);
            sp.execute();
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
        return o instanceof BigDecimal b ? b : new BigDecimal(o.toString());
    }

    private LocalDate fecha(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDate ld) return ld;
        if (o instanceof Date d) return d.toLocalDate();
        if (o instanceof Timestamp ts) return ts.toLocalDateTime().toLocalDate();
        return LocalDate.parse(o.toString().substring(0, 10));
    }

    private LocalDateTime fechaHora(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDateTime ldt) return ldt;
        if (o instanceof Timestamp ts) return ts.toLocalDateTime();
        return Timestamp.valueOf(o.toString()).toLocalDateTime();
    }
}
