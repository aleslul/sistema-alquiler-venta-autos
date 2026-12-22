package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.ReservaAlquilerDAO;
import com.becerra.alquilerventa.modelo.AccesorioDisponible;
import com.becerra.alquilerventa.modelo.ReservaAlquiler;
import com.becerra.alquilerventa.modelo.VehiculoDisponible;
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
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservaAlquilerDAOImpl implements ReservaAlquilerDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<ReservaAlquiler> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createStoredProcedureQuery("sp_listar_reservas_alquiler").getResultList();
            List<ReservaAlquiler> lista = new ArrayList<>();
            for (Object[] r : filas) {
                ReservaAlquiler ra = new ReservaAlquiler();
                ra.setReservaId(entero(r[0]));
                ra.setFechaCreacion(fecha(r[1]));
                ra.setNombreEstado(str(r[2]));
                ra.setMontoTotal(decimal(r[3]));
                ra.setNombreCliente(str(r[4]));
                ra.setNombreSucursalRecogida(str(r[5]));
                ra.setNombreSucursalDevolucion(str(r[6]));
                ra.setFechaHoraRecogida(fecha(r[7]));
                ra.setFechaHoraDevPrevista(fecha(r[8]));
                ra.setCantidadVehiculos(entero(r[9]));
                ra.setIdentificadoresVehiculos(VehiculoIdentificador.mostrar(str(r[10])));
                ra.setDepositoGarantia(decimal(r[11]));
                ra.setCodigoFormateado(CodigoFormato.reservaAlquiler(ra.getReservaId(), ra.getFechaCreacion()));
                ra.setToken(IdCodec.encode(IdCodec.ENTIDAD_RESERVA_ALQUILER, ra.getReservaId()));
                ra.setTokenComprobante(IdCodec.encode(IdCodec.ENTIDAD_COMPROBANTE_ALQUILER, ra.getReservaId()));
                lista.add(ra);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Pagina<ReservaAlquiler> listarPaginado(String q, String estado, int pagina, int tamano) {
        int tam = Math.max(1, tamano);
        int pag = Math.max(1, pagina);
        String texto = q == null ? "" : q.trim();
        String est = estado == null ? "" : estado.trim();
        String colId = VehiculoIdentificador.SQL_COLUMNA;

        String joins = """
                FROM dbo.Reserva r
                INNER JOIN dbo.Reserva_Alquiler ra ON ra.Reserva_ID = r.Reserva_ID
                INNER JOIN dbo.Estado_Reserva er   ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                INNER JOIN dbo.Sucursal sr         ON sr.Sucursal_ID = ra.Sucursal_Recogida_ID
                INNER JOIN dbo.Sucursal sd         ON sd.Sucursal_ID = ra.Sucursal_Devolucion_ID
                INNER JOIN dbo.Persona p           ON p.Persona_ID = r.Cliente_ID
                LEFT JOIN dbo.Cliente_Natural cn   ON cn.Cliente_ID = r.Cliente_ID
                LEFT JOIN dbo.Cliente_Juridico cj  ON cj.Cliente_ID = r.Cliente_ID
                """;

        StringBuilder where = new StringBuilder(" WHERE 1 = 1 ");
        if (!texto.isEmpty()) {
            where.append("""
                      AND (
                            ISNULL(cn.Nombres + ' ' + cn.Apellidos, cj.Razon_Social) LIKE :q
                         OR p.Numero_Documento LIKE :q
                         OR sr.Nombre LIKE :q
                         OR sd.Nombre LIKE :q
                         OR CONCAT('RA-', YEAR(r.Fecha_Creacion), '-', RIGHT('000000' + CAST(r.Reserva_ID AS VARCHAR(10)), 6)) LIKE :q
                         OR EXISTS (
                                SELECT 1
                                FROM dbo.Detalle_Reserva_Alquiler d
                                INNER JOIN dbo.Vehiculo v ON v.Vehiculo_ID = d.Vehiculo_ID
                                WHERE d.Reserva_ID = r.Reserva_ID
                                  AND %s LIKE :q
                            )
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
                           r.Monto_Total,
                           ISNULL(cn.Nombres + ' ' + cn.Apellidos, cj.Razon_Social) AS Nombre_Cliente,
                           sr.Nombre AS Sucursal_Recogida,
                           sd.Nombre AS Sucursal_Devolucion,
                           ra.Fecha_Hora_Recogida,
                           ra.Fecha_Hora_Dev_Prevista,
                           (SELECT COUNT(*) FROM dbo.Detalle_Reserva_Alquiler d WHERE d.Reserva_ID = r.Reserva_ID) AS Cant_Vehiculos,
                           (SELECT STRING_AGG(%s, ', ')
                              FROM dbo.Detalle_Reserva_Alquiler d
                              INNER JOIN dbo.Vehiculo v ON v.Vehiculo_ID = d.Vehiculo_ID
                              WHERE d.Reserva_ID = r.Reserva_ID) AS Identificadores,
                           ISNULL((SELECT SUM(t.Monto)
                                     FROM dbo.Transaccion t
                                     INNER JOIN dbo.Tipo_Transaccion tt ON tt.Tipo_Transaccion_ID = t.Tipo_Transaccion_ID
                                     WHERE t.Reserva_ID = r.Reserva_ID AND tt.Nombre = N'Depósito Garantía'), 0) AS Deposito_Garantia
                    """.formatted(colId) + joins + where + """
                    ORDER BY r.Fecha_Creacion DESC
                    OFFSET :offset ROWS FETCH NEXT :tamano ROWS ONLY
                    """;

            Query dataQ = em.createNativeQuery(selectSql);
            aplicarFiltros(dataQ, texto, est);
            dataQ.setParameter("offset", offset);
            dataQ.setParameter("tamano", tam);

            List<Object[]> filas = dataQ.getResultList();
            List<ReservaAlquiler> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                ReservaAlquiler ra = new ReservaAlquiler();
                ra.setReservaId(entero(r[0]));
                ra.setFechaCreacion(fecha(r[1]));
                ra.setNombreEstado(str(r[2]));
                ra.setMontoTotal(decimal(r[3]));
                ra.setNombreCliente(str(r[4]));
                ra.setNombreSucursalRecogida(str(r[5]));
                ra.setNombreSucursalDevolucion(str(r[6]));
                ra.setFechaHoraRecogida(fecha(r[7]));
                ra.setFechaHoraDevPrevista(fecha(r[8]));
                ra.setCantidadVehiculos(entero(r[9]));
                ra.setIdentificadoresVehiculos(VehiculoIdentificador.mostrar(str(r[10])));
                ra.setDepositoGarantia(decimal(r[11]));
                ra.setCodigoFormateado(CodigoFormato.reservaAlquiler(ra.getReservaId(), ra.getFechaCreacion()));
                ra.setToken(IdCodec.encode(IdCodec.ENTIDAD_RESERVA_ALQUILER, ra.getReservaId()));
                ra.setTokenComprobante(IdCodec.encode(IdCodec.ENTIDAD_COMPROBANTE_ALQUILER, ra.getReservaId()));
                lista.add(ra);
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
    public ReservaAlquiler obtener(int reservaId) {
        EntityManager em = JPAUtil.getEntityManager();
        String colId = VehiculoIdentificador.SQL_COLUMNA;
        try {
            String sql = """
                    SELECT r.Reserva_ID,
                           r.Fecha_Creacion,
                           er.Nombre AS Estado_Reserva,
                           r.Monto_Total,
                           ISNULL(cn.Nombres + ' ' + cn.Apellidos, cj.Razon_Social) AS Nombre_Cliente,
                           sr.Nombre AS Sucursal_Recogida,
                           sd.Nombre AS Sucursal_Devolucion,
                           ra.Fecha_Hora_Recogida,
                           ra.Fecha_Hora_Dev_Prevista,
                           (SELECT COUNT(*) FROM dbo.Detalle_Reserva_Alquiler d WHERE d.Reserva_ID = r.Reserva_ID) AS Cant_Vehiculos,
                           (SELECT STRING_AGG(%s, ', ')
                              FROM dbo.Detalle_Reserva_Alquiler d
                              INNER JOIN dbo.Vehiculo v ON v.Vehiculo_ID = d.Vehiculo_ID
                              WHERE d.Reserva_ID = r.Reserva_ID) AS Identificadores,
                           ISNULL((SELECT SUM(t.Monto)
                                     FROM dbo.Transaccion t
                                     INNER JOIN dbo.Tipo_Transaccion tt ON tt.Tipo_Transaccion_ID = t.Tipo_Transaccion_ID
                                     WHERE t.Reserva_ID = r.Reserva_ID AND tt.Nombre = N'Depósito Garantía'), 0) AS Deposito_Garantia
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Reserva_Alquiler ra ON ra.Reserva_ID = r.Reserva_ID
                    INNER JOIN dbo.Estado_Reserva er   ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    INNER JOIN dbo.Sucursal sr         ON sr.Sucursal_ID = ra.Sucursal_Recogida_ID
                    INNER JOIN dbo.Sucursal sd         ON sd.Sucursal_ID = ra.Sucursal_Devolucion_ID
                    LEFT JOIN dbo.Cliente_Natural cn   ON cn.Cliente_ID = r.Cliente_ID
                    LEFT JOIN dbo.Cliente_Juridico cj  ON cj.Cliente_ID = r.Cliente_ID
                    WHERE r.Reserva_ID = :id
                    """.formatted(colId);
            List<Object[]> filas = em.createNativeQuery(sql).setParameter("id", reservaId).getResultList();
            if (filas.isEmpty()) {
                return null;
            }
            Object[] r = filas.get(0);
            ReservaAlquiler ra = new ReservaAlquiler();
            ra.setReservaId(entero(r[0]));
            ra.setFechaCreacion(fecha(r[1]));
            ra.setNombreEstado(str(r[2]));
            ra.setMontoTotal(decimal(r[3]));
            ra.setNombreCliente(str(r[4]));
            ra.setNombreSucursalRecogida(str(r[5]));
            ra.setNombreSucursalDevolucion(str(r[6]));
            ra.setFechaHoraRecogida(fecha(r[7]));
            ra.setFechaHoraDevPrevista(fecha(r[8]));
            ra.setCantidadVehiculos(entero(r[9]));
            ra.setIdentificadoresVehiculos(VehiculoIdentificador.mostrar(str(r[10])));
            ra.setDepositoGarantia(decimal(r[11]));
            ra.setCodigoFormateado(CodigoFormato.reservaAlquiler(ra.getReservaId(), ra.getFechaCreacion()));
            ra.setToken(IdCodec.encode(IdCodec.ENTIDAD_RESERVA_ALQUILER, ra.getReservaId()));
            ra.setTokenComprobante(IdCodec.encode(IdCodec.ENTIDAD_COMPROBANTE_ALQUILER, ra.getReservaId()));
            return ra;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Object[]> detalleVehiculos(int id) {
        String sql = """
                SELECT %s, ma.Nombre + ' ' + mo.Nombre, c.Nombres + ' ' + c.Apellidos,
                       c.Licencia_Conducir, CONVERT(VARCHAR(10), c.Fecha_Vencimiento_Licencia, 103),
                       d.Tarifa_Diaria_Aplicada, d.Subtotal_Vehiculo
                FROM dbo.Detalle_Reserva_Alquiler d
                INNER JOIN dbo.Vehiculo v  ON v.Vehiculo_ID = d.Vehiculo_ID
                INNER JOIN dbo.Modelo mo   ON mo.Modelo_ID = v.Modelo_ID
                INNER JOIN dbo.Marca ma    ON ma.Marca_ID = mo.Marca_ID
                INNER JOIN dbo.Conductor c ON c.Conductor_ID = d.Conductor_ID
                WHERE d.Reserva_ID = :id
                ORDER BY d.Detalle_Alquiler_ID
                """.formatted(VehiculoIdentificador.SQL_COLUMNA);
        return consulta(sql, id);
    }

    @Override
    public List<Object[]> detalleAccesorios(int id) {
        return consulta("SELECT a.Nombre, ra.Cantidad, a.Costo, ra.Subtotal_Accesorio "
                + "FROM Reserva_Accesorio ra INNER JOIN Accesorio a ON a.Accesorio_ID = ra.Accesorio_ID "
                + "WHERE ra.Reserva_ID = :id", id);
    }

    @Override
    public List<Object[]> detalleSeguro(int id) {
        return consulta("SELECT s.Nombre, s.Costo_Diario, rs.Costo_Aplicado "
                + "FROM Reserva_Seguro rs INNER JOIN Seguro s ON s.Seguro_ID = rs.Seguro_ID "
                + "WHERE rs.Reserva_ID = :id", id);
    }

    @Override
    public List<Object[]> detalleTransacciones(int id) {
        return consulta("SELECT tt.Nombre, t.Monto, CONVERT(VARCHAR(16), t.Fecha, 120), ep.Nombre, "
                + "ISNULL(tr.Nombres + ' ' + tr.Apellidos, '-') "
                + "FROM Transaccion t "
                + "INNER JOIN Tipo_Transaccion tt ON tt.Tipo_Transaccion_ID = t.Tipo_Transaccion_ID "
                + "INNER JOIN Estado_Pago ep ON ep.Estado_Pago_ID = t.Estado_Pago_ID "
                + "LEFT JOIN Trabajador tr ON tr.Trabajador_ID = t.Trabajador_ID "
                + "WHERE t.Reserva_ID = :id ORDER BY t.Transaccion_ID", id);
    }


    @Override
    @SuppressWarnings("unchecked")
    public List<VehiculoDisponible> vehiculosDisponibles(int sucursalId, LocalDateTime desde, LocalDateTime hasta) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_vehiculos_disponibles_alquiler");
            parametrosPeriodo(sp, sucursalId, desde, hasta);
            List<Object[]> filas = sp.getResultList();
            List<VehiculoDisponible> lista = new ArrayList<>();
            for (Object[] r : filas) {
                VehiculoDisponible v = new VehiculoDisponible();
                v.setVehiculoId(entero(r[0]));
                v.setIdentificador(VehiculoIdentificador.mostrar(str(r[1])));
                v.setMarca(str(r[2]));
                v.setModelo(str(r[3]));
                v.setAnio(entero(r[4]));
                v.setCategoria(str(r[5]));
                v.setTransmision(str(r[6]));
                v.setCombustible(str(r[7]));
                v.setNumPasajeros(entero(r[8]));
                v.setKilometraje(entero(r[9]));
                v.setTarifaDiaria(decimal(r[10]));
                v.setDepositoGarantia(decimal(r[11]));
                v.setToken(IdCodec.encode(IdCodec.ENTIDAD_VEHICULO, v.getVehiculoId()));
                lista.add(v);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<AccesorioDisponible> accesoriosDisponibles(int sucursalId, LocalDateTime desde, LocalDateTime hasta) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_accesorios_disponibles_alquiler");
            parametrosPeriodo(sp, sucursalId, desde, hasta);
            List<Object[]> filas = sp.getResultList();
            List<AccesorioDisponible> lista = new ArrayList<>();
            for (Object[] r : filas) {
                AccesorioDisponible a = new AccesorioDisponible();
                a.setAccesorioId(entero(r[0]));
                a.setNombre(str(r[1]));
                a.setCosto(decimal(r[2]));
                a.setTipoCobro(str(r[3]));
                a.setStockPeriodo(entero(r[4]));
                lista.add(a);
            }
            return lista;
        } finally {
            em.close();
        }
    }


    @Override
    public int registrar(ReservaAlquiler ra, String vehiculosJson, String accesoriosJson, int seguroId, int trabajadorId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_registrar_reserva_alquiler");
            entrada(sp, 1, Integer.class, ra.getClienteId());
            entrada(sp, 2, Integer.class, ra.getSucursalRecogidaId());
            entrada(sp, 3, Integer.class, ra.getSucursalDevolucionId());
            entrada(sp, 4, LocalDateTime.class, ra.getFechaHoraRecogida());
            entrada(sp, 5, LocalDateTime.class, ra.getFechaHoraDevPrevista());
            entrada(sp, 6, Integer.class, seguroId);
            entrada(sp, 7, String.class, vehiculosJson);
            entrada(sp, 8, String.class, accesoriosJson);
            entrada(sp, 9, Integer.class, trabajadorId);
            sp.registerStoredProcedureParameter(10, Integer.class, ParameterMode.OUT);
            sp.execute();
            Integer id = (Integer) sp.getOutputParameterValue(10);
            tx.commit();
            return id == null ? 0 : id;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }


    @Override
    public List<Object[]> listarClientes() {
        return consulta("SELECT c.Cliente_ID, ISNULL(cn.Nombres + ' ' + cn.Apellidos, cj.Razon_Social) + ' - ' + p.Numero_Documento "
                + "FROM Cliente c INNER JOIN Persona p ON p.Persona_ID = c.Cliente_ID "
                + "LEFT JOIN Cliente_Natural cn ON cn.Cliente_ID = c.Cliente_ID "
                + "LEFT JOIN Cliente_Juridico cj ON cj.Cliente_ID = c.Cliente_ID "
                + "WHERE p.Estado_Usuario_ID = (SELECT Estado_Usuario_ID FROM Estado_Usuario WHERE Nombre = 'Activo') "
                + "ORDER BY 2", null);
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
    public List<Object[]> listarSucursales() {
        return consulta("SELECT Sucursal_ID, Nombre FROM Sucursal "
                + "WHERE Estado_Sucursal_ID = (SELECT Estado_Sucursal_ID FROM Estado_Sucursal WHERE Nombre = 'Activo') "
                + "ORDER BY Nombre", null);
    }

    @Override
    public List<Object[]> listarSeguros() {
        return consulta("SELECT Seguro_ID, Nombre, Costo_Diario, Responsabilidad_Danios, Limite_Kilometraje "
                + "FROM Seguro ORDER BY Costo_Diario", null);
    }


    @SuppressWarnings("unchecked")
    private List<Object[]> consulta(String sql, Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            var q = em.createNativeQuery(sql);
            if (id != null) q.setParameter("id", id);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    private void parametrosPeriodo(StoredProcedureQuery sp, int sucursalId, LocalDateTime desde, LocalDateTime hasta) {
        entrada(sp, 1, Integer.class, sucursalId);
        entrada(sp, 2, LocalDateTime.class, desde);
        entrada(sp, 3, LocalDateTime.class, hasta);
    }

    private void entrada(StoredProcedureQuery sp, int posicion, Class<?> tipo, Object valor) {
        sp.registerStoredProcedureParameter(posicion, tipo, ParameterMode.IN);
        sp.setParameter(posicion, valor);
    }

    private String str(Object o) { return o == null ? null : o.toString(); }

    private int entero(Object o) { return o == null ? 0 : ((Number) o).intValue(); }

    private BigDecimal decimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        return o instanceof BigDecimal b ? b : new BigDecimal(o.toString());
    }

    private LocalDateTime fecha(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDateTime ldt) return ldt;
        if (o instanceof Timestamp ts) return ts.toLocalDateTime();
        return Timestamp.valueOf(o.toString()).toLocalDateTime();
    }
}
