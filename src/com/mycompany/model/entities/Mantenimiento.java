package com.mycompany.model.entities;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Mantenimiento {
    private Integer id;
    private VehiculoEntity vehiculo;
    private LocalDate fecha;
    private LocalDate proximoMantenimiento;
    private String tipo; // Preventivo, Correctivo
    private String descripcion;
    private List<String> servicios;
    private double costo;
    private String taller;
    private String responsable;
    private String estado; // Pendiente, Completado, Cancelado
    private double kilometrajeActual;

    public Mantenimiento() {
        this.servicios = new ArrayList<>();
        this.estado = "Pendiente";
        this.fecha = LocalDate.now();
    }

    public Mantenimiento(VehiculoEntity vehiculo, String tipo, String descripcion, String taller) {
        this();
        this.vehiculo = vehiculo;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.taller = taller;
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

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalDate getProximoMantenimiento() {
        return proximoMantenimiento;
    }

    public void setProximoMantenimiento(LocalDate proximoMantenimiento) {
        this.proximoMantenimiento = proximoMantenimiento;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<String> getServicios() {
        return servicios;
    }

    public void setServicios(List<String> servicios) {
        this.servicios = servicios;
    }

    public void agregarServicio(String servicio) {
        this.servicios.add(servicio);
    }

    public double getCosto() {
        return costo;
    }

    public void setCosto(double costo) {
        this.costo = costo;
    }

    public String getTaller() {
        return taller;
    }

    public void setTaller(String taller) {
        this.taller = taller;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getKilometrajeActual() {
        return kilometrajeActual;
    }

    public void setKilometrajeActual(double kilometrajeActual) {
        this.kilometrajeActual = kilometrajeActual;
    }

    public boolean esProximo() {
        return proximoMantenimiento != null &&
                LocalDate.now().plusDays(15).isAfter(proximoMantenimiento);
    }

    public long diasParaMantenimiento() {
        if (proximoMantenimiento == null)
            return Long.MAX_VALUE;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), proximoMantenimiento);
    }
}
