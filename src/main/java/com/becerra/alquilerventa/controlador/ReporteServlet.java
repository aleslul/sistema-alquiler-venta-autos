package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.ReporteDAO;
import com.becerra.alquilerventa.dao.impl.ReporteDAOImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/reportes")
public class ReporteServlet extends HttpServlet {

    private static final String VISTA_DASHBOARD = "/WEB-INF/views/reporte/dashboard.jsp";
    private final ReporteDAO reporteDAO = new ReporteDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("resumen", reporteDAO.obtenerResumenGeneral());
            request.setAttribute("ingresosSucursal", reporteDAO.listarIngresosPorSucursal());
            request.setAttribute("autosAlquilados", reporteDAO.listarAutosMasAlquilados());
            request.setAttribute("autosVendidos", reporteDAO.listarAutosMasVendidos());
            request.setAttribute("accesoriosUsados", reporteDAO.listarAccesoriosMasUsados());
            request.setAttribute("segurosUsados", reporteDAO.listarSegurosMasUsados());
            request.setAttribute("trabajadoresTop", reporteDAO.listarTrabajadoresMasOperaciones());
        } catch (SQLException e) {
            request.setAttribute("error", "No se pudieron cargar los reportes gerenciales: " + e.getMessage());
        }
        request.getRequestDispatcher(VISTA_DASHBOARD).forward(request, response);
    }
}