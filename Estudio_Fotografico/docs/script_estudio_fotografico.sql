BEGIN
EXECUTE IMMEDIATE 'DROP TABLE sesion CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN
    IF SQLCODE != -942 THEN RAISE; END IF;
END;
/

BEGIN
EXECUTE IMMEDIATE 'DROP TABLE cliente CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN
    IF SQLCODE != -942 THEN RAISE; END IF;
END;
/

CREATE TABLE cliente (
    rut      VARCHAR2(10)  NOT NULL,
    nombre   VARCHAR2(50)  NOT NULL,
    apellido VARCHAR2(50)  NOT NULL,
    email    VARCHAR2(100) NOT NULL,
    telefono VARCHAR2(9)   NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT chk_cliente_tel CHECK (REGEXP_LIKE(telefono, '^[0-9]{9}$'))
);

CREATE TABLE sesion (
    id                  VARCHAR2(8)      NOT NULL,
    tipo                VARCHAR2(20) NOT NULL,
    fecha               DATE         NOT NULL,
    horas               NUMBER(2)    NOT NULL,
    estado              VARCHAR2(20) DEFAULT 'Agendada' NOT NULL,
    rut_cliente         VARCHAR2(10) NOT NULL,
    tipo_fondo          VARCHAR2(50) NULL,
    fotos_editadas      NUMBER(2)    NULL,
    cantidad_fotografos NUMBER(1)    NULL,
    tipo_evento         VARCHAR2(50) NULL,

    CONSTRAINT pk_sesion PRIMARY KEY (id),
    CONSTRAINT fk_sesion_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente(rut),
    CONSTRAINT chk_sesion_id     CHECK (REGEXP_LIKE(id, '^SES-[0-9]{4}$')),
    CONSTRAINT chk_sesion_tipo   CHECK (tipo IN ('Retrato', 'Evento')),
    CONSTRAINT chk_sesion_horas  CHECK (horas BETWEEN 1 AND 10),
    CONSTRAINT chk_sesion_estado CHECK (estado IN ('Agendada', 'Realizada', 'En Edición', 'Entregada'))
);