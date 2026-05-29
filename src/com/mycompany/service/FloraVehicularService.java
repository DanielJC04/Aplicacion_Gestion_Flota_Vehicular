package com.mycompany.service;

import java.util.List;

import com.mycompany.model.decorator.VehiculoCarga;
import com.mycompany.model.decorator.VehiculoTransporte;
import com.mycompany.model.decorator.VehicuoParticular;
import com.mycompany.model.entities.HistorialKilometraje;
import com.mycompany.model.entities.Mantenimiento;
import com.mycompany.model.entities.Marca;
import com.mycompany.model.entities.Seguro;
import com.mycompany.model.entities.VehiculoEntity;
import com.mycompany.observer.SistemaAlertas;
import com.mycompany.persistence.repository.MantenimientoRepository;
import com.mycompany.persistence.repository.MarcaRepository;
import com.mycompany.persistence.repository.SeguroRepository;
import com.mycompany.persistence.repository.VehiculoRepository;
import com.mycompany.persistence.specification.VehiculosConMantenimientoProximoSpecification;
import com.mycompany.persistence.specification.VehiculosPorAnioSpecification;
import com.mycompany.persistence.specification.VehiculosPorEstadoSpecification;
import com.mycompany.persistence.specification.VehiculosPorMarcaSpecification;
import com.mycompany.persistence.specification.VehiculosPorTipoSpecification;

public class FloraVehicularService {
    private VehiculoRepository vehiculoRepo;
    private MarcaRepository marcaRepo;
    private MantenimientoRepository mantenimientoRepo;
    private SeguroRepository seguroRepo;

    public FloraVehicularService() {
        this.vehiculoRepo = new VehiculoRepository();
        this.marcaRepo = new MarcaRepository();
        this.mantenimientoRepo = new MantenimientoRepository();
        this.seguroRepo = new SeguroRepository();
        inicializarMarcas();
    }

    private void inicializarMarcas() {
        marcaRepo.save(new Marca("Toyota", "Japón", "Marca de vehículos confiables"));
        marcaRepo.save(new Marca("Ford", "USA", "Marca de vehículos de carga"));
        marcaRepo.save(new Marca("BMW", "Alemania", "Marca de lujo"));
        marcaRepo.save(new Marca("Mercedes-Benz", "Alemania", "Marca de transporte"));
        marcaRepo.save(new Marca("Volvo", "Suecia", "Marca de transportes pesados"));
        // Marcas adicionales solicitadas
        marcaRepo.save(new Marca("Chevrolet", "USA", "Marca estadounidense con amplia gama"));
        marcaRepo.save(new Marca("Fiat", "Italia", "Marca italiana de autos compactos y urbanos"));
        marcaRepo.save(new Marca("Lamborghini", "Italia", "Fabricante de superdeportivos de lujo"));
        marcaRepo.save(new Marca("Bugatti", "Francia", "Fabricante de hipercoches exclusivos"));
        marcaRepo.save(new Marca("Ferrari", "Italia", "Icono italiano de automóviles deportivos"));
    }

    // ==== GESTIÓN DE VEHÍCULOS ====
    public VehiculoEntity registrarVehiculo(VehiculoEntity vehiculo) {
        if (vehiculoRepo.findByPlaca(vehiculo.getPlaca()) != null) {
            throw new IllegalArgumentException("Ya existe un vehículo con esa placa");
        }
        return vehiculoRepo.save(vehiculo);
    }

    public VehiculoEntity aplicarDecorador(VehiculoEntity vehiculo, String tipo) {
        switch (tipo.toLowerCase()) {
            case "particular":
                return new VehicuoParticular(vehiculo);
            case "carga":
                return new VehiculoCarga(vehiculo);
            case "transporte":
                return new VehiculoTransporte(vehiculo);
            default:
                return vehiculo;
        }
    }

    public List<VehiculoEntity> listarVehiculos() {
        return vehiculoRepo.findAll();
    }

    public VehiculoEntity buscarPorPlaca(String placa) {
        return vehiculoRepo.findByPlaca(placa);
    }

    public VehiculoEntity actualizarVehiculo(VehiculoEntity vehiculo) {
        return vehiculoRepo.save(vehiculo);
    }

    public void eliminarVehiculo(Integer id) {
        vehiculoRepo.delete(id);
    }

    // ==== CONSULTAS CON SPECIFICATIONS ====
    public List<VehiculoEntity> filtrarPorMarca(String marca) {
        return vehiculoRepo.findBySpecification(new VehiculosPorMarcaSpecification(marca));
    }

    public List<VehiculoEntity> filtrarPorTipo(String tipo) {
        return vehiculoRepo.findBySpecification(new VehiculosPorTipoSpecification(tipo));
    }

    public List<VehiculoEntity> filtrarPorEstado(String estado) {
        return vehiculoRepo.findBySpecification(new VehiculosPorEstadoSpecification(estado));
    }

    public List<VehiculoEntity> filtrarPorAnio(Integer anioMin, Integer anioMax) {
        return vehiculoRepo.findBySpecification(new VehiculosPorAnioSpecification(anioMin, anioMax));
    }

    public List<VehiculoEntity> obtenerVehiculosConMantenimientoProximo() {
        return vehiculoRepo.findBySpecification(new VehiculosConMantenimientoProximoSpecification());
    }

