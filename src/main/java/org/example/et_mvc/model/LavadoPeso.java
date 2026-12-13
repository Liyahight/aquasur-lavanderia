package org.example.et_mvc.model;

import java.time.LocalDate;

public class LavadoPeso extends OrdenServicio{
    private double peso;

    public LavadoPeso(String codigo, Cliente cliente, LocalDate fechaIngreso, Modalidad modalidad, Estado estado, double peso) {
        super(codigo, cliente, fechaIngreso, modalidad, estado);
        validarPeso(peso);
        this.peso = peso;
    }

    public LavadoPeso(String codigo, Cliente cliente, Modalidad modalidad, double peso) {
        super(codigo, cliente, modalidad);
        validarPeso(peso);
        this.peso = peso;
    }
    @Override
    public double calcularValorBase(){
        return peso * 3500;
    }
    private void validarPeso(double peso){
        if (peso < 1) {
            throw new IllegalArgumentException("El peso minimo es 1 kg.");
        }
    }
    public double getPeso(){
        return peso;
    }
    public void setPeso(double peso){
        validarPendiente();
        validarPeso(peso);
        this.peso = peso;
    }
}
