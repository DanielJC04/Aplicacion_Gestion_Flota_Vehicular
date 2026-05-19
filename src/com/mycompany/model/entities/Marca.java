package com.mycompany.model.entities;

public class Marca {
    private Integer id;
    private String nombre;
    private String pais;
    private String descripcion;

    public Marca() {
    }

    public Marca(String nombre, String pais, String descripcion) {
        this.nombre = nombre;
        this.pais = pais;
        this.descripcion = descripcion;
    }

    public Marca(Integer id, String nombre, String pais, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.pais = pais;
        this.descripcion = descripcion;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
