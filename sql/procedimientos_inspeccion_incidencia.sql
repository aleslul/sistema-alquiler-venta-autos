-- =========================================================================
-- MÓDULOS: INSPECCIONES UNIFICADAS E INCIDENCIAS / PENALIDADES (Rama vehiculos)
-- Versión 2 — Blindaje completo (RF-08, RF-09, RF-12, RF-13, RF-20,
-- RN-08 a RN-13, RN-17 a RN-20, RN-25, RN-29)
-- NOTA (Azure SQL): Ejecuta este script conectado directamente a la base de
-- datos [SistemaAlquilerVentaAutos] (clic derecho sobre la BD -> Nueva consulta).
-- =========================================================================

-- =========================================================================
-- 1. AJUSTES SEGUROS DE ESQUEMA Y CATÁLOGOS BASE (solo si faltan)
-- =========================================================================

IF COL_LENGTH('dbo.Incidencia', 'Evidencia_URL') IS NOT NULL
BEGIN
    ALTER TABLE [dbo].[Incidencia]
        ALTER COLUMN [Evidencia_URL] VARCHAR(500) NULL;
END
GO

IF OBJECT_ID(N'[dbo].[Incidencia_Evidencia]', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Incidencia_Evidencia] (
        [Incidencia_Evidencia_ID] INT          IDENTITY(1,1) NOT NULL,
        [Incidencia_ID]           INT          NOT NULL,
        [Url]                     VARCHAR(500) NOT NULL,
        [Public_Id]               VARCHAR(255) NULL,
        [Fecha_Registro]          DATETIME2(0) NOT NULL CONSTRAINT [DF_Incidencia_Evidencia_Fecha] DEFAULT (SYSDATETIME()),
        CONSTRAINT [PK_Incidencia_Evidencia] PRIMARY KEY CLUSTERED ([Incidencia_Evidencia_ID] ASC),
        CONSTRAINT [FK_Incidencia_Evidencia_Incidencia] FOREIGN KEY ([Incidencia_ID])
            REFERENCES [dbo].[Incidencia]([Incidencia_ID]) ON DELETE CASCADE
    );
END
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = 'IX_Incidencia_Evidencia_Incidencia'
      AND object_id = OBJECT_ID(N'[dbo].[Incidencia_Evidencia]')
)
BEGIN
    CREATE NONCLUSTERED INDEX [IX_Incidencia_Evidencia_Incidencia]
        ON [dbo].[Incidencia_Evidencia]([Incidencia_ID], [Incidencia_Evidencia_ID] ASC);
END
GO

-- Semillas preventivas SOLO si alguna tabla catálogo estuviera vacía
IF NOT EXISTS (SELECT 1 FROM [dbo].[Tipo_Inspeccion])
BEGIN
    INSERT INTO [dbo].[Tipo_Inspeccion] ([Nombre])
    VALUES ('Entrega de Alquiler'), ('Devolución de Alquiler'), ('Pre-Entrega de Venta');
END
GO

IF NOT EXISTS (SELECT 1 FROM [dbo].[Nivel_Combustible])
BEGIN
    INSERT INTO [dbo].[Nivel_Combustible] ([Nombre])
    VALUES ('Vacío'), ('1/4'), ('1/2'), ('3/4'), ('Lleno');
END
GO

IF NOT EXISTS (SELECT 1 FROM [dbo].[Resultado_Inspeccion])
BEGIN
    INSERT INTO [dbo].[Resultado_Inspeccion] ([Nombre])
    VALUES ('Aprobada'), ('Con Observaciones'), ('Rechazada');
END
GO

IF NOT EXISTS (SELECT 1 FROM [dbo].[Gravedad_Incidencia])
BEGIN
    INSERT INTO [dbo].[Gravedad_Incidencia] ([Nombre])
    VALUES ('Leve'), ('Moderado'), ('Grave');
END
GO

-- =========================================================================
-- 2. PROCEDIMIENTOS DE CATÁLOGOS COMPARTIDOS (COMBOS)
-- =========================================================================

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_tipos_inspeccion]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT [Tipo_Inspeccion_ID], [Nombre]
    FROM [dbo].[Tipo_Inspeccion]
    ORDER BY [Tipo_Inspeccion_ID] ASC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_niveles_combustible]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT [Nivel_Combustible_ID], [Nombre]
    FROM [dbo].[Nivel_Combustible]
    ORDER BY [Nivel_Combustible_ID] ASC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_resultados_inspeccion]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT [Resultado_Inspeccion_ID], [Nombre]
    FROM [dbo].[Resultado_Inspeccion]
    ORDER BY [Resultado_Inspeccion_ID] ASC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_gravedades_incidencia]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT [Gravedad_Incidencia_ID], [Nombre]
    FROM [dbo].[Gravedad_Incidencia]
    ORDER BY [Gravedad_Incidencia_ID] ASC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_estados_pago]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT [Estado_Pago_ID], [Nombre]
    FROM [dbo].[Estado_Pago]
    ORDER BY [Estado_Pago_ID] ASC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_trabajadores_activos]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        t.[Trabajador_ID],                                      -- 0
        t.[Codigo_Empleado],                                    -- 1
        t.[Nombres] + ' ' + t.[Apellidos] AS [Nombre_Completo], -- 2
        rt.[Nombre] AS [Rol],                                   -- 3
        s.[Nombre]  AS [Sucursal]                               -- 4
    FROM [dbo].[Trabajador] t
    INNER JOIN [dbo].[Persona] p         ON p.[Persona_ID] = t.[Trabajador_ID]
    INNER JOIN [dbo].[Estado_Usuario] eu ON eu.[Estado_Usuario_ID] = p.[Estado_Usuario_ID]
    INNER JOIN [dbo].[Rol_Trabajador] rt ON rt.[Rol_Trabajador_ID] = t.[Rol_Trabajador_ID]
    INNER JOIN [dbo].[Sucursal] s        ON s.[Sucursal_ID] = t.[Sucursal_ID]
    WHERE eu.[Nombre] IN ('Activo', 'Activa')
    ORDER BY t.[Nombres] ASC, t.[Apellidos] ASC;
END
GO

-- =========================================================================
-- 3. PROCEDIMIENTOS ALMACENADOS: INSPECCIONES UNIFICADAS (CON BLINDAJE)
-- =========================================================================

