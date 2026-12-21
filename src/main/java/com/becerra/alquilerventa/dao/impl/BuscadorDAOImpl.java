package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.BuscadorDAO;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BuscadorDAOImpl implements BuscadorDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<ClienteOpcion> buscarClientesActivos(String q, int limite) {
        String termino = q == null ? "" : q.trim();
        if (termino.length() < 2) {
            return List.of();
        }
        int max = Math.max(1, Math.min(limite, 15));

        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT c.Cliente_ID,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Nombre_Cliente,
                           td.Nombre AS Tipo_Documento,
                           p.Numero_Documento,
                           c.Tipo_Cliente
                    FROM dbo.Cliente c
                    INNER JOIN dbo.Persona p          ON p.Persona_ID = c.Cliente_ID
                    INNER JOIN dbo.Estado_Usuario eu  ON eu.Estado_Usuario_ID = p.Estado_Usuario_ID
                    INNER JOIN dbo.Tipo_Documento td  ON td.Tipo_Documento_ID = p.Tipo_Documento_ID
                    LEFT JOIN dbo.Cliente_Natural cn  ON cn.Cliente_ID = c.Cliente_ID
                    LEFT JOIN dbo.Cliente_Juridico cj ON cj.Cliente_ID = c.Cliente_ID
                    WHERE eu.Nombre = 'Activo'
                      AND (
                            p.Numero_Documento LIKE :contiene
                         OR (cn.Nombres + ' ' + cn.Apellidos) LIKE :contiene
                         OR cj.Razon_Social LIKE :contiene
                      )
                    ORDER BY
                        CASE
                            WHEN p.Numero_Documento = :exacto THEN 0
                            WHEN p.Numero_Documento LIKE :prefijo THEN 1
                            WHEN COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) LIKE :prefijo THEN 2
                            ELSE 3
                        END,
                        COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) ASC
                    OFFSET 0 ROWS FETCH NEXT :limite ROWS ONLY
                    """;

            List<Object[]> filas = em.createNativeQuery(sql)
                    .setParameter("exacto", termino)
                    .setParameter("prefijo", termino + "%")
                    .setParameter("contiene", "%" + termino + "%")
                    .setParameter("limite", max)
                    .getResultList();

            List<ClienteOpcion> resultado = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                resultado.add(mapearCliente(r));
            }
            return resultado;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public ClienteOpcion obtenerClienteActivoPorId(int clienteId) {
        if (clienteId <= 0) {
            return null;
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT c.Cliente_ID,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Nombre_Cliente,
                           td.Nombre AS Tipo_Documento,
                           p.Numero_Documento,
                           c.Tipo_Cliente
                    FROM dbo.Cliente c
                    INNER JOIN dbo.Persona p          ON p.Persona_ID = c.Cliente_ID
                    INNER JOIN dbo.Estado_Usuario eu  ON eu.Estado_Usuario_ID = p.Estado_Usuario_ID
                    INNER JOIN dbo.Tipo_Documento td  ON td.Tipo_Documento_ID = p.Tipo_Documento_ID
                    LEFT JOIN dbo.Cliente_Natural cn  ON cn.Cliente_ID = c.Cliente_ID
                    LEFT JOIN dbo.Cliente_Juridico cj ON cj.Cliente_ID = c.Cliente_ID
                    WHERE c.Cliente_ID = :id
                      AND eu.Nombre = 'Activo'
                    """;
            List<Object[]> filas = em.createNativeQuery(sql)
                    .setParameter("id", clienteId)
                    .getResultList();
            return filas.isEmpty() ? null : mapearCliente(filas.get(0));
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<VehiculoVentaOpcion> buscarVehiculosVentaDisponibles(String q, int limite) {
        String termino = q == null ? "" : q.trim();
        if (termino.length() < 2) {
            return List.of();
        }
        int max = Math.max(1, Math.min(limite, 15));
        String colId = VehiculoIdentificador.SQL_COLUMNA;

        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT v.Vehiculo_ID,
                           %s AS Identificador,
                           ma.Nombre AS Marca,
                           mo.Nombre AS Modelo,
                           v.Anio,
                           cv.Nombre AS Condicion,
                           vv.Precio_Venta,
                           v.Kilometraje_Actual,
                           tc.Nombre AS Combustible,
                           tt.Nombre AS Transmision,
                           vv.Meses_Garantia
                    FROM dbo.Vehiculo v
                    INNER JOIN dbo.Vehiculo_Venta vv      ON vv.Vehiculo_ID = v.Vehiculo_ID
                    INNER JOIN dbo.Condicion_Vehiculo cv  ON cv.Condicion_Vehiculo_ID = vv.Condicion_Vehiculo_ID
                    INNER JOIN dbo.Estado_Vehiculo ev     ON ev.Estado_Vehiculo_ID = v.Estado_Vehiculo_ID
                    INNER JOIN dbo.Modelo mo              ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma               ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Tipo_Combustible tc    ON tc.Tipo_Combustible_ID = v.Tipo_Combustible_ID
                    INNER JOIN dbo.Tipo_Transmision tt    ON tt.Tipo_Transmision_ID = v.Tipo_Transmision_ID
                    WHERE v.Modalidad = 'Venta'
                      AND ev.Nombre = 'Disponible'
                      AND (
                            %s LIKE :contiene
                         OR ma.Nombre LIKE :contiene
                         OR mo.Nombre LIKE :contiene
                         OR (ma.Nombre + ' ' + mo.Nombre) LIKE :contiene
                         OR CAST(v.Anio AS VARCHAR(4)) LIKE :contiene
                      )
                    ORDER BY
                        CASE
                            WHEN %s = :exacto THEN 0
                            WHEN %s LIKE :prefijo THEN 1
                            WHEN (ma.Nombre + ' ' + mo.Nombre) LIKE :prefijo THEN 2
                            ELSE 3
                        END,
                        v.Anio DESC,
                        vv.Precio_Venta ASC
                    OFFSET 0 ROWS FETCH NEXT :limite ROWS ONLY
                    """.formatted(colId, colId, colId, colId);

            List<Object[]> filas = em.createNativeQuery(sql)
                    .setParameter("exacto", termino)
                    .setParameter("prefijo", termino + "%")
                    .setParameter("contiene", "%" + termino + "%")
                    .setParameter("limite", max)
                    .getResultList();

            List<VehiculoVentaOpcion> resultado = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                resultado.add(mapearVehiculoVenta(r));
            }
            return resultado;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public VehiculoVentaOpcion obtenerVehiculoVentaDisponiblePorId(int vehiculoId) {
        if (vehiculoId <= 0) {
            return null;
        }
        String colId = VehiculoIdentificador.SQL_COLUMNA;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT v.Vehiculo_ID,
                           %s AS Identificador,
                           ma.Nombre AS Marca,
                           mo.Nombre AS Modelo,
                           v.Anio,
                           cv.Nombre AS Condicion,
                           vv.Precio_Venta,
                           v.Kilometraje_Actual,
                           tc.Nombre AS Combustible,
                           tt.Nombre AS Transmision,
                           vv.Meses_Garantia
                    FROM dbo.Vehiculo v
                    INNER JOIN dbo.Vehiculo_Venta vv      ON vv.Vehiculo_ID = v.Vehiculo_ID
                    INNER JOIN dbo.Condicion_Vehiculo cv  ON cv.Condicion_Vehiculo_ID = vv.Condicion_Vehiculo_ID
                    INNER JOIN dbo.Estado_Vehiculo ev     ON ev.Estado_Vehiculo_ID = v.Estado_Vehiculo_ID
                    INNER JOIN dbo.Modelo mo              ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma               ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Tipo_Combustible tc    ON tc.Tipo_Combustible_ID = v.Tipo_Combustible_ID
                    INNER JOIN dbo.Tipo_Transmision tt    ON tt.Tipo_Transmision_ID = v.Tipo_Transmision_ID
                    WHERE v.Vehiculo_ID = :id
                      AND v.Modalidad = 'Venta'
                      AND ev.Nombre = 'Disponible'
                    """.formatted(colId);
            List<Object[]> filas = em.createNativeQuery(sql)
                    .setParameter("id", vehiculoId)
                    .getResultList();
            return filas.isEmpty() ? null : mapearVehiculoVenta(filas.get(0));
        } finally {
            em.close();
        }
    }

    private ClienteOpcion mapearCliente(Object[] r) {
        int id = ((Number) r[0]).intValue();
        String nombre = str(r[1]);
        String tipoDoc = str(r[2]);
        String numDoc = str(r[3]);
        String tipoCliente = str(r[4]);
        String etiquetaTipo = "Natural".equalsIgnoreCase(tipoCliente) ? "Natural" : "Jurídico";
        String detalle = tipoDoc + " " + numDoc + " · " + etiquetaTipo;
        return new ClienteOpcion(IdCodec.encode(IdCodec.ENTIDAD_CLIENTE, id), nombre, detalle);
    }

    private VehiculoVentaOpcion mapearVehiculoVenta(Object[] r) {
        int id = ((Number) r[0]).intValue();
        String identificador = VehiculoIdentificador.mostrar(str(r[1]));
        String marca = str(r[2]);
        String modelo = str(r[3]);
        int anio = ((Number) r[4]).intValue();
        String condicion = str(r[5]);
        BigDecimal precio = r[6] instanceof BigDecimal b ? b : new BigDecimal(r[6].toString());
        int km = r[7] == null ? 0 : ((Number) r[7]).intValue();
        String combustible = str(r[8]);
        String transmision = str(r[9]);
        int garantia = r[10] == null ? 0 : ((Number) r[10]).intValue();

        String texto = marca + " " + modelo + " · " + identificador;
        String detalle = anio + " · " + condicion + " · S/ " + formatearMonto(precio);

        return new VehiculoVentaOpcion(
                IdCodec.encode(IdCodec.ENTIDAD_VEHICULO, id),
                texto,
                detalle,
                precio,
                marca,
                modelo,
                anio,
                condicion,
                km,
                combustible,
                transmision,
                garantia,
                identificador
        );
    }

    private static String formatearMonto(BigDecimal monto) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.US);
        DecimalFormat df = new DecimalFormat("#,##0.00", sym);
        return df.format(monto != null ? monto : BigDecimal.ZERO);
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString().trim();
    }
}
