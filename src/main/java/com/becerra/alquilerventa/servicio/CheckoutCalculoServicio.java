package com.becerra.alquilerventa.servicio;

import com.becerra.alquilerventa.util.IntegracionModulos;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Cálculos oficiales del servidor para el autoservicio web (venta y alquiler).
 * Nunca se confía en los importes calculados en el navegador.
 */
public final class CheckoutCalculoServicio {

    private CheckoutCalculoServicio() {
    }

    /**
     * Calcula la cuota de separación online para la compra de un vehículo:
     * 5% del precio oficial con un mínimo de S/ 1,000.00 (configurable en IntegracionModulos).
     * Garantiza siempre que 0 < separación < precioVenta para que el saldo pendiente
     * en concesionario cumpla CK_Transaccion_Monto (Monto > 0) al liquidar.
     */
    public static BigDecimal calcularCuotaSeparacionVenta(BigDecimal precioVenta) {
        if (precioVenta == null || precioVenta.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio del vehículo debe ser mayor a cero.");
        }
        BigDecimal precio = precioVenta.setScale(2, RoundingMode.HALF_UP);
        BigDecimal porcentaje = precio.multiply(IntegracionModulos.PORCENTAJE_SEPARACION_VENTA_WEB)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal separacion = porcentaje.max(IntegracionModulos.MONTO_MINIMO_SEPARACION_VENTA_WEB)
                .setScale(2, RoundingMode.HALF_UP);

        // Salvaguarda para precios de prueba menores o iguales al mínimo: mantener saldo positivo
        if (separacion.compareTo(precio) >= 0) {
            separacion = precio.multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP);
            if (separacion.compareTo(BigDecimal.ZERO) <= 0) {
                separacion = new BigDecimal("0.01");
            }
        }
        return separacion;
    }

    /**
     * Calcula los días facturables de alquiler (mínimo 1 día, redondeo hacia arriba por horas).
     */
    public static int calcularDiasAlquiler(LocalDateTime recogida, LocalDateTime devolucion) {
        if (recogida == null || devolucion == null || !devolucion.isAfter(recogida)) {
            return 1;
        }
        long minutos = Duration.between(recogida, devolucion).toMinutes();
        long dias = (minutos + 1439L) / 1440L;
        return (int) Math.max(1L, dias);
    }

    public static BigDecimal calcularSaldoVenta(BigDecimal precioVenta, BigDecimal separacion) {
        if (precioVenta == null) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal sep = separacion == null ? BigDecimal.ZERO : separacion;
        return precioVenta.subtract(sep).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }
}
