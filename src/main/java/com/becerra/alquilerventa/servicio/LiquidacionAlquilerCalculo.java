package com.becerra.alquilerventa.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Cálculo oficial de liquidación de garantía al finalizar un alquiler (RF-10, RN-11, RN-12).
 */
public record LiquidacionAlquilerCalculo(
        BigDecimal depositoGarantia,
        BigDecimal totalIncidencias,
        BigDecimal cargoAdicional,
        BigDecimal totalCargos,
        BigDecimal depositoAplicado,
        BigDecimal devolucionCliente,
        BigDecimal saldoPendiente
) {
    public static LiquidacionAlquilerCalculo calcular(
            BigDecimal depositoGarantia,
            BigDecimal totalIncidencias,
            BigDecimal cargoAdicional) {
        BigDecimal dep = normalizar(depositoGarantia);
        BigDecimal inc = normalizar(totalIncidencias);
        BigDecimal extra = normalizar(cargoAdicional);

        BigDecimal cargos = inc.add(extra).setScale(2, RoundingMode.HALF_UP);
        BigDecimal aplicado = dep.min(cargos).setScale(2, RoundingMode.HALF_UP);
        BigDecimal devolver = dep.subtract(aplicado).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal pendiente = cargos.subtract(aplicado).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        return new LiquidacionAlquilerCalculo(dep, inc, extra, cargos, aplicado, devolver, pendiente);
    }

    private static BigDecimal normalizar(BigDecimal v) {
        if (v == null || v.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return v.setScale(2, RoundingMode.HALF_UP);
    }
}
