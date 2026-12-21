-- NOTA (Azure SQL): Ejecuta este script con la conexión apuntando directamente
-- a la base de datos [SistemaAlquilerVentaAutos] (en SSMS: clic derecho sobre
-- la BD SistemaAlquilerVentaAutos -> Nueva consulta). Azure SQL no admite USE.

-- =========================================================================
-- 1. TABLA DE GALERÍA DE IMÁGENES PARA VEHÍCULOS (1 a N)
-- Almacena URLs de Cloudinary y su Public_Id para permitir borrado remoto
-- =========================================================================
IF OBJECT_ID(N'[dbo].[Vehiculo_Imagen]', N'U') IS NULL
BEGIN
    CREATE TABLE [dbo].[Vehiculo_Imagen] (
        [Vehiculo_Imagen_ID] INT           IDENTITY(1,1) NOT NULL,
        [Vehiculo_ID]        INT           NOT NULL,
        [Url]                VARCHAR(500)  NOT NULL,
        [Public_Id]          VARCHAR(255)  NULL,
        [Es_Principal]       BIT           NOT NULL CONSTRAINT [DF_Vehiculo_Imagen_Principal] DEFAULT (0),
        [Orden]              INT           NOT NULL CONSTRAINT [DF_Vehiculo_Imagen_Orden] DEFAULT (1),
        [Fecha_Registro]     DATETIME2(0)  NOT NULL CONSTRAINT [DF_Vehiculo_Imagen_Fecha] DEFAULT (SYSDATETIME()),
        CONSTRAINT [PK_Vehiculo_Imagen] PRIMARY KEY CLUSTERED ([Vehiculo_Imagen_ID] ASC),
        CONSTRAINT [FK_Vehiculo_Imagen_Vehiculo] FOREIGN KEY ([Vehiculo_ID])
            REFERENCES [dbo].[Vehiculo]([Vehiculo_ID]) ON DELETE CASCADE
    );
END
GO

-- Garantiza como máximo 1 imagen principal por vehículo
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = 'UX_Vehiculo_Imagen_Principal'
      AND object_id = OBJECT_ID(N'[dbo].[Vehiculo_Imagen]')
)
BEGIN
    CREATE UNIQUE NONCLUSTERED INDEX [UX_Vehiculo_Imagen_Principal]
        ON [dbo].[Vehiculo_Imagen]([Vehiculo_ID])
        WHERE [Es_Principal] = 1;
END
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = 'IX_Vehiculo_Imagen_Vehiculo'
      AND object_id = OBJECT_ID(N'[dbo].[Vehiculo_Imagen]')
)
BEGIN
    CREATE NONCLUSTERED INDEX [IX_Vehiculo_Imagen_Vehiculo]
        ON [dbo].[Vehiculo_Imagen]([Vehiculo_ID], [Es_Principal] DESC, [Orden] ASC);
END
GO

-- =========================================================================
-- 2. PROCEDIMIENTOS ALMACENADOS: GALERÍA DE IMÁGENES DE VEHÍCULO
-- =========================================================================

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_imagenes_vehiculo]
    @Vehiculo_ID INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        [Vehiculo_Imagen_ID], -- 0
        [Vehiculo_ID],        -- 1
        [Url],                -- 2
        [Public_Id],          -- 3
        [Es_Principal],       -- 4
        [Orden],              -- 5
        [Fecha_Registro]      -- 6
    FROM [dbo].[Vehiculo_Imagen]
    WHERE [Vehiculo_ID] = @Vehiculo_ID
    ORDER BY [Es_Principal] DESC, [Orden] ASC, [Vehiculo_Imagen_ID] ASC;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_insertar_vehiculo_imagen]
    @Vehiculo_ID        INT,
    @Url                VARCHAR(500),
    @Public_Id          VARCHAR(255) = NULL,
    @Es_Principal       BIT          = 0,
    @Orden              INT          = 0,
    @Vehiculo_Imagen_ID INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;

    -- Si el vehículo aún no tiene ninguna foto, esta pasa a ser la principal automáticamente
    IF NOT EXISTS (SELECT 1 FROM [dbo].[Vehiculo_Imagen] WHERE [Vehiculo_ID] = @Vehiculo_ID)
    BEGIN
        SET @Es_Principal = 1;
    END

    -- Si se marca como principal, desmarcamos cualquier principal previa
    IF @Es_Principal = 1
    BEGIN
        UPDATE [dbo].[Vehiculo_Imagen]
        SET [Es_Principal] = 0
        WHERE [Vehiculo_ID] = @Vehiculo_ID
          AND [Es_Principal] = 1;
    END

    -- Si no se envía orden explícito, asignar el siguiente disponible
    IF @Orden IS NULL OR @Orden <= 0
    BEGIN
        SELECT @Orden = ISNULL(MAX([Orden]), 0) + 1
        FROM [dbo].[Vehiculo_Imagen]
        WHERE [Vehiculo_ID] = @Vehiculo_ID;
    END

    INSERT INTO [dbo].[Vehiculo_Imagen] ([Vehiculo_ID], [Url], [Public_Id], [Es_Principal], [Orden])
    VALUES (@Vehiculo_ID, @Url, @Public_Id, @Es_Principal, @Orden);

    SET @Vehiculo_Imagen_ID = SCOPE_IDENTITY();
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_marcar_imagen_principal]
    @Vehiculo_ID        INT,
    @Vehiculo_Imagen_ID INT
