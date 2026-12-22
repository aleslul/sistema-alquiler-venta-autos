package com.becerra.alquilerventa.seguridad;

import com.becerra.alquilerventa.modelo.PermisoAcceso;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.*;

public class PermisosTest {

    @Test
    public void adminTieneAccesoTotalExceptoPostEnApi() {
        assertTrue(Permisos.permitido("Administrador", "GET", "/personas/nuevo", null));
        assertTrue(Permisos.permitido("Administrador", "GET", "/personas/abc123/editar", null));
        assertTrue(Permisos.permitido("Administrador", "POST", "/personas", "guardar"));
        assertTrue(Permisos.permitido("Administrador", "GET", "/permisos", null));
        assertTrue(Permisos.permitido("Administrador", "POST", "/permisos", "guardar"));
        assertTrue(Permisos.permitido("Administrador", "GET", "/empresas", null));
        assertTrue(Permisos.permitido("Administrador", "GET", "/reportes", null));
        assertTrue(Permisos.permitido("Administrador", "GET", "/accesorios", null));
        assertTrue(Permisos.permitido("Administrador", "GET", "/seguros", null));
        assertTrue(Permisos.permitido("Administrador", "GET", "/categorias", null));
        assertTrue(Permisos.permitido("Administrador", "GET", "/marcas", null));
        assertTrue(Permisos.permitido("Administrador", "GET", "/modelos", null));
        assertTrue(Permisos.permitido("Administrador", "get", "/api/clientes/", null));
        assertFalse("API solo debe aceptar GET incluso para admin", Permisos.permitido("Administrador", "post", "/api/clientes/", null));
    }

    @Test
    public void trabajadoresTienenRestringidosModulosAdministrativosPorDefecto() {
        for (String rol : new String[]{"Operador_Alquiler", "Asesor_Ventas"}) {
            // Módulos solo Administrador por defecto
            assertFalse("Empresas solo admin", Permisos.permitido(rol, "GET", "/empresas", null));
            assertFalse("Reportes solo admin", Permisos.permitido(rol, "GET", "/reportes", null));
            assertFalse("Accesorios solo admin", Permisos.permitido(rol, "GET", "/accesorios", null));
            assertFalse("Seguros solo admin", Permisos.permitido(rol, "GET", "/seguros", null));
            assertFalse("Categorías solo admin", Permisos.permitido(rol, "GET", "/categorias", null));
            assertFalse("Marcas solo admin", Permisos.permitido(rol, "GET", "/marcas", null));
            assertFalse("Modelos solo admin", Permisos.permitido(rol, "GET", "/modelos", null));
            assertFalse("Permisos solo admin", Permisos.permitido(rol, "GET", "/permisos", null));

            // Personas y Sucursales: solo lectura listado
            assertTrue(Permisos.permitido(rol, "GET", "/personas", null));
            assertTrue(Permisos.permitido(rol, "GET", "/personas/", null));
            assertFalse(Permisos.permitido(rol, "GET", "/personas/nuevo", null));
            assertFalse(Permisos.permitido(rol, "GET", "/personas/tok123/editar", null));
            assertFalse(Permisos.permitido(rol, "POST", "/personas", "guardar"));
            assertTrue(Permisos.permitido(rol, "GET", "/sucursales", null));
            assertFalse(Permisos.permitido(rol, "GET", "/sucursales", "nuevo"));
            assertFalse(Permisos.permitido(rol, "POST", "/sucursales", "guardar"));

            // Módulos operativos permitidos por defecto
            assertTrue(Permisos.permitido(rol, "GET", "/reservas-alquiler", null));
            assertTrue(Permisos.permitido(rol, "POST", "/reservas-alquiler", "guardar"));
            assertTrue(Permisos.permitido(rol, "GET", "/reservas-venta/nuevo", null));
            assertTrue(Permisos.permitido(rol, "POST", "/reservas-venta", "liquidar"));
            assertTrue(Permisos.permitido(rol, "GET", "/transacciones", null));
            assertTrue(Permisos.permitido(rol, "GET", "/vehiculos", null));
            assertTrue(Permisos.permitido(rol, "GET", "/api/clientes", null));
            assertFalse("API solo permite GET", Permisos.permitido(rol, "POST", "/api/clientes", null));
        }
    }

    @Test
    public void permisoDinamicoPorRolOTemporalPermiteYExpiraAutomaticamente() {
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 21, 15, 0);