-- Pares válidos Reserva + Vehículo pendientes de inspección (solo Confirmada o En curso)
-- Incluye datos de la Entrega previa y detección de retraso (RN-09) para Devolución
CREATE OR ALTER PROCEDURE [dbo].[sp_listar_reservas_vehiculos_inspeccion]
AS
BEGIN
    SET NOCOUNT ON;

    -- Reservas de Alquiler (Confirmada -> falta Entrega; En curso -> falta Devolución)
    SELECT
        r.[Reserva_ID],                                                               -- 0
        v.[Vehiculo_ID],                                                              -- 1
        r.[Tipo_Reserva],                                                             -- 2
        er.[Nombre] AS [Estado_Reserva],                                              -- 3
        COALESCE(cn.[Nombres] + ' ' + cn.[Apellidos], cj.[Razon_Social], 'Cliente') AS [Nombre_Cliente], -- 4
        v.[Placa],                                                                    -- 5
        v.[Identificador],                                                            -- 6
        m.[Nombre] + ' ' + mo.[Nombre] + ' (' + CAST(v.[Anio] AS VARCHAR(4)) + ')' AS [Vehiculo_Desc], -- 7
        v.[Kilometraje_Actual],                                                       -- 8
        ev.[Nombre] AS [Estado_Vehiculo],                                             -- 9
        CAST(CASE WHEN ent.[Inspeccion_ID] IS NOT NULL THEN 1 ELSE 0 END AS BIT) AS [Tiene_Entrega], -- 10
        ent.[Kilometraje]        AS [Km_Entrega],                                     -- 11
        ent.[Combustible_Entrega],                                                    -- 12
        ent.[Fecha_Hora]         AS [Fecha_Entrega],                                  -- 13
        ra.[Fecha_Hora_Dev_Prevista],                                                 -- 14
        CAST(CASE
            WHEN ent.[Inspeccion_ID] IS NOT NULL AND GETDATE() > ra.[Fecha_Hora_Dev_Prevista]
            THEN 1 ELSE 0
        END AS BIT) AS [En_Retraso]                                                   -- 15
    FROM [dbo].[Reserva] r
    INNER JOIN [dbo].[Reserva_Alquiler] ra        ON ra.[Reserva_ID] = r.[Reserva_ID]
    INNER JOIN [dbo].[Estado_Reserva] er          ON er.[Estado_Reserva_ID] = r.[Estado_Reserva_ID]
    INNER JOIN [dbo].[Detalle_Reserva_Alquiler] d ON d.[Reserva_ID] = r.[Reserva_ID]
    INNER JOIN [dbo].[Vehiculo] v                 ON v.[Vehiculo_ID] = d.[Vehiculo_ID]
    INNER JOIN [dbo].[Modelo] mo                  ON mo.[Modelo_ID] = v.[Modelo_ID]
    INNER JOIN [dbo].[Marca] m                    ON m.[Marca_ID] = mo.[Marca_ID]
    INNER JOIN [dbo].[Estado_Vehiculo] ev         ON ev.[Estado_Vehiculo_ID] = v.[Estado_Vehiculo_ID]
    LEFT  JOIN [dbo].[Cliente_Natural] cn         ON cn.[Cliente_ID] = r.[Cliente_ID]
    LEFT  JOIN [dbo].[Cliente_Juridico] cj        ON cj.[Cliente_ID] = r.[Cliente_ID]
    OUTER APPLY (
        SELECT TOP (1)
            i.[Inspeccion_ID],
            i.[Kilometraje],
            nc.[Nombre] AS [Combustible_Entrega],
            i.[Fecha_Hora]
        FROM [dbo].[Inspeccion] i
        INNER JOIN [dbo].[Tipo_Inspeccion] ti      ON ti.[Tipo_Inspeccion_ID] = i.[Tipo_Inspeccion_ID]
        INNER JOIN [dbo].[Resultado_Inspeccion] ri ON ri.[Resultado_Inspeccion_ID] = i.[Resultado_Inspeccion_ID]
        INNER JOIN [dbo].[Nivel_Combustible] nc    ON nc.[Nivel_Combustible_ID] = i.[Nivel_Combustible_ID]
        WHERE i.[Reserva_ID] = r.[Reserva_ID]
          AND i.[Vehiculo_ID] = v.[Vehiculo_ID]
          AND ti.[Nombre] LIKE N'%Entrega%'
          AND ti.[Nombre] NOT LIKE N'%Pre%'
          AND ti.[Nombre] NOT LIKE N'%Venta%'
          AND ri.[Nombre] NOT LIKE N'%Rechaz%'
        ORDER BY i.[Fecha_Hora] DESC
    ) ent
    WHERE r.[Tipo_Reserva] = 'Alquiler'
      AND er.[Nombre] IN (N'Confirmada', N'Confirmado', N'En curso')
      -- Excluir vehículos que ya tienen Devolución registrada en esta reserva
      AND NOT EXISTS (
          SELECT 1
          FROM [dbo].[Inspeccion] iDev
          INNER JOIN [dbo].[Tipo_Inspeccion] tiDev ON tiDev.[Tipo_Inspeccion_ID] = iDev.[Tipo_Inspeccion_ID]
          WHERE iDev.[Reserva_ID] = r.[Reserva_ID]
            AND iDev.[Vehiculo_ID] = v.[Vehiculo_ID]
            AND tiDev.[Nombre] LIKE N'%Devoluc%'
      )

    UNION ALL

    -- Reservas de Venta (Confirmada / En curso -> falta Pre-Entrega de Venta Aprobada)
    SELECT
        r.[Reserva_ID],                                                               -- 0
        v.[Vehiculo_ID],                                                              -- 1
        r.[Tipo_Reserva],                                                             -- 2
        er.[Nombre] AS [Estado_Reserva],                                              -- 3
        COALESCE(cn.[Nombres] + ' ' + cn.[Apellidos], cj.[Razon_Social], 'Cliente') AS [Nombre_Cliente], -- 4
        v.[Placa],                                                                    -- 5
        v.[Identificador],                                                            -- 6
        m.[Nombre] + ' ' + mo.[Nombre] + ' (' + CAST(v.[Anio] AS VARCHAR(4)) + ')' AS [Vehiculo_Desc], -- 7
        v.[Kilometraje_Actual],                                                       -- 8
        ev.[Nombre] AS [Estado_Vehiculo],                                             -- 9
        CAST(0 AS BIT) AS [Tiene_Entrega],                                            -- 10
        CAST(NULL AS INT)          AS [Km_Entrega],                                   -- 11
        CAST(NULL AS VARCHAR(30))  AS [Combustible_Entrega],                          -- 12
        CAST(NULL AS DATETIME)     AS [Fecha_Entrega],                                -- 13
        CAST(NULL AS DATETIME)     AS [Fecha_Hora_Dev_Prevista],                      -- 14
        CAST(0 AS BIT)             AS [En_Retraso]                                    -- 15
    FROM [dbo].[Reserva] r
    INNER JOIN [dbo].[Estado_Reserva] er   ON er.[Estado_Reserva_ID] = r.[Estado_Reserva_ID]
    INNER JOIN [dbo].[Reserva_Venta] rv    ON rv.[Reserva_ID] = r.[Reserva_ID]
    INNER JOIN [dbo].[Vehiculo] v          ON v.[Vehiculo_ID] = rv.[Vehiculo_ID]
    INNER JOIN [dbo].[Modelo] mo           ON mo.[Modelo_ID] = v.[Modelo_ID]
    INNER JOIN [dbo].[Marca] m             ON m.[Marca_ID] = mo.[Marca_ID]
    INNER JOIN [dbo].[Estado_Vehiculo] ev  ON ev.[Estado_Vehiculo_ID] = v.[Estado_Vehiculo_ID]
    LEFT  JOIN [dbo].[Cliente_Natural] cn  ON cn.[Cliente_ID] = r.[Cliente_ID]
    LEFT  JOIN [dbo].[Cliente_Juridico] cj ON cj.[Cliente_ID] = r.[Cliente_ID]
    WHERE r.[Tipo_Reserva] = 'Venta'
      AND er.[Nombre] IN (N'Confirmada', N'Confirmado', N'En curso')
      -- Excluir ventas que ya aprobaron su inspección Pre-Entrega
      AND NOT EXISTS (
          SELECT 1
          FROM [dbo].[Inspeccion] iPre
          INNER JOIN [dbo].[Tipo_Inspeccion] tiPre      ON tiPre.[Tipo_Inspeccion_ID] = iPre.[Tipo_Inspeccion_ID]
          INNER JOIN [dbo].[Resultado_Inspeccion] riPre ON riPre.[Resultado_Inspeccion_ID] = iPre.[Resultado_Inspeccion_ID]
          WHERE iPre.[Reserva_ID] = r.[Reserva_ID]
            AND iPre.[Vehiculo_ID] = v.[Vehiculo_ID]
            AND (tiPre.[Nombre] LIKE N'%Pre%' OR tiPre.[Nombre] LIKE N'%Venta%')
            AND riPre.[Nombre] LIKE N'%Aprobad%'
      )

    ORDER BY [Reserva_ID] DESC, [Vehiculo_ID] ASC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_inspecciones_completo]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        i.[Inspeccion_ID],                                                            -- 0
        i.[Reserva_ID],                                                               -- 1
        i.[Vehiculo_ID],                                                              -- 2
        i.[Trabajador_ID],                                                            -- 3
        i.[Tipo_Inspeccion_ID],                                                       -- 4
        i.[Nivel_Combustible_ID],                                                     -- 5
        i.[Resultado_Inspeccion_ID],                                                  -- 6
        i.[Kilometraje],                                                              -- 7
        i.[Fecha_Hora],                                                               -- 8
        i.[Observaciones],                                                            -- 9
        r.[Tipo_Reserva],                                                             -- 10
        COALESCE(cn.[Nombres] + ' ' + cn.[Apellidos], cj.[Razon_Social], 'Cliente') AS [Nombre_Cliente], -- 11
        v.[Placa],                                                                    -- 12
        v.[Identificador],                                                            -- 13
        m.[Nombre] + ' ' + mo.[Nombre] + ' (' + CAST(v.[Anio] AS VARCHAR(4)) + ')' AS [Vehiculo_Desc], -- 14
        t.[Nombres] + ' ' + t.[Apellidos] AS [Nombre_Trabajador],                     -- 15
        ti.[Nombre] AS [Nombre_Tipo],                                                 -- 16
        nc.[Nombre] AS [Nombre_Combustible],                                          -- 17
        ri.[Nombre] AS [Nombre_Resultado],                                            -- 18
        d.[Detalle_Alquiler_ID]                                                       -- 19 (para puente directo a Incidencia)
    FROM [dbo].[Inspeccion] i
    INNER JOIN [dbo].[Reserva] r                  ON r.[Reserva_ID] = i.[Reserva_ID]
    INNER JOIN [dbo].[Vehiculo] v                 ON v.[Vehiculo_ID] = i.[Vehiculo_ID]
    INNER JOIN [dbo].[Modelo] mo                  ON mo.[Modelo_ID] = v.[Modelo_ID]
    INNER JOIN [dbo].[Marca] m                    ON m.[Marca_ID] = mo.[Marca_ID]
    INNER JOIN [dbo].[Trabajador] t               ON t.[Trabajador_ID] = i.[Trabajador_ID]
    INNER JOIN [dbo].[Tipo_Inspeccion] ti         ON ti.[Tipo_Inspeccion_ID] = i.[Tipo_Inspeccion_ID]
    INNER JOIN [dbo].[Nivel_Combustible] nc       ON nc.[Nivel_Combustible_ID] = i.[Nivel_Combustible_ID]
    INNER JOIN [dbo].[Resultado_Inspeccion] ri    ON ri.[Resultado_Inspeccion_ID] = i.[Resultado_Inspeccion_ID]
    LEFT  JOIN [dbo].[Detalle_Reserva_Alquiler] d ON d.[Reserva_ID] = i.[Reserva_ID] AND d.[Vehiculo_ID] = i.[Vehiculo_ID]
    LEFT  JOIN [dbo].[Cliente_Natural] cn         ON cn.[Cliente_ID] = r.[Cliente_ID]
    LEFT  JOIN [dbo].[Cliente_Juridico] cj        ON cj.[Cliente_ID] = r.[Cliente_ID]
    ORDER BY i.[Fecha_Hora] DESC, i.[Inspeccion_ID] DESC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_obtener_inspeccion]
    @Inspeccion_ID INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        i.[Inspeccion_ID],                                                            -- 0
        i.[Reserva_ID],                                                               -- 1
        i.[Vehiculo_ID],                                                              -- 2
        i.[Trabajador_ID],                                                            -- 3
        i.[Tipo_Inspeccion_ID],                                                       -- 4
        i.[Nivel_Combustible_ID],                                                     -- 5
        i.[Resultado_Inspeccion_ID],                                                  -- 6
        i.[Kilometraje],                                                              -- 7
        i.[Fecha_Hora],                                                               -- 8
        i.[Observaciones],                                                            -- 9
        r.[Tipo_Reserva],                                                             -- 10
        COALESCE(cn.[Nombres] + ' ' + cn.[Apellidos], cj.[Razon_Social], 'Cliente') AS [Nombre_Cliente], -- 11
        v.[Placa],                                                                    -- 12
        v.[Identificador],                                                            -- 13
        m.[Nombre] + ' ' + mo.[Nombre] + ' (' + CAST(v.[Anio] AS VARCHAR(4)) + ')' AS [Vehiculo_Desc], -- 14
        t.[Nombres] + ' ' + t.[Apellidos] AS [Nombre_Trabajador],                     -- 15
        ti.[Nombre] AS [Nombre_Tipo],                                                 -- 16
        nc.[Nombre] AS [Nombre_Combustible],                                          -- 17
        ri.[Nombre] AS [Nombre_Resultado],                                            -- 18
        d.[Detalle_Alquiler_ID]                                                       -- 19
    FROM [dbo].[Inspeccion] i
    INNER JOIN [dbo].[Reserva] r                  ON r.[Reserva_ID] = i.[Reserva_ID]
    INNER JOIN [dbo].[Vehiculo] v                 ON v.[Vehiculo_ID] = i.[Vehiculo_ID]
    INNER JOIN [dbo].[Modelo] mo                  ON mo.[Modelo_ID] = v.[Modelo_ID]
    INNER JOIN [dbo].[Marca] m                    ON m.[Marca_ID] = mo.[Marca_ID]
    INNER JOIN [dbo].[Trabajador] t               ON t.[Trabajador_ID] = i.[Trabajador_ID]
    INNER JOIN [dbo].[Tipo_Inspeccion] ti         ON ti.[Tipo_Inspeccion_ID] = i.[Tipo_Inspeccion_ID]
    INNER JOIN [dbo].[Nivel_Combustible] nc       ON nc.[Nivel_Combustible_ID] = i.[Nivel_Combustible_ID]
    INNER JOIN [dbo].[Resultado_Inspeccion] ri    ON ri.[Resultado_Inspeccion_ID] = i.[Resultado_Inspeccion_ID]
    LEFT  JOIN [dbo].[Detalle_Reserva_Alquiler] d ON d.[Reserva_ID] = i.[Reserva_ID] AND d.[Vehiculo_ID] = i.[Vehiculo_ID]
    LEFT  JOIN [dbo].[Cliente_Natural] cn         ON cn.[Cliente_ID] = r.[Cliente_ID]
    LEFT  JOIN [dbo].[Cliente_Juridico] cj        ON cj.[Cliente_ID] = r.[Cliente_ID]
    WHERE i.[Inspeccion_ID] = @Inspeccion_ID;
