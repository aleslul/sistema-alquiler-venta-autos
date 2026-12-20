package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.ReservaVentaDAO;
import com.becerra.alquilerventa.dao.impl.ReservaVentaDAOImpl;
import com.becerra.alquilerventa.modelo.ReservaVenta;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.IdInvalidoException;
import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = {"/reservas-venta", "/reservas-venta/*"})
public class ReservaVentaServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/reserva_venta/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/reserva_venta/formulario.jsp";
    private static final String VISTA_DETALLE = "/WEB-INF/views/reserva_venta/detalle.jsp";

    private final ReservaVentaDAO reservaVentaDAO = new ReservaVentaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();

        if (path == null || path.equals("/")) {
            listar(request, response);
            return;
        }

        if (path.equals("/nuevo") || path.equals("/nuevo/")) {
            mostrarFormulario(request, response, new ReservaVenta(), null);
            return;
        }

        String limpio = path.startsWith("/") ? path.substring(1) : path;
        if (limpio.endsWith("/")) {
            limpio = limpio.substring(0, limpio.length() - 1);
        }
        if (!limpio.contains("/")) {
            ver(request, response, limpio);
            return;
        }

        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");

        if ("guardar".equals(accion)) {
            guardar(request, response);
        } else if ("cancelar".equals(accion)) {
            cancelar(request, response);
        } else if ("liquidar".equals(accion)) {
            liquidar(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/reservas-venta");
        }
    }

    private void cancelar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int reservaId;
        try {
            reservaId = IdCodec.decode(IdCodec.ENTIDAD_RESERVA_VENTA, texto(request, "token"));
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            UsuarioSesion usuarioActual = (UsuarioSesion) request.getAttribute("usuarioActual");
            reservaVentaDAO.cancelarReserva(reservaId, usuarioActual.getId());
            String codigo = CodigoFormato.reservaVenta(reservaId, LocalDateTime.now());
            FlashUtil.guardarMensaje(request, "Reserva " + codigo + " cancelada. El vehículo vuelve a estar disponible.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se pudo cancelar la reserva de venta."));
        }
        response.sendRedirect(request.getContextPath() + "/reservas-venta");
    }

    private void liquidar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int reservaId;
        try {
            reservaId = IdCodec.decode(IdCodec.ENTIDAD_RESERVA_VENTA, texto(request, "token"));
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            UsuarioSesion usuarioActual = (UsuarioSesion) request.getAttribute("usuarioActual");
            reservaVentaDAO.liquidarVenta(reservaId, usuarioActual.getId());
            String codigo = CodigoFormato.reservaVenta(reservaId, LocalDateTime.now());
            FlashUtil.guardarMensaje(request, "Venta " + codigo + " liquidada y entregada con éxito.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se pudo liquidar la venta."));
        }
        response.sendRedirect(request.getContextPath() + "/reservas-venta");
    }

    private void listar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        FlashUtil.mover(request);
        try {
            request.setAttribute("reservas", reservaVentaDAO.listar());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar las reservas de venta."));
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void ver(HttpServletRequest request, HttpServletResponse response, String token) throws ServletException, IOException {
        FlashUtil.mover(request);
        int id;
        try {
            id = IdCodec.decode(IdCodec.ENTIDAD_RESERVA_VENTA, token);
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            ReservaVenta rv = reservaVentaDAO.obtenerPorId(id);
            if (rv == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("reserva", rv);
            request.setAttribute("transacciones", reservaVentaDAO.detalleTransacciones(id));
            request.getRequestDispatcher(VISTA_DETALLE).forward(request, response);
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se pudo cargar el detalle de la venta."));
            response.sendRedirect(request.getContextPath() + "/reservas-venta");
        }
    }

    @SuppressWarnings("unchecked")
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, ReservaVenta reserva, List<String> errores) throws ServletException, IOException {
        request.setAttribute("reserva", reserva);
        request.setAttribute("errores", errores);

        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> clientesRaw = em.createNativeQuery(
                    "SELECT c.Cliente_ID, ISNULL(cn.Nombres + ' ' + cn.Apellidos, cj.Razon_Social) + ' · ' + p.Numero_Documento "
                    + "FROM Cliente c INNER JOIN Persona p ON c.Cliente_ID = p.Persona_ID "
                    + "LEFT JOIN Cliente_Natural cn ON c.Cliente_ID = cn.Cliente_ID "
                    + "LEFT JOIN Cliente_Juridico cj ON c.Cliente_ID = cj.Cliente_ID "
                    + "WHERE p.Estado_Usuario_ID = (SELECT Estado_Usuario_ID FROM Estado_Usuario WHERE Nombre = 'Activo') "
                    + "ORDER BY 2").getResultList();
            List<Object[]> clientes = new ArrayList<>(clientesRaw.size());
            for (Object[] c : clientesRaw) {
                int cid = ((Number) c[0]).intValue();
                clientes.add(new Object[]{IdCodec.encode(IdCodec.ENTIDAD_CLIENTE, cid), c[1], cid});
            }
            request.setAttribute("clientes", clientes);

            List<Object[]> vehiculosRaw = em.createNativeQuery(
                    "SELECT v.Vehiculo_ID, v.Placa + ' - ' + m.Nombre + ' ' + mo.Nombre + ' (S/ ' + CAST(vv.Precio_Venta AS VARCHAR) + ')' "
                    + "FROM Vehiculo v INNER JOIN Vehiculo_Venta vv ON v.Vehiculo_ID = vv.Vehiculo_ID "
                    + "INNER JOIN Modelo mo ON v.Modelo_ID = mo.Modelo_ID INNER JOIN Marca m ON mo.Marca_ID = m.Marca_ID "
                    + "INNER JOIN Estado_Vehiculo ev ON v.Estado_Vehiculo_ID = ev.Estado_Vehiculo_ID "
                    + "WHERE v.Modalidad = 'Venta' AND ev.Nombre = 'Disponible' "
                    + "ORDER BY m.Nombre, mo.Nombre").getResultList();
            List<Object[]> vehiculos = new ArrayList<>(vehiculosRaw.size());
            for (Object[] v : vehiculosRaw) {
                int vid = ((Number) v[0]).intValue();
                vehiculos.add(new Object[]{IdCodec.encode(IdCodec.ENTIDAD_VEHICULO, vid), v[1], vid});
            }
            request.setAttribute("vehiculos", vehiculos);

            request.setAttribute("sucursales", em.createNativeQuery(
                    "SELECT Sucursal_ID, Nombre FROM Sucursal WHERE Estado_Sucursal_ID = (SELECT Estado_Sucursal_ID FROM Estado_Sucursal WHERE Nombre = 'Activo') ORDER BY Nombre").getResultList());

            request.setAttribute("modalidades", em.createNativeQuery(
                    "SELECT Modalidad_Compra_ID, Nombre FROM Modalidad_Compra ORDER BY Nombre").getResultList());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los datos para el registro de venta."));
        } finally {
            em.close();
        }

        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        ReservaVenta rv = new ReservaVenta();

        try {
            rv.setClienteId(IdCodec.decode(IdCodec.ENTIDAD_CLIENTE, texto(request, "clienteToken")));
        } catch (IdInvalidoException e) {
            errores.add("Seleccione un cliente válido.");
        }

        try {
            rv.setVehiculoId(IdCodec.decode(IdCodec.ENTIDAD_VEHICULO, texto(request, "vehiculoToken")));
        } catch (IdInvalidoException e) {
            errores.add("Seleccione un vehículo válido.");
        }

        try {
            rv.setSucursalEntregaId(Integer.parseInt(texto(request, "sucursalEntregaId")));
            if (rv.getSucursalEntregaId() <= 0) errores.add("Seleccione una sucursal de entrega.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione una sucursal de entrega.");
        }

        try {
            rv.setModalidadCompraId(Integer.parseInt(texto(request, "modalidadCompraId")));
            if (rv.getModalidadCompraId() <= 0) errores.add("Seleccione la modalidad de compra.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione la modalidad de compra.");
        }

        try {
            rv.setPrecioAcordado(new BigDecimal(texto(request, "precioAcordado")));
            if (rv.getPrecioAcordado().compareTo(BigDecimal.ZERO) <= 0) errores.add("El precio acordado debe ser mayor a 0.");
        } catch (Exception e) {
            errores.add("Precio acordado inválido.");
        }

        try {
            rv.setMontoSeparacion(new BigDecimal(texto(request, "montoSeparacion")));
            if (rv.getMontoSeparacion().compareTo(BigDecimal.ZERO) <= 0
                    || (rv.getPrecioAcordado() != null && rv.getMontoSeparacion().compareTo(rv.getPrecioAcordado()) > 0)) {
                errores.add("La separación debe ser mayor a 0 y no puede exceder el precio acordado.");
            }
        } catch (Exception e) {
            errores.add("Monto de separación inválido.");
        }

        String fechaPactadaStr = texto(request, "fechaEntregaPactada");
        if (!fechaPactadaStr.isEmpty()) {
            try {
                rv.setFechaEntregaPactada(LocalDate.parse(fechaPactadaStr));
                if (rv.getFechaEntregaPactada().isBefore(LocalDate.now())) {
                    errores.add("La fecha de entrega pactada no puede estar en el pasado.");
                }
            } catch (DateTimeParseException e) {
                errores.add("Formato de fecha inválido.");
            }
        } else {
            errores.add("Ingrese la fecha de entrega pactada.");
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, rv, errores);
            return;
        }

        try {
            UsuarioSesion usuarioActual = (UsuarioSesion) request.getAttribute("usuarioActual");
            reservaVentaDAO.registrarReserva(rv, usuarioActual.getId());
            FlashUtil.guardarMensaje(request, "Separación de venta registrada y cobrada correctamente.");
            response.sendRedirect(request.getContextPath() + "/reservas-venta");
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo procesar la separación. Verifique que el vehículo siga disponible."));
            mostrarFormulario(request, response, rv, errores);
        }
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }
}
