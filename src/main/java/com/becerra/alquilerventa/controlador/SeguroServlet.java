package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.SeguroDAO;
import com.becerra.alquilerventa.dao.impl.SeguroDAOImpl;
import com.becerra.alquilerventa.modelo.Seguro;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/seguros")
public class SeguroServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/seguro/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/seguro/formulario.jsp";

    private final SeguroDAO seguroDAO = new SeguroDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo" -> mostrarFormulario(request, response, new Seguro(), null);
            case "editar" -> editar(request, response);
            default -> listar(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");

        if ("guardar".equals(accion)) {
            guardar(request, response);
        } else if ("eliminar".equals(accion)) {
            eliminar(request, response);
        } else {
            redirigirAlListado(request, response);
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        moverMensajeFlash(request);
        try {
            request.setAttribute("seguros", seguroDAO.listar());

            String reservaParam = request.getParameter("reservaId");
            if (reservaParam != null && !reservaParam.isBlank()) {
                int reservaId = Integer.parseInt(reservaParam);
                request.setAttribute("reservaIdFiltro", reservaId);
                request.setAttribute("asignacionesReserva", seguroDAO.listarAsignacionesPorReserva(reservaId));
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error", "El ID de reserva consultado no es válido.");
        } catch (SQLException e) {
            request.setAttribute("error", "Error al cargar los seguros: " + e.getMessage());
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void editar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Seguro s = seguroDAO.obtenerPorId(id);
            if (s == null) {
                guardarMensajeFlash(request, "error", "El plan de seguro no existe.");
                redirigirAlListado(request, response);
                return;
            }
            mostrarFormulario(request, response, s, null);
        } catch (NumberFormatException e) {
            guardarMensajeFlash(request, "error", "ID de seguro no válido.");
            redirigirAlListado(request, response);
        } catch (SQLException e) {
            guardarMensajeFlash(request, "error", "Error al obtener el seguro: " + e.getMessage());
            redirigirAlListado(request, response);
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Seguro s = leerFormulario(request, errores);

        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, s, errores);
            return;
        }

        try {
            if (s.getSeguroId() > 0) {
                seguroDAO.actualizar(s);
                guardarMensajeFlash(request, "mensaje", "Plan de seguro actualizado correctamente.");
            } else {
                seguroDAO.insertar(s);
                guardarMensajeFlash(request, "mensaje", "Plan de seguro registrado correctamente.");
            }
            redirigirAlListado(request, response);
        } catch (SQLException e) {
            errores.add(e.getMessage());
            mostrarFormulario(request, response, s, errores);
        }
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            seguroDAO.eliminar(id);
            guardarMensajeFlash(request, "mensaje", "Plan de seguro eliminado correctamente.");
        } catch (Exception e) {
            guardarMensajeFlash(request, "error", e.getMessage());
        }
        redirigirAlListado(request, response);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   Seguro seguro, List<String> errores)
            throws ServletException, IOException {
        request.setAttribute("seguro", seguro);
        request.setAttribute("errores", errores);
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private Seguro leerFormulario(HttpServletRequest request, List<String> errores) {
        Seguro s = new Seguro();
        String id = texto(request, "seguroId");
        if (!id.isBlank()) {
            try { s.setSeguroId(Integer.parseInt(id)); } catch (NumberFormatException ignored) {}
        }

        s.setNombre(texto(request, "nombre"));
        if (s.getNombre().isEmpty()) {
            errores.add("El nombre del plan de seguro es obligatorio.");
        }

        s.setCostoDiario(leerDecimalNoNegativo(request, "costoDiario", "El costo diario debe ser un número mayor o igual a 0.", errores));
        s.setResponsabilidadDanios(leerDecimalNoNegativo(request, "responsabilidadDanios", "La responsabilidad por daños debe ser mayor o igual a 0.", errores));
        s.setCostoKmExtra(leerDecimalNoNegativo(request, "costoKmExtra", "El costo por km extra debe ser mayor o igual a 0.", errores));

        try {
            int limiteKm = Integer.parseInt(texto(request, "limiteKilometraje"));
            if (limiteKm < 0) {
                errores.add("El límite de kilometraje no puede ser negativo.");
            }
            s.setLimiteKilometraje(limiteKm);
        } catch (NumberFormatException e) {
            errores.add("Ingrese un límite de kilometraje válido.");
        }

        return s;
    }

    private BigDecimal leerDecimalNoNegativo(HttpServletRequest request, String campo,
                                             String mensajeError, List<String> errores) {
        try {
            BigDecimal valor = new BigDecimal(texto(request, campo));
            if (valor.compareTo(BigDecimal.ZERO) < 0) {
                errores.add(mensajeError);
                return BigDecimal.ZERO;
            }
            return valor;
        } catch (Exception e) {
            errores.add(mensajeError);
            return BigDecimal.ZERO;
        }
    }

    private String texto(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    private void guardarMensajeFlash(HttpServletRequest request, String tipo, String texto) {
        request.getSession().setAttribute(tipo, texto);
    }

    private void moverMensajeFlash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return;
        for (String tipo : new String[]{"mensaje", "error"}) {
            Object valor = session.getAttribute(tipo);
            if (valor != null) {
                request.setAttribute(tipo, valor);
                session.removeAttribute(tipo);
            }
        }
    }

    private void redirigirAlListado(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/seguros");
    }
}