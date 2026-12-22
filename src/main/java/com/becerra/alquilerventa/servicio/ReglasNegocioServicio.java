package com.becerra.alquilerventa.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Fuente centralizada de reglas de negocio del sistema para evitar duplicidad entre
 * modelos, servlets y validaciones previas a SQL.
 */
public final class ReglasNegocioServicio {

    // ===== Penalidades por incidencia (RN-18 a RN-20) =====
    public static final int PORCENTAJE_PENALIDAD_LEVE     = 10;
    public static final int PORCENTAJE_PENALIDAD_MODERADO = 30;
    public static final int PORCENTAJE_PENALIDAD_GRAVE    = 60;
    public static final int UMBRAL_EVIDENCIA_OBLIGATORIA  = PORCENTAJE_PENALIDAD_MODERADO;

    // ===== Estados de vehículo =====
    public static final String ESTADO_VEH_DISPONIBLE    = "Disponible";
    public static final String ESTADO_VEH_RESERVADO     = "Reservado";
    public static final String ESTADO_VEH_ALQUILADO     = "Alquilado";
    public static final String ESTADO_VEH_EN_REVISION   = "En revisión";
    public static final String ESTADO_VEH_MANTENIMIENTO = "Mantenimiento";
    public static final String ESTADO_VEH_VENDIDO       = "Vendido";
    public static final String ESTADO_VEH_INACTIVO      = "Inactivo";

    // ===== Validación de VIN (ISO 3779: 17 caracteres alfanuméricos sin I, O, Q) =====
    public static final Pattern PATRON_VIN_ISO3779 = Pattern.compile("^[A-HJ-NPR-Z0-9]{17}$");

    // ===== Validación de conductor / cliente / alquiler (RN-21) =====
    public static final int EDAD_MINIMA_ALQUILER = 21;
    public static final Pattern PATRON_SOLO_LETRAS = Pattern.compile("[\\p{L} ]+");
    public static final Pattern PATRON_LICENCIA    = Pattern.compile("[A-Za-z0-9]{8,9}");
    public static final Pattern PATRON_CORREO      = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    public static final Pattern PATRON_TELEFONO    = Pattern.compile("[+]?[0-9\\s]{9,15}");

    private ReglasNegocioServicio() {}

    // ===================== VIN Y PLACA =====================

    public static String normalizarVin(String vin) {
        return vin == null ? "" : vin.trim().toUpperCase();
    }

    /**
     * Valida el código VIN según norma ISO 3779:
     * exactamente 17 caracteres alfanuméricos en mayúscula, excluyendo las letras I, O y Q.
     */
    public static boolean esVinValidoIso3779(String vin) {
        if (vin == null) return false;
        return PATRON_VIN_ISO3779.matcher(normalizarVin(vin)).matches();
    }

    public static String normalizarPlaca(String placa) {
        if (placa == null) return null;
        String limpia = placa.trim().toUpperCase();
        return limpia.isEmpty() ? null : limpia;
    }

    // ===================== ESTADOS DE VEHÍCULO =====================

    public static boolean esEstadoOperativoEditable(String nombreEstado) {
        if (nombreEstado == null) return false;
        String n = normalizarTextoEstado(nombreEstado);
        return "disponible".equals(n)
                || "en revision".equals(n)
                || "mantenimiento".equals(n);
    }

    public static boolean esEstadoInactivo(String nombreEstado) {
        return nombreEstado != null && "inactivo".equals(normalizarTextoEstado(nombreEstado));
    }

    /**
     * Valida transiciones manuales de activación/desactivación desde el listado de flota:
     * - Inactivo -> Disponible
     * - Disponible / En revisión / Mantenimiento -> Inactivo
     * - Reservado / Alquilado / Vendido -> prohibido (gestionado por flujo de reservas/ventas)
     */
    public static boolean esTransicionDesactivacionPermitida(String estadoActual, String estadoDestino) {
        if (estadoActual == null || estadoDestino == null) return false;
        if (esEstadoInactivo(estadoActual)) {
            return "disponible".equals(normalizarTextoEstado(estadoDestino));
        }
        if (esEstadoOperativoEditable(estadoActual)) {
            return esEstadoInactivo(estadoDestino);
        }
        return false;
    }

    /**
     * Valida transiciones manuales permitidas al guardar un vehículo en el formulario de edición.
     */
    public static boolean esTransicionEdicionPermitida(String estadoActual, String estadoDestino) {
        if (estadoActual == null || estadoDestino == null) return false;
        return esEstadoOperativoEditable(estadoActual) && esEstadoOperativoEditable(estadoDestino);
    }

    private static String normalizarTextoEstado(String texto) {
        return texto.trim().toLowerCase()
                .replace("á", "a")
                .replace("é", "e")
                .replace("í", "i")
                .replace("ó", "o")
                .replace("ú", "u");
    }

