CREATE TABLE IF NOT EXISTS upeu_perfil (
    id_perfil  IDENTITY    NOT NULL,
    nombre     VARCHAR(20) NOT NULL,
    codigo     VARCHAR(60) NOT NULL,
    CONSTRAINT upeu_perfil_pk PRIMARY KEY (id_perfil)
);
CREATE TABLE IF NOT EXISTS upeu_usuario (
    id_usuario IDENTITY    NOT NULL,
    usuario    VARCHAR(20) NOT NULL,
    clave      VARCHAR(60) NOT NULL,
    id_perfil  INTEGER     NOT NULL,
    estado     VARCHAR(10) NOT NULL,
    CONSTRAINT upeu_usuario_pk PRIMARY KEY (id_usuario)
);
CREATE TABLE IF NOT EXISTS upeu_emisor (
    id_emisor        IDENTITY    NOT NULL,
    ruc              VARCHAR(20) NOT NULL,
    nombre_comercial VARCHAR(60) NOT NULL,
    ubigeo           VARCHAR(10) NOT NULL,
    domicilio_fiscal VARCHAR(60) NOT NULL,
    urbanizacion     VARCHAR(40) NOT NULL,
    departamento     VARCHAR(30) NOT NULL,
    provincia        VARCHAR(30) NOT NULL,
    distrito         VARCHAR(30) NOT NULL,
    CONSTRAINT upeu_emisor_pk PRIMARY KEY (id_emisor)
);
CREATE TABLE IF NOT EXISTS upeu_proveedor (
    id_proveedor  IDENTITY    NOT NULL,
    dniruc        VARCHAR(12) NOT NULL,
    nombres_raso  VARCHAR(60) NOT NULL,
    tipo_doc      VARCHAR(12) NOT NULL,
    celular       VARCHAR(12) NOT NULL,
    email         VARCHAR(40) NOT NULL,
    direccion     VARCHAR(80) NOT NULL,
    CONSTRAINT upeu_proveedor_pk PRIMARY KEY (id_proveedor)
);
CREATE TABLE IF NOT EXISTS upeu_unid_medida (
    id_unidad     IDENTITY    NOT NULL,
    nombre_medida VARCHAR(40) NOT NULL,
    CONSTRAINT upeu_unid_medida_pk PRIMARY KEY (id_unidad)
);
CREATE TABLE IF NOT EXISTS upeu_categoria (
    id_categoria IDENTITY    NOT NULL,
    nombre       VARCHAR(40) NOT NULL,
    CONSTRAINT upeu_categoria_pk PRIMARY KEY (id_categoria)
);
CREATE TABLE IF NOT EXISTS upeu_marca (
    id_marca IDENTITY    NOT NULL,
    nombre   VARCHAR(40) NOT NULL,
    CONSTRAINT upeu_marca_pk PRIMARY KEY (id_marca)
);
CREATE TABLE IF NOT EXISTS upeu_producto (
    id_producto  IDENTITY    NOT NULL,
    nombre       VARCHAR(80) NOT NULL,
    pu           DOUBLE      NOT NULL,
    puold        DOUBLE      NOT NULL,
    utilidad     DOUBLE      NOT NULL,
    stock        DOUBLE      NOT NULL,
    stockold     DOUBLE      NOT NULL,
    id_categoria INTEGER     NOT NULL,
    id_marca     INTEGER     NOT NULL,
    id_unidad    INTEGER     NOT NULL,
    CONSTRAINT upeu_producto_pk PRIMARY KEY (id_producto)
);
CREATE TABLE IF NOT EXISTS upeu_cliente (
    dniruc         VARCHAR(12) NOT NULL,
    nombres        VARCHAR(60) NOT NULL,
    tipo_documento VARCHAR(12) NOT NULL,
    rep_legal      VARCHAR(60) NOT NULL,
    CONSTRAINT upeu_cliente_pk PRIMARY KEY (dniruc)
);
CREATE TABLE IF NOT EXISTS upeu_venta (
    id_venta    IDENTITY    NOT NULL,
    preciobase  DOUBLE      NOT NULL,
    igv         DOUBLE      NOT NULL,
    preciototal DOUBLE      NOT NULL,
    dniruc      VARCHAR(12) NOT NULL,
    id_usuario  INTEGER     NOT NULL,
    num_doc     VARCHAR(40) NOT NULL,
    fecha_gener DATE        NOT NULL,
    serie       VARCHAR(10) NOT NULL,
    tipo_doc    VARCHAR(20) NOT NULL,
    CONSTRAINT upeu_venta_pk PRIMARY KEY (id_venta)
);
CREATE TABLE IF NOT EXISTS upeu_venta_detalle (
    id_venta_detalle IDENTITY NOT NULL,
    pu               DOUBLE   NOT NULL,
    cantidad         DOUBLE   NOT NULL,
    descuento        DOUBLE   NOT NULL,
    subtotal         DOUBLE   NOT NULL,
    id_venta         INTEGER  NOT NULL,
    id_producto      INTEGER  NOT NULL,
    CONSTRAINT upeu_venta_detalle_pk PRIMARY KEY (id_venta_detalle)
);
CREATE TABLE IF NOT EXISTS upeu_compra (
    id_compra    IDENTITY    NOT NULL,
    precio_base  DOUBLE      NOT NULL,
    igv          DOUBLE      NOT NULL,
    preciototal  DOUBLE      NOT NULL,
    id_proveedor INTEGER     NOT NULL,
    id_usuario   INTEGER     NOT NULL,
    serie        VARCHAR(10) NOT NULL,
    num_doc      VARCHAR(12) NOT NULL,
    fecha_comp   DATE        NOT NULL,
    tipo_doc     VARCHAR(20) NOT NULL,
    fecha_reg    DATE        NOT NULL,
    CONSTRAINT upeu_compra_pk PRIMARY KEY (id_compra)
);
CREATE TABLE IF NOT EXISTS upeu_compra_detalle (
    id_compra_detalle IDENTITY NOT NULL,
    pu                DOUBLE   NOT NULL,
    cantidad          DOUBLE   NOT NULL,
    subtotal          DOUBLE   NOT NULL,
    id_compra         INTEGER  NOT NULL,
    id_producto       INTEGER  NOT NULL,
    CONSTRAINT upeu_compra_detalle_pk PRIMARY KEY (id_compra_detalle)
);
CREATE TABLE IF NOT EXISTS upeu_vent_carrito (
    id_carrito      IDENTITY    NOT NULL,
    dniruc          VARCHAR(12) NOT NULL,
    id_producto     INTEGER     NOT NULL,
    nombre_producto VARCHAR(80) NOT NULL,
    cantidad        DOUBLE      NOT NULL,
    punitario       DOUBLE      NOT NULL,
    ptotal          DOUBLE      NOT NULL,
    estado          INTEGER     NOT NULL,
    id_usuario      INTEGER     NOT NULL,
    CONSTRAINT upeu_vent_carrito_pk PRIMARY KEY (id_carrito)
);
CREATE TABLE IF NOT EXISTS upeu_comp_carrito (
    id_compcarrito  IDENTITY    NOT NULL,
    id_proveedor    INTEGER     NOT NULL,
    id_producto     INTEGER     NOT NULL,
    nombre_producto VARCHAR(80) NOT NULL,
    cantidad        DOUBLE      NOT NULL,
    punitario       DOUBLE      NOT NULL,
    ptotal          DOUBLE      NOT NULL,
    estado          INTEGER     NOT NULL,
    id_usuario      INTEGER     NOT NULL,
    CONSTRAINT upeu_comp_carrito_pk PRIMARY KEY (id_compcarrito)
);
ALTER TABLE upeu_usuario        ADD CONSTRAINT IF NOT EXISTS fk_usuario_perfil      FOREIGN KEY (id_perfil)    REFERENCES upeu_perfil(id_perfil);
ALTER TABLE upeu_producto       ADD CONSTRAINT IF NOT EXISTS fk_producto_categoria  FOREIGN KEY (id_categoria) REFERENCES upeu_categoria(id_categoria);
ALTER TABLE upeu_producto       ADD CONSTRAINT IF NOT EXISTS fk_producto_marca      FOREIGN KEY (id_marca)     REFERENCES upeu_marca(id_marca);
ALTER TABLE upeu_producto       ADD CONSTRAINT IF NOT EXISTS fk_producto_unidad     FOREIGN KEY (id_unidad)    REFERENCES upeu_unid_medida(id_unidad);
ALTER TABLE upeu_venta          ADD CONSTRAINT IF NOT EXISTS fk_venta_cliente       FOREIGN KEY (dniruc)       REFERENCES upeu_cliente(dniruc);
ALTER TABLE upeu_venta          ADD CONSTRAINT IF NOT EXISTS fk_venta_usuario       FOREIGN KEY (id_usuario)   REFERENCES upeu_usuario(id_usuario);
ALTER TABLE upeu_venta_detalle  ADD CONSTRAINT IF NOT EXISTS fk_ventadet_venta      FOREIGN KEY (id_venta)     REFERENCES upeu_venta(id_venta);
ALTER TABLE upeu_venta_detalle  ADD CONSTRAINT IF NOT EXISTS fk_ventadet_producto   FOREIGN KEY (id_producto)  REFERENCES upeu_producto(id_producto);
ALTER TABLE upeu_compra         ADD CONSTRAINT IF NOT EXISTS fk_compra_proveedor    FOREIGN KEY (id_proveedor) REFERENCES upeu_proveedor(id_proveedor);
ALTER TABLE upeu_compra         ADD CONSTRAINT IF NOT EXISTS fk_compra_usuario      FOREIGN KEY (id_usuario)   REFERENCES upeu_usuario(id_usuario);
ALTER TABLE upeu_compra_detalle ADD CONSTRAINT IF NOT EXISTS fk_compradet_compra    FOREIGN KEY (id_compra)    REFERENCES upeu_compra(id_compra);
ALTER TABLE upeu_compra_detalle ADD CONSTRAINT IF NOT EXISTS fk_compradet_producto  FOREIGN KEY (id_producto)  REFERENCES upeu_producto(id_producto);
MERGE INTO upeu_perfil (id_perfil, nombre, codigo) KEY(id_perfil) VALUES (1, 'Root', 'ROOT');
MERGE INTO upeu_perfil (id_perfil, nombre, codigo) KEY(id_perfil) VALUES (2, 'Administrador', 'ADM');
MERGE INTO upeu_perfil (id_perfil, nombre, codigo) KEY(id_perfil) VALUES (3, 'Reporte', 'REP');
MERGE INTO upeu_usuario (id_usuario, usuario, clave, estado, id_perfil) KEY(id_usuario) VALUES (1, 'admin', 'admin123', 'ACTIVO', 1);
MERGE INTO upeu_unid_medida (id_unidad, nombre_medida) KEY(id_unidad) VALUES (1, 'Unidad');
MERGE INTO upeu_unid_medida (id_unidad, nombre_medida) KEY(id_unidad) VALUES (2, 'Par');
MERGE INTO upeu_unid_medida (id_unidad, nombre_medida) KEY(id_unidad) VALUES (3, 'Caja');
MERGE INTO upeu_unid_medida (id_unidad, nombre_medida) KEY(id_unidad) VALUES (4, 'Kit');
MERGE INTO upeu_categoria (id_categoria, nombre) KEY(id_categoria) VALUES (1, 'Laptops');
MERGE INTO upeu_categoria (id_categoria, nombre) KEY(id_categoria) VALUES (2, 'Desktops');
MERGE INTO upeu_categoria (id_categoria, nombre) KEY(id_categoria) VALUES (3, 'Celulares');
MERGE INTO upeu_categoria (id_categoria, nombre) KEY(id_categoria) VALUES (4, 'Tablets');
MERGE INTO upeu_categoria (id_categoria, nombre) KEY(id_categoria) VALUES (5, 'Accesorios');
MERGE INTO upeu_categoria (id_categoria, nombre) KEY(id_categoria) VALUES (6, 'Componentes');
MERGE INTO upeu_marca (id_marca, nombre) KEY(id_marca) VALUES (1, 'Samsung');
MERGE INTO upeu_marca (id_marca, nombre) KEY(id_marca) VALUES (2, 'Apple');
MERGE INTO upeu_marca (id_marca, nombre) KEY(id_marca) VALUES (3, 'HP');
MERGE INTO upeu_marca (id_marca, nombre) KEY(id_marca) VALUES (4, 'Lenovo');
MERGE INTO upeu_marca (id_marca, nombre) KEY(id_marca) VALUES (5, 'Dell');
MERGE INTO upeu_marca (id_marca, nombre) KEY(id_marca) VALUES (6, 'Asus');
MERGE INTO upeu_marca (id_marca, nombre) KEY(id_marca) VALUES (7, 'Sony');
MERGE INTO upeu_marca (id_marca, nombre) KEY(id_marca) VALUES (8, 'LG');
MERGE INTO upeu_emisor (id_emisor, ruc, nombre_comercial, ubigeo, domicilio_fiscal, urbanizacion, departamento, provincia, distrito) KEY(id_emisor) VALUES (1, '20601234567', 'SysElectroTech SAC', '210101', 'Av. Tecnologia 1234 Piso 3', 'Urb. Industrial', 'Puno', 'Puno', 'Puno');
MERGE INTO upeu_producto (id_producto, nombre, pu, puold, utilidad, stock, stockold, id_categoria, id_marca, id_unidad) KEY(id_producto) VALUES (1, 'Laptop HP Pavilion 15 Core i5', 2800.00, 2500.00, 300.00, 10.0, 10.0, 1, 3, 1);
MERGE INTO upeu_producto (id_producto, nombre, pu, puold, utilidad, stock, stockold, id_categoria, id_marca, id_unidad) KEY(id_producto) VALUES (2, 'Samsung Galaxy A54 5G', 1450.00, 1200.00, 250.00, 15.0, 15.0, 3, 1, 1);
MERGE INTO upeu_producto (id_producto, nombre, pu, puold, utilidad, stock, stockold, id_categoria, id_marca, id_unidad) KEY(id_producto) VALUES (3, 'Laptop Lenovo IdeaPad 3 Ryzen 5', 2400.00, 2100.00, 300.00, 8.0, 8.0, 1, 4, 1);
MERGE INTO upeu_producto (id_producto, nombre, pu, puold, utilidad, stock, stockold, id_categoria, id_marca, id_unidad) KEY(id_producto) VALUES (4, 'Cable HDMI 2.0 1.8m', 25.00, 18.00, 7.00, 50.0, 50.0, 5, 1, 1);
MERGE INTO upeu_producto (id_producto, nombre, pu, puold, utilidad, stock, stockold, id_categoria, id_marca, id_unidad) KEY(id_producto) VALUES (5, 'Mouse Asus ROG Optical Gaming', 180.00, 150.00, 30.00, 20.0, 20.0, 5, 6, 1);
MERGE INTO upeu_cliente (dniruc, nombres, tipo_documento, rep_legal) KEY(dniruc) VALUES ('43631917', 'Cliente General', 'DNI', 'Cliente General');
