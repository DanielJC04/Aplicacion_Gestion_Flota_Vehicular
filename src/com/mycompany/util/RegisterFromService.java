package com.mycompany.util;

import com.mycompany.service.FloraVehicularService;
import com.mycompany.model.entities.VehiculoEntity;
import com.mycompany.model.entities.Marca;
import com.mycompany.model.entities.Modelo;

public class RegisterFromService {
    public static void main(String[] args) {
        FloraVehicularService service = new FloraVehicularService();

        VehiculoEntity v = new VehiculoEntity();
        v.setPlaca("TEST-UI-001");

        Marca m = new Marca();
        m.setNombre("MarcaTest");
        v.setMarca(m);

        Modelo mo = new Modelo();
        mo.setNombre("ModeloTest");
        v.setModelo(mo);

        v.setAnio(2024);
        v.setEstado("Activo");

        try {
            service.registrarVehiculo(v);
            System.out.println("Registered via service: placa=" + v.getPlaca() + " id=" + v.getId());
        } catch (Exception e) {
            System.err.println("Registration failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
