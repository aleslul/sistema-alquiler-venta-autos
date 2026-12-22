package com.becerra.alquilerventa.util;

import java.sql.SQLException;

public final class ErroresUtil {

    private static final System.Logger LOGGER = System.getLogger(ErroresUtil.class.getName());
    private static final int CODIGO_NEGOCIO_MIN = 50000;
    private static final int CODIGO_NEGOCIO_MAX = 50999;

    private ErroresUtil() {}

    public static String manejar(Throwable e, String mensajeGenerico) {
        if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
            if (e.getMessage() != null && !e.getMessage().isBlank()) {
                return e.getMessage().trim();
            }
        }
        Throwable actual = e;
        while (actual != null) {
            if (actual instanceof SQLException sqlEx) {
                int codigo = sqlEx.getErrorCode();
                if (codigo >= CODIGO_NEGOCIO_MIN && codigo <= CODIGO_NEGOCIO_MAX) {
                    String msg = sqlEx.getMessage();
                    if (msg != null && !msg.isBlank()) {
                        LOGGER.log(System.Logger.Level.INFO, "Error de negocio SQL ({0}): {1}", codigo, msg);
                        return msg.trim();
                    }
                }
                if (codigo == 2627 || codigo == 2601) {
                    LOGGER.log(System.Logger.Level.WARNING, "Violación de unicidad SQL ({0})", codigo);
                    return "Ya existe un registro con el mismo documento, correo o código único.";
                }
                if (codigo == 547) {
                    LOGGER.log(System.Logger.Level.WARNING, "Restricción de integridad referencial SQL ({0})", codigo);
                    return "No se puede completar la operación porque existen registros asociados.";
                }
            }
            actual = actual.getCause();
        }

        LOGGER.log(System.Logger.Level.ERROR, mensajeGenerico, e);
        return mensajeGenerico;
    }

    public static void registrarAdvertencia(String mensaje, Throwable e) {
        LOGGER.log(System.Logger.Level.WARNING, mensaje, e);
    }

    public static void registrarError(String mensaje, Throwable e) {
        LOGGER.log(System.Logger.Level.ERROR, mensaje, e);
    }
}
