IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'Distribucion_de_pedidos_Alicorp')
BEGIN
    CREATE DATABASE Distribucion_de_pedidos_Alicorp;
END;
GO

USE Distribucion_de_pedidos_Alicorp;
GO

-- 1. TABLA USUARIO
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'usuario')
BEGIN
    CREATE TABLE usuario (
        id_usuario INT IDENTITY(1,1) PRIMARY KEY,
        nombre VARCHAR(100) NOT NULL,
        apellido VARCHAR(100) NOT NULL,
        dni VARCHAR(8) NOT NULL UNIQUE,
        email VARCHAR(150) NOT NULL UNIQUE,
        username VARCHAR(50) NOT NULL UNIQUE,
        contrasena_hash VARCHAR(255) NOT NULL,
        rol VARCHAR(30) NOT NULL,
        estado BIT DEFAULT 1 NOT NULL,
        intentos_fallidos INT DEFAULT 0 NOT NULL,
        bloqueado_hasta DATETIME NULL,
        creado_por INT NULL,
        fecha_creacion DATETIME DEFAULT GETDATE() NOT NULL,
        ultimo_acceso DATETIME NULL,
        CONSTRAINT FK_Usuario_Creador FOREIGN KEY (creado_por) REFERENCES usuario(id_usuario)
    );
END;
GO

-- 2. TABLA CLIENTE
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'cliente')
BEGIN
    CREATE TABLE cliente (
        id_cliente INT IDENTITY(1,1) PRIMARY KEY,
        ruc VARCHAR(11) NOT NULL UNIQUE,
        nombre VARCHAR(100) NOT NULL,
        apellido VARCHAR(100) NOT NULL,
        dni VARCHAR(8) NOT NULL UNIQUE,
        razon_social VARCHAR(150) NOT NULL,
        distrito VARCHAR(100) NULL,
        direccion VARCHAR(255) NOT NULL,
        referencia VARCHAR(255) NULL,
        telefono VARCHAR(15) NOT NULL,
        estado BIT DEFAULT 1 NOT NULL,
        fecha_registro DATETIME DEFAULT GETDATE() NOT NULL
    );
END;
GO

-- 3. TABLA PRODUCTO
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'producto')
BEGIN
    CREATE TABLE producto (
        id_producto INT IDENTITY(1,1) PRIMARY KEY,
        codigo_gtin VARCHAR(50) NOT NULL UNIQUE,
        nombre VARCHAR(150) NOT NULL,
        descripcion VARCHAR(255) NULL,
        categoria VARCHAR(50) NULL,
        unidad_medida VARCHAR(20) NULL,
        peso DECIMAL(10,2) NULL,
        precio DECIMAL(10,2) NOT NULL,
        stock_minimo INT DEFAULT 0 NOT NULL,
        fecha_creacion DATETIME DEFAULT GETDATE() NOT NULL,
        estado BIT DEFAULT 1 NOT NULL
    );
END;
GO

-- 4. TABLA INVENTARIO (CON OPCION B: stock_reservado)
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'inventario')
BEGIN
    CREATE TABLE inventario (
        id_inventario INT IDENTITY(1,1) PRIMARY KEY,
        id_producto INT NOT NULL,
        stock_disponible INT NOT NULL,
        stock_reservado INT DEFAULT 0 NOT NULL, -- OPCIÓN B: Stock separado/reservado para órdenes en curso
        ubicacion_pasillo VARCHAR(10) NULL,
        ubicacion_estante VARCHAR(10) NULL,
        ubicacion_nivel VARCHAR(10) NULL,
        CONSTRAINT FK_Inventario_Producto FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
    );
END
ELSE
BEGIN
    IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('inventario') AND name = 'stock_reservado')
    BEGIN
        ALTER TABLE inventario ADD stock_reservado INT DEFAULT 0 NOT NULL;
    END;
END;
GO

-- 5. TABLA ORDEN
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'orden')
BEGIN
    CREATE TABLE orden (
        id_orden INT IDENTITY(1,1) PRIMARY KEY,
        numero_orden VARCHAR(20) NULL UNIQUE,
        id_cliente INT NOT NULL,
        id_usuario_ventas INT NOT NULL,
        fecha_orden DATETIME DEFAULT GETDATE() NOT NULL,
        fecha_confirmacion DATETIME NULL,
        fecha_entrega_estimada DATETIME NULL,
        fecha_entrega_real DATETIME NULL,
        monto_total DECIMAL(10,2) NOT NULL,
        estado VARCHAR(30) NOT NULL,
        prioridad VARCHAR(10) NULL,
        observaciones VARCHAR(255) NULL,
        CONSTRAINT FK_Orden_Cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente),
        CONSTRAINT FK_Orden_UsuarioVentas FOREIGN KEY (id_usuario_ventas) REFERENCES usuario(id_usuario)
    );
