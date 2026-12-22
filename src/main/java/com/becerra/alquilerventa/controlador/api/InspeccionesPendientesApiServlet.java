package com.becerra.alquilerventa.controlador.api;

import com.becerra.alquilerventa.dao.InspeccionDAO;
import com.becerra.alquilerventa.dao.InspeccionDAO.InspeccionPendienteOpcion;
import com.becerra.alquilerventa.dao.InspeccionDAO.TrabajadorContexto;
import com.becerra.alquilerventa.dao.impl.InspeccionDAOImpl;
import com.becerra.alquilerventa.seguridad.PermisoAccesoServicio;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/inspecciones-pendientes")
public class InspeccionesPendientesApiServlet extends HttpServlet {

    private static final int LIMITE = 15;
    private static final ObjectMapper JSON = new ObjectMapper();
    private final InspeccionDAO inspeccionDAO = new InspeccionDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json; charset=UTF-8");
        res.setCharacterEncoding("UTF-8");
        res.setHeader("Cache-Control", "no-store");

        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        if (usuario == null || usuario.getId() == null) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            JSON.writeValue(res.getWriter(), Map.of("error", "Sesión no válida."));
            return;
        }
        if (!PermisoAccesoServicio.permitido(usuario, "GET", "/inspecciones", null)) {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            JSON.writeValue(res.getWriter(), Map.of("error", "No tiene permisos para consultar inspecciones pendientes."));
            return;
        }

        String q = req.getParameter("q");
        if (q == null || q.trim().length() < 2) {
            JSON.writeValue(res.getWriter(), List.of());
            return;
        }

        try {
            Integer sucursalRestringida = null;
            if (!usuario.isAdmin()) {
                TrabajadorContexto ctx = inspeccionDAO.obtenerContextoTrabajador(usuario.getId());
                if (ctx == null || ctx.sucursalId() <= 0) {
                    res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    JSON.writeValue(res.getWriter(), Map.of("error", "No se pudo verificar la sucursal asignada a tu cuenta."));
                    return;
                }
                sucursalRestringida = ctx.sucursalId();
            }

            List<InspeccionPendienteOpcion> resultados = inspeccionDAO.buscarPendientes(q, sucursalRestringida, LIMITE);
            JSON.writeValue(res.getWriter(), resultados);
        } catch (RuntimeException e) {
            String msg = ErroresUtil.manejar(e, "No se pudieron buscar las inspecciones pendientes.");
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JSON.writeValue(res.getWriter(), Map.of("error", msg));
        }
    }
}
