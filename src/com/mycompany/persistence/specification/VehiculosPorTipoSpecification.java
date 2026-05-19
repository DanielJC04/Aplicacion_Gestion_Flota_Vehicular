package com.mycompany.persistence.specification;

import com.mycompany.model.entities.VehiculoEntity;
import java.util.ArrayList;
import java.util.List;

public class VehiculosPorTipoSpecification implements Specification<VehiculoEntity> {
    private final String tipo;

    public VehiculosPorTipoSpecification(String tipo) {
        this.tipo = tipo;
    }

    @Override
    public boolean isSatisfiedBy(VehiculoEntity vehiculo) {
        return vehiculo.getTipo().equalsIgnoreCase(tipo);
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