END
ELSE
BEGIN
    IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('orden') AND name = 'numero_orden')
    BEGIN
        ALTER TABLE orden ADD numero_orden VARCHAR(20) NULL;
        ALTER TABLE orden ADD CONSTRAINT UQ_Orden_Numero UNIQUE (numero_orden);
    END;
END;
GO

-- 6. TABLA DETALLE_ORDEN
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'detalle_orden')
BEGIN
    CREATE TABLE detalle_orden (
        id_detalle INT IDENTITY(1,1) PRIMARY KEY,
        id_orden INT NOT NULL,
        id_producto INT NOT NULL,
        cantidad_solicitada INT NOT NULL,
        precio_unitario DECIMAL(10,2) NOT NULL,
        CONSTRAINT FK_DetalleOrden_Orden FOREIGN KEY (id_orden) REFERENCES orden(id_orden),
        CONSTRAINT FK_DetalleOrden_Producto FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
    );
END;
GO

-- 7. TABLA ASIGNACION_PICKING
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'asignacion_picking')
BEGIN
    CREATE TABLE asignacion_picking (
        id_asignacion INT IDENTITY(1,1) PRIMARY KEY,
        id_orden INT NOT NULL,
        id_operario_picking INT NOT NULL,
        id_encargado INT NOT NULL,
        fecha_asignacion DATETIME DEFAULT GETDATE() NOT NULL,
        fecha_finalizacion DATETIME NULL,
        estado VARCHAR(30) NOT NULL,
        CONSTRAINT FK_AsignacionPicking_Orden FOREIGN KEY (id_orden) REFERENCES orden(id_orden),
        CONSTRAINT FK_AsignacionPicking_Operario FOREIGN KEY (id_operario_picking) REFERENCES usuario(id_usuario),
        CONSTRAINT FK_AsignacionPicking_Encargado FOREIGN KEY (id_encargado) REFERENCES usuario(id_usuario)
    );
END;
GO

-- 8. TABLA LISTA_RECOLECCION
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'lista_recoleccion')
BEGIN
    CREATE TABLE lista_recoleccion (
        id_lista INT IDENTITY(1,1) PRIMARY KEY,
        id_asignacion INT NOT NULL,
        id_orden INT NOT NULL,
        id_producto INT NOT NULL,
        cantidad_solicitada INT NOT NULL,
        cantidad_recolectada INT DEFAULT 0 NOT NULL,
        ubicacion_pasillo VARCHAR(10) NULL,
        ubicacion_estante VARCHAR(10) NULL,
        ubicacion_nivel VARCHAR(10) NULL,
        estado VARCHAR(30) NOT NULL,
        fecha_inicio DATETIME NULL,
        fecha_fin DATETIME NULL,
        CONSTRAINT FK_ListaRecoleccion_Asignacion FOREIGN KEY (id_asignacion) REFERENCES asignacion_picking(id_asignacion),
        CONSTRAINT FK_ListaRecoleccion_Orden FOREIGN KEY (id_orden) REFERENCES orden(id_orden),
        CONSTRAINT FK_ListaRecoleccion_Producto FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
    );
END;
GO

-- 9. TABLA INCIDENCIA
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'incidencia')
BEGIN
    CREATE TABLE incidencia (
        id_incidencia INT IDENTITY(1,1) PRIMARY KEY,
        id_orden INT NOT NULL,
        id_usuario_reporta INT NOT NULL,
        etapa VARCHAR(20) NOT NULL,
        tipo_incidencia_general VARCHAR(30) NOT NULL,
        descripcion VARCHAR(255) NULL,
        fecha_registro DATETIME DEFAULT GETDATE() NOT NULL,
        estado VARCHAR(20) NOT NULL,
        id_usuario_resuelve INT NULL,
        fecha_resolucion DATETIME NULL,
        observaciones VARCHAR(255) NULL,
        CONSTRAINT FK_Incidencia_Orden FOREIGN KEY (id_orden) REFERENCES orden(id_orden),
        CONSTRAINT FK_Incidencia_UsuarioReporta FOREIGN KEY (id_usuario_reporta) REFERENCES usuario(id_usuario),
        CONSTRAINT FK_Incidencia_UsuarioResuelve FOREIGN KEY (id_usuario_resuelve) REFERENCES usuario(id_usuario)
    );
