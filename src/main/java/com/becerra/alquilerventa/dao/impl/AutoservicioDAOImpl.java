package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.AutoservicioDAO;
import com.becerra.alquilerventa.modelo.ClienteJuridico;
import com.becerra.alquilerventa.modelo.ClienteNatural;
import com.becerra.alquilerventa.modelo.Persona;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.IntegracionModulos;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AutoservicioDAOImpl implements AutoservicioDAO {

    private static final Pattern CODIGO_RESERVA = Pattern.compile("^(RA|RV)-(\\d{4})-(\\d{1,9})$", Pattern.CASE_INSENSITIVE);
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    @SuppressWarnings("unchecked")
    public int resolverTrabajadorCanalWeb() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            if (IntegracionModulos.TRABAJADOR_PORTAL_WEB_ID > 0) {
                List<?> existe = em.createNativeQuery(
                                "SELECT Trabajador_ID FROM dbo.Trabajador WHERE Trabajador_ID = :id")
                        .setParameter("id", IntegracionModulos.TRABAJADOR_PORTAL_WEB_ID)
                        .getResultList();
                if (!existe.isEmpty()) {
                    return IntegracionModulos.TRABAJADOR_PORTAL_WEB_ID;
                }
            }

            List<?> filas = em.createNativeQuery("""
                    SELECT TOP 1 t.Trabajador_ID
                    FROM dbo.Trabajador t
                    INNER JOIN dbo.Persona p         ON p.Persona_ID = t.Trabajador_ID
                    INNER JOIN dbo.Estado_Usuario eu ON eu.Estado_Usuario_ID = p.Estado_Usuario_ID
                    INNER JOIN dbo.Rol_Trabajador rt ON rt.Rol_Trabajador_ID = t.Rol_Trabajador_ID
                    WHERE eu.Nombre = N'Activo'
                    ORDER BY CASE rt.Nombre
                                 WHEN N'Administrador' THEN 1
                                 WHEN N'Operador_Alquiler' THEN 2
                                 ELSE 3
                             END,
                             t.Trabajador_ID ASC
                    """).getResultList();
            if (filas.isEmpty()) {
                throw new IllegalStateException("No existe un trabajador activo configurado para registrar operaciones del portal web (RN-14).");
            }
            return ((Number) filas.get(0)).intValue();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public VehiculoVentaCheckout obtenerVehiculoVentaDisponible(int vehiculoId) {
        if (vehiculoId <= 0) return null;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT v.Vehiculo_ID,
                           %s AS Identificador,
                           ma.Nombre AS Marca,
                           mo.Nombre AS Modelo,
                           v.Anio,
                           cv.Nombre AS Condicion,
                           tt.Nombre AS Transmision,
                           tc.Nombre AS Combustible,
                           v.Num_Pasajeros,
                           v.Num_Puertas,
                           v.Kilometraje_Actual,
                           vv.Meses_Garantia,
                           vv.Precio_Venta,
                           v.Sucursal_Actual_ID,
                           s.Nombre AS Sucursal_Nombre
                    FROM dbo.Vehiculo v
                    INNER JOIN dbo.Vehiculo_Venta vv      ON vv.Vehiculo_ID = v.Vehiculo_ID
                    INNER JOIN dbo.Estado_Vehiculo ev     ON ev.Estado_Vehiculo_ID = v.Estado_Vehiculo_ID
                    INNER JOIN dbo.Modelo mo              ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma               ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Condicion_Vehiculo cv  ON cv.Condicion_Vehiculo_ID = vv.Condicion_Vehiculo_ID
                    INNER JOIN dbo.Tipo_Transmision tt    ON tt.Tipo_Transmision_ID = v.Tipo_Transmision_ID
                    INNER JOIN dbo.Tipo_Combustible tc    ON tc.Tipo_Combustible_ID = v.Tipo_Combustible_ID
                    INNER JOIN dbo.Sucursal s             ON s.Sucursal_ID = v.Sucursal_Actual_ID
                    WHERE v.Vehiculo_ID = :id
                      AND v.Modalidad = N'Venta'
                      AND ev.Nombre = N'Disponible'
                    """.formatted(VehiculoIdentificador.SQL_COLUMNA_PUBLICA);
            List<Object[]> filas = em.createNativeQuery(sql).setParameter("id", vehiculoId).getResultList();
            return filas.isEmpty() ? null : mapearVehiculoVenta(filas.get(0));
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<VehiculoVentaCheckout> listarVehiculosVentaDisponibles() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT TOP 30 v.Vehiculo_ID,
                           %s AS Identificador,
                           ma.Nombre AS Marca,
                           mo.Nombre AS Modelo,
                           v.Anio,
                           cv.Nombre AS Condicion,
                           tt.Nombre AS Transmision,
                           tc.Nombre AS Combustible,
                           v.Num_Pasajeros,
                           v.Num_Puertas,
                           v.Kilometraje_Actual,
                           vv.Meses_Garantia,
                           vv.Precio_Venta,
                           v.Sucursal_Actual_ID,
                           s.Nombre AS Sucursal_Nombre
                    FROM dbo.Vehiculo v
                    INNER JOIN dbo.Vehiculo_Venta vv      ON vv.Vehiculo_ID = v.Vehiculo_ID
                    INNER JOIN dbo.Estado_Vehiculo ev     ON ev.Estado_Vehiculo_ID = v.Estado_Vehiculo_ID
                    INNER JOIN dbo.Modelo mo              ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma               ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Condicion_Vehiculo cv  ON cv.Condicion_Vehiculo_ID = vv.Condicion_Vehiculo_ID
                    INNER JOIN dbo.Tipo_Transmision tt    ON tt.Tipo_Transmision_ID = v.Tipo_Transmision_ID
                    INNER JOIN dbo.Tipo_Combustible tc    ON tc.Tipo_Combustible_ID = v.Tipo_Combustible_ID
                    INNER JOIN dbo.Sucursal s             ON s.Sucursal_ID = v.Sucursal_Actual_ID
                    WHERE v.Modalidad = N'Venta'
                      AND ev.Nombre = N'Disponible'
                    ORDER BY v.Anio DESC, vv.Precio_Venta ASC
                    """.formatted(VehiculoIdentificador.SQL_COLUMNA_PUBLICA);
            List<Object[]> filas = em.createNativeQuery(sql).getResultList();
            List<VehiculoVentaCheckout> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                lista.add(mapearVehiculoVenta(r));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public VehiculoAlquilerCheckout obtenerVehiculoAlquilerDisponible(int vehiculoId) {
        if (vehiculoId <= 0) return null;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT v.Vehiculo_ID,
                           %s AS Identificador,
                           ma.Nombre AS Marca,
                           mo.Nombre AS Modelo,
                           v.Anio,
                           cat.Nombre AS Categoria,
                           tt.Nombre AS Transmision,
                           tc.Nombre AS Combustible,
                           v.Num_Pasajeros,
                           v.Kilometraje_Actual,
                           COALESCE(va.Tarifa_Diaria_Especifica, cat.Tarifa_Diaria_Base) AS Tarifa_Diaria,
                           va.Deposito_Garantia_Base,
                           v.Sucursal_Actual_ID,
                           s.Nombre AS Sucursal_Nombre
                    FROM dbo.Vehiculo v
                    INNER JOIN dbo.Vehiculo_Alquiler va ON va.Vehiculo_ID = v.Vehiculo_ID
                    INNER JOIN dbo.Estado_Vehiculo ev   ON ev.Estado_Vehiculo_ID = v.Estado_Vehiculo_ID
                    INNER JOIN dbo.Categoria cat        ON cat.Categoria_ID = v.Categoria_ID
                    INNER JOIN dbo.Modelo mo            ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma             ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Tipo_Transmision tt  ON tt.Tipo_Transmision_ID = v.Tipo_Transmision_ID
                    INNER JOIN dbo.Tipo_Combustible tc  ON tc.Tipo_Combustible_ID = v.Tipo_Combustible_ID
                    INNER JOIN dbo.Sucursal s           ON s.Sucursal_ID = v.Sucursal_Actual_ID
                    WHERE v.Vehiculo_ID = :id
                      AND v.Modalidad = N'Alquiler'
                      AND ev.Nombre = N'Disponible'
                    """.formatted(VehiculoIdentificador.SQL_COLUMNA_PUBLICA);
            List<Object[]> filas = em.createNativeQuery(sql).setParameter("id", vehiculoId).getResultList();
            return filas.isEmpty() ? null : mapearVehiculoAlquiler(filas.get(0));
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<VehiculoAlquilerCheckout> listarVehiculosAlquilerDisponibles() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT TOP 30 v.Vehiculo_ID,
                           %s AS Identificador,
                           ma.Nombre AS Marca,
                           mo.Nombre AS Modelo,
                           v.Anio,
                           cat.Nombre AS Categoria,
                           tt.Nombre AS Transmision,
                           tc.Nombre AS Combustible,
                           v.Num_Pasajeros,
                           v.Kilometraje_Actual,
                           COALESCE(va.Tarifa_Diaria_Especifica, cat.Tarifa_Diaria_Base) AS Tarifa_Diaria,
                           va.Deposito_Garantia_Base,
                           v.Sucursal_Actual_ID,
                           s.Nombre AS Sucursal_Nombre
                    FROM dbo.Vehiculo v
                    INNER JOIN dbo.Vehiculo_Alquiler va ON va.Vehiculo_ID = v.Vehiculo_ID
                    INNER JOIN dbo.Estado_Vehiculo ev   ON ev.Estado_Vehiculo_ID = v.Estado_Vehiculo_ID
                    INNER JOIN dbo.Categoria cat        ON cat.Categoria_ID = v.Categoria_ID
                    INNER JOIN dbo.Modelo mo            ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma             ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Tipo_Transmision tt  ON tt.Tipo_Transmision_ID = v.Tipo_Transmision_ID
                    INNER JOIN dbo.Tipo_Combustible tc  ON tc.Tipo_Combustible_ID = v.Tipo_Combustible_ID
                    INNER JOIN dbo.Sucursal s           ON s.Sucursal_ID = v.Sucursal_Actual_ID
                    WHERE v.Modalidad = N'Alquiler'
                      AND ev.Nombre = N'Disponible'
                    ORDER BY COALESCE(va.Tarifa_Diaria_Especifica, cat.Tarifa_Diaria_Base) ASC, v.Anio DESC
                    """.formatted(VehiculoIdentificador.SQL_COLUMNA_PUBLICA);
            List<Object[]> filas = em.createNativeQuery(sql).getResultList();
            List<VehiculoAlquilerCheckout> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                lista.add(mapearVehiculoAlquiler(r));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public ClientePerfilCheckout obtenerPerfilCliente(int clienteId) {
        if (clienteId <= 0) return null;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery("""
                    SELECT p.Persona_ID,
                           CASE WHEN cn.Cliente_ID IS NOT NULL THEN 1 ELSE 0 END AS Es_Natural,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Nombre_Mostrar,
                           cn.Nombres,
                           cn.Apellidos,
                           p.Numero_Documento,
                           p.Correo,
                           p.Telefono,
                           cn.Licencia_Conducir,
                           cn.Fecha_Vencimiento_Licencia
                    FROM dbo.Persona p
                    INNER JOIN dbo.Cliente c          ON c.Cliente_ID = p.Persona_ID
                    LEFT JOIN dbo.Cliente_Natural cn  ON cn.Cliente_ID = p.Persona_ID
                    LEFT JOIN dbo.Cliente_Juridico cj ON cj.Cliente_ID = p.Persona_ID
                    WHERE p.Persona_ID = :id
                    """).setParameter("id", clienteId).getResultList();
            if (filas.isEmpty()) return null;
            Object[] r = filas.get(0);
            return new ClientePerfilCheckout(
                    entero(r[0]),
                    entero(r[1]) == 1,
                    str(r[2]),
                    str(r[3]),
                    str(r[4]),
                    str(r[5]),
                    str(r[6]),
                    str(r[7]),
                    str(r[8]),
                    fecha(r[9])
            );
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public int registrarOObtenerClienteInvitado(DatosInvitado d) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            List<Object[]> coincidencias = em.createNativeQuery("""
                    SELECT p.Persona_ID,
                           p.Numero_Documento,
                           p.Correo,
                           p.Password_Hash,
                           CASE WHEN t.Trabajador_ID IS NOT NULL THEN 1 ELSE 0 END AS Es_Trabajador,
                           CASE WHEN cj.Cliente_ID IS NOT NULL THEN 1 ELSE 0 END AS Es_Juridico,
                           eu.Nombre AS Estado_Usuario
                    FROM dbo.Persona p
                    INNER JOIN dbo.Estado_Usuario eu  ON eu.Estado_Usuario_ID = p.Estado_Usuario_ID
                    LEFT JOIN dbo.Trabajador t        ON t.Trabajador_ID = p.Persona_ID
                    LEFT JOIN dbo.Cliente_Juridico cj ON cj.Cliente_ID = p.Persona_ID
                    WHERE p.Numero_Documento = :doc OR LOWER(p.Correo) = LOWER(:correo)
                    """)
                    .setParameter("doc", d.numeroDocumento())
                    .setParameter("correo", d.correo())
                    .getResultList();

            if (!coincidencias.isEmpty()) {
                if (coincidencias.size() > 1) {
                    throw new IllegalStateException("El documento y el correo corresponden a registros distintos. Verifica tus datos o inicia sesión.");
                }
                Object[] ex = coincidencias.get(0);
                int personaId = entero(ex[0]);
                String docEx = str(ex[1]);
                String correoEx = str(ex[2]);
                String passHash = str(ex[3]);
                boolean esTrabajador = entero(ex[4]) == 1;
                boolean esJuridico = entero(ex[5]) == 1;
                String estado = str(ex[6]);

                if (esTrabajador) {
                    throw new IllegalStateException("Los datos ingresados corresponden a una cuenta interna del sistema. Inicia sesión para operar.");
                }
                if (passHash != null && !passHash.isBlank()) {
                    throw new IllegalStateException("Ya existe una cuenta registrada con ese correo o documento. Por favor, inicia sesión para continuar con tu reserva.");
                }
                if (!"Activo".equalsIgnoreCase(estado)) {
                    throw new IllegalStateException("El registro asociado a esos datos no se encuentra activo. Comunícate con una sucursal.");
                }
                if (esJuridico) {
                    throw new IllegalStateException("Ese documento corresponde a una empresa. Crea o inicia sesión con tu cuenta jurídica.");
                }
                if (!d.numeroDocumento().equalsIgnoreCase(docEx) || !d.correo().equalsIgnoreCase(correoEx)) {
                    throw new IllegalStateException("El documento y el correo no coinciden con tu reserva previa como invitado. Verifica ambos campos o crea una cuenta.");
                }

                // Reutilizar invitado previo (Password_Hash IS NULL) actualizando sus datos de contacto y licencia
                em.createNativeQuery("""
                        UPDATE dbo.Persona
                        SET Telefono = COALESCE(:tel, Telefono),
                            Direccion = COALESCE(:dir, Direccion)
                        WHERE Persona_ID = :id
                        """)
                        .setParameter("tel", d.telefono())
                        .setParameter("dir", d.direccion())
                        .setParameter("id", personaId)
                        .executeUpdate();

                em.createNativeQuery("""
                        UPDATE dbo.Cliente_Natural
                        SET Nombres = :nom,
                            Apellidos = :ape,
                            Fecha_Nacimiento = :nac,
                            Licencia_Conducir = :lic,
                            Fecha_Vencimiento_Licencia = :venc
                        WHERE Cliente_ID = :id
                        """)
                        .setParameter("nom", d.nombres())
                        .setParameter("ape", d.apellidos())
                        .setParameter("nac", Date.valueOf(d.fechaNacimiento()))
                        .setParameter("lic", d.licenciaConducir())
                        .setParameter("venc", Date.valueOf(d.fechaVencimientoLicencia()))
                        .setParameter("id", personaId)
                        .executeUpdate();

                tx.commit();
                return personaId;
            }

            // Nuevo cliente invitado oculto (Password_Hash = NULL)
            Object estadoActivoId = em.createNativeQuery(
                    "SELECT Estado_Usuario_ID FROM dbo.Estado_Usuario WHERE Nombre = N'Activo'")
                    .getSingleResult();

            Object nuevoIdObj = em.createNativeQuery("""
                    INSERT INTO dbo.Persona
                        (Tipo_Documento_ID, Estado_Usuario_ID, Numero_Documento, Correo, Telefono, Direccion, Password_Hash)
                    OUTPUT INSERTED.Persona_ID
                    VALUES (:tipoDoc, :estadoId, :doc, :correo, :tel, :dir, NULL)
                    """)
                    .setParameter("tipoDoc", d.tipoDocumentoId())
                    .setParameter("estadoId", ((Number) estadoActivoId).intValue())
                    .setParameter("doc", d.numeroDocumento())
                    .setParameter("correo", d.correo())
                    .setParameter("tel", d.telefono())
                    .setParameter("dir", d.direccion())
                    .getSingleResult();

            int nuevoPersonaId = ((Number) nuevoIdObj).intValue();

            em.createNativeQuery("""
                    INSERT INTO dbo.Cliente (Cliente_ID, Tipo_Cliente)
                    VALUES (:id, 'Natural')
                    """).setParameter("id", nuevoPersonaId).executeUpdate();

            em.createNativeQuery("""
                    INSERT INTO dbo.Cliente_Natural
                        (Cliente_ID, Nombres, Apellidos, Fecha_Nacimiento, Licencia_Conducir, Fecha_Vencimiento_Licencia)
                    VALUES (:id, :nom, :ape, :nac, :lic, :venc)
                    """)
                    .setParameter("id", nuevoPersonaId)
                    .setParameter("nom", d.nombres())
                    .setParameter("ape", d.apellidos())
                    .setParameter("nac", Date.valueOf(d.fechaNacimiento()))
                    .setParameter("lic", d.licenciaConducir())
                    .setParameter("venc", Date.valueOf(d.fechaVencimientoLicencia()))
                    .executeUpdate();

            tx.commit();
            return nuevoPersonaId;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public int registrarOObtenerClienteInvitadoVenta(DatosInvitadoVenta d) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            List<Object[]> coincidencias = em.createNativeQuery("""
                    SELECT p.Persona_ID,
                           p.Numero_Documento,
                           p.Correo,
                           p.Password_Hash,
                           CASE WHEN t.Trabajador_ID IS NOT NULL THEN 1 ELSE 0 END AS Es_Trabajador,
                           CASE WHEN cj.Cliente_ID IS NOT NULL THEN 1 ELSE 0 END AS Es_Juridico,
                           eu.Nombre AS Estado_Usuario
                    FROM dbo.Persona p
                    INNER JOIN dbo.Estado_Usuario eu  ON eu.Estado_Usuario_ID = p.Estado_Usuario_ID
                    LEFT JOIN dbo.Trabajador t        ON t.Trabajador_ID = p.Persona_ID
                    LEFT JOIN dbo.Cliente_Juridico cj ON cj.Cliente_ID = p.Persona_ID
                    WHERE p.Numero_Documento = :doc OR LOWER(p.Correo) = LOWER(:correo)
                    """)
                    .setParameter("doc", d.numeroDocumento())
                    .setParameter("correo", d.correo())
                    .getResultList();

            if (!coincidencias.isEmpty()) {
                if (coincidencias.size() > 1) {
                    throw new IllegalStateException("El documento y el correo corresponden a registros distintos. Verifica tus datos o inicia sesión.");
                }
                Object[] ex = coincidencias.get(0);
                int personaId = entero(ex[0]);
                String docEx = str(ex[1]);
                String correoEx = str(ex[2]);
                String passHash = str(ex[3]);
                boolean esTrabajador = entero(ex[4]) == 1;
                boolean esJuridicoPrevio = entero(ex[5]) == 1;
                String estado = str(ex[6]);

                if (esTrabajador) {
                    throw new IllegalStateException("Los datos ingresados corresponden a una cuenta interna del sistema. Inicia sesión para operar.");
                }
                if (passHash != null && !passHash.isBlank()) {
                    throw new IllegalStateException("Ya existe una cuenta registrada con ese correo o documento. Por favor, inicia sesión para continuar con tu reserva.");
                }
                if (!"Activo".equalsIgnoreCase(estado)) {
                    throw new IllegalStateException("El registro asociado a esos datos no se encuentra activo. Comunícate con una sucursal.");
                }
                if (esJuridicoPrevio != d.esJuridico()) {
                    throw new IllegalStateException(esJuridicoPrevio
                            ? "Ese documento corresponde a una empresa registrada como invitado. Selecciona 'Empresa / Jurídico'."
                            : "Ese documento corresponde a una persona natural registrada como invitado. Selecciona 'Persona Natural'.");
                }
                if (!d.numeroDocumento().equalsIgnoreCase(docEx) || !d.correo().equalsIgnoreCase(correoEx)) {
                    throw new IllegalStateException("El documento y el correo no coinciden con tu reserva previa como invitado. Verifica ambos campos o crea una cuenta.");
                }

                em.createNativeQuery("""
                        UPDATE dbo.Persona
                        SET Telefono = COALESCE(:tel, Telefono),
                            Direccion = COALESCE(:dir, Direccion)
                        WHERE Persona_ID = :id
                        """)
                        .setParameter("tel", d.telefono())
                        .setParameter("dir", d.direccion())
                        .setParameter("id", personaId)
                        .executeUpdate();

                if (d.esJuridico()) {
                    em.createNativeQuery("""
                            UPDATE dbo.Cliente_Juridico
                            SET Razon_Social = :razon,
                                Representante_Legal = :rep,
                                Giro_Negocio = COALESCE(:giro, Giro_Negocio)
                            WHERE Cliente_ID = :id
                            """)
                            .setParameter("razon", d.razonSocial())
                            .setParameter("rep", d.representanteLegal())
                            .setParameter("giro", d.giroNegocio())
                            .setParameter("id", personaId)
                            .executeUpdate();
                } else {
                    em.createNativeQuery("""
                            UPDATE dbo.Cliente_Natural
                            SET Nombres = :nom,
                                Apellidos = :ape,
                                Fecha_Nacimiento = :nac
                            WHERE Cliente_ID = :id
                            """)
                            .setParameter("nom", d.nombres())
                            .setParameter("ape", d.apellidos())
                            .setParameter("nac", Date.valueOf(d.fechaNacimiento()))
                            .setParameter("id", personaId)
                            .executeUpdate();
                }

                tx.commit();
                return personaId;
            }

            Object estadoActivoId = em.createNativeQuery(
                    "SELECT Estado_Usuario_ID FROM dbo.Estado_Usuario WHERE Nombre = N'Activo'")
                    .getSingleResult();

            int tipoDocId;
            if (d.esJuridico()) {
                List<?> rucRows = em.createNativeQuery(
                        "SELECT TOP 1 Tipo_Documento_ID FROM dbo.Tipo_Documento WHERE UPPER(LTRIM(RTRIM(Nombre))) = N'RUC'")
                        .getResultList();
                if (!rucRows.isEmpty()) {
                    tipoDocId = ((Number) rucRows.get(0)).intValue();
                } else if (d.tipoDocumentoId() != null && d.tipoDocumentoId() > 0) {
                    tipoDocId = d.tipoDocumentoId();
                } else {
                    throw new IllegalStateException("No se encontró el tipo de documento RUC configurado en el sistema.");
                }
            } else {
                tipoDocId = d.tipoDocumentoId() != null ? d.tipoDocumentoId() : 0;
            }

            Object nuevoIdObj = em.createNativeQuery("""
                    INSERT INTO dbo.Persona
                        (Tipo_Documento_ID, Estado_Usuario_ID, Numero_Documento, Correo, Telefono, Direccion, Password_Hash)
                    OUTPUT INSERTED.Persona_ID
                    VALUES (:tipoDoc, :estadoId, :doc, :correo, :tel, :dir, NULL)
                    """)
                    .setParameter("tipoDoc", tipoDocId)
                    .setParameter("estadoId", ((Number) estadoActivoId).intValue())
                    .setParameter("doc", d.numeroDocumento())
                    .setParameter("correo", d.correo())
                    .setParameter("tel", d.telefono())
                    .setParameter("dir", d.direccion())
                    .getSingleResult();

            int nuevoPersonaId = ((Number) nuevoIdObj).intValue();

            em.createNativeQuery("""
                    INSERT INTO dbo.Cliente (Cliente_ID, Tipo_Cliente)
                    VALUES (:id, :tipo)
                    """)
                    .setParameter("id", nuevoPersonaId)
                    .setParameter("tipo", d.esJuridico() ? "Juridico" : "Natural")
                    .executeUpdate();

            if (d.esJuridico()) {
                em.createNativeQuery("""
                        INSERT INTO dbo.Cliente_Juridico
                            (Cliente_ID, Razon_Social, Representante_Legal, Giro_Negocio)
                        VALUES (:id, :razon, :rep, :giro)
                        """)
                        .setParameter("id", nuevoPersonaId)
                        .setParameter("razon", d.razonSocial())
                        .setParameter("rep", d.representanteLegal())
                        .setParameter("giro", d.giroNegocio())
                        .executeUpdate();
            } else {
                em.createNativeQuery("""
                        INSERT INTO dbo.Cliente_Natural
                            (Cliente_ID, Nombres, Apellidos, Fecha_Nacimiento, Licencia_Conducir, Fecha_Vencimiento_Licencia)
                        VALUES (:id, :nom, :ape, :nac, NULL, NULL)
                        """)
                        .setParameter("id", nuevoPersonaId)
                        .setParameter("nom", d.nombres())
                        .setParameter("ape", d.apellidos())
                        .setParameter("nac", Date.valueOf(d.fechaNacimiento()))
                        .executeUpdate();
            }

            tx.commit();
            return nuevoPersonaId;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean activarCuentaInvitadoSiExiste(Persona persona) {
        if (persona == null || persona.getNumeroDocumento() == null || persona.getCorreo() == null) {
            return false;
        }
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            List<Object[]> filas = em.createNativeQuery("""
                    SELECT p.Persona_ID,
                           p.Password_Hash,
                           CASE WHEN t.Trabajador_ID IS NOT NULL THEN 1 ELSE 0 END AS Es_Trabajador,
                           CASE WHEN cn.Cliente_ID IS NOT NULL THEN 1 ELSE 0 END AS Es_Natural
                    FROM dbo.Persona p
                    LEFT JOIN dbo.Trabajador t       ON t.Trabajador_ID = p.Persona_ID
                    LEFT JOIN dbo.Cliente_Natural cn ON cn.Cliente_ID = p.Persona_ID
                    WHERE p.Numero_Documento = :doc
                      AND LOWER(p.Correo) = LOWER(:correo)
                    """)
                    .setParameter("doc", persona.getNumeroDocumento())
                    .setParameter("correo", persona.getCorreo())
                    .getResultList();

            if (filas.isEmpty()) {
                tx.rollback();
                return false;
            }
            Object[] r = filas.get(0);
            int personaId = entero(r[0]);
            String passHash = str(r[1]);
            boolean esTrabajador = entero(r[2]) == 1;
            boolean esNaturalPrevio = entero(r[3]) == 1;

            if (esTrabajador || (passHash != null && !passHash.isBlank())) {
                tx.rollback();
                return false;
            }

            // Solo activamos si el tipo de cliente coincide con la cuenta invitada previa (Natural)
            if (esNaturalPrevio && persona instanceof ClienteNatural cn) {
                em.createNativeQuery("""
                        UPDATE dbo.Persona
                        SET Tipo_Documento_ID = :tipoDoc,
                            Telefono = COALESCE(:tel, Telefono),
                            Direccion = COALESCE(:dir, Direccion),
                            Password_Hash = :hash
                        WHERE Persona_ID = :id
                        """)
                        .setParameter("tipoDoc", persona.getTipoDocumentoId())
                        .setParameter("tel", persona.getTelefono())
                        .setParameter("dir", persona.getDireccion())
                        .setParameter("hash", persona.getPasswordHash())
                        .setParameter("id", personaId)
                        .executeUpdate();

                em.createNativeQuery("""
                        UPDATE dbo.Cliente_Natural
                        SET Nombres = :nom,
                            Apellidos = :ape,
                            Fecha_Nacimiento = :nac,
                            Licencia_Conducir = COALESCE(:lic, Licencia_Conducir),
                            Fecha_Vencimiento_Licencia = COALESCE(:venc, Fecha_Vencimiento_Licencia)
                        WHERE Cliente_ID = :id
                        """)
                        .setParameter("nom", cn.getNombres())
                        .setParameter("ape", cn.getApellidos())
                        .setParameter("nac", Date.valueOf(cn.getFechaNacimiento()))
                        .setParameter("lic", cn.getLicenciaConducir())
                        .setParameter("venc", cn.getFechaVencimientoLicencia() != null ? Date.valueOf(cn.getFechaVencimientoLicencia()) : null)
                        .setParameter("id", personaId)
                        .executeUpdate();

                tx.commit();
                return true;
            }

            if (!esNaturalPrevio && persona instanceof ClienteJuridico cj) {
                em.createNativeQuery("""
                        UPDATE dbo.Persona
                        SET Telefono = COALESCE(:tel, Telefono),
                            Direccion = COALESCE(:dir, Direccion),
                            Password_Hash = :hash
                        WHERE Persona_ID = :id
                        """)
                        .setParameter("tel", persona.getTelefono())
                        .setParameter("dir", persona.getDireccion())
                        .setParameter("hash", persona.getPasswordHash())
                        .setParameter("id", personaId)
                        .executeUpdate();

                em.createNativeQuery("""
                        UPDATE dbo.Cliente_Juridico
                        SET Razon_Social = :razon,
                            Representante_Legal = :rep,
                            Giro_Negocio = COALESCE(:giro, Giro_Negocio)
                        WHERE Cliente_ID = :id
                        """)
                        .setParameter("razon", cj.getRazonSocial())
                        .setParameter("rep", cj.getRepresentanteLegal())
                        .setParameter("giro", cj.getGiroNegocio())
                        .setParameter("id", personaId)
                        .executeUpdate();

                tx.commit();
                return true;
            }

            tx.rollback();
            return false;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public int registrarVentaOnline(int clienteId, int vehiculoId, int sucursalEntregaId,
                                    int modalidadCompraId, BigDecimal precioAcordado,
                                    BigDecimal montoSeparacion, LocalDate fechaEntregaPactada,
                                    int trabajadorId) {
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

            sp.setParameter(1, clienteId);
            sp.setParameter(2, vehiculoId);
            sp.setParameter(3, sucursalEntregaId);
            sp.setParameter(4, modalidadCompraId);
            sp.setParameter(5, precioAcordado);
            sp.setParameter(6, montoSeparacion);
            sp.setParameter(7, fechaEntregaPactada);
            sp.setParameter(8, trabajadorId);
            sp.execute();

            Object idObj = em.createNativeQuery("""
                    SELECT TOP 1 rv.Reserva_ID
                    FROM dbo.Reserva_Venta rv
                    INNER JOIN dbo.Reserva r ON r.Reserva_ID = rv.Reserva_ID
                    WHERE r.Cliente_ID = :cli AND rv.Vehiculo_ID = :veh
                    ORDER BY rv.Reserva_ID DESC
                    """)
                    .setParameter("cli", clienteId)
                    .setParameter("veh", vehiculoId)
                    .getSingleResult();

            tx.commit();
            return ((Number) idObj).intValue();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object[]> listarModalidadesCompra() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createNativeQuery(
                    "SELECT Modalidad_Compra_ID, Nombre FROM dbo.Modalidad_Compra ORDER BY Modalidad_Compra_ID")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public ComprobanteAlquilerDatos obtenerComprobanteAlquiler(int reservaId) {
        if (reservaId <= 0) return null;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> cab = em.createNativeQuery("""
                    SELECT r.Reserva_ID,
                           r.Fecha_Creacion,
                           er.Nombre AS Estado_Reserva,
                           e.Razon_Social,
                           e.RUC,
                           e.Logo_URL,
                           COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Nombre_Cliente,
                           td.Nombre + ' ' + p.Numero_Documento AS Doc_Cliente,
                           p.Correo,
                           p.Telefono,
                           sr.Nombre AS Suc_Recogida,
                           sr.Direccion AS Dir_Recogida,
                           sd.Nombre AS Suc_Devolucion,
                           ra.Fecha_Hora_Recogida,
                           ra.Fecha_Hora_Dev_Prevista,
                           r.Monto_Total,
                           ISNULL((SELECT SUM(t.Monto)
                                     FROM dbo.Transaccion t
                                     INNER JOIN dbo.Tipo_Transaccion tt ON tt.Tipo_Transaccion_ID = t.Tipo_Transaccion_ID
                                     WHERE t.Reserva_ID = r.Reserva_ID AND tt.Nombre = N'Depósito Garantía'), 0) AS Deposito
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Reserva_Alquiler ra ON ra.Reserva_ID = r.Reserva_ID
                    INNER JOIN dbo.Estado_Reserva er   ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    INNER JOIN dbo.Sucursal sr         ON sr.Sucursal_ID = ra.Sucursal_Recogida_ID
                    INNER JOIN dbo.Empresa e           ON e.Empresa_ID = sr.Empresa_ID
                    INNER JOIN dbo.Sucursal sd         ON sd.Sucursal_ID = ra.Sucursal_Devolucion_ID
                    INNER JOIN dbo.Persona p           ON p.Persona_ID = r.Cliente_ID
                    INNER JOIN dbo.Tipo_Documento td   ON td.Tipo_Documento_ID = p.Tipo_Documento_ID
                    LEFT JOIN dbo.Cliente_Natural cn   ON cn.Cliente_ID = r.Cliente_ID
                    LEFT JOIN dbo.Cliente_Juridico cj  ON cj.Cliente_ID = r.Cliente_ID
                    WHERE r.Reserva_ID = :id
                    """).setParameter("id", reservaId).getResultList();
            if (cab.isEmpty()) return null;

            Object[] c = cab.get(0);
            int id = entero(c[0]);
            LocalDateTime creacion = fechaHora(c[1]);

            String sqlVeh = """
                    SELECT %s,
                           ma.Nombre + ' ' + mo.Nombre + ' (' + CAST(v.Anio AS VARCHAR(4)) + ')',
                           co.Nombres + ' ' + co.Apellidos,
                           co.Licencia_Conducir,
                           CONVERT(VARCHAR(10), co.Fecha_Vencimiento_Licencia, 103),
                           d.Tarifa_Diaria_Aplicada,
                           d.Subtotal_Vehiculo
                    FROM dbo.Detalle_Reserva_Alquiler d
                    INNER JOIN dbo.Vehiculo v  ON v.Vehiculo_ID = d.Vehiculo_ID
                    INNER JOIN dbo.Modelo mo   ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma    ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Conductor co ON co.Conductor_ID = d.Conductor_ID
                    WHERE d.Reserva_ID = :id
                    ORDER BY d.Detalle_Alquiler_ID
                    """.formatted(VehiculoIdentificador.SQL_COLUMNA_PUBLICA);

            List<Object[]> vRows = em.createNativeQuery(sqlVeh).setParameter("id", id).getResultList();
            List<ComprobanteVehiculoItem> vehiculos = new ArrayList<>(vRows.size());
            for (Object[] r : vRows) {
                vehiculos.add(new ComprobanteVehiculoItem(
                        VehiculoIdentificador.mostrarPublico(str(r[0])),
                        str(r[1]),
                        str(r[2]),
                        str(r[3]),
                        str(r[4]),
                        decimal(r[5]),
                        decimal(r[6])
                ));
            }

            List<Object[]> aRows = em.createNativeQuery("""
                    SELECT a.Nombre, ra.Cantidad, a.Costo, ra.Subtotal_Accesorio
                    FROM dbo.Reserva_Accesorio ra
                    INNER JOIN dbo.Accesorio a ON a.Accesorio_ID = ra.Accesorio_ID
                    WHERE ra.Reserva_ID = :id
                    """).setParameter("id", id).getResultList();
            List<ComprobanteAccesorioItem> accesorios = new ArrayList<>(aRows.size());
            for (Object[] r : aRows) {
                accesorios.add(new ComprobanteAccesorioItem(
                        str(r[0]), entero(r[1]), decimal(r[2]), decimal(r[3])
                ));
            }

            List<Object[]> sRows = em.createNativeQuery("""
                    SELECT TOP 1 s.Nombre, rs.Costo_Aplicado
                    FROM dbo.Reserva_Seguro rs
                    INNER JOIN dbo.Seguro s ON s.Seguro_ID = rs.Seguro_ID
                    WHERE rs.Reserva_ID = :id
                    """).setParameter("id", id).getResultList();
            String seguroNombre = sRows.isEmpty() ? null : str(sRows.get(0)[0]);
            BigDecimal seguroCosto = sRows.isEmpty() ? BigDecimal.ZERO : decimal(sRows.get(0)[1]);

            return new ComprobanteAlquilerDatos(
                    id,
                    CodigoFormato.reservaAlquiler(id, creacion),
                    creacion,
                    str(c[2]),
                    str(c[3]),
                    str(c[4]),
                    str(c[5]),
                    str(c[6]),
                    str(c[7]),
                    str(c[8]),
                    str(c[9]),
                    str(c[10]),
                    str(c[11]),
                    str(c[12]),
                    fechaHora(c[13]),
                    fechaHora(c[14]),
                    decimal(c[15]),
                    decimal(c[16]),
                    seguroNombre,
                    seguroCosto,
                    vehiculos,
                    accesorios
            );
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public ReservaConsultaPublica consultarReservaPublica(String codigo, String numeroDocumento) {
        if (codigo == null || numeroDocumento == null) return null;
        Matcher m = CODIGO_RESERVA.matcher(codigo.trim());
        if (!m.matches()) {
            return null;
        }
        String prefijo = m.group(1).toUpperCase();
        int anio = Integer.parseInt(m.group(2));
        int reservaId;
        try {
            reservaId = Integer.parseInt(m.group(3));
        } catch (NumberFormatException e) {
            return null;
        }
        String doc = numeroDocumento.trim();
        if (doc.isEmpty()) return null;

        EntityManager em = JPAUtil.getEntityManager();
        try {
            if ("RA".equals(prefijo)) {
                String sql = """
                        SELECT r.Reserva_ID,
                               r.Fecha_Creacion,
                               er.Nombre AS Estado,
                               COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Nombre_Cliente,
                               td.Nombre + ' ' + p.Numero_Documento AS Doc_Cliente,
                               p.Correo,
                               (SELECT STRING_AGG(ma.Nombre + ' ' + mo.Nombre + ' (' + COALESCE(NULLIF(LTRIM(RTRIM(%s)), ''), N'Sin placa') + ')', ', ')
                                  FROM dbo.Detalle_Reserva_Alquiler d
                                  INNER JOIN dbo.Vehiculo v ON v.Vehiculo_ID = d.Vehiculo_ID
                                  INNER JOIN dbo.Modelo mo  ON mo.Modelo_ID = v.Modelo_ID
                                  INNER JOIN dbo.Marca ma   ON ma.Marca_ID = mo.Marca_ID
                                  WHERE d.Reserva_ID = r.Reserva_ID) AS Vehiculos,
                               sr.Nombre + ' -> ' + sd.Nombre AS Sucursales,
                               ra.Fecha_Hora_Recogida,
                               ra.Fecha_Hora_Dev_Prevista,
                               r.Monto_Total,
                               ISNULL((SELECT SUM(t.Monto)
                                         FROM dbo.Transaccion t
                                         INNER JOIN dbo.Tipo_Transaccion tt ON tt.Tipo_Transaccion_ID = t.Tipo_Transaccion_ID
                                         WHERE t.Reserva_ID = r.Reserva_ID AND tt.Nombre = N'Depósito Garantía'), 0) AS Deposito
                        FROM dbo.Reserva r
                        INNER JOIN dbo.Reserva_Alquiler ra ON ra.Reserva_ID = r.Reserva_ID
                        INNER JOIN dbo.Estado_Reserva er   ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                        INNER JOIN dbo.Persona p           ON p.Persona_ID = r.Cliente_ID
                        INNER JOIN dbo.Tipo_Documento td   ON td.Tipo_Documento_ID = p.Tipo_Documento_ID
                        LEFT JOIN dbo.Cliente_Natural cn   ON cn.Cliente_ID = r.Cliente_ID
                        LEFT JOIN dbo.Cliente_Juridico cj  ON cj.Cliente_ID = r.Cliente_ID
                        INNER JOIN dbo.Sucursal sr         ON sr.Sucursal_ID = ra.Sucursal_Recogida_ID
                        INNER JOIN dbo.Sucursal sd         ON sd.Sucursal_ID = ra.Sucursal_Devolucion_ID
                        WHERE r.Reserva_ID = :id
                          AND YEAR(r.Fecha_Creacion) = :anio
                          AND UPPER(LTRIM(RTRIM(p.Numero_Documento))) = UPPER(:doc)
                        """.formatted(VehiculoIdentificador.SQL_COLUMNA_PUBLICA);

                List<Object[]> filas = em.createNativeQuery(sql)
                        .setParameter("id", reservaId)
                        .setParameter("anio", anio)
                        .setParameter("doc", doc)
                        .getResultList();
                if (filas.isEmpty()) return null;
                Object[] r = filas.get(0);
                LocalDateTime creacion = fechaHora(r[1]);
                LocalDateTime rec = fechaHora(r[8]);
                LocalDateTime dev = fechaHora(r[9]);
                String rango = (rec != null ? rec.format(FMT_FECHA_HORA) : "—")
                        + " al " + (dev != null ? dev.format(FMT_FECHA_HORA) : "—");
                return new ReservaConsultaPublica(
                        reservaId,
                        "Alquiler",
                        CodigoFormato.reservaAlquiler(reservaId, creacion),
                        str(r[2]),
                        creacion,
                        str(r[3]),
                        str(r[4]),
                        str(r[5]),
                        str(r[6]),
                        str(r[7]),
                        rango,
                        decimal(r[10]),
                        decimal(r[11]),
                        IdCodec.encode(IdCodec.ENTIDAD_COMPROBANTE_ALQUILER, reservaId)
                );
            } else {
                String sql = """
                        SELECT r.Reserva_ID,
                               r.Fecha_Creacion,
                               er.Nombre AS Estado,
                               COALESCE(NULLIF(LTRIM(RTRIM(ISNULL(cn.Nombres, '') + ' ' + ISNULL(cn.Apellidos, ''))), ''), cj.Razon_Social) AS Nombre_Cliente,
                               td.Nombre + ' ' + p.Numero_Documento AS Doc_Cliente,
                               p.Correo,
                               ma.Nombre + ' ' + mo.Nombre + ' (' + CAST(v.Anio AS VARCHAR(4)) + ') · ' + COALESCE(NULLIF(LTRIM(RTRIM(%s)), ''), N'Sin placa') AS Vehiculo,
                               s.Nombre AS Sucursal,
                               rv.Fecha_Entrega_Pactada,
                               rv.Precio_Acordado,
                               rv.Monto_Separacion
                        FROM dbo.Reserva r
                        INNER JOIN dbo.Reserva_Venta rv  ON rv.Reserva_ID = r.Reserva_ID
                        INNER JOIN dbo.Estado_Reserva er ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                        INNER JOIN dbo.Persona p         ON p.Persona_ID = r.Cliente_ID
                        INNER JOIN dbo.Tipo_Documento td ON td.Tipo_Documento_ID = p.Tipo_Documento_ID
                        LEFT JOIN dbo.Cliente_Natural cn ON cn.Cliente_ID = r.Cliente_ID
                        LEFT JOIN dbo.Cliente_Juridico cj ON cj.Cliente_ID = r.Cliente_ID
                        INNER JOIN dbo.Vehiculo v        ON v.Vehiculo_ID = rv.Vehiculo_ID
                        INNER JOIN dbo.Modelo mo         ON mo.Modelo_ID = v.Modelo_ID
                        INNER JOIN dbo.Marca ma          ON ma.Marca_ID = mo.Marca_ID
                        INNER JOIN dbo.Sucursal s        ON s.Sucursal_ID = rv.Sucursal_Entrega_ID
                        WHERE r.Reserva_ID = :id
                          AND YEAR(r.Fecha_Creacion) = :anio
                          AND UPPER(LTRIM(RTRIM(p.Numero_Documento))) = UPPER(:doc)
                        """.formatted(VehiculoIdentificador.SQL_COLUMNA_PUBLICA);

                List<Object[]> filas = em.createNativeQuery(sql)
                        .setParameter("id", reservaId)
                        .setParameter("anio", anio)
                        .setParameter("doc", doc)
                        .getResultList();
                if (filas.isEmpty()) return null;
                Object[] r = filas.get(0);
                LocalDateTime creacion = fechaHora(r[1]);
                LocalDate ent = fecha(r[8]);
                String detalle = ent != null ? "Entrega pactada: " + ent.format(FMT_FECHA) : "Entrega por coordinar";
                return new ReservaConsultaPublica(
                        reservaId,
                        "Venta",
                        CodigoFormato.reservaVenta(reservaId, creacion),
                        str(r[2]),
                        creacion,
                        str(r[3]),
                        str(r[4]),
                        str(r[5]),
                        str(r[6]),
                        str(r[7]),
                        detalle,
                        decimal(r[9]),
                        decimal(r[10]),
                        IdCodec.encode(IdCodec.ENTIDAD_COMPROBANTE_VENTA, reservaId)
                );
            }
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public String obtenerCorreoClienteDeReserva(int reservaId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<?> filas = em.createNativeQuery("""
                    SELECT p.Correo
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Persona p ON p.Persona_ID = r.Cliente_ID
                    WHERE r.Reserva_ID = :id
                    """).setParameter("id", reservaId).getResultList();
            return filas.isEmpty() ? null : str(filas.get(0));
        } finally {
            em.close();
        }
    }

    private VehiculoVentaCheckout mapearVehiculoVenta(Object[] r) {
        int id = entero(r[0]);
        return new VehiculoVentaCheckout(
                id,
                IdCodec.encode(IdCodec.ENTIDAD_VEHICULO, id),
                VehiculoIdentificador.mostrarPublico(str(r[1])),
                str(r[2]),
                str(r[3]),
                entero(r[4]),
                str(r[5]),
                str(r[6]),
                str(r[7]),
                entero(r[8]),
                entero(r[9]),
                entero(r[10]),
                entero(r[11]),
                decimal(r[12]),
                entero(r[13]),
                str(r[14])
        );
    }

    private VehiculoAlquilerCheckout mapearVehiculoAlquiler(Object[] r) {
        int id = entero(r[0]);
        return new VehiculoAlquilerCheckout(
                id,
                IdCodec.encode(IdCodec.ENTIDAD_VEHICULO, id),
                VehiculoIdentificador.mostrarPublico(str(r[1])),
                str(r[2]),
                str(r[3]),
                entero(r[4]),
                str(r[5]),
                str(r[6]),
                str(r[7]),
                entero(r[8]),
                entero(r[9]),
                decimal(r[10]),
                decimal(r[11]),
                entero(r[12]),
                str(r[13])
        );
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
