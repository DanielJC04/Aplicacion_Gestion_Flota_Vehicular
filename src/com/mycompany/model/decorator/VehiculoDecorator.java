package com.mycompany.model.decorator;

import com.mycompany.model.entities.VehiculoEntity;

public abstract class VehiculoDecorator extends VehiculoEntity {
    protected VehiculoEntity vehiculo;

    public VehiculoDecorator(VehiculoEntity vehiculo) {
        this.vehiculo = vehiculo;
        copiarDatos();
    }

    protected void copiarDatos() {
        this.setId(vehiculo.getId());
        this.setPlaca(vehiculo.getPlaca());
        this.setVin(vehiculo.getVin());
        this.setMarca(vehiculo.getMarca());
        this.setModelo(vehiculo.getModelo());
        this.setAnio(vehiculo.getAnio());
        this.setColor(vehiculo.getColor());
        this.setKilometraje(vehiculo.getKilometraje());
        this.setTipo(vehiculo.getTipo());
        this.setPropietario(vehiculo.getPropietario());
        this.setFechaRegistro(vehiculo.getFechaRegistro());
        this.setEstado(vehiculo.getEstado());
        this.setFotografia(vehiculo.getFotografia());
        this.setCilindrada(vehiculo.getCilindrada());
        this.setCombustible(vehiculo.getCombustible());
        this.setTransmision(vehiculo.getTransmision());
        this.setMantenimientos(vehiculo.getMantenimientos());
        this.setSeguros(vehiculo.getSeguros());
        this.setHistorialKilometraje(vehiculo.getHistorialKilometraje());
    }

    public abstract double obtenerPrecioSeguro();

    public abstract String obtenerRecomendacionesMantenimiento();

    public abstract int obtenerFrecuenciaMantenimientoDias();
}
