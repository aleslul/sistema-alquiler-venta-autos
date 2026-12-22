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
import com.becerra.alquilerventa.servicio.ReglasNegocioServicio;
import com.becerra.alquilerventa.util.CloudinaryService;
import com.becerra.alquilerventa.util.CsrfUtil;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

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

        // Validación CSRF explícita (crítica para solicitudes multipart/form-data en Tomcat 10.1)
        if (!CsrfUtil.esValido(req)) {
            req.setAttribute("errorDetalle", "Tu sesión de formulario expiró o el token de seguridad no es válido. Recarga la página e inténtalo nuevamente.");
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Token CSRF inválido o ausente.");
            return;
        }

        String accion = req.getParameter("accion");
        if ("guardar".equals(accion)) {
            guardar(req, res);
        } else if ("estado".equals(accion)) {
            cambiarEstado(req, res);
        } else if ("imagenPrincipal".equals(accion)) {
            marcarImagenPrincipal(req, res);
        } else if ("reordenarImagen".equals(accion)) {
            reordenarImagen(req, res);
        } else if ("eliminarImagen".equals(accion)) {
            eliminarImagen(req, res);
        } else {
            redirigir(req, res);
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        FlashUtil.mover(req);
        try {
            req.setAttribute("vehiculos", vehiculoDAO.listar());
            req.setAttribute("estadosVehiculo", vehiculoDAO.listarEstadosVehiculo());
            req.setAttribute("categorias", categoriaDAO.listarActivas());
            req.setAttribute("sucursales", vehiculoDAO.listarSucursalesActivas());
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los vehículos."));
        }
        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void editar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        FlashUtil.mover(req);
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Vehiculo v = vehiculoDAO.obtenerPorId(id);
            if (v == null) {
                FlashUtil.guardarError(req, "El vehículo solicitado no existe.");
                redirigir(req, res);
                return;
            }
            if (!v.isEditable()) {
                FlashUtil.guardarError(req,
                        "Solo se pueden editar vehículos en estado Disponible, En revisión o Mantenimiento (estado actual: "
                        + v.getNombreEstado() + ").");
                redirigir(req, res);
                return;
            }
            cargarImagenes(v);
            mostrarFormulario(req, res, v, null);
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "ID de vehículo no válido.");
            redirigir(req, res);
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "Error al obtener el vehículo."));
            redirigir(req, res);
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Vehiculo v = leerFormulario(req, errores);

        // Validar estado permitido (solo Disponible, En revisión o Mantenimiento)
        String nombreEstadoDestino = null;
        if (v.getEstadoVehiculoId() > 0) {
            try {
                nombreEstadoDestino = vehiculoDAO.listarEstadosVehiculo().stream()
                        .filter(e -> e.getEstadoVehiculoId() == v.getEstadoVehiculoId())
                        .map(EstadoVehiculo::getNombre)
                        .findFirst()
                        .orElse(null);
                if (!ReglasNegocioServicio.esEstadoOperativoEditable(nombreEstadoDestino)) {
                    errores.add("El estado seleccionado no está permitido (solo Disponible, En revisión o Mantenimiento).");
                }
            } catch (RuntimeException e) {
                errores.add(ErroresUtil.manejar(e, "No se pudo validar el estado del vehículo."));
            }
        }

        // Validar unicidad de Identificador (VIN)
        if (v.getIdentificador() != null && !v.getIdentificador().isEmpty()
                && ReglasNegocioServicio.esVinValidoIso3779(v.getIdentificador())) {
            try {
                if (vehiculoDAO.existeIdentificador(v.getIdentificador(), v.getVehiculoId())) {
                    errores.add("Ya existe un vehículo registrado con el código VIN '" + v.getIdentificador() + "'.");
                }
            } catch (RuntimeException e) {
                errores.add(ErroresUtil.manejar(e, "No se pudo validar el código VIN."));
            }
        }

        // Validar unicidad de Placa (solo cuando aplica)
        if (v.getPlaca() != null && !v.getPlaca().isEmpty()) {
            try {
                if (vehiculoDAO.existePlaca(v.getPlaca(), v.getVehiculoId())) {
                    errores.add("Ya existe un vehículo registrado con la placa '" + v.getPlaca() + "'.");
                }
            } catch (RuntimeException e) {
                errores.add(ErroresUtil.manejar(e, "No se pudo validar la placa."));
            }
        }

        if (v.getVehiculoId() > 0) {
            try {
                Vehiculo actual = vehiculoDAO.obtenerPorId(v.getVehiculoId());
                if (actual == null) {
                    FlashUtil.guardarError(req, "El vehículo solicitado no existe.");
                    redirigir(req, res);
                    return;
                }
                if (!actual.isEditable()) {
                    FlashUtil.guardarError(req,
                            "No se puede editar un vehículo en estado " + actual.getNombreEstado() + ".");
                    redirigir(req, res);
                    return;
                }
                if (nombreEstadoDestino != null
                        && !ReglasNegocioServicio.esTransicionEdicionPermitida(actual.getNombreEstado(), nombreEstadoDestino)) {
                    errores.add("Transición de estado no permitida desde " + actual.getNombreEstado() + " hacia " + nombreEstadoDestino + ".");
                }
                if (!actual.getModalidad().equalsIgnoreCase(v.getModalidad())) {
                    errores.add("No se puede cambiar la modalidad de un vehículo ya registrado.");
                }
            } catch (RuntimeException e) {
                errores.add(ErroresUtil.manejar(e, "No se pudo verificar el vehículo actual."));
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
                FlashUtil.guardarMensaje(req, msgBase);
            } else {
                FlashUtil.guardarError(req, msgBase + " Sin embargo, algunas imágenes no se pudieron subir: "
                        + String.join(" ", avisosImagenes));
            }
            redirigir(req, res);
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo guardar el vehículo."));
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
            if (!verificarVehiculoEditableParaGaleria(req, vehiculoId)) {
                redirigir(req, res);
                return;
            }
            vehiculoDAO.marcarImagenPrincipal(vehiculoId, imagenId);
            FlashUtil.guardarMensaje(req, "Imagen principal actualizada.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "Parámetros de imagen no válidos.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "No se pudo actualizar la imagen principal."));
        }
        redirigirEdicion(req, res, vehiculoId);
    }

    private void reordenarImagen(HttpServletRequest req, HttpServletResponse res) throws IOException {
        int vehiculoId = 0;
        try {
            vehiculoId = Integer.parseInt(req.getParameter("vehiculoId"));
            int imagenId = Integer.parseInt(req.getParameter("imagenId"));
            String direccion = texto(req, "direccion").toUpperCase();
            if (!"SUBIR".equals(direccion) && !"BAJAR".equals(direccion)) {
                FlashUtil.guardarError(req, "Dirección de reordenamiento no válida.");
                redirigirEdicion(req, res, vehiculoId);
                return;
            }
            if (!verificarVehiculoEditableParaGaleria(req, vehiculoId)) {
                redirigir(req, res);
                return;
            }
            vehiculoDAO.reordenarImagen(vehiculoId, imagenId, direccion);
            FlashUtil.guardarMensaje(req, "Orden de la galería actualizado.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "Parámetros de reordenamiento no válidos.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "No se pudo reordenar la imagen."));
        }
        redirigirEdicion(req, res, vehiculoId);
    }

    private void eliminarImagen(HttpServletRequest req, HttpServletResponse res) throws IOException {
        int vehiculoId = 0;
        try {
            vehiculoId = Integer.parseInt(req.getParameter("vehiculoId"));
            int imagenId = Integer.parseInt(req.getParameter("imagenId"));
            if (!verificarVehiculoEditableParaGaleria(req, vehiculoId)) {
                redirigir(req, res);
                return;
            }
            String publicId = vehiculoDAO.eliminarImagen(vehiculoId, imagenId);
            if (publicId != null && !publicId.isBlank()) {
                boolean borradoRemoto = cloudinary.eliminarImagen(publicId);
                if (!borradoRemoto) {
                    ErroresUtil.registrarAdvertencia("La imagen se eliminó de BD pero no pudo borrarse en Cloudinary: " + publicId, null);
                    FlashUtil.guardarMensaje(req, "Imagen eliminada de la galería (aviso: no se pudo confirmar el borrado remoto en Cloudinary).");
                    redirigirEdicion(req, res, vehiculoId);
                    return;
                }
            }
            FlashUtil.guardarMensaje(req, "Imagen eliminada de la galería.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "Parámetros de imagen no válidos.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "No se pudo eliminar la imagen."));
        }
        redirigirEdicion(req, res, vehiculoId);
    }

    private boolean verificarVehiculoEditableParaGaleria(HttpServletRequest req, int vehiculoId) {
        Vehiculo actual = vehiculoDAO.obtenerPorId(vehiculoId);
        if (actual == null) {
            FlashUtil.guardarError(req, "El vehículo solicitado no existe.");
            return false;
        }
        if (!actual.isEditable()) {
            FlashUtil.guardarError(req,
                    "No se puede modificar la galería de un vehículo en estado " + actual.getNombreEstado() + ".");
            return false;
        }
        return true;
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

            CloudinaryService.ResultadoSubida sub = null;
            try (InputStream is = part.getInputStream()) {
                byte[] bytes = is.readAllBytes();
                sub = cloudinary.subirImagen(bytes, nombre, mime, "vehiculos");
                VehiculoImagen img = new VehiculoImagen(vehiculoId, sub.url(), sub.publicId(), false, 0);
                vehiculoDAO.insertarImagen(img);
            } catch (IOException e) {
                avisos.add("Error al subir '" + nombre + "': " + e.getMessage());
            } catch (RuntimeException e) {
                // Compensación: eliminar imagen recién subida a Cloudinary para evitar archivos huérfanos
                if (sub != null && sub.publicId() != null && !sub.publicId().isBlank()) {
                    cloudinary.eliminarImagen(sub.publicId());
                }
                avisos.add("Error al registrar '" + nombre + "' en BD: " + ErroresUtil.manejar(e, "Error de persistencia."));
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
                FlashUtil.guardarError(req, "El vehículo solicitado no existe.");
                redirigir(req, res);
                return;
            }

            List<EstadoVehiculo> estados = vehiculoDAO.listarEstadosVehiculo();
            String nombreDestino = estados.stream()
                    .filter(e -> e.getEstadoVehiculoId() == nuevoEstadoId)
                    .map(EstadoVehiculo::getNombre)
                    .findFirst()
                    .orElse("");

            if (!ReglasNegocioServicio.esTransicionDesactivacionPermitida(actual.getNombreEstado(), nombreDestino)) {
                if (actual.isInactivo()) {
                    FlashUtil.guardarError(req, "Un vehículo inactivo solo puede reactivarse a estado Disponible.");
                } else if (actual.isEditable()) {
                    FlashUtil.guardarError(req, "Acción de estado no permitida.");
                } else {
                    FlashUtil.guardarError(req,
                            "No se puede desactivar un vehículo en estado " + actual.getNombreEstado()
                            + " (solo se permite en Disponible, En revisión o Mantenimiento).");
                }
                redirigir(req, res);
                return;
            }

            vehiculoDAO.cambiarEstado(id, nuevoEstadoId);
            FlashUtil.guardarMensaje(req, actual.isInactivo()
                    ? "Vehículo reactivado correctamente."
                    : "Vehículo desactivado correctamente.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "Parámetros de estado no válidos.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "No se pudo cambiar el estado del vehículo."));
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
                    .filter(e -> ReglasNegocioServicio.esEstadoOperativoEditable(e.getNombre()))
                    .toList();
            req.setAttribute("estadosVehiculo", estadosPermitidos);

            req.setAttribute("tiposTransmision", vehiculoDAO.listarTiposTransmision());
            req.setAttribute("tiposCombustible", vehiculoDAO.listarTiposCombustible());
            req.setAttribute("condicionesVehiculo", vehiculoDAO.listarCondicionesVehiculo());
            req.setAttribute("sucursales", vehiculoDAO.listarSucursalesActivas());
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "Error al cargar las listas desplegables."));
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

        // Identificador (VIN de 17 caracteres bajo norma ISO 3779: excluye I, O, Q)
        String identificador = ReglasNegocioServicio.normalizarVin(texto(req, "identificador"));
        v.setIdentificador(identificador);
        if (identificador.isEmpty()) {
            errores.add("El código VIN (identificador) es obligatorio.");
        } else if (!ReglasNegocioServicio.esVinValidoIso3779(identificador)) {
            errores.add("El código VIN debe cumplir la norma ISO 3779: exactamente 17 caracteres alfanuméricos (A-Z, 0-9 sin las letras I, O ni Q).");
        }

        // Placa: prohibida en Venta + Nuevo; obligatoria en el resto
        boolean esVentaNuevo = false;
        if (v instanceof VehiculoVenta vv && vv.getCondicionVehiculoId() != null) {
            esVentaNuevo = esCondicionNuevo(vv.getCondicionVehiculoId());
        }

        String placa = ReglasNegocioServicio.normalizarPlaca(texto(req, "placa"));
        if (esVentaNuevo) {
            if (placa != null) {
                errores.add("Los vehículos nuevos en venta no deben llevar placa.");
            }
            v.setPlaca(null);
        } else {
            v.setPlaca(placa);
            if (placa == null) {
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
        } catch (RuntimeException ignored) {}
        return false;
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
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
