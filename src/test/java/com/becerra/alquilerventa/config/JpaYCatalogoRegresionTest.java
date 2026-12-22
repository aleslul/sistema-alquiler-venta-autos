package com.becerra.alquilerventa.config;

import org.junit.Assume;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

/**
 * Pruebas de regresión estructural (en reemplazo de TestJPA.jsp):
 * valida la configuración JPA y la consistencia de los scripts SQL de catálogo y permisos.
 */
public class JpaYCatalogoRegresionTest {

    @Test
    public void persistenceXmlDeclaraEntidadesClaveYUnidadDePersistencia() throws Exception {
        String xml = Files.readString(Path.of("src/main/resources/META-INF/persistence.xml"), StandardCharsets.UTF_8);
        assertTrue(xml.contains("name=\"alquilerventaPU\""));
        assertTrue(xml.contains("com.becerra.alquilerventa.modelo.Vehiculo"));
        assertTrue(xml.contains("com.becerra.alquilerventa.modelo.VehiculoImagen"));
        assertTrue(xml.contains("com.becerra.alquilerventa.modelo.Inspeccion"));
        assertTrue(xml.contains("com.becerra.alquilerventa.modelo.Incidencia"));
        assertTrue(xml.contains("com.becerra.alquilerventa.modelo.IncidenciaEvidencia"));
        assertTrue(xml.contains("com.becerra.alquilerventa.modelo.PermisoAcceso"));
        assertTrue(xml.contains("com.becerra.alquilerventa.modelo.TokenSesion"));
    }

    @Test
    public void scriptsSqlUnificadosNoSobrescribenCatalogoNiExponenVinAlPublico() throws Exception {
        Path pImg = Path.of("sql/procedimientos_vehiculo_imagen.sql");
        Path pMig = Path.of("sql/migracion_vehiculos_categorias_v2.sql");
        Path pPerm = Path.of("sql/procedimientos_permisos_dinamicos.sql");
        Assume.assumeTrue("Carpeta sql/ ignorada en .gitignore y no presente en este entorno",
                Files.exists(pImg) && Files.exists(pMig) && Files.exists(pPerm));

        String sqlImg = Files.readString(pImg, StandardCharsets.UTF_8);
        String sqlMig = Files.readString(pMig, StandardCharsets.UTF_8);
        String sqlPerm = Files.readString(pPerm, StandardCharsets.UTF_8);

        // El script de imágenes no debe redefinir los SPs de catálogo/vehículo v2 ni usar Capacidad_Maletas
        assertFalse("procedimientos_vehiculo_imagen.sql no debe sobrescribir sp_catalogo_buscar_alquiler",
                sqlImg.contains("CREATE OR ALTER PROCEDURE [dbo].[sp_catalogo_buscar_alquiler]"));
        assertFalse("procedimientos_vehiculo_imagen.sql no debe referenciar Capacidad_Maletas",
                sqlImg.contains("Capacidad_Maletas"));
        assertTrue("Debe incluir SP de reordenamiento de fotos",
                sqlImg.contains("sp_reordenar_imagen_vehiculo"));

        // En migracion v2, los SPs de catálogo público conservan portada y maletero, cubren 'Confirmada' y NO exponen Identificador
        int idxAlq = sqlMig.indexOf("CREATE OR ALTER PROCEDURE [dbo].[sp_catalogo_buscar_alquiler]");
        int idxVen = sqlMig.indexOf("CREATE OR ALTER PROCEDURE [dbo].[sp_catalogo_buscar_venta]");
        assertTrue(idxAlq > 0 && idxVen > idxAlq);

        String spAlquiler = sqlMig.substring(idxAlq, idxVen);
        String spVenta = sqlMig.substring(idxVen);

        assertTrue(spAlquiler.contains("Imagen_Principal_Url"));
        assertTrue(spAlquiler.contains("Capacidad_Maletero_Litros"));
        assertTrue(spAlquiler.contains("N'Confirmada'"));
        assertFalse("Catálogo público alquiler no debe proyectar Identificador (VIN)", spAlquiler.contains("v.[Identificador]"));

        assertTrue(spVenta.contains("Imagen_Principal_Url"));
        assertTrue(spVenta.contains("Capacidad_Maletero_Litros"));
        assertFalse("Catálogo público venta no debe proyectar Identificador (VIN)", spVenta.contains("v.[Identificador]"));

        // Permisos dinámicos presentes
        assertTrue(sqlPerm.contains("CREATE TABLE [dbo].[Permiso_Acceso]"));
        assertTrue(sqlPerm.contains("sp_guardar_permiso_acceso"));
        assertTrue(sqlPerm.contains("sp_revocar_permiso_acceso"));
    }

    @Test
    public void testJpaJspFueEliminadoAntesDeProduccion() {
        assertFalse("TestJPA.jsp no debe existir en producción",
                Files.exists(Path.of("src/main/webapp/TestJPA.jsp")));
    }
}
