package com.becerra.alquilerventa.util;

import java.math.BigDecimal;

/**
 * Punto único de configuración para enlazar el módulo de Personas/Reservas/Caja
 * con el módulo en paralelo de Catálogo, Inspecciones e Incidencias (rama vehiculos).
 *
 * Cuando se integren ambas ramas:
 *  - Cambiar EXIGIR_INSPECCION_DEVOLUCION_ALQUILER y/o EXIGIR_INSPECCION_PRE_ENTREGA_VENTA
 *    a true si se desea exigir obligatoriamente el registro previo de la inspección.
 *  - Ajustar MOSTRAR_ENLACES_MODULO_VEHICULOS a true y las rutas si el compañero usa
 *    otros paths para Inspecciones o Incidencias.
 *  - Si algún catálogo usa un nombre distinto en BD, basta actualizar la constante aquí.
 */
public final class IntegracionModulos {

    // Flags de activación tras integrar la rama del compañero (Catálogo / Inspecciones / Incidencias)
    public static final boolean USAR_CATALOGO_COMO_INICIO = false;
    public static final boolean EXIGIR_INSPECCION_DEVOLUCION_ALQUILER = false;
    public static final boolean EXIGIR_INSPECCION_PRE_ENTREGA_VENTA = false;
    public static final boolean MOSTRAR_ENLACES_MODULO_VEHICULOS = false;

    // Rutas del módulo del compañero (ajustar al hacer merge si difieren)
    public static final String RUTA_CATALOGO_PUBLICO = "/catalogo";
    public static final String RUTA_INSPECCIONES = "/inspecciones";
    public static final String RUTA_INCIDENCIAS = "/incidencias";

    // Trabajador usado para canal web en SPs que exigen Trabajador_ID (RN-14).
    // Si es 0, el servicio web resuelve automáticamente un trabajador activo por defecto.
    public static final int TRABAJADOR_PORTAL_WEB_ID = 0;

    // Reglas comerciales de separación online en /checkout/venta
    public static final BigDecimal PORCENTAJE_SEPARACION_VENTA_WEB = new BigDecimal("0.05");
    public static final BigDecimal MONTO_MINIMO_SEPARACION_VENTA_WEB = new BigDecimal("1000.00");

    // Compatibilidad temporal mientras el compañero adopta IdCodec en /catalogo
    public static final boolean ACEPTAR_ID_VEHICULO_NUMERICO_EN_CHECKOUT = true;

    // Nombres de catálogos de Inspección (RN-08, RN-25, RN-29)
    public static final String TIPO_INSPECCION_ENTREGA_ALQUILER = "Entrega de Alquiler";
    public static final String TIPO_INSPECCION_DEVOLUCION_ALQUILER = "Devolución de Alquiler";
    public static final String TIPO_INSPECCION_PRE_ENTREGA_VENTA = "Pre-Entrega de Venta";

    public static final String RESULTADO_INSPECCION_APROBADA = "Aprobada";
    public static final String RESULTADO_INSPECCION_OBSERVACIONES = "Con Observaciones";
    public static final String RESULTADO_INSPECCION_RECHAZADA = "Rechazada";

    // Nombres de catálogos de Transacción y Pago (RF-07, RF-10, RF-19)
    public static final String TIPO_TX_PAGO_ALQUILER = "Pago Alquiler";
    public static final String TIPO_TX_DEPOSITO_GARANTIA = "Depósito Garantía";
    public static final String TIPO_TX_DEVOLUCION_GARANTIA = "Devolución Garantía";
    public static final String TIPO_TX_APLICACION_DEPOSITO = "Aplicación Depósito";
    public static final String TIPO_TX_PENALIDAD = "Penalidad";
    public static final String TIPO_TX_SEPARACION_VENTA = "Separación Venta";
    public static final String TIPO_TX_LIQUIDACION_VENTA = "Liquidación Venta";

    public static final String ESTADO_PAGO_PAGADO_PRIMARIO = "Cancelado";
    public static final String ESTADO_PAGO_PAGADO_ALT = "Pagado";
    public static final String ESTADO_PAGO_PENDIENTE = "Pendiente";

    // Nombres de estados de Reserva y Vehículo
    public static final String ESTADO_RESERVA_CONFIRMADA = "Confirmada";
    public static final String ESTADO_RESERVA_EN_CURSO = "En curso";
    public static final String ESTADO_RESERVA_FINALIZADA = "Finalizada";
    public static final String ESTADO_RESERVA_CANCELADA = "Cancelada";

    public static final String ESTADO_VEHICULO_DISPONIBLE = "Disponible";
    public static final String ESTADO_VEHICULO_MANTENIMIENTO = "Mantenimiento";

    // Movimientos de flota (RN-17, RF-12)
    public static final String TIPO_MOV_INGRESO_DEVOLUCION = "Ingreso por Devolución";

    private IntegracionModulos() {}
}
