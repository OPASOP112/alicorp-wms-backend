SET XACT_ABORT ON;
BEGIN TRANSACTION;
IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.lista_recoleccion') AND name='IX_lista_asignacion_estado')
 CREATE INDEX IX_lista_asignacion_estado ON dbo.lista_recoleccion(id_asignacion,estado);
IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.lista_recoleccion') AND name='IX_lista_orden')
 CREATE INDEX IX_lista_orden ON dbo.lista_recoleccion(id_orden,id_lista);
COMMIT;
GO
