package com.becerra.alquilerventa.servicio;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ReglasNegocioServicioTest {

    @Test
    public void vinIso3779ValidaCorrectamenteYRechazaIOQ() {
        assertTrue(ReglasNegocioServicio.esVinValidoIso3779("1HGCM82633A004352"));
        assertTrue(ReglasNegocioServicio.esVinValidoIso3779("  1hgcm82633a004352 "));
        assertFalse("Debe rechazar letra I", ReglasNegocioServicio.esVinValidoIso3779("1HGCM82633I004352"));
        assertFalse("Debe rechazar letra O", ReglasNegocioServicio.esVinValidoIso3779("1HGCM82633O004352"));
        assertFalse("Debe rechazar letra Q", ReglasNegocioServicio.esVinValidoIso3779("1HGCM82633Q004352"));
        assertFalse("Debe rechazar longitud distinta de 17", ReglasNegocioServicio.esVinValidoIso3779("1HGCM82633A00435"));
        assertFalse("Debe rechazar símbolos", ReglasNegocioServicio.esVinValidoIso3779("1HGCM82633A00435-"));
        assertFalse(ReglasNegocioServicio.esVinValidoIso3779(null));
    }

    @Test
    public void penalidadesIncidenciaAplican10_30_60YEvidenciaObligatoria() {
        BigDecimal subtotal = new BigDecimal("500.00");

        assertEquals(10, ReglasNegocioServicio.porcentajePenalidad("Leve"));
        assertEquals(30, ReglasNegocioServicio.porcentajePenalidad("Moderado"));
        assertEquals(60, ReglasNegocioServicio.porcentajePenalidad("Grave"));

        assertEquals(new BigDecimal("50.00"), ReglasNegocioServicio.calcularPenalidad(subtotal, "Leve"));
        assertEquals(new BigDecimal("150.00"), ReglasNegocioServicio.calcularPenalidad(subtotal, "Moderada"));
        assertEquals(new BigDecimal("300.00"), ReglasNegocioServicio.calcularPenalidad(subtotal, "Grave"));

        assertFalse(ReglasNegocioServicio.requiereEvidenciaObligatoria("Leve"));
        assertTrue(ReglasNegocioServicio.requiereEvidenciaObligatoria("Moderado"));
        assertTrue(ReglasNegocioServicio.requiereEvidenciaObligatoria("Grave"));
    }

    @Test
    public void transicionesDeEstadoVehiculoRespetanEstadosOperativos() {
        assertTrue(ReglasNegocioServicio.esEstadoOperativoEditable("Disponible"));
        assertTrue(ReglasNegocioServicio.esEstadoOperativoEditable("En revisión"));
        assertTrue(ReglasNegocioServicio.esEstadoOperativoEditable("En revision"));
        assertTrue(ReglasNegocioServicio.esEstadoOperativoEditable("Mantenimiento"));

        assertFalse(ReglasNegocioServicio.esEstadoOperativoEditable("Reservado"));
        assertFalse(ReglasNegocioServicio.esEstadoOperativoEditable("Alquilado"));
        assertFalse(ReglasNegocioServicio.esEstadoOperativoEditable("Vendido"));
        assertFalse(ReglasNegocioServicio.esEstadoOperativoEditable("Inactivo"));

        assertTrue(ReglasNegocioServicio.esTransicionDesactivacionPermitida("Disponible", "Inactivo"));
        assertTrue(ReglasNegocioServicio.esTransicionDesactivacionPermitida("Mantenimiento", "Inactivo"));
        assertTrue(ReglasNegocioServicio.esTransicionDesactivacionPermitida("Inactivo", "Disponible"));
        assertFalse(ReglasNegocioServicio.esTransicionDesactivacionPermitida("Inactivo", "Mantenimiento"));
        assertFalse(ReglasNegocioServicio.esTransicionDesactivacionPermitida("Alquilado", "Inactivo"));
        assertFalse(ReglasNegocioServicio.esTransicionDesactivacionPermitida("Vendido", "Inactivo"));
    }

    @Test
    public void inspeccionSugiereIncidenciaSoloEnDevolucionConObservacionesORechazo() {
        assertTrue(ReglasNegocioServicio.sugiereIncidencia(5, "Devolución de Alquiler", "Con Observaciones"));
        assertTrue(ReglasNegocioServicio.sugiereIncidencia(5, "Devolución de Alquiler", "Rechazada"));
        assertFalse(ReglasNegocioServicio.sugiereIncidencia(5, "Devolución de Alquiler", "Aprobada"));
        assertFalse(ReglasNegocioServicio.sugiereIncidencia(5, "Entrega de Alquiler", "Con Observaciones"));
        assertFalse(ReglasNegocioServicio.sugiereIncidencia(null, "Devolución de Alquiler", "Rechazada"));

        assertTrue(ReglasNegocioServicio.esKilometrajeValido(15000, 15000));
        assertTrue(ReglasNegocioServicio.esKilometrajeValido(15100, 15000));
        assertFalse(ReglasNegocioServicio.esKilometrajeValido(14999, 15000));
    }

    @Test
    public void reglasDeEdadLicenciaYPeriodoAlquiler() {
        LocalDate ref = LocalDate.of(2026, 12, 21);
        assertTrue(ReglasNegocioServicio.cumpleEdadMinimaAlquiler(LocalDate.of(2005, 12, 21), ref));
        assertFalse(ReglasNegocioServicio.cumpleEdadMinimaAlquiler(LocalDate.of(2005, 12, 22), ref));

        assertTrue(ReglasNegocioServicio.esLicenciaValida("Q12345678"));
        assertFalse(ReglasNegocioServicio.esLicenciaValida("1234"));
        assertTrue(ReglasNegocioServicio.esLicenciaVigenteHasta(LocalDate.of(2027, 1, 1), ref));
        assertFalse(ReglasNegocioServicio.esLicenciaVigenteHasta(LocalDate.of(2026, 12, 20), ref));

        List<String> errores = new ArrayList<>();
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 21, 14, 0);
        ReglasNegocioServicio.validarPeriodoAlquiler(ahora.minusHours(1), ahora.minusHours(2), ahora, errores);
        assertEquals(2, errores.size());
    }
}