END;
GO

-- 10. TABLA DETALLE_INCIDENCIA
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'detalle_incidencia')
BEGIN
    CREATE TABLE detalle_incidencia (
        id_detalle_incidencia INT IDENTITY(1,1) PRIMARY KEY,
        id_incidencia INT NOT NULL,
        id_producto INT NOT NULL,
        tipo_incidencia VARCHAR(30) NOT NULL,
        descripcion_detalle VARCHAR(255) NULL,
        CONSTRAINT FK_DetalleIncidencia_Incidencia FOREIGN KEY (id_incidencia) REFERENCES incidencia(id_incidencia),
        CONSTRAINT FK_DetalleIncidencia_Producto FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
    );
END;
GO

-- 11. TABLA BULTO_CONSOLIDADO
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'bulto_consolidado')
BEGIN
    CREATE TABLE bulto_consolidado (
        id_bulto INT IDENTITY(1,1) PRIMARY KEY,
        id_orden INT NOT NULL,
        codigo_bulto VARCHAR(30) NOT NULL UNIQUE,
        cantidad_total_productos INT NOT NULL,
        peso_total DECIMAL(10,2) NULL,
        id_operario_consolidacion INT NOT NULL,
        fecha_consolidacion DATETIME DEFAULT GETDATE() NOT NULL,
        estado VARCHAR(30) NOT NULL,
        observaciones VARCHAR(255) NULL,
        CONSTRAINT FK_BultoConsolidado_Orden FOREIGN KEY (id_orden) REFERENCES orden(id_orden),
        CONSTRAINT FK_BultoConsolidado_Operario FOREIGN KEY (id_operario_consolidacion) REFERENCES usuario(id_usuario)
    );
END;
GO

-- 12. TABLA CAMION
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'camion')
BEGIN
    CREATE TABLE camion (
        id_camion INT IDENTITY(1,1) PRIMARY KEY,
        placa VARCHAR(10) NOT NULL UNIQUE,
        marca VARCHAR(50) NULL,
        modelo VARCHAR(50) NULL,
        capacidad_maxima_kg DECIMAL(10,2) NULL,
        capacidad_maxima_bultos INT NULL,
        id_conductor INT NULL,
        estado VARCHAR(20) NOT NULL,
        fecha_registro DATETIME DEFAULT GETDATE() NOT NULL,
        CONSTRAINT FK_Camion_Conductor FOREIGN KEY (id_conductor) REFERENCES usuario(id_usuario)
    );
END;
GO

-- 13. TABLA ASIGNACION_CAMION
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'asignacion_camion')
BEGIN
    CREATE TABLE asignacion_camion (
        id_asignacion_camion INT IDENTITY(1,1) PRIMARY KEY,
        id_camion INT NOT NULL,
        id_encargado INT NOT NULL,
        fecha_asignacion DATETIME DEFAULT GETDATE() NOT NULL,
        turno VARCHAR(20) NULL,
        ruta VARCHAR(100) NULL,
        estado VARCHAR(20) NOT NULL,
        observaciones VARCHAR(255) NULL,
        CONSTRAINT FK_AsignacionCamion_Camion FOREIGN KEY (id_camion) REFERENCES camion(id_camion),
        CONSTRAINT FK_AsignacionCamion_Encargado FOREIGN KEY (id_encargado) REFERENCES usuario(id_usuario)
    );
END;
GO

-- 14. TABLA DETALLE_ASIGNACION_CAMION
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'detalle_asignacion_camion')
BEGIN
    CREATE TABLE detalle_asignacion_camion (
        id_detalle_asignacion INT IDENTITY(1,1) PRIMARY KEY,
        id_asignacion_camion INT NOT NULL,
        id_orden INT NOT NULL,
        CONSTRAINT FK_DetalleAsignacionCamion_Asignacion FOREIGN KEY (id_asignacion_camion) REFERENCES asignacion_camion(id_asignacion_camion),
        CONSTRAINT FK_DetalleAsignacionCamion_Orden FOREIGN KEY (id_orden) REFERENCES orden(id_orden)
    );
END;
GO

