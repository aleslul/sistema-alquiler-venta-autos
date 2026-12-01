package com.becerra.alquilerventa.seguridad;

import com.becerra.alquilerventa.dao.impl.TokenSesionDAO;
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

@WebFilter("/*")
public class SeguridadFiltro implements Filter {
    private final TokenSesionDAO tokenDAO = new TokenSesionDAO();

    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse res = (HttpServletResponse) rs;
        String ruta = req.getRequestURI().substring(req.getContextPath().length());
        
        if (ruta.isEmpty()) ruta = "/";

        if (esPublica(ruta)) {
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

        if (!Permisos.permitido(usuario.getRol(), req.getMethod(), ruta, req.getParameter("accion"))) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        
        chain.doFilter(rq, rs);
    }

    private boolean esPublica(String ruta) {
        return ruta.equals("/login") || ruta.equals("/logout") || 
               ruta.startsWith("/assets/") || ruta.equals("/favicon.ico");
    }

    private void noAutenticado(HttpServletRequest req, HttpServletResponse res, String ruta, String motivo) throws IOException {
        res.sendRedirect(req.getContextPath() + "/login?motivo=" + motivo);
    }
}