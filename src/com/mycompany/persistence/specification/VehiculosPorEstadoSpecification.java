package com.mycompany.persistence.specification;

import com.mycompany.model.entities.VehiculoEntity;
import java.util.ArrayList;
import java.util.List;

public class VehiculosPorEstadoSpecification implements Specification<VehiculoEntity> {
    private String estado;

    public VehiculosPorEstadoSpecification(String estado) {
        this.estado = estado;
    }

    @Override
    public boolean isSatisfiedBy(VehiculoEntity vehiculo) {
        return vehiculo.getEstado().equalsIgnoreCase(estado);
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