    // ===================== PENALIDADES E INCIDENCIAS =====================

    public static int porcentajePenalidad(String nombreGravedad) {
        if (nombreGravedad == null) return PORCENTAJE_PENALIDAD_LEVE;
        String n = nombreGravedad.trim().toLowerCase();
        if (n.contains("grave")) return PORCENTAJE_PENALIDAD_GRAVE;
        if (n.contains("moder")) return PORCENTAJE_PENALIDAD_MODERADO;
        return PORCENTAJE_PENALIDAD_LEVE;
    }

    public static BigDecimal calcularPenalidad(BigDecimal subtotalVehiculo, String nombreGravedad) {
        if (subtotalVehiculo == null || subtotalVehiculo.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        int pct = porcentajePenalidad(nombreGravedad);
        return subtotalVehiculo
                .multiply(BigDecimal.valueOf(pct))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public static boolean requiereEvidenciaObligatoria(String nombreGravedad) {
        return porcentajePenalidad(nombreGravedad) >= UMBRAL_EVIDENCIA_OBLIGATORIA;
    }

    public static boolean esIncidenciaPagada(String nombreEstadoPago) {
        if (nombreEstadoPago == null) return false;
        String n = nombreEstadoPago.trim().toLowerCase();
        return n.contains("pagad") || n.contains("cancelad");
    }

    // ===================== INSPECCIONES =====================

    public static boolean sugiereIncidencia(Integer detalleAlquilerId, String nombreTipo, String nombreResultado) {
        if (detalleAlquilerId == null || detalleAlquilerId <= 0) return false;
        String t = nombreTipo == null ? "" : nombreTipo.toLowerCase();
        String r = nombreResultado == null ? "" : nombreResultado.toLowerCase();
        return t.contains("devoluc") && (r.contains("observ") || r.contains("rechaz"));
    }

    public static boolean esKilometrajeValido(int kmVerificado, int kmActual) {
        return kmVerificado >= 0 && kmVerificado >= kmActual;
    }

    // ===================== CONDUCTOR, EDAD Y LICENCIA =====================

    public static boolean cumpleEdadMinimaAlquiler(LocalDate fechaNacimiento, LocalDate fechaReferencia) {
        if (fechaNacimiento == null) return false;
        LocalDate ref = fechaReferencia != null ? fechaReferencia : LocalDate.now();
        return !fechaNacimiento.isAfter(ref.minusYears(EDAD_MINIMA_ALQUILER));
    }

    public static boolean esLicenciaValida(String licencia) {
        return licencia != null && PATRON_LICENCIA.matcher(licencia.trim()).matches();
    }

    public static boolean esLicenciaVigenteHasta(LocalDate fechaVencimiento, LocalDate fechaReferencia) {
        if (fechaVencimiento == null) return false;
        LocalDate ref = fechaReferencia != null ? fechaReferencia : LocalDate.now();
        return !fechaVencimiento.isBefore(ref);
    }

    public static void validarConductor(String nombres, String apellidos, String licencia,
                                        LocalDate fechaVencimiento, LocalDateTime fechaDevolucion,
                                        List<String> errores) {
        if (nombres == null || nombres.isBlank() || !PATRON_SOLO_LETRAS.matcher(nombres.trim()).matches()) {
            errores.add("Ingrese los nombres del conductor (solo letras).");
        }
        if (apellidos == null || apellidos.isBlank() || !PATRON_SOLO_LETRAS.matcher(apellidos.trim()).matches()) {
            errores.add("Ingrese los apellidos del conductor (solo letras).");
        }
        if (!esLicenciaValida(licencia)) {
            errores.add("La licencia del conductor debe tener 8 o 9 caracteres alfanuméricos.");
        }
        if (fechaVencimiento == null) {
            errores.add("Indique la fecha de vencimiento de la licencia del conductor.");
        } else if (fechaDevolucion != null && !esLicenciaVigenteHasta(fechaVencimiento, fechaDevolucion.toLocalDate())) {
            errores.add("La licencia del conductor vence antes de la devolución prevista.");
        }
    }

    public static void validarPeriodoAlquiler(LocalDateTime recogida, LocalDateTime devolucion,
                                              LocalDateTime ahora, List<String> errores) {
        if (recogida == null || devolucion == null) {
            errores.add("Indique las fechas y horas de recogida y devolución.");
            return;
        }
        LocalDateTime refAhora = ahora != null ? ahora : LocalDateTime.now();
        if (recogida.isBefore(refAhora.minusMinutes(5))) {
            errores.add("La fecha y hora de recogida no pueden estar en el pasado.");
        }
        if (!devolucion.isAfter(recogida)) {
            errores.add("La devolución debe ser posterior a la recogida.");
        }
    }
}
