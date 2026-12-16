DROP DATABASE IF EXISTS aquasur;
CREATE DATABASE aquasur;
       USE aquasur;

           CREATE TABLE cliente (
               rut VARCHAR(10) PRIMARY KEY,
               nombres VARCHAR(60) NOT NULL,
               apellidos VARCHAR(60) NOT NULL,
               telefono VARCHAR(15) NOT NULL,
               correo VARCHAR(100) NOT NULL
           );

CREATE TABLE orden (
    codigo VARCHAR(10) PRIMARY KEY,
    rut_cliente VARCHAR(10) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    estado VARCHAR(10) NOT NULL,
    modalidad VARCHAR(10) NOT NULL,
    FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
);

CREATE TABLE lavado_peso (
    codigo VARCHAR(10) PRIMARY KEY,
    peso DOUBLE NOT NULL,
    FOREIGN KEY (codigo) REFERENCES orden(codigo) ON DELETE CASCADE
);

CREATE TABLE lavado_seco (
    codigo VARCHAR(10) PRIMARY KEY,
    categoria VARCHAR(10) NOT NULL,
    cantidad INT NOT NULL,
    FOREIGN KEY (codigo) REFERENCES orden(codigo) ON DELETE CASCADE
);