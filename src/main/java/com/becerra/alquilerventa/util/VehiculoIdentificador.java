package com.becerra.alquilerventa.util;

/**
 * Fuente única de verdad para el identificador comercial del vehículo
 * (actualmente v.Placa; cuando el equipo de vehículos defina la columna
 * definitiva para autos nuevos sin placa, bastará actualizar estas constantes,
 * por ejemplo a COALESCE(v.Placa, v.VIN)).
 */
public final class VehiculoIdentificador {

    public static final String SQL_COLUMNA = "v.Placa";
    public static final String ETIQUETA_UI = "Placa / Identificador";
    public static final String ETIQUETA_COLUMNA_LISTADO = "Vehículo / Identificador";

    private VehiculoIdentificador() {}

    public static String sqlExpresion(String aliasTabla) {
        if (aliasTabla == null || aliasTabla.isBlank() || "v".equals(aliasTabla.trim())) {
            return SQL_COLUMNA;
        }
        return aliasTabla.trim() + ".Placa";
    }

    public static String mostrar(String valor) {
        return (valor == null || valor.isBlank()) ? "—" : valor.trim();
    }
}
