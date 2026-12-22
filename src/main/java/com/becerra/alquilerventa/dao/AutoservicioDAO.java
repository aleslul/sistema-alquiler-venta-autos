package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.Persona;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface AutoservicioDAO {

    record VehiculoVentaCheckout(
            int vehiculoId,
            String token,
            String identificador,
            String marca,
            String modelo,
            int anio,
            String condicion,
            String transmision,
            String combustible,
            int numPasajeros,
            int numPuertas,
            int kilometraje,
            int mesesGarantia,
            BigDecimal precioVenta,
            int sucursalActualId,
            String sucursalActualNombre
    ) {
        public String titulo() {
            return marca + " " + modelo + " (" + anio + ")";
        }
    }

    record VehiculoAlquilerCheckout(
            int vehiculoId,
            String token,
            String identificador,
            String marca,
            String modelo,
            int anio,
            String categoria,
            String transmision,
            String combustible,
            int numPasajeros,
            int kilometraje,
            BigDecimal tarifaDiaria,
            BigDecimal depositoGarantia,
            int sucursalActualId,
            String sucursalActualNombre
    ) {
        public String titulo() {
            return marca + " " + modelo + " (" + anio + ")";
        }
    }

    record ClientePerfilCheckout(
            int clienteId,
            boolean esNatural,
            String nombreMostrar,
            String nombres,
            String apellidos,
            String numeroDocumento,
            String correo,
            String telefono,
            String licenciaConducir,
            LocalDate fechaVencimientoLicencia
    ) {}

    record ComprobanteVehiculoItem(
            String identificador,
            String descripcionVehiculo,
            String conductorNombre,
            String licencia,
            String vencimientoLicencia,
            BigDecimal tarifaDiaria,
            BigDecimal subtotal
    ) {}

    record ComprobanteAccesorioItem(
            String nombre,
            int cantidad,
            BigDecimal costoUnitario,
            BigDecimal subtotal
    ) {}

    record ComprobanteAlquilerDatos(
            int reservaId,
            String codigo,
            LocalDateTime fechaEmision,
            String estado,
            String empresaRazonSocial,
            String empresaRuc,
            String empresaLogoUrl,
            String clienteNombre,
            String clienteDocumento,
            String clienteCorreo,
            String clienteTelefono,
            String sucursalRecogida,
            String sucursalRecogidaDireccion,
            String sucursalDevolucion,
            LocalDateTime fechaRecogida,
            LocalDateTime fechaDevolucion,
            BigDecimal montoAlquiler,
            BigDecimal depositoGarantia,
            String seguroNombre,
            BigDecimal seguroCosto,
            List<ComprobanteVehiculoItem> vehiculos,
            List<ComprobanteAccesorioItem> accesorios
    ) {
        public BigDecimal totalPagado() {
            BigDecimal a = montoAlquiler == null ? BigDecimal.ZERO : montoAlquiler;
            BigDecimal d = depositoGarantia == null ? BigDecimal.ZERO : depositoGarantia;
            return a.add(d);
        }
    }

    record ReservaConsultaPublica(
            int reservaId,
            String tipoReserva,
            String codigo,
            String estado,
            LocalDateTime fechaCreacion,
            String clienteNombre,
            String documentoCliente,
            String correoCliente,
            String resumenVehiculo,
            String sucursalPrincipal,
            String detalleFechas,
            BigDecimal montoPrincipal,
            BigDecimal montoSecundario,
            String comprobanteToken
    ) {
        public boolean esAlquiler() {
            return "Alquiler".equalsIgnoreCase(tipoReserva);
        }

        public boolean esVenta() {
            return "Venta".equalsIgnoreCase(tipoReserva);
        }

        public boolean permitePdf() {
            if (estado == null) return false;
            return !"Cancelada".equalsIgnoreCase(estado);
        }
    }

    record DatosInvitado(
            int tipoDocumentoId,
            String numeroDocumento,
            String nombres,
            String apellidos,
            LocalDate fechaNacimiento,
            String correo,
            String telefono,
            String direccion,
            String licenciaConducir,
            LocalDate fechaVencimientoLicencia
    ) {}

    record DatosInvitadoVenta(
            boolean esJuridico,
            Integer tipoDocumentoId,
            String numeroDocumento,
            String nombres,
            String apellidos,
            LocalDate fechaNacimiento,
            String razonSocial,
            String representanteLegal,
            String giroNegocio,
            String correo,
            String telefono,
            String direccion
    ) {
        public String nombreMostrar() {
            if (esJuridico) {
                return razonSocial == null ? "" : razonSocial.trim();
            }
            return ((nombres == null ? "" : nombres.trim()) + " " + (apellidos == null ? "" : apellidos.trim())).trim();
        }
    }

    int resolverTrabajadorCanalWeb();

    VehiculoVentaCheckout obtenerVehiculoVentaDisponible(int vehiculoId);

    List<VehiculoVentaCheckout> listarVehiculosVentaDisponibles();

    VehiculoAlquilerCheckout obtenerVehiculoAlquilerDisponible(int vehiculoId);

    List<VehiculoAlquilerCheckout> listarVehiculosAlquilerDisponibles();

    ClientePerfilCheckout obtenerPerfilCliente(int clienteId);

    /**
     * Crea un cliente natural oculto (Password_Hash = NULL) o reutiliza uno existente
     * sin contraseña si coincide documento y correo. Bloquea si el documento o correo ya
     * pertenece a una cuenta registrada con contraseña o a un trabajador.
     */
    int registrarOObtenerClienteInvitado(DatosInvitado datos);

    /**
     * Crea un cliente invitado (Natural o Jurídico, Password_Hash = NULL) para separación/venta
     * sin requerir licencia de conducir, o reutiliza un invitado previo coincidente en documento y correo.
     * Nunca sobrescribe cuentas con contraseña ni trabajadores.
     */
    int registrarOObtenerClienteInvitadoVenta(DatosInvitadoVenta datos);

    /**
     * Si existe una Persona invitada (Password_Hash IS NULL) que coincide con el documento
     * y correo del nuevo registro en /registro, activa su contraseña y actualiza sus datos
     * para que herede su historial de reservas. Devuelve true si se activó una cuenta previa,
     * o false si no existía cuenta invitada coincidente.
     */
    boolean activarCuentaInvitadoSiExiste(Persona persona);

    /**
     * Ejecuta sp_registrar_reserva_venta y devuelve el Reserva_ID recién generado.
     */
    int registrarVentaOnline(int clienteId, int vehiculoId, int sucursalEntregaId,
                             int modalidadCompraId, BigDecimal precioAcordado,
                             BigDecimal montoSeparacion, LocalDate fechaEntregaPactada,
                             int trabajadorId);

    List<Object[]> listarModalidadesCompra();

    ComprobanteAlquilerDatos obtenerComprobanteAlquiler(int reservaId);

    ReservaConsultaPublica consultarReservaPublica(String codigo, String numeroDocumento);

    String obtenerCorreoClienteDeReserva(int reservaId);
}
