package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.servicio.ProformaDatos;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface ProformaVentaDAO {

    ProformaDatos obtenerPorReservaId(int reservaId, String asesorRespaldo);

    ProformaDatos construirBorrador(
            int clienteId,
            int vehiculoId,
            int sucursalId,
            int modalidadId,
            BigDecimal precioAcordado,
            BigDecimal montoSeparacion,
            LocalDate fechaEntregaPactada,
            String nombreAsesor
    );
}