        PermisoAcceso reglaTemporalReportes = new PermisoAcceso();
        reglaTemporalReportes.setTipoObjetivo(PermisoAcceso.TIPO_ROL);
        reglaTemporalReportes.setRolObjetivo("Operador_Alquiler");
        reglaTemporalReportes.setModulo(Permisos.MOD_REPORTES);
        reglaTemporalReportes.setNivelAcceso(PermisoAcceso.NIVEL_LECTURA);
        reglaTemporalReportes.setFechaExpiracion(ahora.plusHours(2));
        reglaTemporalReportes.setActivo(true);

        // Antes de expirar: lectura permitida, POST denegado
        assertTrue(Permisos.permitido(10, "Operador_Alquiler", "GET", "/reportes", null, List.of(reglaTemporalReportes), ahora));
        assertFalse(Permisos.permitido(10, "Operador_Alquiler", "POST", "/reportes", "guardar", List.of(reglaTemporalReportes), ahora));

        // Después de expirar: vuelve a política por defecto (solo admin)
        LocalDateTime despues = ahora.plusHours(3);
        assertFalse(Permisos.permitido(10, "Operador_Alquiler", "GET", "/reportes", null, List.of(reglaTemporalReportes), despues));
    }

    @Test
    public void permisoPorCuentaTienePrioridadSobreRolYNoPermiteDelegarGestionPermisos() {
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 21, 15, 0);

        PermisoAcceso reglaRol = new PermisoAcceso();
        reglaRol.setTipoObjetivo(PermisoAcceso.TIPO_ROL);
        reglaRol.setRolObjetivo("Asesor_Ventas");
        reglaRol.setModulo(Permisos.MOD_EMPRESAS);
        reglaRol.setNivelAcceso(PermisoAcceso.NIVEL_COMPLETO);
        reglaRol.setActivo(true);

        PermisoAcceso reglaUsuarioDenegado = new PermisoAcceso();
        reglaUsuarioDenegado.setTipoObjetivo(PermisoAcceso.TIPO_USUARIO);
        reglaUsuarioDenegado.setPersonaId(42);
        reglaUsuarioDenegado.setModulo(Permisos.MOD_EMPRESAS);
        reglaUsuarioDenegado.setNivelAcceso(PermisoAcceso.NIVEL_DENEGADO);
        reglaUsuarioDenegado.setActivo(true);

        List<PermisoAcceso> reglas = List.of(reglaRol, reglaUsuarioDenegado);

        // Otro asesor (ID 99) hereda el permiso del rol
        assertTrue(Permisos.permitido(99, "Asesor_Ventas", "POST", "/empresas", "guardar", reglas, ahora));
        // La cuenta 42 tiene denegación explícita que prevalece sobre el rol
        assertFalse(Permisos.permitido(42, "Asesor_Ventas", "GET", "/empresas", null, reglas, ahora));

        // /permisos nunca es delegable
        assertFalse(Permisos.permitido(99, "Asesor_Ventas", "GET", "/permisos", null, reglas, ahora));
    }

    @Test
    public void clienteSoloAccedeAInicioYCatalogo() {
        assertTrue(Permisos.permitido("CLIENTE", "GET", "/index.jsp", null));
        assertTrue(Permisos.permitido("CLIENTE", "GET", "/catalogo", null));
        assertTrue(Permisos.permitido("CLIENTE", "GET", "/mis-reservas", null));
        assertTrue(Permisos.permitido("CLIENTE", "GET", "/mis-reservas/tok/proforma.pdf", null));
        assertTrue(Permisos.permitido("CLIENTE", "GET", "/checkout/venta", null));
        assertTrue(Permisos.permitido("CLIENTE", "POST", "/checkout/venta", null));
        assertTrue(Permisos.permitido("CLIENTE", "GET", "/checkout/alquiler", null));
        assertTrue(Permisos.permitido("CLIENTE", "POST", "/checkout/alquiler", null));
        assertTrue(Permisos.permitido("CLIENTE", "GET", "/mi-perfil", null));
        assertTrue(Permisos.permitido("CLIENTE", "POST", "/mi-perfil", null));
        assertFalse(Permisos.permitido("CLIENTE", "POST", "/mis-reservas", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/personas", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/reservas-venta", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/reservas-alquiler", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/transacciones", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/permisos", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/api/clientes", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/api/vehiculos-venta", null));
    }
}
