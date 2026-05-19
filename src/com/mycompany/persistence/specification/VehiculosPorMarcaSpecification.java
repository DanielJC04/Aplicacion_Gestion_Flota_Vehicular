package com.mycompany.persistence.specification;

import com.mycompany.model.entities.VehiculoEntity;
import java.util.ArrayList;
import java.util.List;

public class VehiculosPorMarcaSpecification implements Specification<VehiculoEntity> {
    private final String marca;

    public VehiculosPorMarcaSpecification(String marca) {
        this.marca = marca;
    }

    @Override
    public boolean isSatisfiedBy(VehiculoEntity vehiculo) {
        return vehiculo.getMarca().getNombre().equalsIgnoreCase(marca);
    }

    @Override
    public List<VehiculoEntity> filterList(List<VehiculoEntity> items) {
        List<VehiculoEntity> result = new ArrayList<>();
        for (VehiculoEntity vehiculo : items) {
            if (isSatisfiedBy(vehiculo)) {
                result.add(vehiculo);
            }
        }
        return result;
    }
}
