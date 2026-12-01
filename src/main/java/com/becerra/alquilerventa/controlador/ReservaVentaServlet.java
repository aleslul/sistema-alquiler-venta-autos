package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.ReservaVentaDAO;
import com.becerra.alquilerventa.dao.impl.ReservaVentaDAOImpl;
import com.becerra.alquilerventa.modelo.ReservaVenta;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/reservas-venta")
public class ReservaVentaServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/reserva_venta/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/reserva_venta/formulario.jsp";

    private final ReservaVentaDAO reservaVentaDAO = new ReservaVentaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo" -> mostrarFormulario(request, response, new ReservaVenta(), null);
            default -> listar(request, response);
        }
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
            try {
                int reservaId = Integer.parseInt(request.getParameter("id"));
                UsuarioSesion usuarioActual = (UsuarioSesion) request.getAttribute("usuarioActual");
                reservaVentaDAO.cancelarReserva(reservaId, usuarioActual.getId());
                request.getSession().setAttribute("mensaje", "Reserva #" + reservaId + " cancelada. El vehículo vuelve a estar disponible.");
            } catch (Exception e) {
                request.getSession().setAttribute("error", "Error al cancelar la reserva: " + e.getMessage());
            }
            response.sendRedirect(request.getContextPath() + "/reservas-venta");
        }

        private void liquidar(HttpServletRequest request, HttpServletResponse response) throws IOException {
            try {
                int reservaId = Integer.parseInt(request.getParameter("id"));
                UsuarioSesion usuarioActual = (UsuarioSesion) request.getAttribute("usuarioActual");
                reservaVentaDAO.liquidarVenta(reservaId, usuarioActual.getId());
                request.getSession().setAttribute("mensaje", "Venta #" + reservaId + " liquidada y entregada con éxito.");
            } catch (Exception e) {
                request.getSession().setAttribute("error", "Error al liquidar la venta: " + e.getMessage());
            }
            response.sendRedirect(request.getContextPath() + "/reservas-venta");
        }
    

    private void listar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            request.setAttribute("reservas", reservaVentaDAO.listar());
        } catch (Exception e) {
            request.setAttribute("error", "Error al cargar las reservas: " + e.getMessage());
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, ReservaVenta reserva, List<String> errores) throws ServletException, IOException {
        request.setAttribute("reserva", reserva);
        request.setAttribute("errores", errores);

        EntityManager em = JPAUtil.getEntityManager();
        try {
            request.setAttribute("clientes", em.createNativeQuery("SELECT c.Cliente_ID, ISNULL(cn.Nombres + ' ' + cn.Apellidos, cj.Razon_Social) FROM Cliente c INNER JOIN Persona p ON c.Cliente_ID = p.Persona_ID LEFT JOIN Cliente_Natural cn ON c.Cliente_ID = cn.Cliente_ID LEFT JOIN Cliente_Juridico cj ON c.Cliente_ID = cj.Cliente_ID WHERE p.Estado_Usuario_ID = (SELECT Estado_Usuario_ID FROM Estado_Usuario WHERE Nombre = 'Activo')").getResultList());
            
            request.setAttribute("vehiculos", em.createNativeQuery("SELECT v.Vehiculo_ID, v.Placa + ' - ' + m.Nombre + ' (S/ ' + CAST(vv.Precio_Venta AS VARCHAR) + ')' FROM Vehiculo v INNER JOIN Vehiculo_Venta vv ON v.Vehiculo_ID = vv.Vehiculo_ID INNER JOIN Modelo mo ON v.Modelo_ID = mo.Modelo_ID INNER JOIN Marca m ON mo.Marca_ID = m.Marca_ID INNER JOIN Estado_Vehiculo ev ON v.Estado_Vehiculo_ID = ev.Estado_Vehiculo_ID WHERE v.Modalidad = 'Venta' AND ev.Nombre = 'Disponible'").getResultList());
            
            request.setAttribute("sucursales", em.createNativeQuery("SELECT Sucursal_ID, Nombre FROM Sucursal WHERE Estado_Sucursal_ID = (SELECT Estado_Sucursal_ID FROM Estado_Sucursal WHERE Nombre = 'Activo')").getResultList());
            
            request.setAttribute("modalidades", em.createNativeQuery("SELECT Modalidad_Compra_ID, Nombre FROM Modalidad_Compra").getResultList());
        } finally {
            em.close();
        }

        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        ReservaVenta rv = new ReservaVenta();

        try { rv.setClienteId(Integer.parseInt(request.getParameter("clienteId"))); } catch (Exception e) { errores.add("Seleccione un cliente válido."); }
        try { rv.setVehiculoId(Integer.parseInt(request.getParameter("vehiculoId"))); } catch (Exception e) { errores.add("Seleccione un vehículo."); }
        try { rv.setSucursalEntregaId(Integer.parseInt(request.getParameter("sucursalEntregaId"))); } catch (Exception e) { errores.add("Seleccione una sucursal de entrega."); }
        try { rv.setModalidadCompraId(Integer.parseInt(request.getParameter("modalidadCompraId"))); } catch (Exception e) { errores.add("Seleccione la modalidad de compra."); }
        
        try { 
            rv.setPrecioAcordado(new BigDecimal(request.getParameter("precioAcordado"))); 
            if (rv.getPrecioAcordado().compareTo(BigDecimal.ZERO) <= 0) errores.add("El precio acordado debe ser mayor a 0.");
        } catch (Exception e) { errores.add("Precio acordado inválido."); }

        try { 
            rv.setMontoSeparacion(new BigDecimal(request.getParameter("montoSeparacion"))); 
            if (rv.getMontoSeparacion().compareTo(BigDecimal.ZERO) <= 0 || (rv.getPrecioAcordado() != null && rv.getMontoSeparacion().compareTo(rv.getPrecioAcordado()) > 0)) {
                errores.add("La separación debe ser mayor a 0 y no puede exceder el precio acordado.");
            }
        } catch (Exception e) { errores.add("Monto de separación inválido."); }

        String fechaPactadaStr = request.getParameter("fechaEntregaPactada");
        if (fechaPactadaStr != null && !fechaPactadaStr.isBlank()) {
            try {
                rv.setFechaEntregaPactada(LocalDate.parse(fechaPactadaStr));
                if (rv.getFechaEntregaPactada().isBefore(LocalDate.now())) errores.add("La fecha de entrega pactada no puede estar en el pasado.");
            } catch (DateTimeParseException e) { errores.add("Formato de fecha inválido."); }
        } else {
            errores.add("Ingrese la fecha de entrega pactada.");
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, rv, errores);
            return;
        }

        try {
            // Obtenemos el ID del trabajador logueado para la auditoría de caja
            UsuarioSesion usuarioActual = (UsuarioSesion) request.getAttribute("usuarioActual");
            reservaVentaDAO.registrarReserva(rv, usuarioActual.getId());
            response.sendRedirect(request.getContextPath() + "/reservas-venta");
        } catch (Exception e) {
            errores.add("Error al procesar la reserva, revise que el auto siga disponible: " + e.getMessage());
            mostrarFormulario(request, response, rv, errores);
        }
    }
}