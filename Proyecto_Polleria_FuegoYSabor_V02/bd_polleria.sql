-- ============================================================================
-- Base de Datos: polleria (Polleria Fuego y Sabor - V02 MySQL JDBC)
-- Generado a partir de mysql/ConexionMYSQL.java y los 9 DAOs del proyecto.
-- Nota: El sembrado inicial de registros lo realiza automaticamente
--       SistemaPolleria.cargarDatosIniciales() en la primera ejecucion.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS polleria
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE polleria;

CREATE TABLE IF NOT EXISTS categoria (
    codigo      VARCHAR(20)  PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS proveedor (
    ruc          CHAR(11)     PRIMARY KEY,
    razon_social VARCHAR(150) NOT NULL,
    telefono     VARCHAR(20)  NOT NULL
);

CREATE TABLE IF NOT EXISTS producto (
    codigo        VARCHAR(20)   PRIMARY KEY,
    nombre        VARCHAR(120)  NOT NULL,
    precio        DECIMAL(10,2) NOT NULL,
    stock         INT           NOT NULL,
    estado        VARCHAR(20)   NOT NULL DEFAULT 'ACTIVO',
    cod_categoria VARCHAR(20)   NOT NULL,
    ruc_proveedor CHAR(11)      NULL,
    CONSTRAINT fk_producto_categoria FOREIGN KEY (cod_categoria) REFERENCES categoria(codigo),
    CONSTRAINT fk_producto_proveedor FOREIGN KEY (ruc_proveedor) REFERENCES proveedor(ruc)
);

CREATE TABLE IF NOT EXISTS mesa (
    numero    INT         PRIMARY KEY,
    capacidad INT         NOT NULL,
    estado    VARCHAR(20) NOT NULL DEFAULT 'LIBRE'
);

CREATE TABLE IF NOT EXISTS mesero (
    codigo VARCHAR(20)  PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    turno  VARCHAR(30)  NOT NULL
);

CREATE TABLE IF NOT EXISTS afiliado (
    dni       CHAR(8)      PRIMARY KEY,
    nombre    VARCHAR(120) NOT NULL,
    telefono  VARCHAR(20)  NOT NULL,
    descuento DECIMAL(5,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS metodo_pago (
    codigo VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL,
    activo TINYINT(1)  NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS pedido (
    codigo       VARCHAR(20) PRIMARY KEY,
    fecha_hora   DATETIME    NOT NULL,
    num_mesa     INT         NOT NULL,
    cod_mesero   VARCHAR(20) NOT NULL,
    dni_afiliado CHAR(8)     NULL,
    estado       VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    CONSTRAINT fk_pedido_mesa     FOREIGN KEY (num_mesa)     REFERENCES mesa(numero),
    CONSTRAINT fk_pedido_mesero   FOREIGN KEY (cod_mesero)   REFERENCES mesero(codigo),
    CONSTRAINT fk_pedido_afiliado FOREIGN KEY (dni_afiliado) REFERENCES afiliado(dni)
);

CREATE TABLE IF NOT EXISTS detalle_pedido (
    cod_pedido      VARCHAR(20)   NOT NULL,
    cod_producto    VARCHAR(20)   NOT NULL,
    cantidad        INT           NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (cod_pedido, cod_producto),
    CONSTRAINT fk_detalle_pedido   FOREIGN KEY (cod_pedido)   REFERENCES pedido(codigo) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (cod_producto) REFERENCES producto(codigo)
);

CREATE TABLE IF NOT EXISTS comprobante (
    numero        VARCHAR(30)   PRIMARY KEY,
    tipo          VARCHAR(20)   NOT NULL,
    fecha_emision DATETIME      NOT NULL,
    cod_pedido    VARCHAR(20)   NOT NULL UNIQUE,
    cod_metodo    VARCHAR(20)   NOT NULL,
    subtotal      DECIMAL(10,2) NOT NULL,
    descuento     DECIMAL(10,2) NOT NULL,
    igv           DECIMAL(10,2) NOT NULL,
    total         DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_comp_pedido FOREIGN KEY (cod_pedido) REFERENCES pedido(codigo),
    CONSTRAINT fk_comp_metodo FOREIGN KEY (cod_metodo) REFERENCES metodo_pago(codigo)
);
