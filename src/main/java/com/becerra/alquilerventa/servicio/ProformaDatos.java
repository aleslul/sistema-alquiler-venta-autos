package com.becerra.alquilerventa.servicio;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProformaDatos(
        String numeroProforma,
        boolean esBorrador,
        String estadoReserva,
        LocalDate fechaEmision,
        LocalDate fechaEntregaPactada,
        String empresaRazonSocial,
        String empresaRuc,
        String empresaLogoUrl,
        String sucursalNombre,
        String sucursalDireccion,
        String clienteTipo,
        String clienteNombre,
        String clienteRepresentanteLegal,
        String clienteTipoDocumento,
        String clienteNumeroDocumento,
        String clienteDireccion,
        String clienteTelefono,
        String clienteCorreo,
        String vehiculoMarca,
        String vehiculoModelo,
        int vehiculoAnio,
        String vehiculoCondicion,
        int vehiculoKilometraje,
        String vehiculoCombustible,
        String vehiculoTransmision,
        int vehiculoPasajeros,
        int vehiculoPuertas,
        int vehiculoGarantiaMeses,
        String vehiculoIdentificador,
        BigDecimal precioAcordado,
        BigDecimal montoSeparacion,
        String modalidadCompra,
        String nombreAsesor
) {
    public BigDecimal saldoAPagar() {
        BigDecimal precio = precioAcordado != null ? precioAcordado : BigDecimal.ZERO;
        BigDecimal sep = montoSeparacion != null ? montoSeparacion : BigDecimal.ZERO;
        BigDecimal saldo = precio.subtract(sep);
        return saldo.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : saldo;
    }
}
