package com.becerra.alquilerventa.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class NumeroALetras {

    private static final String[] UNIDADES = {
        "", "UN", "DOS", "TRES", "CUATRO", "CINCO", "SEIS", "SIETE", "OCHO", "NUEVE",
        "DIEZ", "ONCE", "DOCE", "TRECE", "CATORCE", "QUINCE", "DIECISÉIS", "DIECISIETE", "DIECIOCHO", "DIECINUEVE",
        "VEINTE", "VEINTIÚN", "VEINTIDÓS", "VEINTITRÉS", "VEINTICUATRO", "VEINTICINCO", "VEINTISÉIS", "VEINTISIETE", "VEINTIOCHO", "VEINTINUEVE"
    };

    private static final String[] DECENAS = {
        "", "", "", "TREINTA", "CUARENTA", "CINCUENTA", "SESENTA", "SETENTA", "OCHENTA", "NOVENTA"
    };

    private static final String[] CENTENAS = {
        "", "CIENTO", "DOSCIENTOS", "TRESCIENTOS", "CUATROCIENTOS", "QUINIENTOS",
        "SEISCIENTOS", "SETECIENTOS", "OCHOCIENTOS", "NOVECIENTOS"
    };

    private NumeroALetras() {}

    public static String convertirSoles(BigDecimal monto) {
        if (monto == null) {
            return "SON: CERO CON 00/100 SOLES";
        }
        BigDecimal normalizado = monto.abs().setScale(2, RoundingMode.HALF_UP);
        long parteEntera = normalizado.longValue();
        int centimos = normalizado.remainder(BigDecimal.ONE)
                .movePointRight(2)
                .intValue();

        String textoEntero = convertirEntero(parteEntera);
        if (textoEntero.endsWith("VEINTIÚN")) {
            textoEntero = textoEntero.substring(0, textoEntero.length() - "VEINTIÚN".length()) + "VEINTIUNO";
        } else if (textoEntero.equals("UN")) {
            textoEntero = "UNO";
        } else if (textoEntero.endsWith(" UN")) {
            textoEntero = textoEntero.substring(0, textoEntero.length() - 3) + " UNO";
        }

        return String.format("SON: %s CON %02d/100 SOLES", textoEntero, centimos);
    }

    private static String convertirEntero(long numero) {
        if (numero == 0) {
            return "CERO";
        }

        StringBuilder sb = new StringBuilder();
        long millones = numero / 1_000_000L;
        long restoMillones = numero % 1_000_000L;

        if (millones > 0) {
            if (millones == 1) {
                sb.append("UN MILLÓN");
            } else {
                sb.append(convertirGrupo((int) millones)).append(" MILLONES");
            }
            if (restoMillones > 0) {
                sb.append(' ');
            }
        }

        int miles = (int) (restoMillones / 1_000L);
        int cientos = (int) (restoMillones % 1_000L);

        if (miles > 0) {
            if (miles == 1) {
                sb.append("MIL");
            } else {
                sb.append(convertirGrupo(miles)).append(" MIL");
            }
            if (cientos > 0) {
                sb.append(' ');
            }
        }

        if (cientos > 0) {
            sb.append(convertirGrupo(cientos));
        }

        return sb.toString().trim();
    }

    private static String convertirGrupo(int n) {
        if (n == 0) return "";
        if (n == 100) return "CIEN";

        StringBuilder sb = new StringBuilder();
        int c = n / 100;
        int resto = n % 100;

        if (c > 0) {
            sb.append(CENTENAS[c]);
            if (resto > 0) sb.append(' ');
        }

        if (resto > 0) {
            if (resto < 30) {
                sb.append(UNIDADES[resto]);
            } else {
                int d = resto / 10;
                int u = resto % 10;
                sb.append(DECENAS[d]);
                if (u > 0) {
                    sb.append(" Y ").append(UNIDADES[u]);
                }
            }
        }
        return sb.toString();
    }
}
