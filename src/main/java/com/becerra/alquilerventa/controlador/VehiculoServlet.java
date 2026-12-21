package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.CategoriaDAO;
import com.becerra.alquilerventa.dao.MarcaDAO;
import com.becerra.alquilerventa.dao.ModeloDAO;
import com.becerra.alquilerventa.dao.VehiculoDAO;
import com.becerra.alquilerventa.dao.impl.CategoriaDAOImpl;
import com.becerra.alquilerventa.dao.impl.MarcaDAOImpl;
import com.becerra.alquilerventa.dao.impl.ModeloDAOImpl;
import com.becerra.alquilerventa.dao.impl.VehiculoDAOImpl;
import com.becerra.alquilerventa.modelo.Vehiculo;
import com.becerra.alquilerventa.modelo.VehiculoAlquiler;
import com.becerra.alquilerventa.modelo.VehiculoVenta;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/vehiculos")
public class VehiculoServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/vehiculo/listar.jsp";
    private static final String VISTA_FORM   = "/WEB-INF/views/vehiculo/formulario.jsp";

    private final VehiculoDAO vehiculoDAO   = new VehiculoDAOImpl();
    private final CategoriaDAO categoriaDAO = new CategoriaDAOImpl();
    private final MarcaDAO marcaDAO         = new MarcaDAOImpl();
    private final ModeloDAO modeloDAO       = new ModeloDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String accion = req.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo"  -> mostrarFormulario(req, res, new Vehiculo(), null);
            case "editar" -> editar(req, res);
            default       -> listar(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");

        if ("guardar".equals(accion)) {
            guardar(req, res);
        } else if ("estado".equals(accion)) {
            cambiarEstado(req, res);
        } else {
            redirigir(req, res);
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        moverFlash(req);
        try {
            req.setAttribute("vehiculos", vehiculoDAO.listar());
            req.setAttribute("estadosVehiculo", vehiculoDAO.listarEstadosVehiculo());
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar los vehículos: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void editar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Vehiculo v = vehiculoDAO.obtenerPorId(id);
            if (v == null) {
                guardarFlash(req, "error", "El vehículo solicitado no existe.");
                redirigir(req, res);
                return;
            }
            mostrarFormulario(req, res, v, null);
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "ID de vehículo no válido.");
            redirigir(req, res);
        } catch (PersistenceException e) {
            guardarFlash(req, "error", "Error al obtener el vehículo: " + causaRaiz(e));
            redirigir(req, res);
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Vehiculo v = leerFormulario(req, errores);

        if (!v.getPlaca().isEmpty()) {
            try {
                if (vehiculoDAO.existePlaca(v.getPlaca(), v.getVehiculoId())) {
                    errores.add("Ya existe un vehículo registrado con la placa '" + v.getPlaca() + "'.");
                }
            } catch (PersistenceException e) {
                errores.add("No se pudo validar la placa: " + causaRaiz(e));
            }
        }

        if (v.getVehiculoId() > 0) {
            try {
                Vehiculo actual = vehiculoDAO.obtenerPorId(v.getVehiculoId());
                if (actual == null) {
                    guardarFlash(req, "error", "El vehículo solicitado no existe.");
                    redirigir(req, res);
                    return;
                }
                if (!actual.getModalidad().equalsIgnoreCase(v.getModalidad())) {
                    errores.add("No se puede cambiar la modalidad de un vehículo ya registrado.");
                }
            } catch (PersistenceException e) {
                errores.add("No se pudo verificar el vehículo actual: " + causaRaiz(e));
            }
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, v, errores);
            return;
        }

        try {
            if (v.getVehiculoId() > 0) {
                vehiculoDAO.actualizar(v);
                guardarFlash(req, "mensaje", "Vehículo actualizado correctamente.");
            } else {
                vehiculoDAO.insertar(v);
                guardarFlash(req, "mensaje", "Vehículo registrado correctamente.");
            }
            redirigir(req, res);
        } catch (PersistenceException e) {
            errores.add("No se pudo guardar el vehículo: " + causaRaiz(e));
            mostrarFormulario(req, res, v, errores);
        }
    }

    private void cambiarEstado(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            int nuevoEstadoId = Integer.parseInt(req.getParameter("estadoVehiculoId"));
            vehiculoDAO.cambiarEstado(id, nuevoEstadoId);
            guardarFlash(req, "mensaje", "Estado del vehículo actualizado correctamente.");
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "Parámetros de estado no válidos.");
        } catch (PersistenceException e) {
            // Muestra el mensaje del trigger trg_Vehiculo_ValidarInactivacion si está Alquilado, Reservado o Vendido
            guardarFlash(req, "error", causaRaiz(e));
        }
        redirigir(req, res);
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res,
                                   Vehiculo vehiculo, List<String> errores)
            throws ServletException, IOException {
        req.setAttribute("vehiculo", vehiculo);
        req.setAttribute("errores", errores);
        try {
            req.setAttribute("categorias", categoriaDAO.listarActivas());
            req.setAttribute("marcas", marcaDAO.listarActivas());
            req.setAttribute("modelos", modeloDAO.listarActivos());
            req.setAttribute("estadosVehiculo", vehiculoDAO.listarEstadosVehiculo());
            req.setAttribute("tiposTransmision", vehiculoDAO.listarTiposTransmision());
            req.setAttribute("tiposCombustible", vehiculoDAO.listarTiposCombustible());
            req.setAttribute("condicionesVehiculo", vehiculoDAO.listarCondicionesVehiculo());
            req.setAttribute("sucursales", vehiculoDAO.listarSucursalesActivas());
        } catch (PersistenceException e) {
            req.setAttribute("error", "Error al cargar las listas desplegables: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_FORM).forward(req, res);
    }

    private Vehiculo leerFormulario(HttpServletRequest req, List<String> errores) {
        String modalidad = texto(req, "modalidad");
        Vehiculo v;

        if (Vehiculo.MODALIDAD_VENTA.equals(modalidad)) {
            VehiculoVenta vv = new VehiculoVenta();
            vv.setModalidad(Vehiculo.MODALIDAD_VENTA);

            try {
                int condId = Integer.parseInt(texto(req, "condicionVehiculoId"));
                if (condId <= 0) {
                    errores.add("Seleccione la condición del vehículo (Nuevo, Seminuevo o Usado).");
                } else {
                    vv.setCondicionVehiculoId(condId);
                }
            } catch (NumberFormatException e) {
                errores.add("Seleccione una condición válida para la venta.");
            }

            try {
                BigDecimal precio = new BigDecimal(texto(req, "precioVenta"));
                if (precio.compareTo(BigDecimal.ZERO) <= 0) {
                    errores.add("El precio de venta debe ser mayor que 0.");
                } else {
                    vv.setPrecioVenta(precio);
                }
            } catch (NumberFormatException e) {
                errores.add("El precio de venta es obligatorio para vehículos en venta.");
            }

            try {
                int meses = Integer.parseInt(texto(req, "mesesGarantia"));
                if (meses < 0) {
                    errores.add("Los meses de garantía no pueden ser negativos.");
                } else {
                    vv.setMesesGarantia(meses);
                }
            } catch (NumberFormatException e) {
                errores.add("Los meses de garantía son obligatorios para vehículos en venta.");
            }

            v = vv;
        } else {
            VehiculoAlquiler va = new VehiculoAlquiler();
            va.setModalidad(Vehiculo.MODALIDAD_ALQUILER);

            String tarifaTxt = texto(req, "tarifaDiariaEspecifica");
            if (!tarifaTxt.isEmpty()) {
                try {
                    BigDecimal tarifa = new BigDecimal(tarifaTxt);
                    if (tarifa.compareTo(BigDecimal.ZERO) <= 0) {
                        errores.add("La tarifa diaria específica debe ser mayor que 0.");
                    } else {
                        va.setTarifaDiariaEspecifica(tarifa);
                    }
                } catch (NumberFormatException e) {
                    errores.add("La tarifa diaria específica no es válida.");
                }
            }

            try {
                BigDecimal deposito = new BigDecimal(texto(req, "depositoGarantiaBase"));
                if (deposito.compareTo(BigDecimal.ZERO) < 0) {
                    errores.add("El depósito de garantía base no puede ser negativo.");
                } else {
                    va.setDepositoGarantiaBase(deposito);
                }
            } catch (NumberFormatException e) {
                errores.add("El depósito de garantía base es obligatorio para alquiler.");
            }

            v = va;
        }

        String id = req.getParameter("vehiculoId");
        if (id != null && !id.isBlank()) {
            try {
                v.setVehiculoId(Integer.parseInt(id));
            } catch (NumberFormatException e) {
                errores.add("ID de vehículo inválido.");
            }
        }

        try {
            v.setCategoriaId(Integer.parseInt(texto(req, "categoriaId")));
            if (v.getCategoriaId() <= 0) errores.add("Seleccione una categoría.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione una categoría válida.");
        }

        try {
            v.setMarcaId(Integer.parseInt(texto(req, "marcaId")));
            if (v.getMarcaId() > 0) {
                // Se usa solo para re-enfocar el combo de marca si hay error de validación
            }
        } catch (NumberFormatException ignored) {}

        try {
            v.setModeloId(Integer.parseInt(texto(req, "modeloId")));
            if (v.getModeloId() <= 0) errores.add("Seleccione un modelo.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un modelo válido.");
        }

        try {
            v.setEstadoVehiculoId(Integer.parseInt(texto(req, "estadoVehiculoId")));
            if (v.getEstadoVehiculoId() <= 0) errores.add("Seleccione un estado del vehículo.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un estado del vehículo válido.");
        }

        try {
            v.setTipoTransmisionId(Integer.parseInt(texto(req, "tipoTransmisionId")));
            if (v.getTipoTransmisionId() <= 0) errores.add("Seleccione un tipo de transmisión.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un tipo de transmisión válido.");
        }

        try {
            v.setTipoCombustibleId(Integer.parseInt(texto(req, "tipoCombustibleId")));
            if (v.getTipoCombustibleId() <= 0) errores.add("Seleccione un tipo de combustible.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un tipo de combustible válido.");
        }

        try {
            v.setSucursalActualId(Integer.parseInt(texto(req, "sucursalActualId")));
            if (v.getSucursalActualId() <= 0) errores.add("Seleccione una sucursal.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione una sucursal válida.");
        }

        v.setPlaca(texto(req, "placa").toUpperCase());
        if (v.getPlaca().isEmpty()) {
            errores.add("La placa es obligatoria.");
        } else if (v.getPlaca().length() > 20) {
            errores.add("La placa no debe superar los 20 caracteres.");
        }

        if (!Vehiculo.MODALIDAD_ALQUILER.equals(modalidad) && !Vehiculo.MODALIDAD_VENTA.equals(modalidad)) {
            errores.add("Seleccione una modalidad válida (Alquiler o Venta).");
        }

        try {
            int anio = Integer.parseInt(texto(req, "anio"));
            if (anio < 1990 || anio > 2028) {
                errores.add("Ingrese un año válido (entre 1990 y 2028).");
            } else {
                v.setAnio(anio);
            }
        } catch (NumberFormatException e) {
            errores.add("El año no es válido.");
        }

        // Kilometraje centralizado en Vehiculo (RN-23)
        try {
            int km = Integer.parseInt(texto(req, "kilometrajeActual"));
            if (km < 0) {
                errores.add("El kilometraje actual no puede ser negativo.");
            } else {
                v.setKilometrajeActual(km);
            }
        } catch (NumberFormatException e) {
            errores.add("El kilometraje actual es obligatorio y debe ser un número entero.");
        }

        try {
            int pasajeros = Integer.parseInt(texto(req, "numPasajeros"));
            if (pasajeros <= 0) {
                errores.add("El número de pasajeros debe ser mayor que 0.");
            } else {
                v.setNumPasajeros(pasajeros);
            }
        } catch (NumberFormatException e) {
            errores.add("El número de pasajeros no es válido.");
        }

        try {
            int puertas = Integer.parseInt(texto(req, "numPuertas"));
            if (puertas <= 0) {
                errores.add("El número de puertas debe ser mayor que 0.");
            } else {
                v.setNumPuertas(puertas);
            }
        } catch (NumberFormatException e) {
            errores.add("El número de puertas no es válido.");
        }

        String aire = req.getParameter("aireAcondicionado");
        v.setAireAcondicionado("true".equals(aire) || "on".equals(aire));

        return v;
    }

    private String causaRaiz(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null) c = c.getCause();
        return c.getMessage();
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    private void guardarFlash(HttpServletRequest req, String tipo, String msg) {
        req.getSession().setAttribute(tipo, msg);
    }

    private void moverFlash(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return;
        for (String k : new String[]{"mensaje", "error"}) {
            Object v = s.getAttribute(k);
            if (v != null) {
                req.setAttribute(k, v);
                s.removeAttribute(k);
            }
        }
    }

    private void redirigir(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/vehiculos");
    }
}