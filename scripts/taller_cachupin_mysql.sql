DROP DATABASE IF EXISTS taller_cachupin;
CREATE DATABASE taller_cachupin CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE taller_cachupin;

CREATE TABLE cliente (
                         rut              VARCHAR(12)   NOT NULL,
                         nombre_completo  VARCHAR(120)  NOT NULL,
                         telefono         CHAR(9)       NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (rut)
    );

CREATE TABLE tipo_prenda (
                             id_tipo      INT          NOT NULL,
                             descripcion  VARCHAR(30)  NOT NULL,
                             CONSTRAINT pk_tipo_prenda PRIMARY KEY (id_tipo),
                             CONSTRAINT uq_tipo_prenda_descripcion UNIQUE (descripcion)
);

CREATE TABLE prenda_cachupin (
                                 codigo          VARCHAR(6)   NOT NULL,
                                 id_tipo         INT          NOT NULL,
                                 rut_cliente     VARCHAR(12)  NOT NULL,
                                 color           VARCHAR(50)  NOT NULL,
                                 cantidad        INT          NOT NULL,
                                 estado          VARCHAR(20)  NOT NULL DEFAULT 'Recibido',
                                 precio_total    INT          NOT NULL,
                                 tipo_manga      VARCHAR(20)  NULL,
                                 tipo_cuello     VARCHAR(20)  NULL,
                                 tipo_corte      VARCHAR(20)  NULL,
                                 tipo_tiro       VARCHAR(20)  NULL,
                                 CONSTRAINT pk_prenda_cachupin PRIMARY KEY (codigo),
                                 CONSTRAINT fk_prenda_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_prenda (id_tipo),
                                 CONSTRAINT fk_prenda_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
                                 CONSTRAINT ck_prenda_cantidad CHECK (cantidad BETWEEN 1 AND 50),
                                 CONSTRAINT ck_prenda_estado CHECK (estado IN ('Recibido', 'En confección', 'Entregado')),
                                 CONSTRAINT ck_prenda_precio CHECK (precio_total >= 0)
);

INSERT INTO tipo_prenda (id_tipo, descripcion) VALUES (1, 'Camisa');
INSERT INTO tipo_prenda (id_tipo, descripcion) VALUES (2, 'Pantalón');

