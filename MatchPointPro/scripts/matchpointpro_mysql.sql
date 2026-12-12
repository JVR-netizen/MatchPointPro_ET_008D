-- =====================================================================


DROP DATABASE IF EXISTS matchpointpro;
CREATE DATABASE matchpointpro CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE matchpointpro;

-- Catálogo de tipos de equipamiento
CREATE TABLE tipo_equipamiento (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_equipamiento PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_equipamiento_descripcion UNIQUE (descripcion)
);

-- Clientes del taller. El RUT se guarda sin puntos y con guion (12345678-5).
CREATE TABLE jugador (
    id               INT           NOT NULL AUTO_INCREMENT,
    rut              VARCHAR(10)   NOT NULL,
    nombre_completo  VARCHAR(100)  NOT NULL,
    telefono         CHAR(9)       NOT NULL,
    CONSTRAINT pk_jugador PRIMARY KEY (id),
    CONSTRAINT uq_jugador_rut UNIQUE (rut),
    CONSTRAINT ck_jugador_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

-- Equipamiento. Los tres tipos comparten la tabla; cada tipo usa solo sus columnas:
--   Competencia (1): tamano_aro, patron_encordado
--   Junior      (2): longitud_pulgadas, material_marco
--   Bolso       (3): capacidad_raquetas, compartimentos_termicos
-- El estado sigue el orden RECIBIDO -> EN_TALLER -> LISTO_PARA_RETIRO -> ENTREGADO.
CREATE TABLE equipamiento (
    id                      INT            NOT NULL AUTO_INCREMENT,
    id_tipo                 INT            NOT NULL,
    codigo_serie            VARCHAR(6)     NOT NULL,
    marca                   VARCHAR(50)    NOT NULL,
    modelo                  VARCHAR(50)    NOT NULL,
    anio_lanzamiento        INT            NOT NULL,
    peso_gramos             DECIMAL(4,1)   NOT NULL,
    estado                  VARCHAR(20)    NOT NULL DEFAULT 'RECIBIDO',
    id_jugador              INT            NOT NULL,
    tamano_aro              INT            NULL,
    patron_encordado        VARCHAR(5)     NULL,
    longitud_pulgadas       INT            NULL,
    material_marco          VARCHAR(20)    NULL,
    capacidad_raquetas      INT            NULL,
    compartimentos_termicos INT            NULL,
    CONSTRAINT pk_equipamiento PRIMARY KEY (id),
    CONSTRAINT uq_equipamiento_codigo UNIQUE (codigo_serie),
    CONSTRAINT fk_equipamiento_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_equipamiento (id_tipo),
    CONSTRAINT fk_equipamiento_jugador FOREIGN KEY (id_jugador) REFERENCES jugador (id),
    CONSTRAINT ck_equipamiento_anio CHECK (anio_lanzamiento >= 2000),
    CONSTRAINT ck_equipamiento_peso CHECK (peso_gramos > 0 AND peso_gramos <= 400),
    CONSTRAINT ck_equipamiento_estado CHECK (estado IN ('RECIBIDO', 'EN_TALLER', 'LISTO_PARA_RETIRO', 'ENTREGADO')),
    CONSTRAINT ck_equipamiento_aro CHECK (tamano_aro IS NULL OR tamano_aro BETWEEN 85 AND 115),
    CONSTRAINT ck_equipamiento_patron CHECK (patron_encordado IS NULL OR patron_encordado IN ('16x19', '18x20', '16x18')),
    CONSTRAINT ck_equipamiento_longitud CHECK (longitud_pulgadas IS NULL OR longitud_pulgadas BETWEEN 19 AND 26),
    CONSTRAINT ck_equipamiento_material CHECK (material_marco IS NULL OR material_marco IN ('Aluminio', 'Grafito', 'Compuesto')),
    CONSTRAINT ck_equipamiento_capacidad CHECK (capacidad_raquetas IS NULL OR capacidad_raquetas BETWEEN 3 AND 15),
    CONSTRAINT ck_equipamiento_termicos CHECK (compartimentos_termicos IS NULL OR compartimentos_termicos BETWEEN 0 AND 3)
);

-- Datos iniciales
INSERT INTO tipo_equipamiento (id_tipo, descripcion) VALUES (1, 'Raqueta de competencia');
INSERT INTO tipo_equipamiento (id_tipo, descripcion) VALUES (2, 'Raqueta junior');
INSERT INTO tipo_equipamiento (id_tipo, descripcion) VALUES (3, 'Bolso técnico');
