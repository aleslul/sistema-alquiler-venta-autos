package com.becerra.alquilerventa.util;

/**
 * Fuente única de verdad para la expresión SQL y visualización del identificador de vehículo.
 * - En módulos internos (flota, reportes, reservas back-office): usa Placa con fallback a Identificador (VIN).
 * - En vistas públicas (catálogo y checkout): NUNCA expone Identificador (VIN); solo muestra Placa si existe.
 */
public final class VehiculoIdentificador {

    public static final String SQL_COLUMNA_INTERNA = "COALESCE(NULLIF(LTRIM(RTRIM(v.Placa)), ''), v.Identificador)";
    public static final String SQL_COLUMNA_PUBLICA = "v.Placa";
    public static final String SQL_COLUMNA = SQL_COLUMNA_INTERNA;

    public static final String ETIQUETA_UI = "Placa / Identificador";
    public static final String ETIQUETA_UI_PUBLICA = "Placa";
    public static final String ETIQUETA_COLUMNA_LISTADO = "Vehículo / Identificador";

    private VehiculoIdentificador() {}

    public static String sqlExpresion(String aliasTabla) {
        return sqlInterna(aliasTabla);
    }

    public static String sqlInterna(String aliasTabla) {
        if (aliasTabla == null || aliasTabla.isBlank() || "v".equals(aliasTabla.trim())) {
            return SQL_COLUMNA_INTERNA;
        }
        String a = aliasTabla.trim();
        return "COALESCE(NULLIF(LTRIM(RTRIM(" + a + ".Placa)), ''), " + a + ".Identificador)";
    }

    public static String sqlPublica(String aliasTabla) {
        if (aliasTabla == null || aliasTabla.isBlank() || "v".equals(aliasTabla.trim())) {
            return SQL_COLUMNA_PUBLICA;
        }
        return aliasTabla.trim() + ".Placa";
    }

    public static String mostrar(String valor) {
        return (valor == null || valor.isBlank()) ? "—" : valor.trim();
    }

    public static String mostrar(String placa, String identificador) {
        if (placa != null && !placa.isBlank()) {
            return placa.trim();
        }
        if (identificador != null && !identificador.isBlank()) {
            return identificador.trim();
        }
        return "—";
    }

    public static String mostrarPublico(String placa) {
        return (placa == null || placa.isBlank()) ? "Sin placa (Unidad nueva)" : placa.trim();
    }
}