-- 15. TABLA GUIA_REMISION
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'guia_remision')
BEGIN
    CREATE TABLE guia_remision (
        id_grr INT IDENTITY(1,1) PRIMARY KEY,
        id_orden INT NOT NULL,
        numero_grr VARCHAR(20) NOT NULL UNIQUE,
        codigo_unico_verificacion VARCHAR(100) NOT NULL,
        fecha_emision DATE NOT NULL,
        hora_emision TIME NOT NULL,
        id_camion INT NOT NULL,
        nombre_conductor VARCHAR(100) NULL,
        dni_conductor VARCHAR(8) NULL,
        punto_partida VARCHAR(150) NULL,
        punto_llegada VARCHAR(150) NULL,
        monto_total DECIMAL(10,2) NULL,
        estado VARCHAR(20) NOT NULL,
        ruta_pdf VARCHAR(255) NULL,
        CONSTRAINT FK_GuiaRemision_Orden FOREIGN KEY (id_orden) REFERENCES orden(id_orden),
        CONSTRAINT FK_GuiaRemision_Camion FOREIGN KEY (id_camion) REFERENCES camion(id_camion)
    );
END;
GO

-- 16. TABLA RUTA_ENTREGA
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'ruta_entrega')
BEGIN
    CREATE TABLE ruta_entrega (
        id_ruta INT IDENTITY(1,1) PRIMARY KEY,
        id_camion INT NOT NULL,
        id_repartidor INT NOT NULL,
        fecha_ruta DATE NOT NULL,
        turno VARCHAR(20) NULL,
        estado VARCHAR(20) NOT NULL,
        observaciones VARCHAR(255) NULL,
        CONSTRAINT FK_RutaEntrega_Camion FOREIGN KEY (id_camion) REFERENCES camion(id_camion),
        CONSTRAINT FK_RutaEntrega_Repartidor FOREIGN KEY (id_repartidor) REFERENCES usuario(id_usuario)
    );
END;
GO

-- 17. TABLA ENTREGA
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'entrega')
BEGIN
    CREATE TABLE entrega (
        id_entrega INT IDENTITY(1,1) PRIMARY KEY,
        id_orden INT NOT NULL,
        id_ruta INT NOT NULL,
        id_repartidor INT NOT NULL,
        tipo VARCHAR(20) NOT NULL,
        dni_receptor VARCHAR(8) NULL,
        nombre_receptor VARCHAR(100) NULL,
        fecha_entrega DATETIME NULL,
        ubicacion_gps VARCHAR(50) NULL,
        motivo_no_entrega VARCHAR(50) NULL,
        descripcion_no_entrega VARCHAR(255) NULL,
        firma_digital VARCHAR(500) NULL,
        estado VARCHAR(20) NOT NULL,
        CONSTRAINT FK_Entrega_Orden FOREIGN KEY (id_orden) REFERENCES orden(id_orden),
        CONSTRAINT FK_Entrega_Ruta FOREIGN KEY (id_ruta) REFERENCES ruta_entrega(id_ruta),
        CONSTRAINT FK_Entrega_Repartidor FOREIGN KEY (id_repartidor) REFERENCES usuario(id_usuario)
    );
END;
GO

-- 18. TABLA LOG_AUDITORIA
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'log_auditoria')
BEGIN
    CREATE TABLE log_auditoria (
        id_log INT IDENTITY(1,1) PRIMARY KEY,
        id_usuario INT NOT NULL,
        accion VARCHAR(50) NOT NULL,
        entidad_afectada VARCHAR(50) NOT NULL,
        id_entidad INT NULL,
        estado_anterior VARCHAR(50) NULL,
        estado_nuevo VARCHAR(50) NULL,
        fecha_hora DATETIME DEFAULT GETDATE() NOT NULL,
        direccion_ip VARCHAR(45) NULL,
        dispositivo VARCHAR(100) NULL,
        observaciones VARCHAR(255) NULL,
        CONSTRAINT FK_LogAuditoria_Usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
    );
END;
GO

