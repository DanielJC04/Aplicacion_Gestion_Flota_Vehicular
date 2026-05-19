package com.mycompany;

import com.mycompany.model.entities.*;
import com.mycompany.service.FloraVehicularService;
import java.time.LocalDate;

public class DatosDemo {

    public static void inicializarDatos(FloraVehicularService servicio) {
        // Crear marcas adicionales
        Marca toyota = servicio.getMarcaRepository().findByNombre("Toyota");
        Marca ford = servicio.getMarcaRepository().findByNombre("Ford");
        Marca mercedes = servicio.getMarcaRepository().findByNombre("Mercedes-Benz");

        // Crear modelos
        Modelo corolla = new Modelo("Corolla", toyota, 2020, 2024, "Sedán confiable");
        Modelo ranger = new Modelo("Ranger", ford, 2019, 2024, "Camioneta de carga");
        Modelo sprinter = new Modelo("Sprinter", mercedes, 2018, 2024, "Furgoneta de transporte");

        // Crear propietarios
        Propietario prop1 = new Propietario("Juan", "Pérez", "123456789", "juan@email.com", "555-1234", "Calle 1",
                "Física");
        Propietario prop2 = new Propietario("María", "García", "987654321", "maria@email.com", "555-5678", "Calle 2",
                "Física");
        Propietario prop3 = new Propietario("Carlos", "López", "456789123", "carlos@email.com", "555-9012", "Calle 3",
                "Jurídica");

        // Crear vehículos
        VehiculoEntity v1 = new VehiculoEntity("ABC-001", toyota, corolla, 2023, "Blanco", "Particular", prop1);
        v1.setKilometraje(15000);
        v1.setCilindrada(1600);
        v1.setCombustible("Gasolina");
        v1.setTransmision("Automática");

        VehiculoEntity v2 = new VehiculoEntity("DEF-002", ford, ranger, 2022, "Negro", "Carga", prop2);
        v2.setKilometraje(45000);
        v2.setCilindrada(3200);
        v2.setCombustible("Diesel");
        v2.setTransmision("Manual");

        VehiculoEntity v3 = new VehiculoEntity("GHI-003", mercedes, sprinter, 2021, "Plateado", "Transporte", prop3);
        v3.setKilometraje(80000);
        v3.setCilindrada(2200);
        v3.setCombustible("Diesel");
        v3.setTransmision("Automática");

        servicio.registrarVehiculo(v1);
        servicio.registrarVehiculo(v2);
        servicio.registrarVehiculo(v3);

        // Agregar mantenimientos
        Mantenimiento m1 = new Mantenimiento(v1, "Preventivo", "Cambio de aceite", "Taller Principal");
        m1.setCosto(150.00);
        m1.setProximoMantenimiento(LocalDate.now().plusDays(30));
        servicio.registrarMantenimiento(v1, m1);

        Mantenimiento m2 = new Mantenimiento(v2, "Preventivo", "Revisión de frenos", "Taller Servicio");
        m2.setCosto(250.00);
        m2.setProximoMantenimiento(LocalDate.now().plusDays(60));
        servicio.registrarMantenimiento(v2, m2);

        // Agregar seguros
        Seguro s1 = new Seguro(v1, "Seguros XYZ", "POL-2024-001", LocalDate.now(),
                LocalDate.now().plusYears(1), "Todo Riesgo", 800.00);
        servicio.registrarSeguro(v1, s1);

        Seguro s2 = new Seguro(v2, "Seguros ABC", "POL-2024-002", LocalDate.now(),
                LocalDate.now().plusYears(1), "Responsabilidad Civil", 600.00);
        servicio.registrarSeguro(v2, s2);

        // Registrar histórico de kilometraje
        servicio.registrarKilometraje(v1, 16000, "Viaje mensual");
        servicio.registrarKilometraje(v2, 46000, "Reparto de carga");
    }
}
