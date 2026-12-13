package org.example.et_mvc.model;

import java.time.LocalDate;

public abstract class OrdenServicio implements ICalculable{
    private final String codigo;
    private Cliente cliente;
    private final LocalDate fechaIngreso;
    private Modalidad modalidad;
    private Estado estado;

    protected OrdenServicio(String codigo, Cliente cliente, LocalDate fechaIngreso, Modalidad modalidad, Estado estado) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.fechaIngreso = fechaIngreso;
        this.modalidad = modalidad;
        this.estado = estado;
    }

    protected OrdenServicio(String codigo, Cliente cliente, Modalidad modalidad) {
        this (codigo, cliente, LocalDate.now(), modalidad, Estado.PENDIENTE);
    }
}
