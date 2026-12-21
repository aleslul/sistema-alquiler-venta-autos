package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.CategoriaDAO;
import com.becerra.alquilerventa.dao.MarcaDAO;
import com.becerra.alquilerventa.dao.ModeloDAO;
import com.becerra.alquilerventa.dao.VehiculoDAO;
import com.becerra.alquilerventa.dao.impl.CategoriaDAOImpl;
import com.becerra.alquilerventa.dao.impl.MarcaDAOImpl;
import com.becerra.alquilerventa.dao.impl.ModeloDAOImpl;
import com.becerra.alquilerventa.dao.impl.VehiculoDAOImpl;
import com.becerra.alquilerventa.modelo.CondicionVehiculo;
import com.becerra.alquilerventa.modelo.EstadoVehiculo;
import com.becerra.alquilerventa.modelo.Vehiculo;
import com.becerra.alquilerventa.modelo.VehiculoAlquiler;
import com.becerra.alquilerventa.modelo.VehiculoImagen;
import com.becerra.alquilerventa.modelo.VehiculoVenta;
import com.becerra.alquilerventa.util.CloudinaryService;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@WebServlet("/vehiculos")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,      // 1 MB
    maxFileSize       = 5 * 1024 * 1024,  // 5 MB por imagen
    maxRequestSize    = 30 * 1024 * 1024  // 30 MB por solicitud
)
public class VehiculoServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/vehiculo/listar.jsp";
    private static final String VISTA_FORM   = "/WEB-INF/views/vehiculo/formulario.jsp";
    private static final long MAX_BYTES_IMAGEN = 5L * 1024 * 1024;
    private static final Pattern PATRON_VIN = Pattern.compile("^[A-Z0-9]{17}$");
    private static final Set<String> MIMES_PERMITIDOS = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );

    private final VehiculoDAO vehiculoDAO          = new VehiculoDAOImpl();
    private final CategoriaDAO categoriaDAO        = new CategoriaDAOImpl();
    private final MarcaDAO marcaDAO                = new MarcaDAOImpl();
    private final ModeloDAO modeloDAO              = new ModeloDAOImpl();
    private final CloudinaryService cloudinary     = new CloudinaryService();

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
        } else if ("imagenPrincipal".equals(accion)) {
            marcarImagenPrincipal(req, res);
        } else if ("eliminarImagen".equals(accion)) {
            eliminarImagen(req, res);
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
            req.setAttribute("categorias", categoriaDAO.listarActivas());
            req.setAttribute("sucursales", vehiculoDAO.listarSucursalesActivas());
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar los vehículos: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void editar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        moverFlash(req);
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Vehiculo v = vehiculoDAO.obtenerPorId(id);
            if (v == null) {
                guardarFlash(req, "error", "El vehículo solicitado no existe.");
                redirigir(req, res);
                return;
            }
            if (!v.isEditable()) {
                guardarFlash(req, "error",
                        "Solo se pueden editar vehículos en estado Disponible, En revisión o Mantenimiento (estado actual: "
                        + v.getNombreEstado() + ").");
                redirigir(req, res);
                return;
            }
            cargarImagenes(v);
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

        // Validar estado permitido (solo Disponible, En revisión o Mantenimiento)
        if (v.getEstadoVehiculoId() > 0) {
            try {
                boolean estadoValido = vehiculoDAO.listarEstadosVehiculo().stream()
                        .anyMatch(e -> e.getEstadoVehiculoId() == v.getEstadoVehiculoId()
                                && Vehiculo.esEstadoOperativoEditable(e.getNombre()));
                if (!estadoValido) {
                    errores.add("El estado seleccionado no está permitido (solo Disponible, En revisión o Mantenimiento).");
                }
            } catch (PersistenceException e) {
                errores.add("No se pudo validar el estado del vehículo: " + causaRaiz(e));
            }
        }

        // Validar unicidad de Identificador (VIN)
        if (v.getIdentificador() != null && !v.getIdentificador().isEmpty()) {
            try {
                if (vehiculoDAO.existeIdentificador(v.getIdentificador(), v.getVehiculoId())) {
                    errores.add("Ya existe un vehículo registrado con el código VIN '" + v.getIdentificador() + "'.");
                }
            } catch (PersistenceException e) {
                errores.add("No se pudo validar el código VIN: " + causaRaiz(e));
            }
        }

        // Validar unicidad de Placa (solo cuando aplica)
        if (v.getPlaca() != null && !v.getPlaca().isEmpty()) {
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
                if (!actual.isEditable()) {
                    guardarFlash(req, "error",
                            "No se puede editar un vehículo en estado " + actual.getNombreEstado() + ".");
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
            if (v.getVehiculoId() > 0) {
                cargarImagenes(v);
            }
            mostrarFormulario(req, res, v, errores);
            return;
        }

        try {
            boolean esActualizacion = v.getVehiculoId() > 0;
            if (esActualizacion) {
                vehiculoDAO.actualizar(v);
            } else {
                vehiculoDAO.insertar(v);
            }

            List<String> avisosImagenes = procesarImagenesSubidas(req, v.getVehiculoId());

            String msgBase = esActualizacion
                    ? "Vehículo actualizado correctamente."
                    : "Vehículo registrado correctamente.";

            if (avisosImagenes.isEmpty()) {
                guardarFlash(req, "mensaje", msgBase);
            } else {
                guardarFlash(req, "mensaje", msgBase);
                guardarFlash(req, "error", "Algunas imágenes no se pudieron subir: " + String.join(" ", avisosImagenes));
            }
            redirigir(req, res);
        } catch (PersistenceException e) {
            errores.add("No se pudo guardar el vehículo: " + causaRaiz(e));
            if (v.getVehiculoId() > 0) {
                cargarImagenes(v);
            }
            mostrarFormulario(req, res, v, errores);
        }
    }

    private void marcarImagenPrincipal(HttpServletRequest req, HttpServletResponse res) throws IOException {
        int vehiculoId = 0;
        try {
            vehiculoId = Integer.parseInt(req.getParameter("vehiculoId"));
            int imagenId = Integer.parseInt(req.getParameter("imagenId"));
            vehiculoDAO.marcarImagenPrincipal(vehiculoId, imagenId);
            guardarFlash(req, "mensaje", "Imagen principal actualizada.");
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "Parámetros de imagen no válidos.");
        } catch (PersistenceException e) {
            guardarFlash(req, "error", "No se pudo actualizar la imagen principal: " + causaRaiz(e));
        }
        redirigirEdicion(req, res, vehiculoId);
    }

    private void eliminarImagen(HttpServletRequest req, HttpServletResponse res) throws IOException {
        int vehiculoId = 0;
        try {
            vehiculoId = Integer.parseInt(req.getParameter("vehiculoId"));
            int imagenId = Integer.parseInt(req.getParameter("imagenId"));
            String publicId = vehiculoDAO.eliminarImagen(imagenId);
            if (publicId != null && !publicId.isBlank()) {
                cloudinary.eliminarImagen(publicId);
            }
            guardarFlash(req, "mensaje", "Imagen eliminada de la galería.");
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "Parámetros de imagen no válidos.");
        } catch (PersistenceException e) {
            guardarFlash(req, "error", "No se pudo eliminar la imagen: " + causaRaiz(e));
        }
        redirigirEdicion(req, res, vehiculoId);
    }

    private List<String> procesarImagenesSubidas(HttpServletRequest req, int vehiculoId)
            throws IOException, ServletException {
        List<String> avisos = new ArrayList<>();
        String contentType = req.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("multipart/")) {
            return avisos;
        }

        List<Part> partesImagen = new ArrayList<>();
        for (Part part : req.getParts()) {
            if ("imagenes".equals(part.getName()) && part.getSize() > 0) {
                partesImagen.add(part);
            }
        }
        if (partesImagen.isEmpty()) {
            return avisos;
        }

        if (!cloudinary.estaConfigurado()) {
            avisos.add("Configure las credenciales de Cloudinary en src/main/resources/cloudinary.properties.");
            return avisos;
        }

        for (Part part : partesImagen) {
            String nombre = part.getSubmittedFileName();
            String mime = part.getContentType() == null ? "" : part.getContentType().toLowerCase();

            if (!MIMES_PERMITIDOS.contains(mime)) {
                avisos.add("'" + nombre + "' no es un formato permitido (use JPG, PNG o WebP).");
                continue;
            }
            if (part.getSize() > MAX_BYTES_IMAGEN) {
                avisos.add("'" + nombre + "' supera el límite de 5 MB.");
                continue;
            }

            try (InputStream is = part.getInputStream()) {
                byte[] bytes = is.readAllBytes();
                CloudinaryService.ResultadoSubida res = cloudinary.subirImagen(bytes, nombre, mime, "vehiculos");
                VehiculoImagen img = new VehiculoImagen(vehiculoId, res.url(), res.publicId(), false, 0);
                vehiculoDAO.insertarImagen(img);
            } catch (IOException | PersistenceException e) {
                avisos.add("Error con '" + nombre + "': " + causaRaiz(e));
            }
        }
        return avisos;
    }

    private void cargarImagenes(Vehiculo v) {
        try {
            v.setImagenes(vehiculoDAO.listarImagenes(v.getVehiculoId()));
        } catch (PersistenceException ignored) {
            // Si aún no se ejecutó el script SQL de Vehiculo_Imagen, no bloquea la edición del vehículo
        }
    }

    private void cambiarEstado(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            int nuevoEstadoId = Integer.parseInt(req.getParameter("estadoVehiculoId"));

            Vehiculo actual = vehiculoDAO.obtenerPorId(id);
            if (actual == null) {
                guardarFlash(req, "error", "El vehículo solicitado no existe.");
                redirigir(req, res);
                return;
            }

            List<EstadoVehiculo> estados = vehiculoDAO.listarEstadosVehiculo();
            String nombreDestino = estados.stream()
                    .filter(e -> e.getEstadoVehiculoId() == nuevoEstadoId)
                    .map(EstadoVehiculo::getNombre)
                    .findFirst()
                    .orElse("");

            if (actual.isInactivo()) {
                if (!"Disponible".equalsIgnoreCase(nombreDestino)) {
                    guardarFlash(req, "error", "Un vehículo inactivo solo puede reactivarse a estado Disponible.");
                    redirigir(req, res);
                    return;
                }
            } else if (actual.isEditable()) {
                if (!"Inactivo".equalsIgnoreCase(nombreDestino)) {
                    guardarFlash(req, "error", "Acción de estado no permitida.");
                    redirigir(req, res);
                    return;
                }
            } else {
                guardarFlash(req, "error",
                        "No se puede desactivar un vehículo en estado " + actual.getNombreEstado()
                        + " (solo se permite en Disponible, En revisión o Mantenimiento).");
                redirigir(req, res);
                return;
            }

            vehiculoDAO.cambiarEstado(id, nuevoEstadoId);
            guardarFlash(req, "mensaje", actual.isInactivo()
                    ? "Vehículo reactivado correctamente."
                    : "Vehículo desactivado correctamente.");
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "Parámetros de estado no válidos.");
        } catch (PersistenceException e) {
            guardarFlash(req, "error", causaRaiz(e));
        }
        redirigir(req, res);
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res,
                                   Vehiculo vehiculo, List<String> errores)
            throws ServletException, IOException {
        req.setAttribute("vehiculo", vehiculo);
        req.setAttribute("errores", errores);
        req.setAttribute("anioActual", Year.now().getValue());
        try {
            req.setAttribute("categorias", categoriaDAO.listarActivas());
            req.setAttribute("marcas", marcaDAO.listarActivas());
            req.setAttribute("modelos", modeloDAO.listarActivos());

            List<EstadoVehiculo> estadosPermitidos = vehiculoDAO.listarEstadosVehiculo().stream()
                    .filter(e -> Vehiculo.esEstadoOperativoEditable(e.getNombre()))
                    .toList();
            req.setAttribute("estadosVehiculo", estadosPermitidos);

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

        // Identificador (VIN de 17 caracteres, obligatorio para todos los vehículos)
        String identificador = texto(req, "identificador").toUpperCase();
        v.setIdentificador(identificador);
        if (identificador.isEmpty()) {
            errores.add("El código VIN (identificador) es obligatorio.");
        } else if (!PATRON_VIN.matcher(identificador).matches()) {
            errores.add("El código VIN debe tener exactamente 17 caracteres alfanuméricos (letras A-Z y números 0-9).");
        }

        // Placa: prohibida en Venta + Nuevo; obligatoria en el resto
        boolean esVentaNuevo = false;
        if (v instanceof VehiculoVenta vv && vv.getCondicionVehiculoId() != null) {
            esVentaNuevo = esCondicionNuevo(vv.getCondicionVehiculoId());
        }

        String placa = texto(req, "placa").toUpperCase();
        if (esVentaNuevo) {
            if (!placa.isEmpty()) {
                errores.add("Los vehículos nuevos en venta no deben llevar placa.");
            }
            v.setPlaca(null);
        } else {
            v.setPlaca(placa);
            if (placa.isEmpty()) {
                errores.add("La placa es obligatoria para vehículos de alquiler, seminuevos o usados.");
            } else if (placa.length() > 20) {
                errores.add("La placa no debe superar los 20 caracteres.");
            }
        }

        if (!Vehiculo.MODALIDAD_ALQUILER.equals(modalidad) && !Vehiculo.MODALIDAD_VENTA.equals(modalidad)) {
            errores.add("Seleccione una modalidad válida (Alquiler o Venta).");
        }

        int anioActual = Year.now().getValue();
        try {
            int anio = Integer.parseInt(texto(req, "anio"));
            if (anio < 1990 || anio > anioActual) {
                errores.add("Ingrese un año válido (entre 1990 y " + anioActual + ").");
            } else {
                v.setAnio(anio);
            }
        } catch (NumberFormatException e) {
            errores.add("El año no es válido.");
        }

        // Capacidad de maletero en litros (> 0)
        try {
            int litros = Integer.parseInt(texto(req, "capacidadMaleteroLitros"));
            if (litros <= 0) {
                errores.add("La capacidad de maletero (litros) debe ser mayor que 0.");
            } else {
                v.setCapacidadMaleteroLitros(litros);
            }
        } catch (NumberFormatException e) {
            errores.add("La capacidad de maletero (litros) es obligatoria y debe ser un número entero.");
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

    private boolean esCondicionNuevo(int condicionId) {
        try {
            for (CondicionVehiculo cv : vehiculoDAO.listarCondicionesVehiculo()) {
                if (cv.getCondicionVehiculoId() == condicionId) {
                    return "Nuevo".equalsIgnoreCase(cv.getNombre() == null ? "" : cv.getNombre().trim());
                }
            }
        } catch (PersistenceException ignored) {}
        return false;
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

    private void redirigirEdicion(HttpServletRequest req, HttpServletResponse res, int vehiculoId) throws IOException {
        if (vehiculoId > 0) {
            res.sendRedirect(req.getContextPath() + "/vehiculos?accion=editar&id=" + vehiculoId);
        } else {
            redirigir(req, res);
        }
    }
}