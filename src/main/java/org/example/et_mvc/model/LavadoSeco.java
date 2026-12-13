package org.example.et_mvc.model;

import java.time.LocalDate;

public class LavadoSeco extends OrdenServicio{
    private CategoriaPrenda categoria;
    private int cantidad;

    public LavadoSeco(String codigo, Cliente cliente, LocalDate fechaIngreso, Modalidad modalidad, Estado estado, CategoriaPrenda categoria, int cantidad) {
        super(codigo, cliente, fechaIngreso, modalidad, estado);
        this.categoria = categoria;
        this.cantidad = cantidad;
    }

    public LavadoSeco(String codigo, Cliente cliente, Modalidad modalidad, CategoriaPrenda categoria, int cantidad) {
        super(codigo, cliente, modalidad);
        this.categoria = categoria;
        this.cantidad = cantidad;
    }
    @Override
    public double calcularValorBase(){
        return categoria.getTarifa() * cantidad;
    }
}
