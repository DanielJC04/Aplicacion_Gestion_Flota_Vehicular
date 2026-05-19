package com.mycompany.example;

import com.mycompany.model.decorator.*;
import com.mycompany.model.entities.*;
import com.mycompany.observer.AlertaObserver;
import com.mycompany.observer.SistemaAlertas;
import com.mycompany.service.FloraVehicularService;
import java.time.LocalDate;
import java.util.List;

/**
 * Ejemplos de uso del Sistema de Gestión de Flota de Vehículos
 */
public class EjemplosUso {

    public static void main(String[] args) {
        // Inicializar servicio
        FloraVehicularService servicio = new FloraVehicularService();

        // 1. EJEMPLO: Crear y registrar vehículos
        ejemploRegistrarVehiculos(servicio);

        // 2. EJEMPLO: Usar Decorator Pattern
        ejemploDecoratorPattern(servicio);

        // 3. EJEMPLO: Usar Specification Pattern
        ejemploSpecificationPattern(servicio);

        // 4. EJEMPLO: Gestión de Mantenimientos
        ejemploMantenimientos(servicio);

        // 5. EJEMPLO: Gestión de Seguros
        ejemploSeguros(servicio);

        // 6. EJEMPLO: Sistema de Alertas (Observer)
        ejemploAlertas(servicio);

        // 7. EJEMPLO: Estadísticas
        ejemploEstadisticas(servicio);
    }

    /**
     * Ejemplo 1: Registrar vehículos
     */
    public static void ejemploRegistrarVehiculos(FloraVehicularService servicio) {
        System.out.println("\n=== EJEMPLO 1: Registrar Vehículos ===");

        // Obtener marca
        Marca toyota = servicio.getMarcaRepository().findByNombre("Toyota");
        Modelo corolla = new Modelo("Corolla", toyota, 2023, 2024, "Sedán confiable");
        Propietario propietario = new Propietario("Juan", "Pérez", "123456789",
                "juan@email.com", "555-1234", "Calle 1", "Física");

        // Crear vehículo
        VehiculoEntity vehiculo = new VehiculoEntity(
                "XYZ-999",
                toyota,
                corolla,
                2023,
                "Azul",
                "Particular",
                propietario);

        vehiculo.setCilindrada(1600);
        vehiculo.setCombustible("Gasolina");
        vehiculo.setTransmision("Automática");
        vehiculo.setKilometraje(5000);

        // Registrar
        VehiculoEntity registrado = servicio.registrarVehiculo(vehiculo);
        System.out.println("Vehículo registrado: " + registrado);
        System.out.println("ID: " + registrado.getId());
    }

    /**
     * Ejemplo 2: Usar Decorator Pattern
     */
    public static void ejemploDecoratorPattern(FloraVehicularService servicio) {
        System.out.println("\n=== EJEMPLO 2: Decorator Pattern ===");

        // Obtener un vehículo
        VehiculoEntity vehiculo = servicio.listarVehiculos().get(0);
        System.out.println("Vehículo original: " + vehiculo);

        // Aplicar decoradores según tipo
        if ("Particular".equals(vehiculo.getTipo())) {
            VehiculoDecorator particular = new VehicuoParticular(vehiculo);
            System.out.println("Tipo: Particular");
            System.out.println("Precio Seguro: $" + particular.obtenerPrecioSeguro());
            System.out.println("Mantenimiento: " + particular.obtenerRecomendacionesMantenimiento());
            System.out.println("Frecuencia (días): " + particular.obtenerFrecuenciaMantenimientoDias());
        }

        if ("Carga".equals(vehiculo.getTipo())) {
            VehiculoDecorator carga = new VehiculoCarga(vehiculo);
            System.out.println("Tipo: Carga");
            System.out.println("Precio Seguro: $" + carga.obtenerPrecioSeguro());
        }
    }

    /**
     * Ejemplo 3: Usar Specification Pattern
     */
    public static void ejemploSpecificationPattern(FloraVehicularService servicio) {
        System.out.println("\n=== EJEMPLO 3: Specification Pattern ===");

        // Especificación 1: Vehículos Activos
        List<VehiculoEntity> activos = servicio.filtrarPorEstado("Activo");
        System.out.println("Vehículos Activos: " + activos.size());
        activos.forEach(v -> System.out.println("  - " + v));

        // Especificación 2: Vehículos por Marca
        List<VehiculoEntity> toyota = servicio.filtrarPorMarca("Toyota");
        System.out.println("Vehículos Toyota: " + toyota.size());

        // Especificación 3: Vehículos con Mantenimiento Próximo
        List<VehiculoEntity> proximoMtto = servicio.obtenerVehiculosConMantenimientoProximo();
        System.out.println("Vehículos con Mantenimiento Próximo: " + proximoMtto.size());

        // Especificación 4: Vehículos por Año
        List<VehiculoEntity> ultimos3Anios = servicio.filtrarPorAnio(2021, 2024);
        System.out.println("Vehículos 2021-2024: " + ultimos3Anios.size());
    }