END
GO

-- Inserta inspección con blindaje de secuencia, anti-duplicados, Movimiento_Flota (RF-12/RN-17)
-- y transición automática de Kilometraje_Actual y Estado_Vehiculo (RN-08, RN-25, RN-29)
CREATE OR ALTER PROCEDURE [dbo].[sp_insertar_inspeccion]
    @Reserva_ID              INT,
    @Vehiculo_ID             INT,
    @Trabajador_ID           INT,
    @Tipo_Inspeccion_ID      INT,
    @Nivel_Combustible_ID    INT,
    @Resultado_Inspeccion_ID INT,
    @Kilometraje             INT,
    @Observaciones           VARCHAR(MAX) = NULL,
    @Inspeccion_ID           INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    DECLARE @propia BIT = CASE WHEN @@TRANCOUNT = 0 THEN 1 ELSE 0 END;

    BEGIN TRY
        IF @propia = 1 BEGIN TRANSACTION;

        -- 1. Validar reserva y su estado operativo
        DECLARE @TipoReserva VARCHAR(20);
        DECLARE @EstadoReservaNombre NVARCHAR(50);
        SELECT @TipoReserva = r.[Tipo_Reserva], @EstadoReservaNombre = er.[Nombre]
        FROM [dbo].[Reserva] r
        INNER JOIN [dbo].[Estado_Reserva] er ON er.[Estado_Reserva_ID] = r.[Estado_Reserva_ID]
        WHERE r.[Reserva_ID] = @Reserva_ID;

        IF @TipoReserva IS NULL
            THROW 50101, N'La reserva seleccionada no existe.', 1;

        IF @EstadoReservaNombre NOT IN (N'Confirmada', N'Confirmado', N'En curso')
            THROW 50110, N'Solo se pueden registrar inspecciones sobre reservas en estado Confirmada o En curso.', 1;

        -- Validar correspondencia Reserva <-> Vehículo
        IF @TipoReserva = 'Alquiler' AND NOT EXISTS (
            SELECT 1 FROM [dbo].[Detalle_Reserva_Alquiler]
            WHERE [Reserva_ID] = @Reserva_ID AND [Vehiculo_ID] = @Vehiculo_ID
        )
            THROW 50102, N'El vehículo seleccionado no pertenece a la reserva de alquiler indicada.', 1;

        IF @TipoReserva = 'Venta' AND NOT EXISTS (
            SELECT 1 FROM [dbo].[Reserva_Venta]
            WHERE [Reserva_ID] = @Reserva_ID AND [Vehiculo_ID] = @Vehiculo_ID
        )
            THROW 50103, N'El vehículo seleccionado no pertenece a la reserva de venta indicada.', 1;

        -- 2. Resolver nombres de tipo y resultado
        DECLARE @NombreTipo      NVARCHAR(50) = (SELECT [Nombre] FROM [dbo].[Tipo_Inspeccion] WHERE [Tipo_Inspeccion_ID] = @Tipo_Inspeccion_ID);
        DECLARE @NombreResultado NVARCHAR(30) = (SELECT [Nombre] FROM [dbo].[Resultado_Inspeccion] WHERE [Resultado_Inspeccion_ID] = @Resultado_Inspeccion_ID);

        IF @NombreTipo IS NULL OR @NombreResultado IS NULL
            THROW 50111, N'El tipo o resultado de inspección seleccionado no existe.', 1;

        DECLARE @EsDevolucion BIT = CASE WHEN @NombreTipo LIKE N'%Devoluc%' THEN 1 ELSE 0 END;
        DECLARE @EsPreVenta   BIT = CASE WHEN (@NombreTipo LIKE N'%Pre%' OR @NombreTipo LIKE N'%Venta%') THEN 1 ELSE 0 END;
        DECLARE @EsEntregaAlq BIT = CASE WHEN (@NombreTipo LIKE N'%Entrega%' AND @EsPreVenta = 0) THEN 1 ELSE 0 END;

        -- 3. Validar compatibilidad modalidad <-> tipo y secuencia anti-duplicados
        IF @TipoReserva = 'Venta' AND @EsPreVenta = 0
            THROW 50112, N'Para una reserva de Venta solo corresponde una inspección de tipo Pre-Entrega de Venta.', 1;

        IF @TipoReserva = 'Alquiler' AND @EsPreVenta = 1
            THROW 50113, N'No se puede registrar una Pre-Entrega de Venta sobre una reserva de Alquiler.', 1;

        IF @EsEntregaAlq = 1
        BEGIN
            IF EXISTS (
                SELECT 1
                FROM [dbo].[Inspeccion] i
                INNER JOIN [dbo].[Tipo_Inspeccion] ti      ON ti.[Tipo_Inspeccion_ID] = i.[Tipo_Inspeccion_ID]
                INNER JOIN [dbo].[Resultado_Inspeccion] ri ON ri.[Resultado_Inspeccion_ID] = i.[Resultado_Inspeccion_ID]
                WHERE i.[Reserva_ID] = @Reserva_ID AND i.[Vehiculo_ID] = @Vehiculo_ID
                  AND ti.[Nombre] LIKE N'%Entrega%' AND ti.[Nombre] NOT LIKE N'%Pre%' AND ti.[Nombre] NOT LIKE N'%Venta%'
                  AND ri.[Nombre] NOT LIKE N'%Rechaz%'
            )
                THROW 50106, N'Este vehículo ya cuenta con una inspección de Entrega de Alquiler registrada para esta reserva.', 1;
        END

        IF @EsDevolucion = 1
        BEGIN
            IF NOT EXISTS (
                SELECT 1
                FROM [dbo].[Inspeccion] i
                INNER JOIN [dbo].[Tipo_Inspeccion] ti      ON ti.[Tipo_Inspeccion_ID] = i.[Tipo_Inspeccion_ID]
                INNER JOIN [dbo].[Resultado_Inspeccion] ri ON ri.[Resultado_Inspeccion_ID] = i.[Resultado_Inspeccion_ID]
                WHERE i.[Reserva_ID] = @Reserva_ID AND i.[Vehiculo_ID] = @Vehiculo_ID
                  AND ti.[Nombre] LIKE N'%Entrega%' AND ti.[Nombre] NOT LIKE N'%Pre%' AND ti.[Nombre] NOT LIKE N'%Venta%'
                  AND ri.[Nombre] NOT LIKE N'%Rechaz%'
            )
                THROW 50107, N'No se puede registrar la devolución sin una inspección previa de Entrega de Alquiler.', 1;

            IF EXISTS (
                SELECT 1
                FROM [dbo].[Inspeccion] i
                INNER JOIN [dbo].[Tipo_Inspeccion] ti ON ti.[Tipo_Inspeccion_ID] = i.[Tipo_Inspeccion_ID]
                WHERE i.[Reserva_ID] = @Reserva_ID AND i.[Vehiculo_ID] = @Vehiculo_ID
                  AND ti.[Nombre] LIKE N'%Devoluc%'
            )
                THROW 50108, N'Este vehículo ya cuenta con una inspección de Devolución de Alquiler en esta reserva.', 1;
        END

        IF @EsPreVenta = 1
        BEGIN
            IF EXISTS (
                SELECT 1
                FROM [dbo].[Inspeccion] i
                INNER JOIN [dbo].[Tipo_Inspeccion] ti      ON ti.[Tipo_Inspeccion_ID] = i.[Tipo_Inspeccion_ID]
                INNER JOIN [dbo].[Resultado_Inspeccion] ri ON ri.[Resultado_Inspeccion_ID] = i.[Resultado_Inspeccion_ID]
                WHERE i.[Reserva_ID] = @Reserva_ID AND i.[Vehiculo_ID] = @Vehiculo_ID
                  AND (ti.[Nombre] LIKE N'%Pre%' OR ti.[Nombre] LIKE N'%Venta%')
                  AND ri.[Nombre] LIKE N'%Aprobad%'
            )
                THROW 50109, N'Esta reserva de venta ya cuenta con una inspección Pre-Entrega Aprobada.', 1;
        END

        -- 4. Validar kilometraje no menor al actual del vehículo
        DECLARE @KmActual INT, @SucActual INT;
        SELECT @KmActual = [Kilometraje_Actual], @SucActual = [Sucursal_Actual_ID]
        FROM [dbo].[Vehiculo]
        WHERE [Vehiculo_ID] = @Vehiculo_ID;

        IF @KmActual IS NULL
            THROW 50104, N'El vehículo seleccionado no existe.', 1;

        IF @Kilometraje < @KmActual
            THROW 50105, N'El kilometraje verificado no puede ser menor al kilometraje actual del vehículo.', 1;

        -- 5. Insertar registro de inspección
        INSERT INTO [dbo].[Inspeccion] (
            [Reserva_ID], [Vehiculo_ID], [Trabajador_ID],
            [Tipo_Inspeccion_ID], [Nivel_Combustible_ID], [Resultado_Inspeccion_ID],
            [Kilometraje], [Fecha_Hora], [Observaciones]
        )
        VALUES (
            @Reserva_ID, @Vehiculo_ID, @Trabajador_ID,
            @Tipo_Inspeccion_ID, @Nivel_Combustible_ID, @Resultado_Inspeccion_ID,
            @Kilometraje, GETDATE(), NULLIF(LTRIM(RTRIM(@Observaciones)), '')
        );
        SET @Inspeccion_ID = SCOPE_IDENTITY();

        -- 6. Actualizar kilometraje actual del vehículo
        UPDATE [dbo].[Vehiculo]
        SET [Kilometraje_Actual] = @Kilometraje
        WHERE [Vehiculo_ID] = @Vehiculo_ID;

        -- 7. Transición de estado + Registro automático en Movimiento_Flota (RF-12 / RN-17)
        DECLARE @NuevoEstadoVehNombre NVARCHAR(50) = NULL;
        DECLARE @TipoMovNombre        VARCHAR(50)  = NULL;
        DECLARE @MotivoMov            VARCHAR(100) = NULL;
        DECLARE @SucursalMov          INT          = @SucActual;

        IF @NombreResultado LIKE N'%Rechaz%'
        BEGIN
            SET @NuevoEstadoVehNombre = N'Mantenimiento';

            -- Si fue Devolución rechazada por daño grave, el auto igual reingresó físicamente a la sucursal
            IF @EsDevolucion = 1
            BEGIN
                DECLARE @SucDevRech INT = (SELECT [Sucursal_Devolucion_ID] FROM [dbo].[Reserva_Alquiler] WHERE [Reserva_ID] = @Reserva_ID);
                IF @SucDevRech IS NOT NULL
                BEGIN
                    SET @SucursalMov = @SucDevRech;
                    UPDATE [dbo].[Vehiculo] SET [Sucursal_Actual_ID] = @SucDevRech WHERE [Vehiculo_ID] = @Vehiculo_ID;
                    UPDATE [dbo].[Reserva_Alquiler] SET [Fecha_Hora_Dev_Real] = ISNULL([Fecha_Hora_Dev_Real], GETDATE()) WHERE [Reserva_ID] = @Reserva_ID;
                END
                SET @TipoMovNombre = 'Ingreso por Devolución';
                SET @MotivoMov     = 'Devolución de alquiler con inspección rechazada (pasa a Mantenimiento)';
            END
        END
        ELSE IF @EsDevolucion = 1
        BEGIN
            DECLARE @SucDev INT = (SELECT [Sucursal_Devolucion_ID] FROM [dbo].[Reserva_Alquiler] WHERE [Reserva_ID] = @Reserva_ID);
            IF @SucDev IS NOT NULL
            BEGIN
                SET @SucursalMov = @SucDev;
                UPDATE [dbo].[Vehiculo] SET [Sucursal_Actual_ID] = @SucDev WHERE [Vehiculo_ID] = @Vehiculo_ID;
                UPDATE [dbo].[Reserva_Alquiler] SET [Fecha_Hora_Dev_Real] = ISNULL([Fecha_Hora_Dev_Real], GETDATE()) WHERE [Reserva_ID] = @Reserva_ID;
            END

            SET @TipoMovNombre = 'Ingreso por Devolución';
            IF @NombreResultado LIKE N'%Observ%'
            BEGIN
                SET @NuevoEstadoVehNombre = N'En revisión';
                SET @MotivoMov = 'Devolución de alquiler con observaciones';
            END
            ELSE
            BEGIN
                SET @NuevoEstadoVehNombre = N'Disponible';
                SET @MotivoMov = 'Devolución de alquiler aprobada';
            END
        END
        ELSE IF @EsEntregaAlq = 1
        BEGIN
            DECLARE @SucRec INT = (SELECT [Sucursal_Recogida_ID] FROM [dbo].[Reserva_Alquiler] WHERE [Reserva_ID] = @Reserva_ID);
            IF @SucRec IS NOT NULL SET @SucursalMov = @SucRec;

            SET @NuevoEstadoVehNombre = N'Alquilado';
            SET @TipoMovNombre = 'Salida por Alquiler';
            SET @MotivoMov     = 'Entrega de vehículo al cliente por reserva #' + CAST(@Reserva_ID AS VARCHAR(15));

            DECLARE @EstadoReservaEnCurso INT = (
                SELECT TOP 1 [Estado_Reserva_ID]
                FROM [dbo].[Estado_Reserva]
                WHERE [Nombre] LIKE N'%curso%'
            );
            IF @EstadoReservaEnCurso IS NOT NULL
            BEGIN
                UPDATE [dbo].[Reserva]
                SET [Estado_Reserva_ID] = @EstadoReservaEnCurso
                WHERE [Reserva_ID] = @Reserva_ID;
            END
        END
        ELSE IF @EsPreVenta = 1
        BEGIN
            -- RF-20 / RN-29: Pre-Entrega Con Observaciones pasa a En revisión hasta subsanarse; Aprobada queda Reservado
            IF @NombreResultado LIKE N'%Observ%'
                SET @NuevoEstadoVehNombre = N'En revisión';
            ELSE
                SET @NuevoEstadoVehNombre = N'Reservado';
        END

        -- Aplicar cambio de estado del vehículo
        IF @NuevoEstadoVehNombre IS NOT NULL
        BEGIN
            DECLARE @NuevoEstadoVehID INT = (
                SELECT TOP 1 [Estado_Vehiculo_ID]
                FROM [dbo].[Estado_Vehiculo]
                WHERE [Nombre] = @NuevoEstadoVehNombre
                   OR (@NuevoEstadoVehNombre = N'En revisión' AND [Nombre] IN (N'En revisión', N'En revision'))
            );

            IF @NuevoEstadoVehID IS NOT NULL
            BEGIN
                UPDATE [dbo].[Vehiculo]
                SET [Estado_Vehiculo_ID] = @NuevoEstadoVehID
                WHERE [Vehiculo_ID] = @Vehiculo_ID;
            END
        END

        -- Insertar registro en Movimiento_Flota si corresponde (RF-12 / RN-17)
        IF @TipoMovNombre IS NOT NULL AND @SucursalMov IS NOT NULL
        BEGIN
            DECLARE @TipoMovID INT = (
                SELECT TOP 1 [Tipo_Movimiento_ID]
                FROM [dbo].[Tipo_Movimiento]
                WHERE [Nombre] = @TipoMovNombre
            );
            IF @TipoMovID IS NULL
            BEGIN
                INSERT INTO [dbo].[Tipo_Movimiento] ([Nombre]) VALUES (@TipoMovNombre);
                SET @TipoMovID = SCOPE_IDENTITY();
            END

            INSERT INTO [dbo].[Movimiento_Flota] (
                [Vehiculo_ID], [Sucursal_ID], [Reserva_ID], [Trabajador_ID],
                [Tipo_Movimiento_ID], [Motivo], [Fecha_Hora_Movimiento]
            )
            VALUES (
                @Vehiculo_ID, @SucursalMov, @Reserva_ID, @Trabajador_ID,
                @TipoMovID, @MotivoMov, GETDATE()
            );
        END

        IF @propia = 1 COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @propia = 1 AND @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END