-- 19. TABLA REPORTE_PRODUCTIVIDAD
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'reporte_productividad')
BEGIN
    CREATE TABLE reporte_productividad (
        id_reporte INT IDENTITY(1,1) PRIMARY KEY,
        id_operario INT NOT NULL,
        fecha_inicio DATE NOT NULL,
        fecha_fin DATE NOT NULL,
        pedidos_completados INT NOT NULL,
        tiempo_promedio_por_pedido DECIMAL(10,2) NULL,
        incidencias_registradas INT NOT NULL,
        productos_recolectados INT NOT NULL,
        fecha_generacion DATETIME DEFAULT GETDATE() NOT NULL,
        id_usuario_genera INT NOT NULL,
        formato VARCHAR(10) NULL,
        CONSTRAINT FK_ReporteProductividad_Operario FOREIGN KEY (id_operario) REFERENCES usuario(id_usuario),
        CONSTRAINT FK_ReporteProductividad_UsuarioGenera FOREIGN KEY (id_usuario_genera) REFERENCES usuario(id_usuario)
    );
END;
GO

-- 20. ÍNDICES
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_Usuario_Username')
    CREATE INDEX IX_Usuario_Username ON usuario(username);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_Usuario_Email')
    CREATE INDEX IX_Usuario_Email ON usuario(email);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_Orden_Estado')
    CREATE INDEX IX_Orden_Estado ON orden(estado);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_LogAuditoria_Fecha')
    CREATE INDEX IX_LogAuditoria_Fecha ON log_auditoria(fecha_hora DESC);
GO

-- 21. DATOS INICIALES (SEEDS)
IF NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'admin_user')
BEGIN
    INSERT INTO usuario (nombre, apellido, dni, email, username, contrasena_hash, rol, estado, intentos_fallidos, creado_por, fecha_creacion)
    VALUES 
    ('Administrador', 'WMS', '00000001', 'admin@alicorp.com', 'admin_user', '$2a$10$FZ.oDOtZ5Cv4abDzDsTLReVVQNl4YkoWczvT8RyqnMG2XGsdSO6Pe', 'Administrador', 1, 0, NULL, GETDATE()),
    ('Carlos', 'Mendoza', '10203040', 'carlos.mendoza@alicorp.com', 'carlos_ventas', '$2a$10$FZ.oDOtZ5Cv4abDzDsTLReVVQNl4YkoWczvT8RyqnMG2XGsdSO6Pe', 'Representante de Ventas', 1, 0, 1, GETDATE()),
    ('Roberto', 'Gomez', '20304050', 'roberto.gomez@alicorp.com', 'roberto_almacen', '$2a$10$FZ.oDOtZ5Cv4abDzDsTLReVVQNl4YkoWczvT8RyqnMG2XGsdSO6Pe', 'Encargado de Almacén', 1, 0, 1, GETDATE()),
    ('Luis', 'Torres', '30405060', 'luis.torres@alicorp.com', 'luis_picking', '$2a$10$FZ.oDOtZ5Cv4abDzDsTLReVVQNl4YkoWczvT8RyqnMG2XGsdSO6Pe', 'Operario de Picking', 1, 0, 1, GETDATE());
END;
GO

-- Usuarios para Postman y roles de consolidación / despacho / reparto
IF NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'admin')
BEGIN
    INSERT INTO usuario (nombre, apellido, dni, email, username, contrasena_hash, rol, estado, intentos_fallidos, creado_por)
    VALUES ('Admin', 'Sistema', '00000002', 'admin.sys@alicorp.com', 'admin', '$2a$10$FZ.oDOtZ5Cv4abDzDsTLReVVQNl4YkoWczvT8RyqnMG2XGsdSO6Pe', 'Administrador', 1, 0, 1);
END;

IF NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'maria_consolidacion')
BEGIN
    INSERT INTO usuario (nombre, apellido, dni, email, username, contrasena_hash, rol, estado, intentos_fallidos, creado_por)
    VALUES ('Maria', 'Ríos', '40506070', 'maria.rios@alicorp.com', 'maria_consolidacion', '$2a$10$FZ.oDOtZ5Cv4abDzDsTLReVVQNl4YkoWczvT8RyqnMG2XGsdSO6Pe', 'Operario de Consolidación', 1, 0, 1);
END;

IF NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'ana_consolidacion')
BEGIN
    INSERT INTO usuario (nombre, apellido, dni, email, username, contrasena_hash, rol, estado, intentos_fallidos, creado_por)
    VALUES ('Ana', 'Consolidación', '40506071', 'ana.consol@alicorp.com', 'ana_consolidacion', '$2a$10$FZ.oDOtZ5Cv4abDzDsTLReVVQNl4YkoWczvT8RyqnMG2XGsdSO6Pe', 'Operario de Consolidación', 1, 0, 1);
END;

