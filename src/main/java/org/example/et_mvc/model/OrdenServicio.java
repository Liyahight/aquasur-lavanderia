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

    public double calcularDescuento(){
        double base = calcularValorBase();
        if (base >= 30000){
            return base * 0.10;
        }
        return 0;
    }

    public double calcularRecargo(){
        double subtotal = calcularValorBase() - calcularDescuento();
        if (modalidad == Modalidad.EXPRESS){
            return subtotal * 0.20;
        }
        return 0;
    }
    public long calcularValorFinal(){
        return Math.round(calcularValorBase() - calcularDescuento() + calcularRecargo());
    }

    protected void validarPendiente(){
        if (estado == Estado.ENTREGADA){
            throw new IllegalStateException("La orden ya fue entregada y no se puede modificar.");
        }
    }
    public void marcarEntregada(){
        validarPendiente();
        estado = Estado.ENTREGADA;
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        validarPendiente();
        this.cliente = cliente;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public void setModalidad(Modalidad modalidad) {
        validarPendiente();
        this.modalidad = modalidad;
    }

    public Estado getEstado() {
        return estado;
    }

}