GO

-- =========================================================================
-- 4. PROCEDIMIENTOS ALMACENADOS: INCIDENCIAS, PENALIDADES Y EVIDENCIAS
-- =========================================================================

-- Solo alquileres que YA SALIERON (En curso o Finalizada/Finalizado, o con Entrega previa)
CREATE OR ALTER PROCEDURE [dbo].[sp_listar_detalles_alquiler_incidencia]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        d.[Detalle_Alquiler_ID],                                                      -- 0
        r.[Reserva_ID],                                                               -- 1
        v.[Vehiculo_ID],                                                              -- 2
        er.[Nombre] AS [Estado_Reserva],                                              -- 3
        COALESCE(cn.[Nombres] + ' ' + cn.[Apellidos], cj.[Razon_Social], 'Cliente') AS [Nombre_Cliente], -- 4
        v.[Placa],                                                                    -- 5
        v.[Identificador],                                                            -- 6
        m.[Nombre] + ' ' + mo.[Nombre] + ' (' + CAST(v.[Anio] AS VARCHAR(4)) + ')' AS [Vehiculo_Desc], -- 7
        d.[Subtotal_Vehiculo]                                                         -- 8
    FROM [dbo].[Detalle_Reserva_Alquiler] d
    INNER JOIN [dbo].[Reserva] r          ON r.[Reserva_ID] = d.[Reserva_ID]
    INNER JOIN [dbo].[Estado_Reserva] er  ON er.[Estado_Reserva_ID] = r.[Estado_Reserva_ID]
    INNER JOIN [dbo].[Vehiculo] v         ON v.[Vehiculo_ID] = d.[Vehiculo_ID]
    INNER JOIN [dbo].[Modelo] mo          ON mo.[Modelo_ID] = v.[Modelo_ID]
    INNER JOIN [dbo].[Marca] m            ON m.[Marca_ID] = mo.[Marca_ID]
    LEFT  JOIN [dbo].[Cliente_Natural] cn  ON cn.[Cliente_ID] = r.[Cliente_ID]
    LEFT  JOIN [dbo].[Cliente_Juridico] cj ON cj.[Cliente_ID] = r.[Cliente_ID]
    WHERE er.[Nombre] IN (N'En curso', N'Finalizada', N'Finalizado')
       OR EXISTS (
           SELECT 1
           FROM [dbo].[Inspeccion] i
           INNER JOIN [dbo].[Tipo_Inspeccion] ti      ON ti.[Tipo_Inspeccion_ID] = i.[Tipo_Inspeccion_ID]
           INNER JOIN [dbo].[Resultado_Inspeccion] ri ON ri.[Resultado_Inspeccion_ID] = i.[Resultado_Inspeccion_ID]
           WHERE i.[Reserva_ID] = d.[Reserva_ID] AND i.[Vehiculo_ID] = d.[Vehiculo_ID]
             AND ti.[Nombre] LIKE N'%Entrega%' AND ti.[Nombre] NOT LIKE N'%Pre%'
             AND ri.[Nombre] NOT LIKE N'%Rechaz%'
       )
    ORDER BY r.[Reserva_ID] DESC, d.[Detalle_Alquiler_ID] DESC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_incidencias_completo]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        inc.[Incidencia_ID],                                                          -- 0
        inc.[Detalle_Alquiler_ID],                                                    -- 1
        d.[Reserva_ID],                                                               -- 2
        d.[Vehiculo_ID],                                                              -- 3
        inc.[Trabajador_ID],                                                          -- 4
        inc.[Gravedad_ID],                                                            -- 5
        inc.[Estado_Pago_ID],                                                         -- 6
        inc.[Descripcion],                                                            -- 7
        COALESCE(evImg.[Url], inc.[Evidencia_URL]) AS [Evidencia_URL],                -- 8
        inc.[Costo_Penalidad],                                                        -- 9
        d.[Subtotal_Vehiculo],                                                        -- 10
        COALESCE(cn.[Nombres] + ' ' + cn.[Apellidos], cj.[Razon_Social], 'Cliente') AS [Nombre_Cliente], -- 11
        v.[Placa],                                                                    -- 12
        v.[Identificador],                                                            -- 13
        m.[Nombre] + ' ' + mo.[Nombre] + ' (' + CAST(v.[Anio] AS VARCHAR(4)) + ')' AS [Vehiculo_Desc], -- 14
        t.[Nombres] + ' ' + t.[Apellidos] AS [Nombre_Trabajador],                     -- 15
        g.[Nombre]  AS [Nombre_Gravedad],                                             -- 16
        ep.[Nombre] AS [Nombre_Estado_Pago],                                          -- 17
        (SELECT COUNT(*) FROM [dbo].[Incidencia_Evidencia] ie WHERE ie.[Incidencia_ID] = inc.[Incidencia_ID]) AS [Total_Evidencias] -- 18
    FROM [dbo].[Incidencia] inc
    INNER JOIN [dbo].[Detalle_Reserva_Alquiler] d ON d.[Detalle_Alquiler_ID] = inc.[Detalle_Alquiler_ID]
    INNER JOIN [dbo].[Reserva] r                  ON r.[Reserva_ID] = d.[Reserva_ID]
    INNER JOIN [dbo].[Vehiculo] v                 ON v.[Vehiculo_ID] = d.[Vehiculo_ID]
    INNER JOIN [dbo].[Modelo] mo                  ON mo.[Modelo_ID] = v.[Modelo_ID]
    INNER JOIN [dbo].[Marca] m                    ON m.[Marca_ID] = mo.[Marca_ID]
    INNER JOIN [dbo].[Trabajador] t               ON t.[Trabajador_ID] = inc.[Trabajador_ID]
    INNER JOIN [dbo].[Gravedad_Incidencia] g      ON g.[Gravedad_Incidencia_ID] = inc.[Gravedad_ID]
    INNER JOIN [dbo].[Estado_Pago] ep             ON ep.[Estado_Pago_ID] = inc.[Estado_Pago_ID]
    LEFT  JOIN [dbo].[Cliente_Natural] cn         ON cn.[Cliente_ID] = r.[Cliente_ID]
    LEFT  JOIN [dbo].[Cliente_Juridico] cj        ON cj.[Cliente_ID] = r.[Cliente_ID]
    OUTER APPLY (
        SELECT TOP (1) ie.[Url]
        FROM [dbo].[Incidencia_Evidencia] ie
        WHERE ie.[Incidencia_ID] = inc.[Incidencia_ID]
        ORDER BY ie.[Incidencia_Evidencia_ID] ASC
    ) evImg
    ORDER BY inc.[Incidencia_ID] DESC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_obtener_incidencia]
    @Incidencia_ID INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        inc.[Incidencia_ID],                                                          -- 0
        inc.[Detalle_Alquiler_ID],                                                    -- 1
        d.[Reserva_ID],                                                               -- 2
        d.[Vehiculo_ID],                                                              -- 3
        inc.[Trabajador_ID],                                                          -- 4
        inc.[Gravedad_ID],                                                            -- 5
        inc.[Estado_Pago_ID],                                                         -- 6
        inc.[Descripcion],                                                            -- 7
        COALESCE(evImg.[Url], inc.[Evidencia_URL]) AS [Evidencia_URL],                -- 8
        inc.[Costo_Penalidad],                                                        -- 9
        d.[Subtotal_Vehiculo],                                                        -- 10
        COALESCE(cn.[Nombres] + ' ' + cn.[Apellidos], cj.[Razon_Social], 'Cliente') AS [Nombre_Cliente], -- 11
        v.[Placa],                                                                    -- 12
        v.[Identificador],                                                            -- 13
        m.[Nombre] + ' ' + mo.[Nombre] + ' (' + CAST(v.[Anio] AS VARCHAR(4)) + ')' AS [Vehiculo_Desc], -- 14
        t.[Nombres] + ' ' + t.[Apellidos] AS [Nombre_Trabajador],                     -- 15
        g.[Nombre]  AS [Nombre_Gravedad],                                             -- 16
        ep.[Nombre] AS [Nombre_Estado_Pago],                                          -- 17
        (SELECT COUNT(*) FROM [dbo].[Incidencia_Evidencia] ie WHERE ie.[Incidencia_ID] = inc.[Incidencia_ID]) AS [Total_Evidencias] -- 18
    FROM [dbo].[Incidencia] inc
    INNER JOIN [dbo].[Detalle_Reserva_Alquiler] d ON d.[Detalle_Alquiler_ID] = inc.[Detalle_Alquiler_ID]
    INNER JOIN [dbo].[Reserva] r                  ON r.[Reserva_ID] = d.[Reserva_ID]
    INNER JOIN [dbo].[Vehiculo] v                 ON v.[Vehiculo_ID] = d.[Vehiculo_ID]
    INNER JOIN [dbo].[Modelo] mo                  ON mo.[Modelo_ID] = v.[Modelo_ID]
    INNER JOIN [dbo].[Marca] m                    ON m.[Marca_ID] = mo.[Marca_ID]
    INNER JOIN [dbo].[Trabajador] t               ON t.[Trabajador_ID] = inc.[Trabajador_ID]
    INNER JOIN [dbo].[Gravedad_Incidencia] g      ON g.[Gravedad_Incidencia_ID] = inc.[Gravedad_ID]
    INNER JOIN [dbo].[Estado_Pago] ep             ON ep.[Estado_Pago_ID] = inc.[Estado_Pago_ID]
    LEFT  JOIN [dbo].[Cliente_Natural] cn         ON cn.[Cliente_ID] = r.[Cliente_ID]
    LEFT  JOIN [dbo].[Cliente_Juridico] cj        ON cj.[Cliente_ID] = r.[Cliente_ID]
    OUTER APPLY (
        SELECT TOP (1) ie.[Url]
        FROM [dbo].[Incidencia_Evidencia] ie
        WHERE ie.[Incidencia_ID] = inc.[Incidencia_ID]
        ORDER BY ie.[Incidencia_Evidencia_ID] ASC
    ) evImg
    WHERE inc.[Incidencia_ID] = @Incidencia_ID;
