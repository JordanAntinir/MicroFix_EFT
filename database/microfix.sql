CREATE TABLE CLIENTES (
                          rut VARCHAR2(20) PRIMARY KEY,
                          nombre VARCHAR2(120) NOT NULL,
                          telefono VARCHAR2(20) NOT NULL
);

CREATE TABLE NOTEBOOKS (
                           codigo_orden VARCHAR2(30) PRIMARY KEY,
                           marca VARCHAR2(60) NOT NULL,
                           modelo VARCHAR2(80) NOT NULL,
                           anio_compra NUMBER(4) NOT NULL,
                           tipo_servicio VARCHAR2(60) NOT NULL,
                           estado VARCHAR2(40) NOT NULL,
                           pulgadas NUMBER(4,1) NOT NULL,
                           estado_bateria VARCHAR2(40) NOT NULL,
                           cargador_original NUMBER(1) DEFAULT 0 NOT NULL,
                           rut_cliente VARCHAR2(20) NOT NULL,
                           CONSTRAINT fk_notebooks_cliente FOREIGN KEY (rut_cliente)
                               REFERENCES CLIENTES (rut),
                           CONSTRAINT chk_notebooks_cargador CHECK (cargador_original IN (0, 1))
);

CREATE TABLE COMPUTADORES_ESCRITORIO (
                                         codigo_orden VARCHAR2(30) PRIMARY KEY,
                                         marca VARCHAR2(60) NOT NULL,
                                         modelo VARCHAR2(80) NOT NULL,
                                         anio_compra NUMBER(4) NOT NULL,
                                         tipo_servicio VARCHAR2(60) NOT NULL,
                                         estado VARCHAR2(40) NOT NULL,
                                         formato_gabinete VARCHAR2(40) NOT NULL,
                                         refrigeracion_liquida NUMBER(1) DEFAULT 0 NOT NULL,
                                         tarjeta_grafica_dedicada NUMBER(1) DEFAULT 0 NOT NULL,
                                         rut_cliente VARCHAR2(20) NOT NULL,
                                         CONSTRAINT fk_escritorio_cliente FOREIGN KEY (rut_cliente)
                                             REFERENCES CLIENTES (rut),
                                         CONSTRAINT chk_escritorio_rl CHECK (refrigeracion_liquida IN (0, 1)),
                                         CONSTRAINT chk_escritorio_gpu CHECK (tarjeta_grafica_dedicada IN (0, 1))
);