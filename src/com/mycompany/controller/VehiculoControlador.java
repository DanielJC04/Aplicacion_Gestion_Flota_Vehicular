package com.mycompany.controller;

import com.mycompany.exception.VehiculoInvalidoException;
import com.mycompany.model.Vehiculo;
import com.mycompany.view.VehiculoVista;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class VehiculoControlador {
    private final List<Vehiculo> vehiculos;
    private final VehiculoVista vista;

    public VehiculoControlador(VehiculoVista vista) {
        this.vista = vista;
        this.vehiculos = new ArrayList<>();
    }

    public void registrarVehiculo(Vehiculo vehiculo) throws VehiculoInvalidoException {
        vehiculo.validar();
        if (existePlaca(vehiculo.getPlaca())) {
            throw new IllegalArgumentException("Ya existe un vehículo con esa placa.");
        }
        vehiculos.add(vehiculo);
        vista.mostrarMensaje("Vehículo registrado correctamente.");
    }

    public List<Vehiculo> listarVehiculos() {
        return new ArrayList<>(vehiculos);
    }

    public Vehiculo buscarPorPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            return null;
        }
        String buscada = placa.trim().toLowerCase();
        return vehiculos.stream()
                .filter(v -> v.getPlaca().equalsIgnoreCase(buscada))
                .findFirst()
                .orElse(null);
    }

    public List<Vehiculo> filtrarPorMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String marcaFiltro = marca.trim().toLowerCase();
        return vehiculos.stream()
                .filter(v -> v.getMarca().toLowerCase().contains(marcaFiltro))
                .collect(Collectors.toList());
    }

    /**
     * Filtra vehículos por marca (opcional) y por rango de kilometraje.
     * @param marca puede ser null o vacío para no filtrar por marca
     * @param kmRange -1 = todos, 0 = 0-999, 1 = 1000-2999, 2 = 3000+
     * @return lista filtrada
     */
    public List<Vehiculo> filtrar(String marca, int kmRange) {
        String marcaFiltro = (marca == null) ? "" : marca.trim().toLowerCase();
        return vehiculos.stream()
                .filter(v -> {
                    boolean marcaOk = marcaFiltro.isEmpty() || v.getMarca().toLowerCase().contains(marcaFiltro);
                    double km = v.getKilometraje();
                    boolean kmOk;
                    switch (kmRange) {
                        case 0:
                            kmOk = km >= 0 && km <= 999.0; // Nuevo
                            break;
                        case 1:
                            kmOk = km >= 1000.0 && km <= 9999.0; // Casi nuevo
                            break;
                        case 2:
                            kmOk = km >= 10000.0; // Usado
                            break;
                        default:
                            kmOk = true; // Todos
                    }
                    return marcaOk && kmOk;
                })
                .collect(Collectors.toList());
    }

    public boolean existePlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            return false;
        }
        String buscada = placa.trim().toLowerCase();
        return vehiculos.stream().anyMatch(v -> v.getPlaca().equalsIgnoreCase(buscada));
    }

    public int obtenerTotalVehiculos() {
        return vehiculos.size();
    }

    public double calcularPromedioKilometraje() {
        if (vehiculos.isEmpty()) {
            return 0;
        }
        return vehiculos.stream()
                .mapToDouble(Vehiculo::getKilometraje)
                .average()
                .orElse(0);
    }
}