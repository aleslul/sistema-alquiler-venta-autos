package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.AccesorioDAO;
import com.becerra.alquilerventa.dao.impl.AccesorioDAOImpl;
import com.becerra.alquilerventa.modelo.Accesorio;
import com.becerra.alquilerventa.modelo.SucursalAccesorio;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/accesorios")
public class AccesorioServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/accesorio/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/accesorio/formulario.jsp";

    private final AccesorioDAO accesorioDAO = new AccesorioDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo" -> mostrarFormulario(request, response, new Accesorio(), null);
            case "editar" -> editar(request, response);
            default -> listar(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");
        if (accion == null) accion = "";

        switch (accion) {
            case "guardar" -> guardar(request, response);
            case "eliminar" -> eliminar(request, response);
            case "guardarStock" -> guardarStock(request, response);
            case "eliminarStock" -> eliminarStock(request, response);
            default -> redirigirAlListado(request, response, 0);
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        FlashUtil.mover(request);
        int sucursalFiltro = 0;
        String sucParam = request.getParameter("sucursalId");
        if (sucParam != null && !sucParam.isBlank()) {
            try { sucursalFiltro = Integer.parseInt(sucParam); } catch (NumberFormatException ignored) {}
        }

        try {
            request.setAttribute("sucursalFiltro", sucursalFiltro);
            request.setAttribute("accesorios", accesorioDAO.listar());
            request.setAttribute("stocks", accesorioDAO.listarStockPorSucursal(sucursalFiltro));
            request.setAttribute("sucursales", accesorioDAO.listarSucursales());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "Error al cargar accesorios o stock."));
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void editar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Accesorio a = accesorioDAO.obtenerPorId(id);
            if (a == null) {
                FlashUtil.guardarError(request, "El accesorio no existe.");
                redirigirAlListado(request, response, 0);
                return;
            }
            mostrarFormulario(request, response, a, null);
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(request, "ID de accesorio no válido.");
            redirigirAlListado(request, response, 0);
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "Error al obtener accesorio."));
            redirigirAlListado(request, response, 0);
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Accesorio a = leerAccesorio(request, errores);

        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, a, errores);
            return;
        }

        try {
            if (a.getAccesorioId() > 0) {
                accesorioDAO.actualizar(a);
                FlashUtil.guardarMensaje(request, "Accesorio actualizado correctamente.");
            } else {
                accesorioDAO.insertar(a);
                FlashUtil.guardarMensaje(request, "Accesorio registrado correctamente.");
            }
            redirigirAlListado(request, response, 0);
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo guardar el accesorio."));
            mostrarFormulario(request, response, a, errores);
        }
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            accesorioDAO.eliminar(id);
            FlashUtil.guardarMensaje(request, "Accesorio eliminado correctamente.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(request, "ID de accesorio no válido.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se puede eliminar el accesorio porque tiene stock o reservas asociadas."));
        }
        redirigirAlListado(request, response, 0);
    }

    private void guardarStock(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int sucursalId = 0;
        try {
            sucursalId = Integer.parseInt(texto(request, "sucursalId"));
            int accesorioId = Integer.parseInt(texto(request, "accesorioId"));
            int stockTotal = Integer.parseInt(texto(request, "stockTotal"));

            if (sucursalId <= 0 || accesorioId <= 0 || stockTotal < 0) {
                FlashUtil.guardarError(request, "Seleccione sucursal, accesorio y un stock total >= 0.");
                redirigirAlListado(request, response, sucursalId);
                return;
            }

            SucursalAccesorio sa = new SucursalAccesorio();
            sa.setSucursalId(sucursalId);
            sa.setAccesorioId(accesorioId);
            sa.setStockTotal(stockTotal);

            accesorioDAO.guardarStock(sa);
            FlashUtil.guardarMensaje(request, "Stock por sucursal guardado correctamente.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(request, "Verifique los valores numéricos de stock.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "Error al guardar stock en sucursal."));
        }
        redirigirAlListado(request, response, sucursalId);
    }

    private void eliminarStock(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int sucursalId = 0;
        try {
            sucursalId = Integer.parseInt(texto(request, "sucursalId"));
            int accesorioId = Integer.parseInt(texto(request, "accesorioId"));
            accesorioDAO.eliminarStock(sucursalId, accesorioId);
            FlashUtil.guardarMensaje(request, "Asignación de stock eliminada.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(request, "Parámetros de stock no válidos.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se puede eliminar el stock porque hay reservas asociadas."));
        }
        redirigirAlListado(request, response, sucursalId);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   Accesorio accesorio, List<String> errores)
            throws ServletException, IOException {
        request.setAttribute("accesorio", accesorio);
        request.setAttribute("errores", errores);
        try {
            request.setAttribute("tiposCobro", accesorioDAO.listarTiposCobro());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los tipos de cobro."));
        }
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private Accesorio leerAccesorio(HttpServletRequest request, List<String> errores) {
        Accesorio a = new Accesorio();
        String id = texto(request, "accesorioId");
        if (!id.isBlank()) {
            try { a.setAccesorioId(Integer.parseInt(id)); } catch (NumberFormatException ignored) {}
        }

        a.setNombre(texto(request, "nombre"));
        if (a.getNombre().isEmpty()) errores.add("El nombre del accesorio es obligatorio.");

        try {
            a.setTipoCobroId(Integer.parseInt(texto(request, "tipoCobroId")));
            if (a.getTipoCobroId() <= 0) errores.add("Seleccione un tipo de cobro.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un tipo de cobro.");
        }

        try {
            BigDecimal costo = new BigDecimal(texto(request, "costo"));
            if (costo.compareTo(BigDecimal.ZERO) < 0) errores.add("El costo no puede ser negativo.");
            a.setCosto(costo);
        } catch (Exception e) {
            errores.add("Ingrese un costo válido.");
        }

        return a;
    }

    private String texto(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    private void redirigirAlListado(HttpServletRequest request, HttpServletResponse response, int sucursalId)
            throws IOException {
        String url = request.getContextPath() + "/accesorios" + (sucursalId > 0 ? "?sucursalId=" + sucursalId : "");
        response.sendRedirect(url);
    }
}
