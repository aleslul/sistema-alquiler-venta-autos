package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.ReporteDAO;
import com.becerra.alquilerventa.dao.impl.ReporteDAOImpl;
import com.becerra.alquilerventa.util.ErroresUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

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
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los reportes gerenciales."));
        }
        request.getRequestDispatcher(VISTA_DASHBOARD).forward(request, response);
    }
}
