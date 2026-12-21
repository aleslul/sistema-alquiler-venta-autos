package com.becerra.alquilerventa.controlador.api;

import com.becerra.alquilerventa.dao.TransaccionDAO;
import com.becerra.alquilerventa.dao.impl.TransaccionDAOImpl;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/reservas")
public class ReservasApiServlet extends HttpServlet {

    private static final int LIMITE = 15;
    private static final ObjectMapper JSON = new ObjectMapper();
    private final TransaccionDAO transaccionDAO = new TransaccionDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json; charset=UTF-8");
        res.setCharacterEncoding("UTF-8");
        res.setHeader("Cache-Control", "no-store");

        String q = req.getParameter("q");
        if (q == null || q.trim().length() < 2) {
            JSON.writeValue(res.getWriter(), List.of());
            return;
        }

        try {
            List<TransaccionDAO.ReservaOpcion> resultados = transaccionDAO.buscarReservas(q, LIMITE);
            JSON.writeValue(res.getWriter(), resultados);
        } catch (RuntimeException e) {
            String msg = ErroresUtil.manejar(e, "No se pudo buscar las reservas.");
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JSON.writeValue(res.getWriter(), Map.of("error", msg));
        }
    }
}
