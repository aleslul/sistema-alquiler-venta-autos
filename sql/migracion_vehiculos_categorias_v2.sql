-- =========================================================================
-- MIGRACIÓN v2: CATEGORÍA + VEHÍCULO (Identificador VIN, Placa NULL en Nuevos,
-- Capacidad de Maletero en Litros) + ACTUALIZACIÓN DE SPs
-- NOTA (Azure SQL): Ejecuta este script conectado directamente a la base de
-- datos [SistemaAlquilerVentaAutos] (clic derecho sobre la BD -> Nueva consulta).
-- =========================================================================

-- =========================================================================
-- 1. QUITAR Capacidad_Maletas DE Categoria (eliminando constraints previos)
-- =========================================================================
IF COL_LENGTH('dbo.Categoria', 'Capacidad_Maletas') IS NOT NULL
BEGIN
    DECLARE @sqlDropCat NVARCHAR(MAX) = N'';

    SELECT @sqlDropCat += N'ALTER TABLE [dbo].[Categoria] DROP CONSTRAINT ' + QUOTENAME(dc.name) + N';'
    FROM sys.default_constraints dc
    INNER JOIN sys.columns col ON dc.parent_object_id = col.object_id AND dc.parent_column_id = col.column_id
    WHERE dc.parent_object_id = OBJECT_ID(N'[dbo].[Categoria]')
      AND col.name = 'Capacidad_Maletas';

    SELECT @sqlDropCat += N'ALTER TABLE [dbo].[Categoria] DROP CONSTRAINT ' + QUOTENAME(cc.name) + N';'
    FROM sys.check_constraints cc
    WHERE cc.parent_object_id = OBJECT_ID(N'[dbo].[Categoria]')
      AND cc.definition LIKE '%Capacidad_Maletas%';

    IF LEN(@sqlDropCat) > 0
        EXEC sp_executesql @sqlDropCat;

    ALTER TABLE [dbo].[Categoria] DROP COLUMN [Capacidad_Maletas];
END
GO

-- =========================================================================
-- 2. AGREGAR Capacidad_Maletero_Litros EN Vehiculo (CHECK > 0)
-- =========================================================================
IF COL_LENGTH('dbo.Vehiculo', 'Capacidad_Maletero_Litros') IS NULL
BEGIN
    ALTER TABLE [dbo].[Vehiculo]
        ADD [Capacidad_Maletero_Litros] INT NOT NULL
            CONSTRAINT [DF_Vehiculo_Maletero_Tmp] DEFAULT (400);

    ALTER TABLE [dbo].[Vehiculo] DROP CONSTRAINT [DF_Vehiculo_Maletero_Tmp];
END
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE name = 'CK_Vehiculo_Capacidad_Maletero_Litros'
      AND parent_object_id = OBJECT_ID(N'[dbo].[Vehiculo]')
)
BEGIN
    ALTER TABLE [dbo].[Vehiculo]
        ADD CONSTRAINT [CK_Vehiculo_Capacidad_Maletero_Litros]
            CHECK ([Capacidad_Maletero_Litros] > 0);
END
GO