    /**
     * Ejemplo 4: Gestión de Mantenimientos
     */
    public static void ejemploMantenimientos(FloraVehicularService servicio) {
        System.out.println("\n=== EJEMPLO 4: Gestión de Mantenimientos ===");

        VehiculoEntity vehiculo = servicio.listarVehiculos().get(0);

        // Crear mantenimiento
        Mantenimiento mtto = new Mantenimiento(
                vehiculo,
                "Preventivo",
                "Cambio de filtros y aceite",
                "Taller XYZ");

        mtto.setCosto(250.00);
        mtto.setResponsable("Técnico Juan");
        mtto.setProximoMantenimiento(LocalDate.now().plusDays(45));
        mtto.agregarServicio("Cambio de aceite");
        mtto.agregarServicio("Cambio de filtro de aire");
        mtto.agregarServicio("Inspección de frenos");

        // Registrar
        Mantenimiento registrado = servicio.registrarMantenimiento(vehiculo, mtto);
        System.out.println("Mantenimiento registrado para: " + vehiculo.getPlaca());
        System.out.println("Tipo: " + registrado.getTipo());
        System.out.println("Costo: $" + registrado.getCosto());
        System.out.println("Próximo en: " + registrado.diasParaMantenimiento() + " días");

        // Obtener mantenimientos próximos
        List<Mantenimiento> proximos = servicio.obtenerMantenimientosProximos();
        System.out.println("Total de mantenimientos próximos: " + proximos.size());
    }

    /**
     * Ejemplo 5: Gestión de Seguros
     */
    public static void ejemploSeguros(FloraVehicularService servicio) {
        System.out.println("\n=== EJEMPLO 5: Gestión de Seguros ===");

        VehiculoEntity vehiculo = servicio.listarVehiculos().get(0);

        // Crear seguro
        Seguro seguro = new Seguro(
                vehiculo,
                "Seguros ABC",
                "POL-2024-XYZ",
                LocalDate.now(),
                LocalDate.now().plusYears(1),
                "Todo Riesgo",
                1200.00);

        seguro.setCobertura("Cobertura completa");
        seguro.setLimite(50000);
        seguro.setContactoAsegurador("0800-123-4567");

        // Registrar
        Seguro registrado = servicio.registrarSeguro(vehiculo, seguro);
        System.out.println("Seguro registrado para: " + vehiculo.getPlaca());
        System.out.println("Compañía: " + registrado.getCompania());
        System.out.println("Tipo: " + registrado.getTipo());
        System.out.println("Prima: $" + registrado.getPrima());
        System.out.println("Vencimiento en: " + registrado.diasParaVencimiento() + " días");

        // Obtener seguros próximos a vencer
        List<Seguro> proximosVencer = servicio.obtenerSegurosProximosAVencer();
        System.out.println("Seguros próximos a vencer: " + proximosVencer.size());
    }

    /**
     * Ejemplo 6: Sistema de Alertas (Observer)
     */
    public static void ejemploAlertas(FloraVehicularService servicio) {
        System.out.println("\n=== EJEMPLO 6: Sistema de Alertas (Observer) ===");

        // Crear observador personalizado
        AlertaObserver miObservador = new AlertaObserver() {
            @Override
            public void update(String mensaje, String tipo) {
                System.out.println("[" + tipo + "] " + mensaje);
            }

            @Override
            public void onMantenimientoProximo(String vehiculo, int diasFaltantes) {
                System.out.println("[ALERTA MANTENIMIENTO] " + vehiculo + " - " + diasFaltantes + " días");
            }

            @Override
            public void onSeguroProximoAVencer(String vehiculo, int diasFaltantes) {
                System.out.println("[ALERTA SEGURO] " + vehiculo + " - " + diasFaltantes + " días");
            }
        };

        // Suscribirse al sistema de alertas
        SistemaAlertas.getInstance().subscribe(miObservador);

        // Provocar alertas
        SistemaAlertas.getInstance().notifyAll("Vehículo nuevo registrado", "INFO");
        SistemaAlertas.getInstance().notifyMantenimientoProximo("ABC-001", 10);
        SistemaAlertas.getInstance().notifySeguroProximoAVencer("DEF-002", 20);
    }

    /**
     * Ejemplo 7: Estadísticas y Reportes
     */
    public static void ejemploEstadisticas(FloraVehicularService servicio) {
        System.out.println("\n=== EJEMPLO 7: Estadísticas y Reportes ===");

        System.out.println("ESTADÍSTICAS DE LA FLOTA");
        System.out.println("========================");
        System.out.println("Total de vehículos: " + servicio.obtenerTotalVehiculos());
        System.out.println("Vehículos activos: " + servicio.obtenerVehiculosActivos());
        System.out.println("Vehículos inactivos: " + servicio.obtenerVehiculosInactivos());
        System.out.println("Vehículos en mantenimiento: " + servicio.obtenerVehiculosEnMantenimiento());
        System.out.println("Kilometraje promedio: " + String.format("%.2f km", servicio.obtenerKilometrajePromedio()));
        System.out.println("Costo promedio mantenimiento: $"
                + String.format("%.2f", servicio.obtenerCostoMantenimientoPromedio()));

        // Distribución por tipo
        List<VehiculoEntity> particulares = servicio.filtrarPorTipo("Particular");
        List<VehiculoEntity> carga = servicio.filtrarPorTipo("Carga");
        List<VehiculoEntity> transporte = servicio.filtrarPorTipo("Transporte");

        System.out.println("\nDISTRIBUCIÓN POR TIPO");
        System.out.println("====================");
        System.out.println("Particulares: " + particulares.size());
        System.out.println("Carga: " + carga.size());
        System.out.println("Transporte: " + transporte.size());
    }
}
