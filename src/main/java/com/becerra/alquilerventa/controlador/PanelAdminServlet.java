package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.ReporteDAO;
import com.becerra.alquilerventa.dao.ReporteDAO.EstadoFlotaItem;
import com.becerra.alquilerventa.dao.ReporteDAO.FilaRanking;
import com.becerra.alquilerventa.dao.ReporteDAO.MetricasDashboard;
import com.becerra.alquilerventa.dao.ReporteDAO.SerieMensual;
import com.becerra.alquilerventa.dao.impl.ReporteDAOImpl;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.IntegracionModulos;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/panel")
public class PanelAdminServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/views/admin/dashboard.jsp";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final ReporteDAO reporteDAO = new ReporteDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        if (usuario == null || "CLIENTE".equalsIgnoreCase(usuario.getRol())) {
            res.sendRedirect(req.getContextPath() + IntegracionModulos.RUTA_CATALOGO_PUBLICO);
            return;
        }

        try {
            MetricasDashboard metricas = reporteDAO.obtenerMetricasDashboard();
            List<EstadoFlotaItem> flotaEstados = reporteDAO.listarFlotaPorEstado();
            List<SerieMensual> ingresosMensuales = reporteDAO.listarIngresosUltimos6Meses();
            List<FilaRanking> ingresosSucursal = reporteDAO.listarIngresosPorSucursal();
            var reservasRecientes = reporteDAO.listarReservasRecientes(6);

            req.setAttribute("metricas", metricas);
            req.setAttribute("flotaEstados", flotaEstados);
            req.setAttribute("ingresosSucursal", ingresosSucursal);
            req.setAttribute("reservasRecientes", reservasRecientes);

            req.setAttribute("jsonIngresosMensuales", serializarIngresosMensuales(ingresosMensuales));
            req.setAttribute("jsonFlotaEstados", serializarFlotaEstados(flotaEstados));
            req.setAttribute("jsonIngresosSucursal", serializarIngresosSucursal(ingresosSucursal));
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar las métricas del dashboard."));
            req.setAttribute("jsonIngresosMensuales", "{\"labels\":[],\"alquiler\":[],\"venta\":[]}");
            req.setAttribute("jsonFlotaEstados", "{\"labels\":[],\"valores\":[]}");
            req.setAttribute("jsonIngresosSucursal", "{\"labels\":[],\"valores\":[]}");
            req.setAttribute("reservasRecientes", Collections.emptyList());
        }

        req.getRequestDispatcher(VISTA).forward(req, res);
    }

    private String serializarIngresosMensuales(List<SerieMensual> serie) {
        List<String> labels = new ArrayList<>();
        List<BigDecimal> alquiler = new ArrayList<>();
        List<BigDecimal> venta = new ArrayList<>();
        for (SerieMensual s : serie) {
            labels.add(s.mes());
            alquiler.add(s.montoAlquiler());
            venta.add(s.montoVenta());
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("labels", labels);
        payload.put("alquiler", alquiler);
        payload.put("venta", venta);
        return aJson(payload);
    }

    private String serializarFlotaEstados(List<EstadoFlotaItem> estados) {
        List<String> labels = new ArrayList<>();
        List<Long> valores = new ArrayList<>();
        for (EstadoFlotaItem e : estados) {
            labels.add(e.estado());
            valores.add(e.cantidad());
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("labels", labels);
        payload.put("valores", valores);
        return aJson(payload);
    }

    private String serializarIngresosSucursal(List<FilaRanking> filas) {
        List<String> labels = new ArrayList<>();
        List<BigDecimal> valores = new ArrayList<>();
        int lim = Math.min(filas.size(), 6);
        for (int i = 0; i < lim; i++) {
            FilaRanking f = filas.get(i);
            labels.add(f.etiqueta());
            valores.add(f.monto());
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("labels", labels);
        payload.put("valores", valores);
        return aJson(payload);
    }

    private String aJson(Object obj) {
        try {
            return JSON.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
