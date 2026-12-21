package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.ProformaVentaDAO;
import com.becerra.alquilerventa.servicio.ProformaDatos;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ProformaVentaDAOImpl implements ProformaVentaDAO {

    @Override
    @SuppressWarnings("unchecked")
    public ProformaDatos obtenerPorReservaId(int reservaId, String asesorRespaldo) {
        EntityManager em = JPAUtil.getEntityManager();
        String colId = VehiculoIdentificador.SQL_COLUMNA;
        try {
            String sql = """
                    SELECT r.Reserva_ID,
                           r.Fecha_Creacion,
                           er.Nombre AS Estado_Reserva,
                           rv.Fecha_Entrega_Pactada,
                           e.Razon_Social AS Empresa_Razon_Social,
                           e.RUC AS Empresa_RUC,
                           e.Logo_URL AS Empresa_Logo_URL,
                           s.Nombre AS Sucursal_Nombre,
                           s.Direccion AS Sucursal_Direccion,
                           c.Tipo_Cliente,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Cliente_Nombre,
                           cj.Representante_Legal,
                           td.Nombre AS Tipo_Documento,
                           p.Numero_Documento,
                           p.Direccion AS Cliente_Direccion,
                           p.Telefono AS Cliente_Telefono,
                           p.Correo AS Cliente_Correo,
                           ma.Nombre AS Vehiculo_Marca,
                           mo.Nombre AS Vehiculo_Modelo,
                           v.Anio,
                           cv.Nombre AS Condicion,
                           v.Kilometraje_Actual,
                           tc.Nombre AS Combustible,
                           tt.Nombre AS Transmision,
                           v.Num_Pasajeros,
                           v.Num_Puertas,
                           vv.Meses_Garantia,
                           %s AS Vehiculo_Identificador,
                           rv.Precio_Acordado,
                           rv.Monto_Separacion,
                           mc.Nombre AS Modalidad_Compra,
                           (SELECT TOP 1 tr.Nombres + ' ' + tr.Apellidos
                            FROM dbo.Transaccion tx
                            INNER JOIN dbo.Trabajador tr ON tr.Trabajador_ID = tx.Trabajador_ID
                            WHERE tx.Reserva_ID = r.Reserva_ID
                            ORDER BY tx.Transaccion_ID ASC) AS Asesor_Nombre
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Reserva_Venta rv      ON rv.Reserva_ID = r.Reserva_ID
                    INNER JOIN dbo.Estado_Reserva er     ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    INNER JOIN dbo.Cliente c             ON c.Cliente_ID = r.Cliente_ID
                    INNER JOIN dbo.Persona p             ON p.Persona_ID = c.Cliente_ID
                    INNER JOIN dbo.Tipo_Documento td     ON td.Tipo_Documento_ID = p.Tipo_Documento_ID
                    LEFT JOIN dbo.Cliente_Natural cn     ON cn.Cliente_ID = c.Cliente_ID
                    LEFT JOIN dbo.Cliente_Juridico cj    ON cj.Cliente_ID = c.Cliente_ID
                    INNER JOIN dbo.Vehiculo v            ON v.Vehiculo_ID = rv.Vehiculo_ID
                    INNER JOIN dbo.Vehiculo_Venta vv     ON vv.Vehiculo_ID = v.Vehiculo_ID
                    INNER JOIN dbo.Condicion_Vehiculo cv ON cv.Condicion_Vehiculo_ID = vv.Condicion_Vehiculo_ID
                    INNER JOIN dbo.Modelo mo             ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma              ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Tipo_Combustible tc   ON tc.Tipo_Combustible_ID = v.Tipo_Combustible_ID
                    INNER JOIN dbo.Tipo_Transmision tt   ON tt.Tipo_Transmision_ID = v.Tipo_Transmision_ID
                    INNER JOIN dbo.Sucursal s            ON s.Sucursal_ID = rv.Sucursal_Entrega_ID
                    INNER JOIN dbo.Empresa e             ON e.Empresa_ID = s.Empresa_ID
                    INNER JOIN dbo.Modalidad_Compra mc   ON mc.Modalidad_Compra_ID = rv.Modalidad_Compra_ID
                    WHERE r.Reserva_ID = :id
                    """.formatted(colId);

            List<Object[]> filas = em.createNativeQuery(sql)
                    .setParameter("id", reservaId)
                    .getResultList();
            if (filas.isEmpty()) {
                return null;
            }

            Object[] r = filas.get(0);
            int id = entero(r[0]);
            LocalDateTime fechaCreacion = fechaHora(r[1]);
            LocalDate fechaEmision = fechaCreacion != null ? fechaCreacion.toLocalDate() : LocalDate.now();
            String asesor = str(r[31]);
            if (asesor == null || asesor.isBlank()) {
                asesor = asesorRespaldo;
            }

            return new ProformaDatos(
                    CodigoFormato.proforma(id, fechaCreacion),
                    false,
                    str(r[2]),
                    fechaEmision,
                    fecha(r[3]),
                    str(r[4]),
                    str(r[5]),
                    str(r[6]),
                    str(r[7]),
                    str(r[8]),
                    str(r[9]),
                    str(r[10]),
                    str(r[11]),
                    str(r[12]),
                    str(r[13]),
                    str(r[14]),
                    str(r[15]),
                    str(r[16]),
                    str(r[17]),
                    str(r[18]),
                    entero(r[19]),
                    str(r[20]),
                    entero(r[21]),
                    str(r[22]),
                    str(r[23]),
                    entero(r[24]),
                    entero(r[25]),
                    entero(r[26]),
                    VehiculoIdentificador.mostrar(str(r[27])),
                    decimal(r[28]),
                    decimal(r[29]),
                    str(r[30]),
                    asesor
            );
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public ProformaDatos construirBorrador(
            int clienteId,
            int vehiculoId,
            int sucursalId,
            int modalidadId,
            BigDecimal precioAcordado,
            BigDecimal montoSeparacion,
            LocalDate fechaEntregaPactada,
            String nombreAsesor) {
        EntityManager em = JPAUtil.getEntityManager();
        String colId = VehiculoIdentificador.SQL_COLUMNA;
        try {
            String sqlCliente = """
                    SELECT c.Tipo_Cliente,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social),
                           cj.Representante_Legal,
                           td.Nombre,
                           p.Numero_Documento,
                           p.Direccion,
                           p.Telefono,
                           p.Correo
                    FROM dbo.Cliente c
                    INNER JOIN dbo.Persona p         ON p.Persona_ID = c.Cliente_ID
                    INNER JOIN dbo.Estado_Usuario eu ON eu.Estado_Usuario_ID = p.Estado_Usuario_ID
                    INNER JOIN dbo.Tipo_Documento td ON td.Tipo_Documento_ID = p.Tipo_Documento_ID
                    LEFT JOIN dbo.Cliente_Natural cn ON cn.Cliente_ID = c.Cliente_ID
                    LEFT JOIN dbo.Cliente_Juridico cj ON cj.Cliente_ID = c.Cliente_ID
                    WHERE c.Cliente_ID = :id AND eu.Nombre = 'Activo'
                    """;
            List<Object[]> cliFilas = em.createNativeQuery(sqlCliente).setParameter("id", clienteId).getResultList();
            if (cliFilas.isEmpty()) return null;
            Object[] cli = cliFilas.get(0);

            String sqlVehiculo = """
                    SELECT ma.Nombre,
                           mo.Nombre,
                           v.Anio,
                           cv.Nombre,
                           v.Kilometraje_Actual,
                           tc.Nombre,
                           tt.Nombre,
                           v.Num_Pasajeros,
                           v.Num_Puertas,
                           vv.Meses_Garantia,
                           %s,
                           vv.Precio_Venta
                    FROM dbo.Vehiculo v
                    INNER JOIN dbo.Vehiculo_Venta vv      ON vv.Vehiculo_ID = v.Vehiculo_ID
                    INNER JOIN dbo.Condicion_Vehiculo cv  ON cv.Condicion_Vehiculo_ID = vv.Condicion_Vehiculo_ID
                    INNER JOIN dbo.Modelo mo              ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma               ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Tipo_Combustible tc    ON tc.Tipo_Combustible_ID = v.Tipo_Combustible_ID
                    INNER JOIN dbo.Tipo_Transmision tt    ON tt.Tipo_Transmision_ID = v.Tipo_Transmision_ID
                    WHERE v.Vehiculo_ID = :id AND v.Modalidad = 'Venta'
                    """.formatted(colId);
            List<Object[]> vehFilas = em.createNativeQuery(sqlVehiculo).setParameter("id", vehiculoId).getResultList();
            if (vehFilas.isEmpty()) return null;
            Object[] veh = vehFilas.get(0);

            String sqlSucursal = """
                    SELECT e.Razon_Social, e.RUC, e.Logo_URL, s.Nombre, s.Direccion
                    FROM dbo.Sucursal s
                    INNER JOIN dbo.Empresa e ON e.Empresa_ID = s.Empresa_ID
                    WHERE s.Sucursal_ID = :id
                    """;
            List<Object[]> sucFilas = em.createNativeQuery(sqlSucursal).setParameter("id", sucursalId).getResultList();
            if (sucFilas.isEmpty()) return null;
            Object[] suc = sucFilas.get(0);

            List<Object> modFilas = em.createNativeQuery(
                    "SELECT Nombre FROM dbo.Modalidad_Compra WHERE Modalidad_Compra_ID = :id")
                    .setParameter("id", modalidadId)
                    .getResultList();
            if (modFilas.isEmpty()) return null;
            String modalidad = str(modFilas.get(0));

            BigDecimal precioFinal = precioAcordado != null ? precioAcordado : decimal(veh[11]);
            BigDecimal separacionFinal = montoSeparacion != null ? montoSeparacion : BigDecimal.ZERO;

            return new ProformaDatos(
                    "PF-BORRADOR",
                    true,
                    "Borrador",
                    LocalDate.now(),
                    fechaEntregaPactada,
                    str(suc[0]),
                    str(suc[1]),
                    str(suc[2]),
                    str(suc[3]),
                    str(suc[4]),
                    str(cli[0]),
                    str(cli[1]),
                    str(cli[2]),
                    str(cli[3]),
                    str(cli[4]),
                    str(cli[5]),
                    str(cli[6]),
                    str(cli[7]),
                    str(veh[0]),
                    str(veh[1]),
                    entero(veh[2]),
                    str(veh[3]),
                    entero(veh[4]),
                    str(veh[5]),
                    str(veh[6]),
                    entero(veh[7]),
                    entero(veh[8]),
                    entero(veh[9]),
                    VehiculoIdentificador.mostrar(str(veh[10])),
                    precioFinal,
                    separacionFinal,
                    modalidad,
                    nombreAsesor
            );
        } finally {
            em.close();
        }
    }

    private static String str(Object o) { return o == null ? null : o.toString().trim(); }

    private static int entero(Object o) { return o == null ? 0 : ((Number) o).intValue(); }

    private static BigDecimal decimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        return o instanceof BigDecimal b ? b : new BigDecimal(o.toString());
    }

    private static LocalDate fecha(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDate ld) return ld;
        if (o instanceof Date d) return d.toLocalDate();
        if (o instanceof Timestamp ts) return ts.toLocalDateTime().toLocalDate();
        return LocalDate.parse(o.toString().substring(0, 10));
    }

    private static LocalDateTime fechaHora(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDateTime ldt) return ldt;
        if (o instanceof Timestamp ts) return ts.toLocalDateTime();
        return Timestamp.valueOf(o.toString()).toLocalDateTime();
    }
}