END
GO

-- Inserta incidencia calculando penalidad (RN-18..20) y bloqueando vehículo si es Moderado/Grave (RN-13)
CREATE OR ALTER PROCEDURE [dbo].[sp_insertar_incidencia]
    @Detalle_Alquiler_ID INT,
    @Trabajador_ID       INT,
    @Gravedad_ID         INT,
    @Estado_Pago_ID      INT,
    @Descripcion         VARCHAR(MAX),
    @Evidencia_URL       VARCHAR(500) = NULL,
    @Incidencia_ID       INT OUTPUT,
    @Costo_Penalidad     DECIMAL(10, 2) OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    DECLARE @propia BIT = CASE WHEN @@TRANCOUNT = 0 THEN 1 ELSE 0 END;

    BEGIN TRY
        IF @propia = 1 BEGIN TRANSACTION;

        DECLARE @Subtotal DECIMAL(10, 2), @Reserva_ID INT, @Vehiculo_ID INT, @EstadoRes NVARCHAR(50);
        SELECT
            @Subtotal   = d.[Subtotal_Vehiculo],
            @Reserva_ID = d.[Reserva_ID],
            @Vehiculo_ID = d.[Vehiculo_ID],
            @EstadoRes  = er.[Nombre]
        FROM [dbo].[Detalle_Reserva_Alquiler] d
        INNER JOIN [dbo].[Reserva] r         ON r.[Reserva_ID] = d.[Reserva_ID]
        INNER JOIN [dbo].[Estado_Reserva] er ON er.[Estado_Reserva_ID] = r.[Estado_Reserva_ID]
        WHERE d.[Detalle_Alquiler_ID] = @Detalle_Alquiler_ID;

        IF @Subtotal IS NULL
            THROW 50201, N'El detalle de alquiler seleccionado no existe.', 1;

        IF @EstadoRes NOT IN (N'En curso', N'Finalizada', N'Finalizado')
           AND NOT EXISTS (
               SELECT 1
               FROM [dbo].[Inspeccion] i
               INNER JOIN [dbo].[Tipo_Inspeccion] ti      ON ti.[Tipo_Inspeccion_ID] = i.[Tipo_Inspeccion_ID]
               INNER JOIN [dbo].[Resultado_Inspeccion] ri ON ri.[Resultado_Inspeccion_ID] = i.[Resultado_Inspeccion_ID]
               WHERE i.[Reserva_ID] = @Reserva_ID AND i.[Vehiculo_ID] = @Vehiculo_ID
                 AND ti.[Nombre] LIKE N'%Entrega%' AND ti.[Nombre] NOT LIKE N'%Pre%'
                 AND ri.[Nombre] NOT LIKE N'%Rechaz%'
           )
            THROW 50204, N'Solo se pueden registrar incidencias en alquileres que ya fueron entregados al cliente.', 1;

        DECLARE @NombreGravedad NVARCHAR(50) = (
            SELECT [Nombre] FROM [dbo].[Gravedad_Incidencia] WHERE [Gravedad_Incidencia_ID] = @Gravedad_ID
        );
        IF @NombreGravedad IS NULL
            THROW 50202, N'La gravedad de incidencia seleccionada no existe.', 1;

        DECLARE @Porcentaje DECIMAL(5, 2) = CASE
            WHEN @NombreGravedad LIKE N'%Leve%'  THEN 0.10
            WHEN @NombreGravedad LIKE N'%Moder%' THEN 0.30
            WHEN @NombreGravedad LIKE N'%Grave%' THEN 0.60
            ELSE 0.10
        END;

        SET @Costo_Penalidad = ROUND(@Subtotal * @Porcentaje, 2);

        INSERT INTO [dbo].[Incidencia] (
            [Detalle_Alquiler_ID], [Trabajador_ID], [Gravedad_ID], [Estado_Pago_ID],
            [Descripcion], [Evidencia_URL], [Costo_Penalidad]
        )
        VALUES (
            @Detalle_Alquiler_ID, @Trabajador_ID, @Gravedad_ID, @Estado_Pago_ID,
            LTRIM(RTRIM(@Descripcion)), NULLIF(LTRIM(RTRIM(@Evidencia_URL)), ''), @Costo_Penalidad
        );
        SET @Incidencia_ID = SCOPE_IDENTITY();

        -- RN-13: Si es Grave -> Mantenimiento; si es Moderado y el auto estaba Disponible -> En revisión
        DECLARE @EstadoVehActual NVARCHAR(50) = (
            SELECT ev.[Nombre]
            FROM [dbo].[Vehiculo] v
            INNER JOIN [dbo].[Estado_Vehiculo] ev ON ev.[Estado_Vehiculo_ID] = v.[Estado_Vehiculo_ID]
            WHERE v.[Vehiculo_ID] = @Vehiculo_ID
        );

        DECLARE @NuevoEstadoVehID INT = NULL;
        IF @NombreGravedad LIKE N'%Grave%' AND @EstadoVehActual NOT IN (N'Vendido', N'Alquilado')
        BEGIN
            SELECT TOP 1 @NuevoEstadoVehID = [Estado_Vehiculo_ID]
            FROM [dbo].[Estado_Vehiculo]
            WHERE [Nombre] = N'Mantenimiento';
        END
        ELSE IF @NombreGravedad LIKE N'%Moder%' AND @EstadoVehActual = N'Disponible'
        BEGIN
            SELECT TOP 1 @NuevoEstadoVehID = [Estado_Vehiculo_ID]
            FROM [dbo].[Estado_Vehiculo]
            WHERE [Nombre] IN (N'En revisión', N'En revision');
        END

        IF @NuevoEstadoVehID IS NOT NULL
        BEGIN
            UPDATE [dbo].[Vehiculo]
            SET [Estado_Vehiculo_ID] = @NuevoEstadoVehID
            WHERE [Vehiculo_ID] = @Vehiculo_ID;
        END

        IF @propia = 1 COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @propia = 1 AND @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END
