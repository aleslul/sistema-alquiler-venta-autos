package com.becerra.alquilerventa.seguridad;

import com.becerra.alquilerventa.controlador.LoginServlet;
import com.becerra.alquilerventa.modelo.VehiculoAlquiler;
import com.becerra.alquilerventa.modelo.VehiculoVenta;
import com.becerra.alquilerventa.servicio.CheckoutValidacionServicio;
import com.becerra.alquilerventa.util.IntegracionModulos;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class FlujoAccesoPublicoTest {

    @Test
    public void inicioUsaCatalogoPublicoParaVisitantes() {
        assertTrue("El catálogo debe estar habilitado como página de inicio",
                IntegracionModulos.USAR_CATALOGO_COMO_INICIO);

        // Rutas públicas del flujo tienda (catálogo + alquiler + opciones de venta + auth)
        assertTrue(SeguridadFiltro.esPublica("/", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/index.jsp", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/catalogo", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/catalogo/alquiler", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/catalogo/venta", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/catalogo/vehiculo/abc123", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/faq", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/soporte", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/soporte", "POST"));
        assertTrue(SeguridadFiltro.esPublica("/checkout/alquiler", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/checkout/alquiler", "POST"));
        assertTrue(SeguridadFiltro.esPublica("/checkout/venta", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/mi-reserva", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/login", "GET"));
        assertTrue(SeguridadFiltro.esPublica("/registro", "GET"));

        // Confirmación y envío de compra siguen exigiendo autenticación
        assertFalse("POST /checkout/venta debe requerir sesión de cliente",
                SeguridadFiltro.esPublica("/checkout/venta", "POST"));
        assertFalse("Confirmación de venta debe requerir sesión",
                SeguridadFiltro.esPublica("/checkout/venta/confirmacion", "GET"));

        // Paneles y módulos internos permanecen protegidos
        assertFalse(SeguridadFiltro.esPublica("/panel", "GET"));
        assertFalse(SeguridadFiltro.esPublica("/personas", "GET"));
        assertFalse(SeguridadFiltro.esPublica("/vehiculos", "GET"));
        assertFalse(SeguridadFiltro.esPublica("/reservas-alquiler", "GET"));
        assertFalse(SeguridadFiltro.esPublica("/reservas-venta", "GET"));
        assertFalse(SeguridadFiltro.esPublica("/transacciones", "GET"));
        assertFalse(SeguridadFiltro.esPublica("/reportes", "GET"));
        assertFalse(SeguridadFiltro.esPublica("/permisos", "GET"));
        assertFalse(SeguridadFiltro.esPublica("/mis-reservas", "GET"));
        assertFalse(SeguridadFiltro.esPublica("/mi-perfil", "GET"));
        assertFalse(SeguridadFiltro.esPublica("/mi-perfil", "POST"));
        assertFalse(SeguridadFiltro.esPublica("/api/clientes", "GET"));
    }

    @Test
    public void redireccionPostLoginSeparaClienteDeAdminYPersonal() {
        UsuarioSesion cliente = new UsuarioSesion(10, "cliente@correo.com", "Ana Pérez", "CLIENTE", "jti-1", new Date());
        UsuarioSesion admin = new UsuarioSesion(1, "admin@becerra.pe", "Admin", "Administrador", "jti-2", new Date());
        UsuarioSesion asesor = new UsuarioSesion(2, "asesor@becerra.pe", "Luis", "Asesor_Ventas", "jti-3", new Date());

        // Cliente sin retorno -> catálogo público
        assertEquals("/catalogo", LoginServlet.resolverDestinoPostLogin(cliente, null));
        // Cliente viniendo desde checkout de venta/alquiler -> retoma su operación
        assertEquals("/checkout/venta?vehiculo=tok123",
                LoginServlet.resolverDestinoPostLogin(cliente, "/checkout/venta?vehiculo=tok123"));
        assertEquals("/checkout/alquiler?vehiculo=tok456",
                LoginServlet.resolverDestinoPostLogin(cliente, "/checkout/alquiler?vehiculo=tok456"));

        // Admin / personal sin retorno -> dashboard administrativo (/panel)
        assertEquals("/panel", LoginServlet.resolverDestinoPostLogin(admin, null));
        assertEquals("/panel", LoginServlet.resolverDestinoPostLogin(asesor, null));
        // Admin con retorno a módulo interno -> entra directo a ese módulo
        assertEquals("/reportes", LoginServlet.resolverDestinoPostLogin(admin, "/reportes"));
        // Admin que inició sesión desde un enlace de checkout cliente -> va al dashboard administrativo
        assertEquals("/panel",
                LoginServlet.resolverDestinoPostLogin(admin, "/checkout/venta?vehiculo=tok123"));
        assertEquals("/panel",
                LoginServlet.resolverDestinoPostLogin(asesor, "/mis-reservas"));
    }

    @Test
    public void tokenDeVehiculoEnCatalogoEsDecodificableEnCheckout() {
        VehiculoAlquiler va = new VehiculoAlquiler();
        va.setVehiculoId(17);
        String tokAlq = va.getToken();
        assertNotNull(tokAlq);
        assertFalse(tokAlq.isBlank());
        assertEquals(Integer.valueOf(17), CheckoutValidacionServicio.resolverVehiculoId(tokAlq));

        VehiculoVenta vv = new VehiculoVenta();
        vv.setVehiculoId(42);
        String tokVen = vv.getToken();
        assertNotNull(tokVen);
        assertFalse(tokVen.isBlank());
        assertEquals(Integer.valueOf(42), CheckoutValidacionServicio.resolverVehiculoId(tokVen));
    }

    @Test
    public void serializacionAccesoriosCheckoutGeneraJsonValido() {
        assertEquals("[]", CheckoutValidacionServicio.construirAccesoriosAlquilerJson(null));
        assertEquals("[]", CheckoutValidacionServicio.construirAccesoriosAlquilerJson(java.util.Collections.emptyMap()));

        java.util.Map<Integer, Integer> sel = new java.util.LinkedHashMap<>();
        sel.put(2, 1);
        sel.put(5, 0);
        sel.put(7, 3);
        String json = CheckoutValidacionServicio.construirAccesoriosAlquilerJson(sel);
        assertEquals("[{\"accesorioId\":2,\"cantidad\":1},{\"accesorioId\":7,\"cantidad\":3}]", json);
    }
}
