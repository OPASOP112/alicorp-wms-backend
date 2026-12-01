SET XACT_ABORT ON;
BEGIN TRANSACTION;
IF OBJECT_ID('dbo.parada_reparto','U') IS NULL
BEGIN
 CREATE TABLE dbo.parada_reparto (
 id_orden int NOT NULL PRIMARY KEY REFERENCES dbo.orden(id_orden),
 id_ruta int NOT NULL REFERENCES dbo.ruta_entrega(id_ruta),
 secuencia int NOT NULL CHECK(secuencia>0),
 CONSTRAINT UQ_parada_ruta_secuencia UNIQUE(id_ruta,secuencia));
END;
COMMIT;
GO
