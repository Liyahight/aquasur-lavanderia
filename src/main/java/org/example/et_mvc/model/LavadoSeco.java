package org.example.et_mvc.model;

import java.time.LocalDate;

public class LavadoSeco extends OrdenServicio{
    private CategoriaPrenda categoria;
    private int cantidad;

    public LavadoSeco(String codigo, Cliente cliente, LocalDate fechaIngreso, Modalidad modalidad, Estado estado, CategoriaPrenda categoria, int cantidad) {
        super(codigo, cliente, fechaIngreso, modalidad, estado);
        validarCantidad(cantidad);
        this.categoria = categoria;
        this.cantidad = cantidad;
    }

    public LavadoSeco(String codigo, Cliente cliente, Modalidad modalidad, CategoriaPrenda categoria, int cantidad) {
        super(codigo, cliente, modalidad);
        validarCantidad(cantidad);
        this.categoria = categoria;
        this.cantidad = cantidad;
    }
    @Override
    public double calcularValorBase(){
        return categoria.getTarifa() * cantidad;
    }
    private void validarCantidad(int cantidad){
        if (cantidad <= 0){
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
    }

    public CategoriaPrenda getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaPrenda categoria) {
        validarPendiente();
        this.categoria = categoria;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        validarPendiente();
        validarCantidad(cantidad);
        this.cantidad = cantidad;
    }
}
