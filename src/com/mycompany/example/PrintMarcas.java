package com.mycompany.example;

import com.mycompany.service.FloraVehicularService;
import com.mycompany.model.entities.Marca;

import java.util.List;

public class PrintMarcas {
    public static void main(String[] args) {
        FloraVehicularService servicio = new FloraVehicularService();
        List<Marca> marcas = servicio.getMarcaRepository().findAll();
        System.out.println("Marcas registradas: " + marcas.size());
        for (Marca m : marcas) {
            System.out.printf("- %s (%s) - %s%n", m.getNombre(), m.getPais(), m.getDescripcion());
        }
    }
}
