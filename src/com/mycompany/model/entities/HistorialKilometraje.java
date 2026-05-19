package com.mycompany.model.entities;

import java.time.LocalDate;

public class HistorialKilometraje {
    private Integer id;
    private VehiculoEntity vehiculo;
    private LocalDate fecha;
    private double kilometrajeActual;
    private double kilometrajeRecorrido;
    private String motivo; // Cambio de aceite, Viaje, Revisión
    private String descripcion;
    private String responsable;
    private String ubicacion;

    public HistorialKilometraje() {
    }

    public HistorialKilometraje(VehiculoEntity vehiculo, double kilometrajeActual, String motivo) {
        this.vehiculo = vehiculo;
        this.kilometrajeActual = kilometrajeActual;
        this.motivo = motivo;
        this.fecha = LocalDate.now();
        this.kilometrajeRecorrido = kilometrajeActual - vehiculo.getKilometraje();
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

    public double getKilometrajeActual() {
        return kilometrajeActual;
    }

    public void setKilometrajeActual(double kilometrajeActual) {
        this.kilometrajeActual = kilometrajeActual;
    }

    public double getKilometrajeRecorrido() {
        return kilometrajeRecorrido;
    }

    public void setKilometrajeRecorrido(double kilometrajeRecorrido) {
        this.kilometrajeRecorrido = kilometrajeRecorrido;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    @Override
    public String toString() {
        return "HistorialKilometraje{" +
                "fecha=" + fecha +
                ", kilometrajeActual=" + kilometrajeActual +
                ", motivo='" + motivo + '\'' +
                '}';
    }
}
