package com.mycompany.persistence.specification;

import com.mycompany.model.entities.VehiculoEntity;
import java.util.ArrayList;
import java.util.List;

public class VehiculosConMantenimientoProximoSpecification implements Specification<VehiculoEntity> {

    @Override
    public boolean isSatisfiedBy(VehiculoEntity vehiculo) {
        return vehiculo.getMantenimientos().stream()
                .anyMatch(m -> m.esProximo());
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
