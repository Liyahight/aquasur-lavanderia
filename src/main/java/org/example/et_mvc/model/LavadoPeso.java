package org.example.et_mvc.model;

import java.time.LocalDate;

public class LavadoPeso extends OrdenServicio{
    private double peso;

    public LavadoPeso(String codigo, Cliente cliente, LocalDate fechaIngreso, Modalidad modalidad, Estado estado, double peso) {
        super(codigo, cliente, fechaIngreso, modalidad, estado);
        this.peso = peso;
    }

    public LavadoPeso(String codigo, Cliente cliente, Modalidad modalidad, double peso) {
        super(codigo, cliente, modalidad);
        this.peso = peso;
    }
    @Override
    public double calcularValorBase(){
        return peso * 3500;
    }
}
