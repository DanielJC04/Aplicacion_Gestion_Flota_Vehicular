package com.mycompany.model.entities;

import java.time.LocalDate;

public class Seguro {
    private Integer id;
    private VehiculoEntity vehiculo;
    private String compania;
    private String numeroPoliza;
    private LocalDate fechaInicio;
    private LocalDate fechaVencimiento;
    private String tipo; // Responsabilidad Civil, Todo Riesgo, Terceros
    private double prima;
    private String estado; // Activo, Vencido, Cancelado
    private String cobertura;
    private double limite;
    private String contactoAsegurador;
    private String telefonoAsegurador;

    public Seguro() {
    }

    public Seguro(VehiculoEntity vehiculo, String compania, String numeroPoliza,
            LocalDate fechaInicio, LocalDate fechaVencimiento, String tipo, double prima) {
        this.vehiculo = vehiculo;
        this.compania = compania;
        this.numeroPoliza = numeroPoliza;
        this.fechaInicio = fechaInicio;
        this.fechaVencimiento = fechaVencimiento;
        this.tipo = tipo;
        this.prima = prima;
        this.estado = "Activo";
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public VehiculoEntity getVehiculo() {
        return vehiculo;
    }

    public void setVehiculo(VehiculoEntity vehiculo) {
        this.vehiculo = vehiculo;
    }

    public String getCompania() {
        return compania;
    }

    public void setCompania(String compania) {
        this.compania = compania;
    }

    public String getNumeroPoliza() {
        return numeroPoliza;
    }

    public void setNumeroPoliza(String numeroPoliza) {
        this.numeroPoliza = numeroPoliza;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getPrima() {
        return prima;
    }

    public void setPrima(double prima) {
        this.prima = prima;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCobertura() {
        return cobertura;
    }

    public void setCobertura(String cobertura) {
        this.cobertura = cobertura;
    }

    public double getLimite() {
        return limite;
    }

    public void setLimite(double limite) {
        this.limite = limite;
    }

    public String getContactoAsegurador() {
        return contactoAsegurador;
    }

    public void setContactoAsegurador(String contactoAsegurador) {
        this.contactoAsegurador = contactoAsegurador;
    }

    public String getTelefonoAsegurador() {
        return telefonoAsegurador;
    }

    public void setTelefonoAsegurador(String telefonoAsegurador) {
        this.telefonoAsegurador = telefonoAsegurador;
    }

    public boolean estaActivo() {
        return estado.equals("Activo") && LocalDate.now().isBefore(fechaVencimiento);
    }

    public boolean estaProximoAVencer() {
        LocalDate proximaNotificacion = LocalDate.now().plusDays(30);
        return estaActivo() && fechaVencimiento.isBefore(proximaNotificacion);
    }

    public long diasParaVencimiento() {
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }
}
