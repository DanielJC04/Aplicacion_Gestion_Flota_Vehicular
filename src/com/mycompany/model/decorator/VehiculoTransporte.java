package com.mycompany.model.decorator;

import com.mycompany.model.entities.VehiculoEntity;

public class VehiculoTransporte extends VehiculoDecorator {
    private int capacidadPasajeros;
    private boolean tieneAireAcondicionado;
    private boolean tieneWifi;
    private boolean tieneGPS;
    private boolean tieneVideoSurveilancia;
    private String nivelConfort; // Económico, Ejecutivo, Lujo

    public VehiculoTransporte(VehiculoEntity vehiculo) {
        super(vehiculo);
        this.capacidadPasajeros = 50;
        this.tieneAireAcondicionado = true;
        this.tieneWifi = true;
        this.tieneGPS = true;
        this.tieneVideoSurveilancia = true;
        this.nivelConfort = "Ejecutivo";
    }

    @Override
    public double obtenerPrecioSeguro() {
        // Transporte público: tarifa intermedia
        double precioBase = 1200.0 + (getCilindrada() / 100) * 20;
        if (nivelConfort.equals("Lujo")) {
            precioBase *= 1.3;
        }
        return precioBase;
    }

    @Override
    public String obtenerRecomendacionesMantenimiento() {
        return "Cambio de aceite cada 2,000 km. Revisión de frenos cada 3,000 km. " +
                "Inspección de sistemas de seguridad cada 5,000 km. Limpieza y desinfección diaria.";
    }

    @Override
    public int obtenerFrecuenciaMantenimientoDias() {
        return 60; // Cada 2 meses (muy frecuente por uso intensivo)
    }

    public int getCapacidadPasajeros() {
        return capacidadPasajeros;
    }

    public void setCapacidadPasajeros(int capacidadPasajeros) {
        this.capacidadPasajeros = capacidadPasajeros;
    }

    public boolean isTieneAireAcondicionado() {
        return tieneAireAcondicionado;
    }

    public void setTieneAireAcondicionado(boolean tieneAireAcondicionado) {
        this.tieneAireAcondicionado = tieneAireAcondicionado;
    }

    public boolean isTieneWifi() {
        return tieneWifi;
    }

    public void setTieneWifi(boolean tieneWifi) {
        this.tieneWifi = tieneWifi;
    }

    public boolean isTieneGPS() {
        return tieneGPS;
    }

    public void setTieneGPS(boolean tieneGPS) {
        this.tieneGPS = tieneGPS;
    }

    public boolean isTieneVideoSurveilancia() {
        return tieneVideoSurveilancia;
    }

    public void setTieneVideoSurveilancia(boolean tieneVideoSurveilancia) {
        this.tieneVideoSurveilancia = tieneVideoSurveilancia;
    }

    public String getNivelConfort() {
        return nivelConfort;
    }

    public void setNivelConfort(String nivelConfort) {
        this.nivelConfort = nivelConfort;
    }
}
