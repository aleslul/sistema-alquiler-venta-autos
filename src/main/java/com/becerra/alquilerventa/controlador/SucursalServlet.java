package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.SucursalDAO;
import com.becerra.alquilerventa.dao.impl.SucursalDAOImpl;
import com.becerra.alquilerventa.modelo.Empresa;
import com.becerra.alquilerventa.modelo.Sucursal;
import com.becerra.alquilerventa.modelo.SucursalCorreo;
import com.becerra.alquilerventa.modelo.SucursalTelefono;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebServlet("/sucursales")
public class SucursalServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/sucursal/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/sucursal/formulario.jsp";

    private final SucursalDAO sucursalDAO = new SucursalDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo" -> mostrarFormulario(request, response, new Sucursal(), new ArrayList<>(), new ArrayList<>(), null);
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
            request.setAttribute("sucursales", sucursalDAO.listar());
        } catch (SQLException e) {
            request.setAttribute("error", "No se pudo cargar las sucursales: " + e.getMessage());
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void editar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        moverMensajeFlash(request);
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Sucursal s = sucursalDAO.obtenerPorId(id);
            if (s == null) {
                guardarMensajeFlash(request, "error", "La sucursal no existe.");
                redirigirAlListado(request, response);
                return;
            }
            List<SucursalTelefono> telefonos = sucursalDAO.listarTelefonos(id);
            List<SucursalCorreo> correos = sucursalDAO.listarCorreos(id);
            mostrarFormulario(request, response, s, telefonos, correos, null);
        } catch (NumberFormatException e) {
            guardarMensajeFlash(request, "error", "ID de sucursal no válido.");
            redirigirAlListado(request, response);
        } catch (SQLException e) {
            guardarMensajeFlash(request, "error", "Error al obtener la sucursal: " + e.getMessage());
            redirigirAlListado(request, response);
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Sucursal s = leerFormulario(request, errores);
        List<SucursalTelefono> telefonos = leerTelefonos(request, errores);
        List<SucursalCorreo> correos = leerCorreos(request, errores);

        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, s, telefonos, correos, errores);
            return;
        }

        try {
            if (s.getSucursalId() > 0) {
                sucursalDAO.actualizar(s, telefonos, correos);
                guardarMensajeFlash(request, "mensaje", "Sucursal y contactos actualizados correctamente.");
            } else {
                sucursalDAO.insertar(s, telefonos, correos);
                guardarMensajeFlash(request, "mensaje", "Sucursal y contactos registrados correctamente.");
            }
            redirigirAlListado(request, response);
        } catch (SQLException e) {
            errores.add(e.getMessage());
            mostrarFormulario(request, response, s, telefonos, correos, errores);
        }
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            sucursalDAO.eliminar(id);
            guardarMensajeFlash(request, "mensaje", "Sucursal eliminada correctamente.");
        } catch (NumberFormatException e) {
            guardarMensajeFlash(request, "error", "ID no válido.");
        } catch (SQLException e) {
            guardarMensajeFlash(request, "error", e.getMessage());
        }
        redirigirAlListado(request, response);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   Sucursal sucursal, List<SucursalTelefono> telefonos,
                                   List<SucursalCorreo> correos, List<String> errores)
            throws ServletException, IOException {
        request.setAttribute("sucursal", sucursal);
        request.setAttribute("telefonos", telefonos);
        request.setAttribute("correos", correos);
        request.setAttribute("errores", errores);
        try {
            List<Empresa> empresas = sucursalDAO.listarEmpresas();
            if (empresas == null || empresas.isEmpty()) {
                request.setAttribute("error", "Advertencia: No hay empresas registradas. Registre al menos una Empresa antes de crear sucursales.");
            }
            request.setAttribute("empresas", empresas);
            request.setAttribute("estadosSucursal", sucursalDAO.listarEstadosSucursal());
            request.setAttribute("tiposTelefono", sucursalDAO.listarTiposTelefono());
            request.setAttribute("tiposArea", sucursalDAO.listarTiposArea());
        } catch (SQLException e) {
            request.setAttribute("error", "Error al cargar catálogos de sucursal: " + e.getMessage());
        }
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private Sucursal leerFormulario(HttpServletRequest request, List<String> errores) {
        Sucursal s = new Sucursal();
        String id = texto(request, "sucursalId");
        if (!id.isBlank()) {
            try { s.setSucursalId(Integer.parseInt(id)); } catch (NumberFormatException ignored) {}
        }

        try {
            s.setEmpresaId(Integer.parseInt(texto(request, "empresaId")));
            if (s.getEmpresaId() <= 0) errores.add("Seleccione una empresa.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione una empresa.");
        }

        try {
            s.setEstadoSucursalId(Integer.parseInt(texto(request, "estadoSucursalId")));
            if (s.getEstadoSucursalId() <= 0) errores.add("Seleccione el estado de la sucursal.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione el estado de la sucursal.");
        }

        s.setNombre(texto(request, "nombre"));
        s.setDireccion(texto(request, "direccion"));
        s.setHorarioAtencion(texto(request, "horarioAtencion"));

        if (s.getNombre().isEmpty()) errores.add("El nombre de la sucursal es obligatorio.");
        if (s.getDireccion().isEmpty()) errores.add("La dirección es obligatoria.");

        return s;
    }

    private List<SucursalTelefono> leerTelefonos(HttpServletRequest request, List<String> errores) {
        List<SucursalTelefono> lista = new ArrayList<>();
        String[] tipos = request.getParameterValues("tipoTelefonoId");
        String[] numeros = request.getParameterValues("telefono");
        if (tipos == null || numeros == null) return lista;

        int total = Math.min(tipos.length, numeros.length);
        for (int i = 0; i < total; i++) {
            String num = numeros[i] == null ? "" : numeros[i].trim();
            String tipoStr = tipos[i] == null ? "" : tipos[i].trim();
            if (num.isEmpty() && tipoStr.isEmpty()) continue;

            try {
                int tipoId = Integer.parseInt(tipoStr);
                if (tipoId <= 0 || num.isEmpty()) {
                    errores.add("Complete el tipo y el número en cada fila de teléfono.");
                } else {
                    SucursalTelefono t = new SucursalTelefono();
                    t.setTipoTelefonoId(tipoId);
                    t.setTelefono(num);
                    lista.add(t);
                }
            } catch (NumberFormatException e) {
                errores.add("Seleccione un tipo de teléfono válido.");
            }
        }
        return lista;
    }

    private List<SucursalCorreo> leerCorreos(HttpServletRequest request, List<String> errores) {
        List<SucursalCorreo> lista = new ArrayList<>();
        String[] areas = request.getParameterValues("tipoAreaId");
        String[] correos = request.getParameterValues("correo");
        if (areas == null || correos == null) return lista;

        Set<String> correosVistos = new HashSet<>();
        int total = Math.min(areas.length, correos.length);
        for (int i = 0; i < total; i++) {
            String mail = correos[i] == null ? "" : correos[i].trim();
            String areaStr = areas[i] == null ? "" : areas[i].trim();
            if (mail.isEmpty() && areaStr.isEmpty()) continue;

            try {
                int areaId = Integer.parseInt(areaStr);
                if (areaId <= 0 || mail.isEmpty()) {
                    errores.add("Complete el área y el correo en cada fila de correo.");
                } else if (!correosVistos.add(mail.toLowerCase())) {
                    errores.add("El correo '" + mail + "' está repetido en el formulario.");
                } else {
                    SucursalCorreo c = new SucursalCorreo();
                    c.setTipoAreaId(areaId);
                    c.setCorreo(mail);
                    lista.add(c);
                }
            } catch (NumberFormatException e) {
                errores.add("Seleccione un área válida para el correo.");
            }
        }
        return lista;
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
        response.sendRedirect(request.getContextPath() + "/sucursales");
    }
}