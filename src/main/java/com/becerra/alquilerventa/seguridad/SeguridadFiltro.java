package com.becerra.alquilerventa.seguridad;

import com.becerra.alquilerventa.dao.impl.TokenSesionDAO;
import com.becerra.alquilerventa.util.CsrfUtil;
import com.becerra.alquilerventa.util.IntegracionModulos;
import com.becerra.alquilerventa.util.UrlSeguraUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;

@WebFilter("/*")
public class SeguridadFiltro implements Filter {

    private static final System.Logger LOGGER = System.getLogger(SeguridadFiltro.class.getName());

    /**
     * Prefijos protegidos con validación CSRF en solicitudes POST.
     * Cubre la totalidad de módulos con formularios mutables de la aplicación.
     */
    private static final List<String> PREFIJOS_CSRF = List.of(
            "/login",
            "/registro",
            "/personas",
            "/reservas-alquiler",
            "/reservas-venta",
            "/transacciones",
            "/checkout",
            "/mi-reserva",
            "/vehiculos",
            "/categorias",
            "/marcas",
            "/modelos",
            "/inspecciones",
            "/incidencias",
            "/empresas",
            "/sucursales",
            "/accesorios",
            "/seguros",
            "/movimientos-flota",
            "/permisos",
            "/mi-perfil",
            "/soporte"
    );

    /**
     * Rutas con @MultipartConfig donde un POST multipart/form-data debe validar CSRF
     * al inicio de Servlet.doPost (Tomcat 10.1 no parsea partes multipart desde un Filter).
     * Los POST no-multipart en estas mismas rutas siguen validándose aquí.
     */
    private static final Set<String> RUTAS_CSRF_MULTIPART_EN_SERVLET = Set.of(
            "/vehiculos",
            "/incidencias"
    );

    private final TokenSesionDAO tokenDAO = new TokenSesionDAO();

    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse res = (HttpServletResponse) rs;
        String ruta = req.getRequestURI().substring(req.getContextPath().length());

        if (ruta.isEmpty()) {
            ruta = "/";
        }

        if (esRecursoEstatico(ruta)) {
            chain.doFilter(rq, rs);
            return;
        }

        // Exponer token CSRF por sesión para las vistas JSP (incluido /login)
        CsrfUtil.obtenerOCrear(req);

        // Validar CSRF en todo POST perteneciente a los prefijos configurados
        if ("POST".equalsIgnoreCase(req.getMethod()) && requiereCsrfEnFiltro(req, ruta)) {
            if (!CsrfUtil.esValido(req)) {
                LOGGER.log(System.Logger.Level.WARNING, "Solicitud POST bloqueada por CSRF inválido en ruta: {0}", ruta);
                req.setAttribute("errorDetalle", "Tu sesión de formulario expiró o el token de seguridad no es válido. Vuelve atrás, recarga la página e inténtalo nuevamente.");
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Token CSRF inválido o ausente.");
                return;
            }
        }

        if (esPublica(ruta, req.getMethod())) {
            if (!ruta.equals("/logout")) {
                cargarSesionOpcional(req, res);
            }
            chain.doFilter(rq, rs);
            return;
        }

        String token = CookieUtil.leerToken(req);
        if (token == null) {
            noAutenticado(req, res, ruta, "requerido");
            return;
        }

        UsuarioSesion usuario;
        try {
            usuario = JwtUtil.validar(token);
        } catch (ExpiredJwtException e) {
            CookieUtil.eliminar(req, res);
            noAutenticado(req, res, ruta, "expirado");
            return;
        } catch (JwtException | IllegalArgumentException e) {
            CookieUtil.eliminar(req, res);
            noAutenticado(req, res, ruta, "invalido");
            return;
        }

        if (!tokenDAO.estaActivo(usuario.getJti())) {
            CookieUtil.eliminar(req, res);
            noAutenticado(req, res, ruta, "revocado");
            return;
        }

        req.setAttribute("usuarioActual", usuario);

