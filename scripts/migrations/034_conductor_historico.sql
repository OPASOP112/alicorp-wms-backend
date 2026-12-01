SET XACT_ABORT ON;
BEGIN TRANSACTION;
SELECT d.id_asignacion_camion,e.id_repartidor AS id_conductor INTO #historial_conductor FROM dbo.detalle_asignacion_camion d JOIN dbo.entrega e ON e.id_orden=d.id_orden
UNION ALL SELECT d.id_asignacion_camion,u.id_usuario FROM dbo.detalle_asignacion_camion d JOIN dbo.guia_remision g ON g.id_orden=d.id_orden JOIN dbo.usuario u ON u.dni=g.dni_conductor
UNION ALL SELECT d.id_asignacion_camion,r.id_repartidor FROM dbo.detalle_asignacion_camion d JOIN dbo.parada_reparto p ON p.id_orden=d.id_orden JOIN dbo.ruta_entrega r ON r.id_ruta=p.id_ruta;
IF EXISTS(SELECT id_asignacion_camion FROM #historial_conductor GROUP BY id_asignacion_camion HAVING COUNT(DISTINCT id_conductor)>1)
 THROW 50001,'El historial contiene conductores contradictorios; no se adivinará la identidad',1;
IF COL_LENGTH('dbo.asignacion_camion','id_conductor_asignado') IS NULL
 EXEC(N'ALTER TABLE dbo.asignacion_camion ADD id_conductor_asignado int NULL');
EXEC(N'UPDATE a SET id_conductor_asignado=COALESCE(h.id_conductor,CASE WHEN NOT EXISTS(SELECT 1 FROM dbo.detalle_asignacion_camion d JOIN dbo.orden o ON o.id_orden=d.id_orden WHERE d.id_asignacion_camion=a.id_asignacion_camion AND o.estado IN (''Entregado'',''No Entregado'')) THEN c.id_conductor ELSE NULL END) FROM dbo.asignacion_camion a JOIN dbo.camion c ON c.id_camion=a.id_camion LEFT JOIN (SELECT id_asignacion_camion,MIN(id_conductor) id_conductor FROM #historial_conductor GROUP BY id_asignacion_camion) h ON h.id_asignacion_camion=a.id_asignacion_camion WHERE a.id_conductor_asignado IS NULL');
IF NOT EXISTS(SELECT 1 FROM sys.foreign_keys WHERE name='FK_asignacion_conductor_historico')
 EXEC(N'ALTER TABLE dbo.asignacion_camion ADD CONSTRAINT FK_asignacion_conductor_historico FOREIGN KEY(id_conductor_asignado) REFERENCES dbo.usuario(id_usuario)');
IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.asignacion_camion') AND name='IX_asignacion_conductor_historico')
 EXEC(N'CREATE INDEX IX_asignacion_conductor_historico ON dbo.asignacion_camion(id_conductor_asignado,id_camion)');
COMMIT;
GO