    // ==== GESTIÓN DE MANTENIMIENTOS ====
    public Mantenimiento registrarMantenimiento(VehiculoEntity vehiculo, Mantenimiento mantenimiento) {
        mantenimiento.setVehiculo(vehiculo);
        // Ensure vehicle is persisted first so DB foreign keys are valid
        vehiculoRepo.save(vehiculo);
        if (mantenimiento.getProximoMantenimiento() == null) {
            int dias = 180; // por defecto
            Mantenimiento savedMtto = mantenimientoRepo.save(mantenimiento);
            vehiculo.agregarMantenimiento(savedMtto);
            // Marcar vehículo en mantenimiento y guardar para notificar cambios
            vehiculo.setEstado("Mantenimiento");
            vehiculoRepo.save(vehiculo);

            // Notificar
            SistemaAlertas.getInstance().notifyMantenimientoProximo(
                    vehiculo.getPlaca(),
                    (int) mantenimiento.diasParaMantenimiento());

            return savedMtto;
        }
        Mantenimiento savedMtto = mantenimientoRepo.save(mantenimiento);
        vehiculo.agregarMantenimiento(savedMtto);
        // Marcar vehículo en mantenimiento y guardar para notificar cambios
        vehiculo.setEstado("Mantenimiento");
        vehiculoRepo.save(vehiculo);

        // Notificar
        SistemaAlertas.getInstance().notifyMantenimientoProximo(
                vehiculo.getPlaca(),
                (int) mantenimiento.diasParaMantenimiento());

        return savedMtto;
    }

    public List<Mantenimiento> obtenerMantenimientosProximos() {
        return mantenimientoRepo.findProximos();
    }

    public List<Mantenimiento> obtenerMantenimientosVehiculo(Integer vehiculoId) {
        return mantenimientoRepo.findByVehiculoId(vehiculoId);
    }

    public void completarMantenimiento(Integer mantenimientoId) {
        Mantenimiento mtto = mantenimientoRepo.findById(mantenimientoId);
        if (mtto != null) {
            mtto.setEstado("Completado");
            mantenimientoRepo.save(mtto);
            // Si el mantenimiento tiene vehículo asociado, devolverlo a Activo y guardar
            VehiculoEntity vehiculo = mtto.getVehiculo();
            if (vehiculo != null) {
                vehiculo.setEstado("Activo");
                vehiculoRepo.save(vehiculo);
            }

            SistemaAlertas.getInstance().notifyAll(
                    "Mantenimiento completado: " + mtto.getDescripcion(),
                    "INFO");
        }
    }

    // ==== GESTIÓN DE SEGUROS ====
    public Seguro registrarSeguro(VehiculoEntity vehiculo, Seguro seguro) {
        seguro.setVehiculo(vehiculo);
        // Ensure vehicle is persisted to have valid foreign key
        vehiculoRepo.save(vehiculo);
        Seguro savedSeguro = seguroRepo.save(seguro);
        vehiculo.agregarSeguro(savedSeguro);
        vehiculoRepo.save(vehiculo);
        return savedSeguro;
    }

    public List<Seguro> obtenerSegurosVehiculo(Integer vehiculoId) {
        return seguroRepo.findByVehiculoId(vehiculoId);
    }

    public List<Seguro> obtenerSegurosProximosAVencer() {
        List<Seguro> seguros = seguroRepo.findProximosAVencer();
        for (Seguro seguro : seguros) {
            SistemaAlertas.getInstance().notifySeguroProximoAVencer(
                    seguro.getVehiculo().getPlaca(),
                    (int) seguro.diasParaVencimiento());
        }
        return seguros;
    }

    public List<Seguro> obtenerSegurosActivos() {
        return seguroRepo.findActivos();
    }

    // ==== GESTIÓN DE HISTORIAL DE KILOMETRAJE ====
    public void registrarKilometraje(VehiculoEntity vehiculo, double nuevoKilometraje, String motivo) {
        HistorialKilometraje historial = new HistorialKilometraje(vehiculo, nuevoKilometraje, motivo);
        vehiculo.agregarHistorialKilometraje(historial);
        vehiculoRepo.save(vehiculo);
        SistemaAlertas.getInstance().notifyAll(
                "Kilometraje actualizado: " + vehiculo.getPlaca() + " - " + nuevoKilometraje + " km",
                "INFO");
    }

    // ==== ESTADÍSTICAS DE FLOTA ====
    public int obtenerTotalVehiculos() {
        return vehiculoRepo.count();
    }

    public int obtenerVehiculosActivos() {
        return filtrarPorEstado("Activo").size();
    }

    public int obtenerVehiculosInactivos() {
        return filtrarPorEstado("Inactivo").size();
    }

    public int obtenerVehiculosEnMantenimiento() {
        return filtrarPorEstado("Mantenimiento").size();
    }

    public double obtenerKilometrajePromedio() {
        List<VehiculoEntity> vehiculos = listarVehiculos();
        if (vehiculos.isEmpty())
            return 0;
        double totalKm = vehiculos.stream()
                .mapToDouble(VehiculoEntity::getKilometraje)
                .sum();
        return totalKm / vehiculos.size();
    }

    public double obtenerCostoMantenimientoPromedio() {
        List<Mantenimiento> mantenimientos = mantenimientoRepo.findAll();
        if (mantenimientos.isEmpty())
            return 0;
        double totalCosto = mantenimientos.stream()
                .mapToDouble(Mantenimiento::getCosto)
                .sum();
        return totalCosto / mantenimientos.size();
    }

    // ==== GETTERS ====
    public MarcaRepository getMarcaRepository() {
        return marcaRepo;
    }

    public VehiculoRepository getVehiculoRepository() {
        return vehiculoRepo;
    }

    public MantenimientoRepository getMantenimientoRepository() {
        return mantenimientoRepo;
    }

    public SeguroRepository getSeguroRepository() {
        return seguroRepo;
    }
}