        if (!PermisoAccesoServicio.permitido(usuario, req.getMethod(), ruta, req.getParameter("accion"))) {
            if (esApi(ruta)) {
                responderErrorJson(res, HttpServletResponse.SC_FORBIDDEN, "No tiene permisos para acceder a este recurso.");
            } else {
                res.sendError(HttpServletResponse.SC_FORBIDDEN);
            }
            return;
        }

        res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        res.setHeader("Pragma", "no-cache");

        chain.doFilter(rq, rs);
    }

    private boolean esRecursoEstatico(String ruta) {
        return ruta.startsWith("/assets/") || ruta.equals("/favicon.ico");
    }

    static boolean esPublica(String ruta, String metodo) {
        if (ruta.equals("/login") || ruta.equals("/logout") || ruta.equals("/registro")
                || ruta.equals("/soporte") || ruta.equals("/faq")) {
            return true;
        }
        if (ruta.equals("/checkout/alquiler") || ruta.startsWith("/checkout/alquiler/")
                || ruta.equals("/mi-reserva") || ruta.startsWith("/mi-reserva/")) {
            return true;
        }
        if ("GET".equalsIgnoreCase(metodo)
                && (ruta.equals("/checkout/venta") || ruta.equals("/checkout/venta/"))) {
            return true;
        }
        String rutaCatalogo = IntegracionModulos.RUTA_CATALOGO_PUBLICO;
        if (ruta.equals(rutaCatalogo) || ruta.startsWith(rutaCatalogo + "/")) {
            return true;
        }
        return IntegracionModulos.USAR_CATALOGO_COMO_INICIO
                && (ruta.equals("/") || ruta.equals("/index.jsp"));
    }

    private void cargarSesionOpcional(HttpServletRequest req, HttpServletResponse res) {
        String token = CookieUtil.leerToken(req);
        if (token == null) {
            return;
        }
        try {
            UsuarioSesion usuario = JwtUtil.validar(token);
            if (tokenDAO.estaActivo(usuario.getJti())) {
                req.setAttribute("usuarioActual", usuario);
                res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
                res.setHeader("Pragma", "no-cache");
            } else {
                CookieUtil.eliminar(req, res);
            }
        } catch (JwtException | IllegalArgumentException e) {
            CookieUtil.eliminar(req, res);
        }
    }

    private boolean requiereCsrfEnFiltro(HttpServletRequest req, String ruta) {
        if (!requiereCsrf(ruta)) {
            return false;
        }
        String contentType = req.getContentType();
        if (contentType != null
                && contentType.toLowerCase().startsWith("multipart/")
                && RUTAS_CSRF_MULTIPART_EN_SERVLET.contains(ruta)) {
            return false;
        }
        return true;
    }

    private boolean requiereCsrf(String ruta) {
        for (String prefijo : PREFIJOS_CSRF) {
            if (ruta.equals(prefijo) || ruta.startsWith(prefijo + "/")) {
                return true;
            }
        }
        return false;
    }

    private boolean esApi(String ruta) {
        return ruta.equals("/api") || ruta.startsWith("/api/");
    }

    private void responderErrorJson(HttpServletResponse res, int status, String mensaje) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json; charset=UTF-8");
        res.setCharacterEncoding("UTF-8");
        res.setHeader("Cache-Control", "no-store");
        String escapado = mensaje.replace("\\", "\\\\").replace("\"", "\\\"");
        res.getWriter().write("{\"error\":\"" + escapado + "\"}");
    }

    private void noAutenticado(HttpServletRequest req, HttpServletResponse res, String ruta, String motivo) throws IOException {
        if (esApi(ruta)) {
            responderErrorJson(res, HttpServletResponse.SC_UNAUTHORIZED, "Sesión no válida o expirada (" + motivo + ").");
            return;
        }
        String destino = req.getContextPath() + "/login?motivo=" + motivo;
        String siguiente = UrlSeguraUtil.extraerRutaRetorno(req, ruta);
        if (siguiente != null) {
            destino += "&siguiente=" + UrlSeguraUtil.codificarParametro(siguiente);
        }
        res.sendRedirect(destino);
    }
}
