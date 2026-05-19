package com.mycompany.model.decorator;

import com.mycompany.model.entities.VehiculoEntity;

public class VehicuoParticular extends VehiculoDecorator {
    private int numPasajeros;
    private boolean tieneAireAcondicionado;
    private boolean tieneDireccionAsistida;

    public VehicuoParticular(VehiculoEntity vehiculo) {
        super(vehiculo);
        this.numPasajeros = 5;
        this.tieneAireAcondicionado = true;
        this.tieneDireccionAsistida = true;
    }

    @Override
    public double obtenerPrecioSeguro() {
        // Los vehículos particulares son más baratos
        return 500.0 + (getCilindrada() / 100) * 10;
    }

    @Override
    public String obtenerRecomendacionesMantenimiento() {
        return "Cambio de aceite cada 5,000 km. Revisión de frenos cada 15,000 km. Inspección anual.";
    }

    @Override
    public int obtenerFrecuenciaMantenimientoDias() {
        return 180; // Cada 6 meses
    }

    public int getNumPasajeros() {
        return numPasajeros;
    }

    public void setNumPasajeros(int numPasajeros) {
        this.numPasajeros = numPasajeros;
    }

    public boolean isTieneAireAcondicionado() {
        return tieneAireAcondicionado;
    }

    public void setTieneAireAcondicionado(boolean tieneAireAcondicionado) {
        this.tieneAireAcondicionado = tieneAireAcondicionado;
    }

    public boolean isTieneDireccionAsistida() {
        return tieneDireccionAsistida;
    }

    public void setTieneDireccionAsistida(boolean tieneDireccionAsistida) {
        this.tieneDireccionAsistida = tieneDireccionAsistida;
    }
}