-- =========================================================================
-- 3. AGREGAR Identificador (VIN de 17 caracteres, NOT NULL y UNIQUE) EN Vehiculo
-- =========================================================================
IF COL_LENGTH('dbo.Vehiculo', 'Identificador') IS NULL
BEGIN
    ALTER TABLE [dbo].[Vehiculo]
        ADD [Identificador] VARCHAR(17) NULL;

    -- Poblar vehículos ya existentes con un código único provisional de 17 caracteres
    EXEC(N'
        UPDATE [dbo].[Vehiculo]
        SET [Identificador] = ''VEH'' + RIGHT(''00000000000000'' + CAST([Vehiculo_ID] AS VARCHAR(14)), 14)
        WHERE [Identificador] IS NULL OR LTRIM(RTRIM([Identificador])) = '''';
    ');

    ALTER TABLE [dbo].[Vehiculo]
        ALTER COLUMN [Identificador] VARCHAR(17) NOT NULL;
END
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = 'UX_Vehiculo_Identificador'
      AND object_id = OBJECT_ID(N'[dbo].[Vehiculo]')
)
BEGIN
    CREATE UNIQUE NONCLUSTERED INDEX [UX_Vehiculo_Identificador]
        ON [dbo].[Vehiculo]([Identificador]);
END
GO

-- =========================================================================
-- 4. PERMITIR Placa NULL EN Vehiculo + ÍNDICE ÚNICO FILTRADO (WHERE Placa IS NOT NULL)
-- =========================================================================
BEGIN
    DECLARE @sqlDropPlaca NVARCHAR(MAX) = N'';

    -- Quitar restricciones UNIQUE que afecten a Placa
    SELECT @sqlDropPlaca += N'ALTER TABLE [dbo].[Vehiculo] DROP CONSTRAINT ' + QUOTENAME(kc.name) + N';'
    FROM sys.key_constraints kc
    INNER JOIN sys.index_columns ic ON kc.parent_object_id = ic.object_id AND kc.unique_index_id = ic.index_id
    INNER JOIN sys.columns col ON ic.object_id = col.object_id AND ic.column_id = col.column_id
    WHERE kc.parent_object_id = OBJECT_ID(N'[dbo].[Vehiculo]')
      AND kc.type = 'UQ'
      AND col.name = 'Placa';

    -- Quitar cualquier índice (incluyendo UX_Vehiculo_Placa si existía) que dependa de Placa
    SELECT @sqlDropPlaca += N'DROP INDEX ' + QUOTENAME(i.name) + N' ON [dbo].[Vehiculo];'
    FROM sys.indexes i
    INNER JOIN sys.index_columns ic ON i.object_id = ic.object_id AND i.index_id = ic.index_id
    INNER JOIN sys.columns col ON ic.object_id = col.object_id AND ic.column_id = col.column_id
    WHERE i.object_id = OBJECT_ID(N'[dbo].[Vehiculo]')
      AND i.is_unique_constraint = 0
      AND i.is_primary_key = 0
      AND col.name = 'Placa';

    IF LEN(@sqlDropPlaca) > 0
        EXEC sp_executesql @sqlDropPlaca;

    ALTER TABLE [dbo].[Vehiculo] ALTER COLUMN [Placa] VARCHAR(20) NULL;
END
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = 'UX_Vehiculo_Placa'
      AND object_id = OBJECT_ID(N'[dbo].[Vehiculo]')
)
BEGIN
    CREATE UNIQUE NONCLUSTERED INDEX [UX_Vehiculo_Placa]
        ON [dbo].[Vehiculo]([Placa])
        WHERE [Placa] IS NOT NULL;
END
GO

-- =========================================================================
-- 5. PROCEDIMIENTOS ALMACENADOS ACTUALIZADOS: CATEGORÍA (sin Capacidad_Maletas)
-- =========================================================================

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_categorias_completo]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        c.[Categoria_ID],          -- 0
        c.[Estado_Categoria_ID],   -- 1
        ec.[Nombre] AS [Nombre_Estado], -- 2
        c.[Nombre],                -- 3
        c.[Tarifa_Diaria_Base],    -- 4
        (SELECT COUNT(*) FROM [dbo].[Vehiculo] v WHERE v.[Categoria_ID] = c.[Categoria_ID]) AS [Total_Vehiculos] -- 5
    FROM [dbo].[Categoria] c
    INNER JOIN [dbo].[Estado_Categoria] ec ON c.[Estado_Categoria_ID] = ec.[Estado_Categoria_ID]
    ORDER BY c.[Nombre] ASC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_categorias_activas]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT [Categoria_ID], [Estado_Categoria_ID], [Nombre], [Tarifa_Diaria_Base]
    FROM [dbo].[Categoria]
    WHERE [Estado_Categoria_ID] = 1
    ORDER BY [Nombre] ASC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_obtener_categoria]
    @Categoria_ID INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        c.[Categoria_ID],          -- 0
        c.[Estado_Categoria_ID],   -- 1
        ec.[Nombre] AS [Nombre_Estado], -- 2
        c.[Nombre],                -- 3
        c.[Tarifa_Diaria_Base]     -- 4
    FROM [dbo].[Categoria] c
    INNER JOIN [dbo].[Estado_Categoria] ec ON c.[Estado_Categoria_ID] = ec.[Estado_Categoria_ID]
    WHERE c.[Categoria_ID] = @Categoria_ID;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_insertar_categoria]
    @Estado_Categoria_ID INT,
    @Nombre              VARCHAR(100),
    @Tarifa_Diaria_Base  DECIMAL(10, 2),
    @Categoria_ID        INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    INSERT INTO [dbo].[Categoria] ([Estado_Categoria_ID], [Nombre], [Tarifa_Diaria_Base])
    VALUES (@Estado_Categoria_ID, LTRIM(RTRIM(@Nombre)), @Tarifa_Diaria_Base);

    SET @Categoria_ID = SCOPE_IDENTITY();
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_actualizar_categoria]
    @Categoria_ID        INT,
    @Estado_Categoria_ID INT,
    @Nombre              VARCHAR(100),
    @Tarifa_Diaria_Base  DECIMAL(10, 2)
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE [dbo].[Categoria]
    SET [Estado_Categoria_ID] = @Estado_Categoria_ID,
        [Nombre]              = LTRIM(RTRIM(@Nombre)),
        [Tarifa_Diaria_Base]  = @Tarifa_Diaria_Base
    WHERE [Categoria_ID] = @Categoria_ID;
END
GO

-- =========================================================================
-- 6. PROCEDIMIENTOS ALMACENADOS ACTUALIZADOS: VEHÍCULO
-- =========================================================================

CREATE OR ALTER PROCEDURE [dbo].[sp_vehiculo_existe_identificador]
    @Identificador VARCHAR(17),
    @IdExcluir     INT,
    @Existe        INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    IF @Identificador IS NULL OR LTRIM(RTRIM(@Identificador)) = ''
    BEGIN
        SET @Existe = 0;
        RETURN;
    END

    SELECT @Existe = COUNT(*)
    FROM [dbo].[Vehiculo]
    WHERE UPPER(LTRIM(RTRIM([Identificador]))) = UPPER(LTRIM(RTRIM(@Identificador)))
      AND ([Vehiculo_ID] <> @IdExcluir OR @IdExcluir = 0);
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_vehiculo_existe_placa]
    @Placa     VARCHAR(20),
    @IdExcluir INT,
    @Existe    INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    IF @Placa IS NULL OR LTRIM(RTRIM(@Placa)) = ''
    BEGIN
        SET @Existe = 0;
        RETURN;
    END

    SELECT @Existe = COUNT(*)
    FROM [dbo].[Vehiculo]
    WHERE [Placa] IS NOT NULL
      AND UPPER(LTRIM(RTRIM([Placa]))) = UPPER(LTRIM(RTRIM(@Placa)))
      AND ([Vehiculo_ID] <> @IdExcluir OR @IdExcluir = 0);
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_vehiculos_completo]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        v.[Vehiculo_ID],                      -- 0
        v.[Categoria_ID],                     -- 1
        v.[Modelo_ID],                        -- 2
        mo.[Marca_ID],                        -- 3
        v.[Estado_Vehiculo_ID],               -- 4
        v.[Tipo_Transmision_ID],              -- 5
        v.[Tipo_Combustible_ID],              -- 6
        v.[Sucursal_Actual_ID],               -- 7
        v.[Placa],                            -- 8
        v.[Anio],                             -- 9
        v.[Kilometraje_Actual],               -- 10
        v.[Num_Pasajeros],                    -- 11
        v.[Num_Puertas],                      -- 12
        v.[Aire_Acondicionado],               -- 13
        v.[Modalidad],                        -- 14
        c.[Nombre]  AS [Nombre_Categoria],    -- 15
        m.[Nombre]  AS [Nombre_Marca],        -- 16
        mo.[Nombre] AS [Nombre_Modelo],       -- 17
        ev.[Nombre] AS [Nombre_Estado],       -- 18
        tt.[Nombre] AS [Nombre_Transmision],  -- 19
        tc.[Nombre] AS [Nombre_Combustible],  -- 20
        s.[Nombre]  AS [Nombre_Sucursal],     -- 21
        va.[Tarifa_Diaria_Especifica],        -- 22
        va.[Deposito_Garantia_Base],          -- 23
        vv.[Condicion_Vehiculo_ID],           -- 24
        cv.[Nombre] AS [Nombre_Condicion],    -- 25
        vv.[Precio_Venta],                    -- 26
        vv.[Meses_Garantia],                  -- 27
        img.[Url]   AS [Imagen_Principal_Url],-- 28
        v.[Identificador],                    -- 29
        v.[Capacidad_Maletero_Litros]         -- 30
    FROM [dbo].[Vehiculo] v
    INNER JOIN [dbo].[Categoria] c           ON v.[Categoria_ID] = c.[Categoria_ID]
    INNER JOIN [dbo].[Modelo] mo             ON v.[Modelo_ID] = mo.[Modelo_ID]
    INNER JOIN [dbo].[Marca] m               ON mo.[Marca_ID] = m.[Marca_ID]
    INNER JOIN [dbo].[Estado_Vehiculo] ev    ON v.[Estado_Vehiculo_ID] = ev.[Estado_Vehiculo_ID]
    INNER JOIN [dbo].[Tipo_Transmision] tt   ON v.[Tipo_Transmision_ID] = tt.[Tipo_Transmision_ID]
    INNER JOIN [dbo].[Tipo_Combustible] tc   ON v.[Tipo_Combustible_ID] = tc.[Tipo_Combustible_ID]
    INNER JOIN [dbo].[Sucursal] s            ON v.[Sucursal_Actual_ID] = s.[Sucursal_ID]
    LEFT  JOIN [dbo].[Vehiculo_Alquiler] va  ON va.[Vehiculo_ID] = v.[Vehiculo_ID]
    LEFT  JOIN [dbo].[Vehiculo_Venta] vv     ON vv.[Vehiculo_ID] = v.[Vehiculo_ID]
    LEFT  JOIN [dbo].[Condicion_Vehiculo] cv ON vv.[Condicion_Vehiculo_ID] = cv.[Condicion_Vehiculo_ID]
    OUTER APPLY (
        SELECT TOP (1) vi.[Url]
        FROM [dbo].[Vehiculo_Imagen] vi
        WHERE vi.[Vehiculo_ID] = v.[Vehiculo_ID]
        ORDER BY vi.[Es_Principal] DESC, vi.[Orden] ASC, vi.[Vehiculo_Imagen_ID] ASC
    ) img
    ORDER BY v.[Vehiculo_ID] DESC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_obtener_vehiculo]
    @Vehiculo_ID INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        v.[Vehiculo_ID],                      -- 0
        v.[Categoria_ID],                     -- 1
        v.[Modelo_ID],                        -- 2
        mo.[Marca_ID],                        -- 3
        v.[Estado_Vehiculo_ID],               -- 4
        v.[Tipo_Transmision_ID],              -- 5
        v.[Tipo_Combustible_ID],              -- 6
        v.[Sucursal_Actual_ID],               -- 7
        v.[Placa],                            -- 8
        v.[Anio],                             -- 9
        v.[Kilometraje_Actual],               -- 10
        v.[Num_Pasajeros],                    -- 11
        v.[Num_Puertas],                      -- 12
        v.[Aire_Acondicionado],               -- 13
        v.[Modalidad],                        -- 14
        c.[Nombre]  AS [Nombre_Categoria],    -- 15
        m.[Nombre]  AS [Nombre_Marca],        -- 16
        mo.[Nombre] AS [Nombre_Modelo],       -- 17
        ev.[Nombre] AS [Nombre_Estado],       -- 18
        tt.[Nombre] AS [Nombre_Transmision],  -- 19
        tc.[Nombre] AS [Nombre_Combustible],  -- 20
        s.[Nombre]  AS [Nombre_Sucursal],     -- 21
        va.[Tarifa_Diaria_Especifica],        -- 22
        va.[Deposito_Garantia_Base],          -- 23
        vv.[Condicion_Vehiculo_ID],           -- 24
        cv.[Nombre] AS [Nombre_Condicion],    -- 25
        vv.[Precio_Venta],                    -- 26
        vv.[Meses_Garantia],                  -- 27
        img.[Url]   AS [Imagen_Principal_Url],-- 28
        v.[Identificador],                    -- 29
        v.[Capacidad_Maletero_Litros]         -- 30
    FROM [dbo].[Vehiculo] v
    INNER JOIN [dbo].[Categoria] c           ON v.[Categoria_ID] = c.[Categoria_ID]
    INNER JOIN [dbo].[Modelo] mo             ON v.[Modelo_ID] = mo.[Modelo_ID]
    INNER JOIN [dbo].[Marca] m               ON mo.[Marca_ID] = m.[Marca_ID]
    INNER JOIN [dbo].[Estado_Vehiculo] ev    ON v.[Estado_Vehiculo_ID] = ev.[Estado_Vehiculo_ID]
    INNER JOIN [dbo].[Tipo_Transmision] tt   ON v.[Tipo_Transmision_ID] = tt.[Tipo_Transmision_ID]
    INNER JOIN [dbo].[Tipo_Combustible] tc   ON v.[Tipo_Combustible_ID] = tc.[Tipo_Combustible_ID]
    INNER JOIN [dbo].[Sucursal] s            ON v.[Sucursal_Actual_ID] = s.[Sucursal_ID]
    LEFT  JOIN [dbo].[Vehiculo_Alquiler] va  ON va.[Vehiculo_ID] = v.[Vehiculo_ID]
    LEFT  JOIN [dbo].[Vehiculo_Venta] vv     ON vv.[Vehiculo_ID] = v.[Vehiculo_ID]
    LEFT  JOIN [dbo].[Condicion_Vehiculo] cv ON vv.[Condicion_Vehiculo_ID] = cv.[Condicion_Vehiculo_ID]
    OUTER APPLY (
        SELECT TOP (1) vi.[Url]
        FROM [dbo].[Vehiculo_Imagen] vi
        WHERE vi.[Vehiculo_ID] = v.[Vehiculo_ID]
        ORDER BY vi.[Es_Principal] DESC, vi.[Orden] ASC, vi.[Vehiculo_Imagen_ID] ASC
    ) img
    WHERE v.[Vehiculo_ID] = @Vehiculo_ID;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_insertar_vehiculo]
    @Categoria_ID              INT,
    @Modelo_ID                 INT,
    @Estado_Vehiculo_ID        INT,
    @Tipo_Transmision_ID       INT,
    @Tipo_Combustible_ID       INT,
    @Sucursal_Actual_ID        INT,
    @Placa                     VARCHAR(20) = NULL,
    @Anio                      INT,
    @Kilometraje_Actual        INT,
    @Num_Pasajeros             INT,
    @Num_Puertas               INT,
    @Aire_Acondicionado        BIT,
    @Modalidad                 VARCHAR(20),
    @Identificador             VARCHAR(17),
    @Capacidad_Maletero_Litros INT,
    @Vehiculo_ID               INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @PlacaLimpia VARCHAR(20) = NULLIF(UPPER(LTRIM(RTRIM(@Placa))), '');

    INSERT INTO [dbo].[Vehiculo] (
        [Categoria_ID], [Modelo_ID], [Estado_Vehiculo_ID], [Tipo_Transmision_ID],
        [Tipo_Combustible_ID], [Sucursal_Actual_ID], [Placa], [Anio],
        [Kilometraje_Actual], [Num_Pasajeros], [Num_Puertas], [Aire_Acondicionado],
        [Modalidad], [Identificador], [Capacidad_Maletero_Litros]
    )
    VALUES (
        @Categoria_ID, @Modelo_ID, @Estado_Vehiculo_ID, @Tipo_Transmision_ID,
        @Tipo_Combustible_ID, @Sucursal_Actual_ID, @PlacaLimpia, @Anio,
        @Kilometraje_Actual, @Num_Pasajeros, @Num_Puertas, @Aire_Acondicionado,
        @Modalidad, UPPER(LTRIM(RTRIM(@Identificador))), @Capacidad_Maletero_Litros
    );

    SET @Vehiculo_ID = SCOPE_IDENTITY();
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_actualizar_vehiculo]
    @Vehiculo_ID               INT,
    @Categoria_ID              INT,
    @Modelo_ID                 INT,
    @Estado_Vehiculo_ID        INT,
    @Tipo_Transmision_ID       INT,
    @Tipo_Combustible_ID       INT,
    @Sucursal_Actual_ID        INT,
    @Placa                     VARCHAR(20) = NULL,
    @Anio                      INT,
    @Kilometraje_Actual        INT,
    @Num_Pasajeros             INT,
    @Num_Puertas               INT,
    @Aire_Acondicionado        BIT,
    @Modalidad                 VARCHAR(20),
    @Identificador             VARCHAR(17),
    @Capacidad_Maletero_Litros INT
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @PlacaLimpia VARCHAR(20) = NULLIF(UPPER(LTRIM(RTRIM(@Placa))), '');

    UPDATE [dbo].[Vehiculo]
    SET [Categoria_ID]              = @Categoria_ID,
        [Modelo_ID]                 = @Modelo_ID,
        [Estado_Vehiculo_ID]        = @Estado_Vehiculo_ID,
        [Tipo_Transmision_ID]       = @Tipo_Transmision_ID,
        [Tipo_Combustible_ID]       = @Tipo_Combustible_ID,
        [Sucursal_Actual_ID]        = @Sucursal_Actual_ID,
        [Placa]                     = @PlacaLimpia,
        [Anio]                      = @Anio,
        [Kilometraje_Actual]        = @Kilometraje_Actual,
        [Num_Pasajeros]             = @Num_Pasajeros,
        [Num_Puertas]               = @Num_Puertas,
        [Aire_Acondicionado]        = @Aire_Acondicionado,
        [Modalidad]                 = @Modalidad,
        [Identificador]             = UPPER(LTRIM(RTRIM(@Identificador))),
        [Capacidad_Maletero_Litros] = @Capacidad_Maletero_Litros
    WHERE [Vehiculo_ID] = @Vehiculo_ID;
END
GO

-- =========================================================================
-- 7. PROCEDIMIENTOS ALMACENADOS ACTUALIZADOS: CATÁLOGO (maletero en litros;
--    Identificador NO se expone al público)
-- =========================================================================

CREATE OR ALTER PROCEDURE [dbo].[sp_catalogo_buscar_alquiler]
    @Sucursal_ID         INT      = NULL,
    @Fecha_Recogida      DATETIME = NULL,
    @Fecha_Devolucion    DATETIME = NULL,
    @Categoria_ID        INT      = NULL,
    @Tipo_Transmision_ID INT      = NULL,
    @Tipo_Combustible_ID INT      = NULL
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        v.[Vehiculo_ID],                                              -- 0
        v.[Placa],                                                    -- 1
        v.[Anio],                                                     -- 2
        v.[Kilometraje_Actual],                                       -- 3
        v.[Num_Pasajeros],                                            -- 4
        v.[Num_Puertas],                                              -- 5
        v.[Aire_Acondicionado],                                       -- 6
        c.[Nombre]  AS [Nombre_Categoria],                            -- 7
        v.[Capacidad_Maletero_Litros],                                -- 8
        m.[Nombre]  AS [Nombre_Marca],                                -- 9
        mo.[Nombre] AS [Nombre_Modelo],                               -- 10
        tt.[Nombre] AS [Nombre_Transmision],                          -- 11
        tc.[Nombre] AS [Nombre_Combustible],                          -- 12
        s.[Sucursal_ID],                                              -- 13
        s.[Nombre]  AS [Nombre_Sucursal],                             -- 14
        COALESCE(va.[Tarifa_Diaria_Especifica], c.[Tarifa_Diaria_Base]) AS [Tarifa_Diaria_Efectiva], -- 15
        va.[Deposito_Garantia_Base],                                  -- 16
        img.[Url]   AS [Imagen_Principal_Url]                         -- 17
    FROM [dbo].[Vehiculo] v
    INNER JOIN [dbo].[Vehiculo_Alquiler] va ON va.[Vehiculo_ID]        = v.[Vehiculo_ID]
    INNER JOIN [dbo].[Categoria] c          ON v.[Categoria_ID]        = c.[Categoria_ID]
    INNER JOIN [dbo].[Estado_Categoria] ec  ON c.[Estado_Categoria_ID] = ec.[Estado_Categoria_ID]
    INNER JOIN [dbo].[Modelo] mo            ON v.[Modelo_ID]           = mo.[Modelo_ID]
    INNER JOIN [dbo].[Marca] m              ON mo.[Marca_ID]           = m.[Marca_ID]
    INNER JOIN [dbo].[Estado_Vehiculo] ev   ON v.[Estado_Vehiculo_ID]  = ev.[Estado_Vehiculo_ID]
    INNER JOIN [dbo].[Tipo_Transmision] tt  ON v.[Tipo_Transmision_ID] = tt.[Tipo_Transmision_ID]
    INNER JOIN [dbo].[Tipo_Combustible] tc  ON v.[Tipo_Combustible_ID] = tc.[Tipo_Combustible_ID]
    INNER JOIN [dbo].[Sucursal] s           ON v.[Sucursal_Actual_ID]  = s.[Sucursal_ID]
    INNER JOIN [dbo].[Estado_Sucursal] es   ON s.[Estado_Sucursal_ID]  = es.[Estado_Sucursal_ID]
    OUTER APPLY (
        SELECT TOP (1) vi.[Url]
        FROM [dbo].[Vehiculo_Imagen] vi
        WHERE vi.[Vehiculo_ID] = v.[Vehiculo_ID]
        ORDER BY vi.[Es_Principal] DESC, vi.[Orden] ASC, vi.[Vehiculo_Imagen_ID] ASC
    ) img
    WHERE v.[Modalidad]  = 'Alquiler'
      AND ev.[Nombre]    = 'Disponible'
      AND ec.[Nombre]    = 'Activo'
      AND es.[Nombre]    = 'Activo'
      AND m.[Activo]     = 1
      AND mo.[Activo]    = 1
      AND (@Sucursal_ID         IS NULL OR v.[Sucursal_Actual_ID]  = @Sucursal_ID)
      AND (@Categoria_ID        IS NULL OR v.[Categoria_ID]        = @Categoria_ID)
      AND (@Tipo_Transmision_ID IS NULL OR v.[Tipo_Transmision_ID] = @Tipo_Transmision_ID)
      AND (@Tipo_Combustible_ID IS NULL OR v.[Tipo_Combustible_ID] = @Tipo_Combustible_ID)
      AND (
          @Fecha_Recogida IS NULL OR @Fecha_Devolucion IS NULL
          OR NOT EXISTS (
              SELECT 1
              FROM [dbo].[Detalle_Reserva_Alquiler] dra
              INNER JOIN [dbo].[Reserva_Alquiler] ra ON dra.[Reserva_ID]       = ra.[Reserva_ID]
              INNER JOIN [dbo].[Reserva] r           ON ra.[Reserva_ID]        = r.[Reserva_ID]
              INNER JOIN [dbo].[Estado_Reserva] er   ON r.[Estado_Reserva_ID]  = er.[Estado_Reserva_ID]
              WHERE dra.[Vehiculo_ID] = v.[Vehiculo_ID]
                AND er.[Nombre] IN ('Pendiente', 'Confirmado', 'En curso')
                AND ra.[Fecha_Hora_Recogida]     < @Fecha_Devolucion
                AND ra.[Fecha_Hora_Dev_Prevista] > @Fecha_Recogida
          )
      )
    ORDER BY [Tarifa_Diaria_Efectiva] ASC, m.[Nombre] ASC, mo.[Nombre] ASC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_catalogo_buscar_venta]
    @Sucursal_ID           INT = NULL,
    @Categoria_ID          INT = NULL,
    @Marca_ID              INT = NULL,
    @Condicion_Vehiculo_ID INT = NULL,
    @Tipo_Transmision_ID   INT = NULL,
    @Tipo_Combustible_ID   INT = NULL
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        v.[Vehiculo_ID],                               -- 0
        v.[Placa],                                     -- 1
        v.[Anio],                                      -- 2
        v.[Kilometraje_Actual],                        -- 3
        v.[Num_Pasajeros],                             -- 4
        v.[Num_Puertas],                               -- 5
        v.[Aire_Acondicionado],                        -- 6
        c.[Nombre]  AS [Nombre_Categoria],             -- 7
        m.[Nombre]  AS [Nombre_Marca],                 -- 8
        mo.[Nombre] AS [Nombre_Modelo],                -- 9
        tt.[Nombre] AS [Nombre_Transmision],           -- 10
        tc.[Nombre] AS [Nombre_Combustible],           -- 11
        s.[Sucursal_ID],                               -- 12
        s.[Nombre]  AS [Nombre_Sucursal],              -- 13
        cv.[Nombre] AS [Nombre_Condicion],             -- 14
        vv.[Precio_Venta],                             -- 15
        vv.[Meses_Garantia],                           -- 16
        img.[Url]   AS [Imagen_Principal_Url],         -- 17
        v.[Capacidad_Maletero_Litros]                  -- 18
    FROM [dbo].[Vehiculo] v
    INNER JOIN [dbo].[Vehiculo_Venta] vv     ON vv.[Vehiculo_ID]        = v.[Vehiculo_ID]
    INNER JOIN [dbo].[Condicion_Vehiculo] cv ON vv.[Condicion_Vehiculo_ID] = cv.[Condicion_Vehiculo_ID]
    INNER JOIN [dbo].[Categoria] c           ON v.[Categoria_ID]        = c.[Categoria_ID]
    INNER JOIN [dbo].[Estado_Categoria] ec   ON c.[Estado_Categoria_ID] = ec.[Estado_Categoria_ID]
    INNER JOIN [dbo].[Modelo] mo             ON v.[Modelo_ID]           = mo.[Modelo_ID]
    INNER JOIN [dbo].[Marca] m               ON mo.[Marca_ID]           = m.[Marca_ID]
    INNER JOIN [dbo].[Estado_Vehiculo] ev    ON v.[Estado_Vehiculo_ID]  = ev.[Estado_Vehiculo_ID]
    INNER JOIN [dbo].[Tipo_Transmision] tt   ON v.[Tipo_Transmision_ID] = tt.[Tipo_Transmision_ID]
    INNER JOIN [dbo].[Tipo_Combustible] tc   ON v.[Tipo_Combustible_ID] = tc.[Tipo_Combustible_ID]
    INNER JOIN [dbo].[Sucursal] s            ON v.[Sucursal_Actual_ID]  = s.[Sucursal_ID]
    INNER JOIN [dbo].[Estado_Sucursal] es    ON s.[Estado_Sucursal_ID]  = es.[Estado_Sucursal_ID]
    OUTER APPLY (
        SELECT TOP (1) vi.[Url]
        FROM [dbo].[Vehiculo_Imagen] vi
        WHERE vi.[Vehiculo_ID] = v.[Vehiculo_ID]
        ORDER BY vi.[Es_Principal] DESC, vi.[Orden] ASC, vi.[Vehiculo_Imagen_ID] ASC
    ) img
    WHERE v.[Modalidad]  = 'Venta'
      AND ev.[Nombre]    = 'Disponible'
      AND ec.[Nombre]    = 'Activo'
      AND es.[Nombre]    = 'Activo'
      AND m.[Activo]     = 1
      AND mo.[Activo]    = 1
      AND (@Sucursal_ID           IS NULL OR v.[Sucursal_Actual_ID]     = @Sucursal_ID)
      AND (@Categoria_ID          IS NULL OR v.[Categoria_ID]           = @Categoria_ID)
      AND (@Marca_ID              IS NULL OR mo.[Marca_ID]              = @Marca_ID)
      AND (@Condicion_Vehiculo_ID IS NULL OR vv.[Condicion_Vehiculo_ID] = @Condicion_Vehiculo_ID)
      AND (@Tipo_Transmision_ID   IS NULL OR v.[Tipo_Transmision_ID]    = @Tipo_Transmision_ID)
      AND (@Tipo_Combustible_ID   IS NULL OR v.[Tipo_Combustible_ID]    = @Tipo_Combustible_ID)
    ORDER BY vv.[Precio_Venta] ASC, v.[Anio] DESC;
END
GO
