package com.mycompany.persistence.repository;

import com.mycompany.model.entities.Marca;
import java.util.ArrayList;
import java.util.List;

public class MarcaRepository {
    private static final List<Marca> marcas = new ArrayList<>();
    private static Integer nextId = 1;

    public Marca save(Marca marca) {
        if (marca.getId() == null) {
            marca.setId(nextId++);
        }
        marcas.removeIf(m -> m.getId().equals(marca.getId()));
        marcas.add(marca);
        return marca;
    }

    public Marca findById(Integer id) {
        return marcas.stream()
                .filter(m -> m.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Marca findByNombre(String nombre) {
        return marcas.stream()
                .filter(m -> m.getNombre().equalsIgnoreCase(nombre))
                .findFirst()
                .orElse(null);
    }

    public List<Marca> findAll() {
        return new ArrayList<>(marcas);
    }

    public void delete(Integer id) {
        marcas.removeIf(m -> m.getId().equals(id));
    }

    public void deleteAll() {
        marcas.clear();
    }
}
