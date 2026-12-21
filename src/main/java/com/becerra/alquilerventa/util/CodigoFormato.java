package com.becerra.alquilerventa.util;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class CodigoFormato {

    private CodigoFormato() {}

    public static String reservaAlquiler(int reservaId, LocalDateTime fechaCreacion) {
        return formatear("RA", reservaId, fechaCreacion);
    }

    public static String reservaVenta(int reservaId, LocalDateTime fechaCreacion) {
        return formatear("RV", reservaId, fechaCreacion);
    }

    public static String proforma(int reservaId, LocalDateTime fechaCreacion) {
        return formatear("PF", reservaId, fechaCreacion);
    }

    private static String formatear(String prefijo, int id, LocalDateTime fecha) {
        int anio = fecha != null ? fecha.getYear() : LocalDate.now().getYear();
        return String.format("%s-%d-%06d", prefijo, anio, Math.max(0, id));
    }
}
