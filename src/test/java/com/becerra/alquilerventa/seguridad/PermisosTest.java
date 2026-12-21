package com.becerra.alquilerventa.seguridad;

import org.junit.Test;
import static org.junit.Assert.*;

public class PermisosTest {

    @Test
    public void adminTieneAccesoTotal() {
        assertTrue(Permisos.permitido("Administrador", "GET", "/personas/nuevo", null));
        assertTrue(Permisos.permitido("Administrador", "GET", "/personas/abc123/editar", null));
        assertTrue(Permisos.permitido("Administrador", "POST", "/personas", "guardar"));
        assertTrue(Permisos.permitido("Administrador", "GET", "/TestJPA.jsp", null));
        assertTrue(Permisos.permitido("Administrador", "get", "/api/clientes/", null));
        assertTrue(Permisos.permitido("Administrador", "GET", "/api/", null));
        assertFalse("API solo debe aceptar GET incluso para admin", Permisos.permitido("Administrador", "post", "/api/clientes/", null));
    }

    @Test
    public void operadorYAsesorSoloPuedenListarPersonas() {
        for (String rol : new String[]{"Operador_Alquiler", "Asesor_Ventas"}) {
            assertTrue(Permisos.permitido(rol, "GET", "/personas", null));
            assertTrue(Permisos.permitido(rol, "GET", "/personas/", null));
            assertFalse("No debe entrar a /personas/nuevo", Permisos.permitido(rol, "GET", "/personas/nuevo", null));
            assertFalse("No debe entrar a /personas/{token}/editar", Permisos.permitido(rol, "GET", "/personas/tok123/editar", null));
            assertFalse("No debe hacer POST /personas", Permisos.permitido(rol, "POST", "/personas", "guardar"));
            assertFalse("No debe hacer POST /personas eliminar", Permisos.permitido(rol, "POST", "/personas", "eliminar"));
            assertFalse("No debe acceder a TestJPA.jsp", Permisos.permitido(rol, "GET", "/TestJPA.jsp", null));

            assertTrue(Permisos.permitido(rol, "GET", "/reservas-alquiler", null));
            assertTrue(Permisos.permitido(rol, "POST", "/reservas-alquiler", "guardar"));
            assertTrue(Permisos.permitido(rol, "GET", "/reservas-venta/nuevo", null));
            assertTrue(Permisos.permitido(rol, "POST", "/reservas-venta", "liquidar"));
            assertTrue(Permisos.permitido(rol, "GET", "/transacciones", null));
            assertTrue(Permisos.permitido(rol, "POST", "/transacciones", "cobrar"));
            assertTrue(Permisos.permitido(rol, "GET", "/api/clientes", null));
            assertTrue(Permisos.permitido(rol, "GET", "/api/vehiculos-venta", null));
            assertTrue(Permisos.permitido(rol, "GET", "/api/reservas", null));
            assertFalse("API solo permite GET para trabajadores", Permisos.permitido(rol, "POST", "/api/clientes", null));
        }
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
        assertFalse(Permisos.permitido("CLIENTE", "POST", "/mis-reservas", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/personas", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/reservas-venta", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/reservas-alquiler", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/transacciones", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/api/clientes", null));
        assertFalse(Permisos.permitido("CLIENTE", "GET", "/api/vehiculos-venta", null));
    }
}
