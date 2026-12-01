SET XACT_ABORT ON;
BEGIN TRANSACTION;
IF OBJECT_ID(N'dbo.verificacion_consolidacion', N'U') IS NULL
BEGIN
 CREATE TABLE dbo.verificacion_consolidacion (
  id_verificacion INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
  id_orden INT NOT NULL REFERENCES dbo.orden(id_orden),
  id_producto INT NOT NULL REFERENCES dbo.producto(id_producto),
  cantidad_verificada INT NOT NULL CHECK(cantidad_verificada >= 0),
  id_usuario INT NOT NULL REFERENCES dbo.usuario(id_usuario),
  fecha_verificacion DATETIME2 NOT NULL,
  CONSTRAINT UQ_verificacion_orden_producto UNIQUE(id_orden,id_producto)
 );
END;
IF OBJECT_ID(N'dbo.carga_bulto', N'U') IS NULL
BEGIN
 CREATE TABLE dbo.carga_bulto (
  id_bulto INT NOT NULL PRIMARY KEY REFERENCES dbo.bulto_consolidado(id_bulto),
  id_camion INT NOT NULL REFERENCES dbo.camion(id_camion),
  id_usuario INT NOT NULL REFERENCES dbo.usuario(id_usuario),
  fecha_carga DATETIME2 NOT NULL
 );
END;
COMMIT;
GO
