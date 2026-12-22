package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.seguridad.AutenticacionServicio;
import com.becerra.alquilerventa.seguridad.AutenticacionServicio.AutenticacionException;
import com.becerra.alquilerventa.seguridad.CookieUtil;
import com.becerra.alquilerventa.seguridad.JwtUtil;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.util.CsrfUtil;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.IntegracionModulos;
import com.becerra.alquilerventa.util.UrlSeguraUtil;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(urlPatterns = {"/login", "/logout"})
public class LoginServlet extends HttpServlet {
    private static final String VISTA = "/WEB-INF/views/persona/login.jsp";

    private final AutenticacionServicio auth = new AutenticacionServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if ("/logout".equals(req.getServletPath())) {
            cerrarSesion(req, res);
            return;
        }
        
        String siguiente = UrlSeguraUtil.sanitizarSiguiente(req.getParameter("siguiente"));
        String token = CookieUtil.leerToken(req);
        if (token != null) {
            try {
                UsuarioSesion usuario = JwtUtil.validar(token);
                res.sendRedirect(req.getContextPath() + resolverDestinoPostLogin(usuario, siguiente));
                return;
            } catch (JwtException | IllegalArgumentException e) {
                CookieUtil.eliminar(req, res);
            }
        }
        
        req.setAttribute("aviso", mensajeMotivo(req.getParameter("motivo")));
        exponerSiguiente(req, siguiente);
        req.getRequestDispatcher(VISTA).forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String correo = req.getParameter("correo");
        String contrasena = req.getParameter("contrasena");
        String siguiente = UrlSeguraUtil.sanitizarSiguiente(req.getParameter("siguiente"));
        
        try {
            JwtUtil.TokenGenerado tg = auth.iniciarSesion(
                correo, contrasena, req.getRemoteAddr(), req.getHeader("User-Agent")
            );
            
            CookieUtil.guardar(req, res, tg.token(), JwtUtil.getMinutos() * 60);
            CsrfUtil.rotar(req);
            UsuarioSesion usuario = JwtUtil.validar(tg.token());
            res.sendRedirect(req.getContextPath() + resolverDestinoPostLogin(usuario, siguiente));
            
        } catch (AutenticacionException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("correo", correo);
            exponerSiguiente(req, siguiente);
            req.getRequestDispatcher(VISTA).forward(req, res);
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudo iniciar sesión en este momento. Intente nuevamente."));
            req.setAttribute("correo", correo);
            exponerSiguiente(req, siguiente);
            req.getRequestDispatcher(VISTA).forward(req, res);
        }
    }

    /**
     * Decide el destino tras iniciar sesión:
     * - Clientes (Persona Natural o Empresa): vuelven a 'siguiente' si existe, o al catálogo público.
     * - Administradores y trabajadores: acceden al panel interno (/index.jsp) o a su ruta interna solicitada.
     */
    public static String resolverDestinoPostLogin(UsuarioSesion usuario, String siguiente) {
        boolean esCliente = usuario != null && "CLIENTE".equalsIgnoreCase(usuario.getRol());
        if (esCliente) {
            if (siguiente != null) {
                return siguiente;
            }
            return IntegracionModulos.USAR_CATALOGO_COMO_INICIO
                    ? IntegracionModulos.RUTA_CATALOGO_PUBLICO
                    : "/index.jsp";
        }
        if (siguiente != null
                && !siguiente.startsWith("/checkout/")
                && !siguiente.startsWith("/mis-reservas")) {
            return siguiente;
        }
        return "/panel";
    }

    private void exponerSiguiente(HttpServletRequest req, String siguiente) {
        if (siguiente != null) {
            req.setAttribute("siguiente", siguiente);
            req.setAttribute("siguienteCodificado", UrlSeguraUtil.codificarParametro(siguiente));
        }
    }

    private void cerrarSesion(HttpServletRequest req, HttpServletResponse res) throws IOException {
        boolean todas = "1".equals(req.getParameter("todas"));
        auth.cerrarSesion(CookieUtil.leerToken(req), todas);
        CookieUtil.eliminar(req, res);
        String destino = IntegracionModulos.USAR_CATALOGO_COMO_INICIO
                ? IntegracionModulos.RUTA_CATALOGO_PUBLICO + "?motivo=salida"
                : "/login?motivo=salida";
        res.sendRedirect(req.getContextPath() + destino);
    }

    private String mensajeMotivo(String motivo) {
        if (motivo == null) return null;
        return switch (motivo) {
            case "salida" -> "Cerró sesión correctamente.";
            case "registrado" -> "¡Cuenta creada correctamente! Ingresa con tu correo y contraseña.";
            case "expirado" -> "Su sesión expiró. Vuelva a ingresar.";
            case "revocado" -> "Su sesión fue cerrada. Vuelva a ingresar.";
            case "invalido" -> "El token no es válido. Vuelva a ingresar.";
            case "requerido" -> "Inicie sesión para continuar.";
            default -> null;
        };
    }
}