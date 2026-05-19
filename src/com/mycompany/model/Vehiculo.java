package com.mycompany.model;

import com.mycompany.exception.VehiculoInvalidoException;

public class Vehiculo {
    private String marca;
    private String modelo;
    private int anio;
    private String color;
    private String placa;
    private double kilometraje;

    public Vehiculo(String marca, String modelo, int anio, String color, String placa, double kilometraje) {
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.color = color;
        this.placa = placa;
        this.kilometraje = kilometraje;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public int getAnio() {
        return anio;
    }

    public String getColor() {
        return color;
    }

    public String getPlaca() {
        return placa;
    }

    public double getKilometraje() {
        return kilometraje;
    }

    public void setMarca(String marca) {
        if (marca != null && !marca.trim().isEmpty()) {
            this.marca = marca.trim();
        }
    }

    public void setModelo(String modelo) {
        if (modelo != null && !modelo.trim().isEmpty()) {
            this.modelo = modelo.trim();
        }
    }

    public void setAnio(int anio) {
        if (anio >= 1886 && anio <= 2100) {
            this.anio = anio;
        }
    }

    public void setColor(String color) {
        if (color != null && !color.trim().isEmpty()) {
            this.color = color.trim();
        }
    }

    public void setPlaca(String placa) {
        if (placa != null && !placa.trim().isEmpty()) {
            this.placa = placa.trim();
        }
    }

    public void setKilometraje(double kilometraje) {
        if (kilometraje >= 0) {
            this.kilometraje = kilometraje;
        }
    }

    public boolean esNuevo() {
        return this.kilometraje <= 999.0;
    }

    public String getEstado() {
        if (this.kilometraje <= 999.0) {
            return "Nuevo";
        } else if (this.kilometraje <= 9999.0) {
            return "Casi nuevo";
        } else {
            return "Usado";
        }
    }

    public void validar() throws VehiculoInvalidoException {
        if (marca == null || marca.trim().isEmpty()) {
            throw new VehiculoInvalidoException("La marca es obligatoria.");
        }
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new VehiculoInvalidoException("El modelo es obligatorio.");
        }
        if (color == null || color.trim().isEmpty()) {
            throw new VehiculoInvalidoException("El color es obligatorio.");
        }
        if (placa == null || placa.trim().isEmpty()) {
            throw new VehiculoInvalidoException("La placa es obligatoria.");
        }
        if (anio < 1886 || anio > 2100) {
            throw new VehiculoInvalidoException("Año inválido. Ingrese un año entre 1886 y 2100.");
        }
        if (kilometraje < 0) {
            throw new VehiculoInvalidoException("El kilometraje no puede ser negativo.");
        }
    }

    public boolean esValido() {
        try {
            validar();
            return true;
        } catch (VehiculoInvalidoException e) {
            return false;
        }
    }
}