AS
BEGIN
    SET NOCOUNT ON;

    IF NOT EXISTS (
        SELECT 1
        FROM [dbo].[Vehiculo_Imagen]
        WHERE [Vehiculo_Imagen_ID] = @Vehiculo_Imagen_ID
          AND [Vehiculo_ID] = @Vehiculo_ID
    )
    BEGIN
        THROW 50010, 'La imagen indicada no pertenece al vehículo especificado.', 1;
    END

    UPDATE [dbo].[Vehiculo_Imagen]
    SET [Es_Principal] = 0
    WHERE [Vehiculo_ID] = @Vehiculo_ID
      AND [Es_Principal] = 1;

    UPDATE [dbo].[Vehiculo_Imagen]
    SET [Es_Principal] = 1
    WHERE [Vehiculo_Imagen_ID] = @Vehiculo_Imagen_ID
      AND [Vehiculo_ID] = @Vehiculo_ID;
END
GO

CREATE OR ALTER PROCEDURE [dbo].[sp_eliminar_vehiculo_imagen]
    @Vehiculo_Imagen_ID  INT,
    @Public_Id_Eliminado VARCHAR(255) OUTPUT
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @Vehiculo_ID  INT;
    DECLARE @EraPrincipal BIT;

    SELECT
        @Vehiculo_ID         = [Vehiculo_ID],
        @EraPrincipal        = [Es_Principal],
        @Public_Id_Eliminado = [Public_Id]
    FROM [dbo].[Vehiculo_Imagen]
    WHERE [Vehiculo_Imagen_ID] = @Vehiculo_Imagen_ID;

    IF @Vehiculo_ID IS NULL
    BEGIN
        SET @Public_Id_Eliminado = NULL;
        RETURN;
    END

    DELETE FROM [dbo].[Vehiculo_Imagen]
    WHERE [Vehiculo_Imagen_ID] = @Vehiculo_Imagen_ID;

    -- Si se eliminó la imagen principal, promover la primera restante
    IF @EraPrincipal = 1
    BEGIN
        ;WITH Siguiente AS (
            SELECT TOP (1) [Vehiculo_Imagen_ID]
            FROM [dbo].[Vehiculo_Imagen]
            WHERE [Vehiculo_ID] = @Vehiculo_ID
            ORDER BY [Orden] ASC, [Vehiculo_Imagen_ID] ASC
        )
        UPDATE vi
        SET vi.[Es_Principal] = 1
        FROM [dbo].[Vehiculo_Imagen] vi
        INNER JOIN Siguiente s ON vi.[Vehiculo_Imagen_ID] = s.[Vehiculo_Imagen_ID];
    END
END
GO

-- =========================================================================
-- 3. ACTUALIZACIÓN DE SPs DE VEHÍCULO Y CATÁLOGO PARA INCLUIR PORTADA
-- Agrega Imagen_Principal_Url al final de cada SELECT sin alterar índices previos
-- =========================================================================

CREATE OR ALTER PROCEDURE [dbo].[sp_listar_vehiculos_completo]
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        v.[Vehiculo_ID],               -- 0
        v.[Categoria_ID],              -- 1
        v.[Modelo_ID],                 -- 2
        mo.[Marca_ID],                 -- 3
        v.[Estado_Vehiculo_ID],        -- 4
        v.[Tipo_Transmision_ID],       -- 5
        v.[Tipo_Combustible_ID],       -- 6
        v.[Sucursal_Actual_ID],        -- 7
        v.[Placa],                     -- 8
        v.[Anio],                      -- 9
        v.[Kilometraje_Actual],        -- 10
        v.[Num_Pasajeros],             -- 11
        v.[Num_Puertas],               -- 12
        v.[Aire_Acondicionado],        -- 13
        v.[Modalidad],                 -- 14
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
        img.[Url]   AS [Imagen_Principal_Url] -- 28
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
        v.[Vehiculo_ID],               -- 0
        v.[Categoria_ID],              -- 1
        v.[Modelo_ID],                 -- 2
        mo.[Marca_ID],                 -- 3
        v.[Estado_Vehiculo_ID],        -- 4
        v.[Tipo_Transmision_ID],       -- 5
        v.[Tipo_Combustible_ID],       -- 6
        v.[Sucursal_Actual_ID],        -- 7
        v.[Placa],                     -- 8
        v.[Anio],                      -- 9
        v.[Kilometraje_Actual],        -- 10
        v.[Num_Pasajeros],             -- 11
        v.[Num_Puertas],               -- 12
        v.[Aire_Acondicionado],        -- 13
        v.[Modalidad],                 -- 14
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
        img.[Url]   AS [Imagen_Principal_Url] -- 28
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
        c.[Capacidad_Maletas],                                        -- 8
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
        img.[Url]   AS [Imagen_Principal_Url]          -- 17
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