GO

-- Actualiza incidencia bloqueando edición si ya está Pagada/Cancelada y aplicando RN-13
CREATE OR ALTER PROCEDURE [dbo].[sp_actualizar_incidencia]
    @Incidencia_ID       INT,
    @Detalle_Alquiler_ID INT,
    @Trabajador_ID       INT,
    @Gravedad_ID         INT,
    @Estado_Pago_ID      INT,
    @Descripcion         VARCHAR(MAX),
    @Costo_Penalidad     DECIMAL(10, 2) OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    DECLARE @propia BIT = CASE WHEN @@TRANCOUNT = 0 THEN 1 ELSE 0 END;

    BEGIN TRY
        IF @propia = 1 BEGIN TRANSACTION;

        DECLARE @EstadoPagoActual NVARCHAR(50) = (
            SELECT ep.[Nombre]
            FROM [dbo].[Incidencia] inc
            INNER JOIN [dbo].[Estado_Pago] ep ON ep.[Estado_Pago_ID] = inc.[Estado_Pago_ID]
            WHERE inc.[Incidencia_ID] = @Incidencia_ID
        );

        IF @EstadoPagoActual IS NULL
            THROW 50205, N'La incidencia indicada no existe.', 1;

        IF @EstadoPagoActual LIKE N'%Pagad%' OR @EstadoPagoActual LIKE N'%Cancelad%'
            THROW 50203, N'No se puede modificar una incidencia cuya penalidad ya fue pagada/cancelada.', 1;

        DECLARE @Subtotal DECIMAL(10, 2), @Vehiculo_ID INT;
        SELECT @Subtotal = [Subtotal_Vehiculo], @Vehiculo_ID = [Vehiculo_ID]
        FROM [dbo].[Detalle_Reserva_Alquiler]
        WHERE [Detalle_Alquiler_ID] = @Detalle_Alquiler_ID;

        IF @Subtotal IS NULL
            THROW 50201, N'El detalle de alquiler seleccionado no existe.', 1;

        DECLARE @NombreGravedad NVARCHAR(50) = (
            SELECT [Nombre] FROM [dbo].[Gravedad_Incidencia] WHERE [Gravedad_Incidencia_ID] = @Gravedad_ID
        );
        IF @NombreGravedad IS NULL
            THROW 50202, N'La gravedad de incidencia seleccionada no existe.', 1;

        DECLARE @Porcentaje DECIMAL(5, 2) = CASE
            WHEN @NombreGravedad LIKE N'%Leve%'  THEN 0.10
            WHEN @NombreGravedad LIKE N'%Moder%' THEN 0.30
            WHEN @NombreGravedad LIKE N'%Grave%' THEN 0.60
            ELSE 0.10
        END;

        SET @Costo_Penalidad = ROUND(@Subtotal * @Porcentaje, 2);

        UPDATE [dbo].[Incidencia]
        SET [Detalle_Alquiler_ID] = @Detalle_Alquiler_ID,
            [Trabajador_ID]       = @Trabajador_ID,
            [Gravedad_ID]         = @Gravedad_ID,
            [Estado_Pago_ID]      = @Estado_Pago_ID,
            [Descripcion]         = LTRIM(RTRIM(@Descripcion)),
            [Costo_Penalidad]     = @Costo_Penalidad
        WHERE [Incidencia_ID] = @Incidencia_ID;

        -- RN-13: Si se elevó a Grave o Moderado, bloquear vehículo disponible
        DECLARE @EstadoVehActual NVARCHAR(50) = (
            SELECT ev.[Nombre]
            FROM [dbo].[Vehiculo] v
            INNER JOIN [dbo].[Estado_Vehiculo] ev ON ev.[Estado_Vehiculo_ID] = v.[Estado_Vehiculo_ID]
            WHERE v.[Vehiculo_ID] = @Vehiculo_ID
        );

        DECLARE @NuevoEstadoVehID INT = NULL;
        IF @NombreGravedad LIKE N'%Grave%' AND @EstadoVehActual NOT IN (N'Vendido', N'Alquilado')
        BEGIN
            SELECT TOP 1 @NuevoEstadoVehID = [Estado_Vehiculo_ID]
            FROM [dbo].[Estado_Vehiculo]
            WHERE [Nombre] = N'Mantenimiento';
        END
        ELSE IF @NombreGravedad LIKE N'%Moder%' AND @EstadoVehActual = N'Disponible'
        BEGIN
            SELECT TOP 1 @NuevoEstadoVehID = [Estado_Vehiculo_ID]
            FROM [dbo].[Estado_Vehiculo]
            WHERE [Nombre] IN (N'En revisión', N'En revision');
        END

        IF @NuevoEstadoVehID IS NOT NULL
        BEGIN
            UPDATE [dbo].[Vehiculo]
            SET [Estado_Vehiculo_ID] = @NuevoEstadoVehID
            WHERE [Vehiculo_ID] = @Vehiculo_ID;
        END

        IF @propia = 1 COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @propia = 1 AND @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_cambiar_estado_pago_incidencia]
    @Incidencia_ID  INT,
    @Estado_Pago_ID INT
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @EstadoActual NVARCHAR(50) = (
        SELECT ep.[Nombre]
        FROM [dbo].[Incidencia] inc
        INNER JOIN [dbo].[Estado_Pago] ep ON ep.[Estado_Pago_ID] = inc.[Estado_Pago_ID]
        WHERE inc.[Incidencia_ID] = @Incidencia_ID
    );

    IF @EstadoActual LIKE N'%Pagad%' OR @EstadoActual LIKE N'%Cancelad%'
        THROW 50203, N'La incidencia ya se encuentra pagada/cancelada y no puede modificarse.', 1;

    UPDATE [dbo].[Incidencia]
    SET [Estado_Pago_ID] = @Estado_Pago_ID
    WHERE [Incidencia_ID] = @Incidencia_ID;
