package com.becerra.alquilerventa.controlador.api;

import com.becerra.alquilerventa.dao.BuscadorDAO;
import com.becerra.alquilerventa.dao.impl.BuscadorDAOImpl;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/vehiculos-venta")
public class VehiculosVentaApiServlet extends HttpServlet {

    private static final int LIMITE_RESULTADOS = 15;
    private static final ObjectMapper JSON = new ObjectMapper();
    private final BuscadorDAO buscadorDAO = new BuscadorDAOImpl();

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
            List<BuscadorDAO.VehiculoVentaOpcion> resultados = buscadorDAO.buscarVehiculosVentaDisponibles(q, LIMITE_RESULTADOS);
            JSON.writeValue(res.getWriter(), resultados);
        } catch (RuntimeException e) {
            String msg = ErroresUtil.manejar(e, "No se pudo realizar la búsqueda de vehículos disponibles.");
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JSON.writeValue(res.getWriter(), Map.of("error", msg));
        }
    }
}