IF NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'jose_despacho')
BEGIN
    INSERT INTO usuario (nombre, apellido, dni, email, username, contrasena_hash, rol, estado, intentos_fallidos, creado_por)
    VALUES ('José', 'Ramirez', '50607080', 'jose.ramirez@alicorp.com', 'jose_despacho', '$2a$10$FZ.oDOtZ5Cv4abDzDsTLReVVQNl4YkoWczvT8RyqnMG2XGsdSO6Pe', 'Operario de Despacho', 1, 0, 1);
END;

IF NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'pedro_despacho')
BEGIN
    INSERT INTO usuario (nombre, apellido, dni, email, username, contrasena_hash, rol, estado, intentos_fallidos, creado_por)
    VALUES ('Pedro', 'Despacho', '50607081', 'pedro.despacho@alicorp.com', 'pedro_despacho', '$2a$10$FZ.oDOtZ5Cv4abDzDsTLReVVQNl4YkoWczvT8RyqnMG2XGsdSO6Pe', 'Operario de Despacho', 1, 0, 1);
END;

IF NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'juan_reparto')
BEGIN
    INSERT INTO usuario (nombre, apellido, dni, email, username, contrasena_hash, rol, estado, intentos_fallidos, creado_por)
    VALUES ('Juan', 'Flores', '60708090', 'juan.flores@alicorp.com', 'juan_reparto', '$2a$10$FZ.oDOtZ5Cv4abDzDsTLReVVQNl4YkoWczvT8RyqnMG2XGsdSO6Pe', 'Chofer de Reparto', 1, 0, 1);
END;
GO

IF NOT EXISTS (SELECT 1 FROM cliente)
BEGIN
    INSERT INTO cliente (ruc, nombre, apellido, dni, razon_social, distrito, direccion, referencia, telefono, estado, fecha_registro)
    VALUES 
    ('20123456789', 'Bodega', 'Los Amigos', '12345678', 'BODEGA LOS AMIGOS EIRL', 'Surco', 'Av. Tomas Marsano 123', 'Frente al parque', '987654321', 1, GETDATE()),
    ('20987654321', 'Minimarket', 'El Sol', '87654321', 'MINIMARKET EL SOL SAC', 'Miraflores', 'Av. Larco 456', 'Cruce con Benavides', '912345678', 1, GETDATE());
END;
GO

IF NOT EXISTS (SELECT 1 FROM producto)
BEGIN
    INSERT INTO producto (codigo_gtin, nombre, descripcion, categoria, unidad_medida, peso, precio, stock_minimo, fecha_creacion, estado)
    VALUES 
    ('775123456789', 'Fideos Don Vittorio 500g', 'Fideos spaghetti de sémola', 'Abarrotes', 'Bolsa', 0.50, 2.50, 50, GETDATE(), 1),
    ('775123456790', 'Aceite Primor Premium 1L', 'Aceite vegetal refinado', 'Aceites', 'Botella', 0.92, 8.90, 40, GETDATE(), 1),
    ('775123456791', 'Galletas Margarita 6pk', 'Galletas dulces tradicionales', 'Golosinas', 'Paquete', 0.36, 3.20, 60, GETDATE(), 1),
    ('775123456792', 'Detergente Bolívar 1kg', 'Detergente en polvo limpieza profunda', 'Cuidado del Hogar', 'Bolsa', 1.00, 7.50, 30, GETDATE(), 1);
END;
GO

IF NOT EXISTS (SELECT 1 FROM inventario)
BEGIN
    INSERT INTO inventario (id_producto, stock_disponible, stock_reservado, ubicacion_pasillo, ubicacion_estante, ubicacion_nivel)
    VALUES 
    (1, 500, 0, 'P-01', 'E-03', 'N-01'),
    (2, 350, 0, 'P-02', 'E-01', 'N-02'),
    (3, 600, 0, 'P-03', 'E-02', 'N-01'),
    (4, 200, 0, 'P-04', 'E-04', 'N-01');
END;
GO

IF NOT EXISTS (SELECT 1 FROM camion)
BEGIN
    INSERT INTO camion (placa, marca, modelo, capacidad_maxima_kg, capacidad_maxima_bultos, id_conductor, estado)
    VALUES 
    ('ABC-123', 'Volvo', 'FH16', 15000.00, 500, NULL, 'Disponible'),
    ('DEF-456', 'Mercedes-Benz', 'Actros', 12000.00, 400, NULL, 'Disponible');
END;
GO