END
GO

-- =========================================================================
-- 5. PROCEDIMIENTOS DE EVIDENCIAS FOTOGRÁFICAS DE INCIDENCIA (Cloudinary)
-- =========================================================================

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_evidencias_incidencia]
    @Incidencia_ID INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        [Incidencia_Evidencia_ID], -- 0
        [Incidencia_ID],           -- 1
        [Url],                     -- 2
        [Public_Id],               -- 3
        [Fecha_Registro]           -- 4
    FROM [dbo].[Incidencia_Evidencia]
    WHERE [Incidencia_ID] = @Incidencia_ID
    ORDER BY [Incidencia_Evidencia_ID] ASC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_insertar_incidencia_evidencia]
    @Incidencia_ID           INT,
    @Url                     VARCHAR(500),
    @Public_Id               VARCHAR(255) = NULL,
    @Incidencia_Evidencia_ID INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;

    INSERT INTO [dbo].[Incidencia_Evidencia] ([Incidencia_ID], [Url], [Public_Id])
    VALUES (@Incidencia_ID, @Url, @Public_Id);

    SET @Incidencia_Evidencia_ID = SCOPE_IDENTITY();

    UPDATE [dbo].[Incidencia]
    SET [Evidencia_URL] = @Url
    WHERE [Incidencia_ID] = @Incidencia_ID
      AND ([Evidencia_URL] IS NULL OR LTRIM(RTRIM([Evidencia_URL])) = '');
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_eliminar_incidencia_evidencia]
    @Incidencia_Evidencia_ID INT,
    @Public_Id_Eliminado     VARCHAR(255) OUTPUT
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @Incidencia_ID INT;
    SELECT
        @Incidencia_ID       = [Incidencia_ID],
        @Public_Id_Eliminado = [Public_Id]
    FROM [dbo].[Incidencia_Evidencia]
    WHERE [Incidencia_Evidencia_ID] = @Incidencia_Evidencia_ID;

    IF @Incidencia_ID IS NULL
    BEGIN
        SET @Public_Id_Eliminado = NULL;
        RETURN;
    END

    -- Impedir borrar evidencias de incidencias ya pagadas
    IF EXISTS (
        SELECT 1
        FROM [dbo].[Incidencia] inc
        INNER JOIN [dbo].[Estado_Pago] ep ON ep.[Estado_Pago_ID] = inc.[Estado_Pago_ID]
        WHERE inc.[Incidencia_ID] = @Incidencia_ID
          AND (ep.[Nombre] LIKE N'%Pagad%' OR ep.[Nombre] LIKE N'%Cancelad%')
    )
        THROW 50203, N'No se pueden eliminar evidencias de una incidencia ya pagada/cancelada.', 1;

    DELETE FROM [dbo].[Incidencia_Evidencia]
    WHERE [Incidencia_Evidencia_ID] = @Incidencia_Evidencia_ID;

    DECLARE @NuevaUrl VARCHAR(500) = (
        SELECT TOP (1) [Url]
        FROM [dbo].[Incidencia_Evidencia]
        WHERE [Incidencia_ID] = @Incidencia_ID
        ORDER BY [Incidencia_Evidencia_ID] ASC
    );

    UPDATE [dbo].[Incidencia]
    SET [Evidencia_URL] = @NuevaUrl
    WHERE [Incidencia_ID] = @Incidencia_ID;
END
GO
