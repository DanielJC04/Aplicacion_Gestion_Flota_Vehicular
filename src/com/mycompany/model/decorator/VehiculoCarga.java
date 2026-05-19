package com.mycompany.model.decorator;

import com.mycompany.model.entities.VehiculoEntity;

public class VehiculoCarga extends VehiculoDecorator {
    private double capacidadCarga; // en kg
    private String tipoCarroceria;
    private boolean tieneRefrigeracion;
    private double volumenCarga; // en m3
    private int numEjes;

    public VehiculoCarga(VehiculoEntity vehiculo) {
        super(vehiculo);
        this.capacidadCarga = 5000;
        this.tipoCarroceria = "Abierta";
        this.tieneRefrigeracion = false;
        this.volumenCarga = 20;
        this.numEjes = 2;
    }

    @Override
    public double obtenerPrecioSeguro() {
        // Vehículos de carga más caros
        return 1500.0 + (getCilindrada() / 100) * 25 + (capacidadCarga / 1000) * 50;
    }

    @Override
    public String obtenerRecomendacionesMantenimiento() {
        return "Cambio de aceite cada 3,000 km. Revisión de frenos cada 5,000 km. " +
                "Inspección de suspensión cada 10,000 km. Inspección de neumáticos cada 5,000 km.";
    }

    @Override
    public int obtenerFrecuenciaMantenimientoDias() {
        return 90; // Cada 3 meses (más frecuente por el desgaste)
    }

    public double getCapacidadCarga() {
        return capacidadCarga;
    }

    public void setCapacidadCarga(double capacidadCarga) {
        this.capacidadCarga = capacidadCarga;
    }

    public String getTipoCarroceria() {
        return tipoCarroceria;
    }

    public void setTipoCarroceria(String tipoCarroceria) {
        this.tipoCarroceria = tipoCarroceria;
    }

    public boolean isTieneRefrigeracion() {
        return tieneRefrigeracion;
    }

    public void setTieneRefrigeracion(boolean tieneRefrigeracion) {
        this.tieneRefrigeracion = tieneRefrigeracion;
    }

    public double getVolumenCarga() {
        return volumenCarga;
    }

    public void setVolumenCarga(double volumenCarga) {
        this.volumenCarga = volumenCarga;
    }

    public int getNumEjes() {
        return numEjes;
    }

    public void setNumEjes(int numEjes) {
        this.numEjes = numEjes;
    }
}
