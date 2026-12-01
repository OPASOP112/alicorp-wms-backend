SET XACT_ABORT ON;
BEGIN TRANSACTION;
IF OBJECT_ID('dbo.sesion_revocada','U') IS NULL
BEGIN
 CREATE TABLE dbo.sesion_revocada(huella char(64) NOT NULL PRIMARY KEY,expira_en bigint NOT NULL);
 CREATE INDEX IX_sesion_revocada_expira ON dbo.sesion_revocada(expira_en);
END;
COMMIT;
GO
