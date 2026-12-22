package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.EmpresaDAO;
import com.becerra.alquilerventa.dao.impl.EmpresaDAOImpl;
import com.becerra.alquilerventa.modelo.DirectorioEmpresa;
import com.becerra.alquilerventa.modelo.Empresa;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/empresas")
public class EmpresaServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/empresa/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/empresa/formulario.jsp";

    private final EmpresaDAO empresaDAO = new EmpresaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo" -> mostrarFormulario(request, response, new Empresa(), null);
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
            case "agregarMiembro" -> agregarMiembro(request, response);
            case "eliminarMiembro" -> eliminarMiembro(request, response);
            default -> redirigirAlListado(request, response);
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        FlashUtil.mover(request);
        try {
            request.setAttribute("empresas", empresaDAO.listar());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar las empresas."));
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void editar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        FlashUtil.mover(request);
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Empresa empresa = empresaDAO.obtenerPorId(id);
            if (empresa == null) {
                FlashUtil.guardarError(request, "La empresa no existe.");
                redirigirAlListado(request, response);
                return;
            }
            mostrarFormulario(request, response, empresa, null);
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(request, "ID de empresa no válido.");
            redirigirAlListado(request, response);
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "Error al obtener la empresa."));
            redirigirAlListado(request, response);
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Empresa e = leerFormularioEmpresa(request, errores);

        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, e, errores);
            return;
        }

        try {
            if (e.getEmpresaId() > 0) {
                empresaDAO.actualizar(e);
                FlashUtil.guardarMensaje(request, "Empresa actualizada correctamente.");
            } else {
                empresaDAO.insertar(e);
                FlashUtil.guardarMensaje(request, "Empresa registrada correctamente.");
            }
            redirigirAlListado(request, response);
        } catch (RuntimeException ex) {
            errores.add(ErroresUtil.manejar(ex, "No se pudo guardar la empresa (verifique que el RUC no esté duplicado)."));
            mostrarFormulario(request, response, e, errores);
        }
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            empresaDAO.eliminar(id);
            FlashUtil.guardarMensaje(request, "Empresa eliminada correctamente.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(request, "ID de empresa no válido.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se puede eliminar la empresa porque tiene sucursales o miembros asociados."));
        }
        redirigirAlListado(request, response);
    }

    private void agregarMiembro(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int empresaId = 0;
        try {
            empresaId = Integer.parseInt(texto(request, "empresaId"));
            int cargoId = Integer.parseInt(texto(request, "cargoId"));
            int orden = Integer.parseInt(texto(request, "ordenJerarquico"));
            String nombres = texto(request, "nombres");
            String apellidos = texto(request, "apellidos");
            String correo = texto(request, "correoCorporativo");
            String fotoUrl = texto(request, "fotoUrl");

            if (nombres.isEmpty() || apellidos.isEmpty() || cargoId <= 0 || orden <= 0) {
                FlashUtil.guardarError(request, "Complete nombres, apellidos, cargo y un orden jerárquico mayor a 0.");
                redirigirAEdicion(request, response, empresaId);
                return;
            }

            DirectorioEmpresa m = new DirectorioEmpresa();
            m.setEmpresaId(empresaId);
            m.setCargoId(cargoId);
            m.setNombres(nombres);
            m.setApellidos(apellidos);
            m.setCorreoCorporativo(correo.isEmpty() ? null : correo);
            m.setFotoUrl(fotoUrl.isEmpty() ? null : fotoUrl);
            m.setOrdenJerarquico(orden);

            empresaDAO.insertarMiembro(m);
            FlashUtil.guardarMensaje(request, "Miembro agregado al directorio correctamente.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(request, "Verifique los datos numéricos (cargo u orden jerárquico).");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "Error al agregar miembro al directorio."));
        }

        if (empresaId > 0) {
            redirigirAEdicion(request, response, empresaId);
        } else {
            redirigirAlListado(request, response);
        }
    }

    private void eliminarMiembro(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int empresaId = 0;
        try {
            empresaId = Integer.parseInt(texto(request, "empresaId"));
            int miembroId = Integer.parseInt(texto(request, "miembroId"));
            empresaDAO.eliminarMiembro(miembroId);
            FlashUtil.guardarMensaje(request, "Miembro eliminado del directorio.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(request, "ID de miembro no válido.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "Error al eliminar miembro del directorio."));
        }

        if (empresaId > 0) {
            redirigirAEdicion(request, response, empresaId);
        } else {
            redirigirAlListado(request, response);
        }
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   Empresa empresa, List<String> errores)
            throws ServletException, IOException {
        request.setAttribute("empresa", empresa);
        request.setAttribute("errores", errores);

        if (empresa.getEmpresaId() > 0) {
            try {
                request.setAttribute("directorio", empresaDAO.listarDirectorio(empresa.getEmpresaId()));
                request.setAttribute("cargos", empresaDAO.listarCargos());
            } catch (RuntimeException e) {
                request.setAttribute("error", ErroresUtil.manejar(e, "No se pudo cargar el directorio o cargos."));
            }
        }
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private Empresa leerFormularioEmpresa(HttpServletRequest request, List<String> errores) {
        Empresa e = new Empresa();
        String id = texto(request, "empresaId");
        if (!id.isBlank()) {
            try {
                e.setEmpresaId(Integer.parseInt(id));
            } catch (NumberFormatException ignored) {}
        }

        e.setRazonSocial(texto(request, "razonSocial"));
        e.setRuc(texto(request, "ruc"));
        e.setLogoUrl(texto(request, "logoUrl"));
        e.setDescripcionNosotros(texto(request, "descripcionNosotros"));

        if (e.getRazonSocial().isEmpty()) {
            errores.add("La razón social es obligatoria.");
        }
        if (!e.getRuc().matches("\\d{11}")) {
            errores.add("El RUC debe tener exactamente 11 dígitos numéricos.");
        }
        if (e.getLogoUrl().isEmpty()) e.setLogoUrl(null);
        if (e.getDescripcionNosotros().isEmpty()) e.setDescripcionNosotros(null);

        return e;
    }

    private String texto(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    private void redirigirAlListado(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/empresas");
    }

    private void redirigirAEdicion(HttpServletRequest request, HttpServletResponse response, int empresaId)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/empresas?accion=editar&id=" + empresaId);
    }
}
