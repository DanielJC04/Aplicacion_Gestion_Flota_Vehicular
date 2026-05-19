package com.mycompany.model.entities;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VehiculoEntity {
    private Integer id;
    private String placa;
    private String vin;
    private Marca marca;
    private Modelo modelo;
    private Integer anio;
    private String color;
    private double kilometraje;
    private String tipo; // Particular, Carga, Transporte
    private Propietario propietario;
    private LocalDate fechaRegistro;
    private String estado; // Activo, Inactivo, Mantenimiento
    private String fotografia; // Base64 o ruta
    private double cilindrada;
    private String combustible;
    private String transmision;
    private List<Mantenimiento> mantenimientos;
    private List<Seguro> seguros;
    private List<HistorialKilometraje> historialKilometraje;

    public VehiculoEntity() {
        this.mantenimientos = new ArrayList<>();
        this.seguros = new ArrayList<>();
        this.historialKilometraje = new ArrayList<>();
        this.estado = "Activo";
        this.fechaRegistro = LocalDate.now();
    }

    public VehiculoEntity(String placa, Marca marca, Modelo modelo, Integer anio,
            String color, String tipo, Propietario propietario) {
        this();
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.color = color;
        this.tipo = tipo;
        this.propietario = propietario;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public Modelo getModelo() {
        return modelo;
    }

    public void setModelo(Modelo modelo) {
        this.modelo = modelo;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public double getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(double kilometraje) {
        this.kilometraje = kilometraje;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) {
        this.propietario = propietario;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getFotografia() {
        return fotografia;
    }

    public void setFotografia(String fotografia) {
        this.fotografia = fotografia;
    }

    public double getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(double cilindrada) {
        this.cilindrada = cilindrada;
    }

    public String getCombustible() {
        return combustible;
    }

    public void setCombustible(String combustible) {
        this.combustible = combustible;
    }

    public String getTransmision() {
        return transmision;
    }

    public void setTransmision(String transmision) {
        this.transmision = transmision;
    }

    public List<Mantenimiento> getMantenimientos() {
        return mantenimientos;
    }

    public void setMantenimientos(List<Mantenimiento> mantenimientos) {
        this.mantenimientos = mantenimientos;
    }

    public List<Seguro> getSeguros() {
        return seguros;
    }

    public void setSeguros(List<Seguro> seguros) {
        this.seguros = seguros;
    }

    public List<HistorialKilometraje> getHistorialKilometraje() {
        return historialKilometraje;
    }

    public void setHistorialKilometraje(List<HistorialKilometraje> historialKilometraje) {
        this.historialKilometraje = historialKilometraje;
    }

    public void agregarMantenimiento(Mantenimiento mantenimiento) {
        this.mantenimientos.add(mantenimiento);
    }

    public void agregarSeguro(Seguro seguro) {
        this.seguros.add(seguro);
    }

    public void agregarHistorialKilometraje(HistorialKilometraje historial) {
        this.historialKilometraje.add(historial);
        this.kilometraje = historial.getKilometrajeActual();
    }

    @Override
    public String toString() {
        return marca.getNombre() + " " + modelo.getNombre() + " (" + placa + ")";
    }
}
