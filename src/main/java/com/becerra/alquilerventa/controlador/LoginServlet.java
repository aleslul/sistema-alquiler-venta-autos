package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.seguridad.AutenticacionServicio;
import com.becerra.alquilerventa.seguridad.AutenticacionServicio.AutenticacionException;
import com.becerra.alquilerventa.seguridad.CookieUtil;
import com.becerra.alquilerventa.seguridad.JwtUtil;
import com.becerra.alquilerventa.util.CsrfUtil;
import com.becerra.alquilerventa.util.ErroresUtil;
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
                JwtUtil.validar(token);
                res.sendRedirect(req.getContextPath() + (siguiente != null ? siguiente : "/index.jsp"));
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
            res.sendRedirect(req.getContextPath() + (siguiente != null ? siguiente : "/index.jsp"));
            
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
        res.sendRedirect(req.getContextPath() + "/login?motivo=salida");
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