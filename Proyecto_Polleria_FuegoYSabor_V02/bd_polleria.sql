DROP DATABASE IF  EXISTS polleria;
CREATE DATABASE IF NOT EXISTS polleria;
USE polleria;

CREATE TABLE categoria (
  codigo VARCHAR(10) PRIMARY KEY,
  nombre VARCHAR(50) NOT NULL,
  descripcion VARCHAR(150) NOT NULL
);

CREATE TABLE proveedor (
  ruc CHAR(11) PRIMARY KEY,
  razon_social VARCHAR(100) NOT NULL,
  telefono VARCHAR(15) NOT NULL
);

CREATE TABLE producto (
  codigo VARCHAR(10) PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  precio DECIMAL(8,2) NOT NULL,
  stock INT NOT NULL,
  estado VARCHAR(10) NOT NULL DEFAULT 'ACTIVO',
  cod_categoria VARCHAR(10) NOT NULL,
  ruc_proveedor CHAR(11) NULL,
  FOREIGN KEY (cod_categoria) REFERENCES categoria(codigo),
  FOREIGN KEY (ruc_proveedor) REFERENCES proveedor(ruc)
);

CREATE TABLE mesa (
  numero INT PRIMARY KEY,
  capacidad INT NOT NULL,
  estado VARCHAR(10) NOT NULL DEFAULT 'LIBRE'
);

CREATE TABLE mesero (
  codigo VARCHAR(10) PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  turno VARCHAR(20) NOT NULL
);

CREATE TABLE afiliado (
  dni CHAR(8) PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  telefono VARCHAR(15) NOT NULL,
  descuento DECIMAL(5,2) NOT NULL
);

CREATE TABLE metodo_pago (
  codigo VARCHAR(10) PRIMARY KEY,
  nombre VARCHAR(30) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE pedido (
  codigo VARCHAR(10) PRIMARY KEY,
  fecha_hora DATETIME NOT NULL,
  num_mesa INT NOT NULL,
  cod_mesero VARCHAR(10) NOT NULL,
  dni_afiliado CHAR(8) NULL,
  estado VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE',
  FOREIGN KEY (num_mesa) REFERENCES mesa(numero),
  FOREIGN KEY (cod_mesero) REFERENCES mesero(codigo),
  FOREIGN KEY (dni_afiliado) REFERENCES afiliado(dni)
);

CREATE TABLE detalle_pedido (
  cod_pedido VARCHAR(10),
  cod_producto VARCHAR(10),
  cantidad INT NOT NULL,
  precio_unitario DECIMAL(8,2) NOT NULL,
  PRIMARY KEY (cod_pedido, cod_producto),
  FOREIGN KEY (cod_pedido) REFERENCES pedido(codigo),
  FOREIGN KEY (cod_producto) REFERENCES producto(codigo)
);

CREATE TABLE comprobante (
  numero VARCHAR(15) PRIMARY KEY,
  tipo VARCHAR(10) NOT NULL,
  fecha_emision DATETIME NOT NULL,
  cod_pedido VARCHAR(10) NOT NULL,
  cod_metodo VARCHAR(10) NOT NULL,
  subtotal DECIMAL(10,2) NOT NULL,
  descuento DECIMAL(10,2) NOT NULL,
  igv DECIMAL(10,2) NOT NULL,
  total DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (cod_pedido) REFERENCES pedido(codigo),
  FOREIGN KEY (cod_metodo) REFERENCES metodo_pago(codigo)
);
