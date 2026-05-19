package com.mycompany.persistence.specification;

import com.mycompany.model.entities.VehiculoEntity;
import java.util.ArrayList;
import java.util.List;

public class VehiculosPorAnioSpecification implements Specification<VehiculoEntity> {
    private Integer anioMin;
    private Integer anioMax;

    public VehiculosPorAnioSpecification(Integer anioMin, Integer anioMax) {
        this.anioMin = anioMin;
        this.anioMax = anioMax;
    }

    @Override
    public boolean isSatisfiedBy(VehiculoEntity vehiculo) {
        return vehiculo.getAnio() >= anioMin && vehiculo.getAnio() <= anioMax;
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
