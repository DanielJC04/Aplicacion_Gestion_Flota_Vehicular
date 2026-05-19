package com.mycompany.persistence.repository;

import com.mycompany.model.entities.Marca;
import com.mycompany.model.entities.Modelo;
import com.mycompany.model.entities.Propietario;
import com.mycompany.model.entities.VehiculoEntity;
import com.mycompany.persistence.DB;
import com.mycompany.persistence.specification.Specification;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VehiculoRepository {
    private final List<VehiculoChangeListener> listeners = new ArrayList<>();
    private final List<VehiculoEntity> inMemoryVehiculos = new ArrayList<>();
    private static Integer nextId = 1;
    private boolean useDb = false;

    public VehiculoRepository() {
        try (Connection c = DB.getConnection()) {
            DB.initSchema();
            useDb = true;
        } catch (Exception e) {
            useDb = false;
            System.err.println("DB unavailable, falling back to in-memory storage: " + e.getMessage());
        }
    }

    private VehiculoEntity mapRow(ResultSet rs) throws SQLException {
        VehiculoEntity v = new VehiculoEntity();
        v.setId(rs.getInt("id"));
        v.setPlaca(rs.getString("placa"));
        v.setVin(rs.getString("vin"));
        String marcaName = rs.getString("marca");
        if (marcaName != null) {
            Marca m = new Marca();
            m.setNombre(marcaName);
            v.setMarca(m);
        }
        String modeloName = rs.getString("modelo");
        if (modeloName != null) {
            Modelo mo = new Modelo();
            mo.setNombre(modeloName);
            v.setModelo(mo);
        }
        int anio = rs.getInt("anio");
        if (!rs.wasNull())
            v.setAnio(anio);
        v.setColor(rs.getString("color"));
        v.setKilometraje(rs.getDouble("kilometraje"));
        v.setTipo(rs.getString("tipo"));
        String prop = rs.getString("propietario");
        if (prop != null) {
            Propietario p = new Propietario();
            p.setNombre(prop);
            v.setPropietario(p);
        }
        Date fr = rs.getDate("fecha_registro");
        if (fr != null)
            v.setFechaRegistro(fr.toLocalDate());
        v.setEstado(rs.getString("estado"));
        v.setFotografia(rs.getString("fotografia"));
        v.setCilindrada(rs.getDouble("cilindrada"));
        v.setCombustible(rs.getString("combustible"));
        v.setTransmision(rs.getString("transmision"));
        return v;
    }

    public synchronized VehiculoEntity save(VehiculoEntity vehiculo) {
        if (!useDb) {
            if (vehiculo.getId() == null) {
                vehiculo.setId(nextId++);
            }
            inMemoryVehiculos.removeIf(v -> v.getId().equals(vehiculo.getId()));
            inMemoryVehiculos.add(vehiculo);
            notifyListeners();
            return vehiculo;
        }

        try (Connection c = DB.getConnection()) {
            if (vehiculo.getId() == null) {
                String sql = "INSERT INTO vehiculos (placa, vin, marca, modelo, anio, color, kilometraje, tipo, propietario, fecha_registro, estado, fotografia, cilindrada, combustible, transmision) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, vehiculo.getPlaca());
                    ps.setString(2, vehiculo.getVin());
                    ps.setString(3, vehiculo.getMarca() != null ? vehiculo.getMarca().getNombre() : null);
                    ps.setString(4, vehiculo.getModelo() != null ? vehiculo.getModelo().getNombre() : null);
                    if (vehiculo.getAnio() != null)
                        ps.setInt(5, vehiculo.getAnio());
                    else
                        ps.setNull(5, java.sql.Types.INTEGER);
                    ps.setString(6, vehiculo.getColor());
                    ps.setDouble(7, vehiculo.getKilometraje());
                    ps.setString(8, vehiculo.getTipo());
                    ps.setString(9,
                            vehiculo.getPropietario() != null ? vehiculo.getPropietario().getNombreCompleto() : null);
                    ps.setDate(10, vehiculo.getFechaRegistro() != null ? Date.valueOf(vehiculo.getFechaRegistro())
                            : Date.valueOf(LocalDate.now()));
                    ps.setString(11, vehiculo.getEstado());
                    ps.setString(12, vehiculo.getFotografia());
                    ps.setDouble(13, vehiculo.getCilindrada());
                    ps.setString(14, vehiculo.getCombustible());
                    ps.setString(15, vehiculo.getTransmision());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            vehiculo.setId(rs.getInt(1));
                        }
                    }
                }
            } else {
                String sql = "UPDATE vehiculos SET placa=?, vin=?, marca=?, modelo=?, anio=?, color=?, kilometraje=?, tipo=?, propietario=?, fecha_registro=?, estado=?, fotografia=?, cilindrada=?, combustible=?, transmision=? WHERE id=?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, vehiculo.getPlaca());
                    ps.setString(2, vehiculo.getVin());
                    ps.setString(3, vehiculo.getMarca() != null ? vehiculo.getMarca().getNombre() : null);
                    ps.setString(4, vehiculo.getModelo() != null ? vehiculo.getModelo().getNombre() : null);
                    if (vehiculo.getAnio() != null)
                        ps.setInt(5, vehiculo.getAnio());
                    else
                        ps.setNull(5, java.sql.Types.INTEGER);
                    ps.setString(6, vehiculo.getColor());
                    ps.setDouble(7, vehiculo.getKilometraje());
                    ps.setString(8, vehiculo.getTipo());
                    ps.setString(9,
                            vehiculo.getPropietario() != null ? vehiculo.getPropietario().getNombreCompleto() : null);
                    ps.setDate(10, vehiculo.getFechaRegistro() != null ? Date.valueOf(vehiculo.getFechaRegistro())
                            : Date.valueOf(LocalDate.now()));
                    ps.setString(11, vehiculo.getEstado());
                    ps.setString(12, vehiculo.getFotografia());
                    ps.setDouble(13, vehiculo.getCilindrada());
                    ps.setString(14, vehiculo.getCombustible());
                    ps.setString(15, vehiculo.getTransmision());
                    ps.setInt(16, vehiculo.getId());
                    ps.executeUpdate();
                }
            }
            notifyListeners();
            return vehiculo;
        } catch (SQLException e) {
            // Fallback to in-memory storage if DB fails during runtime
            System.err.println("DB error during save, switching to in-memory: " + e.getMessage());
            useDb = false;
            return save(vehiculo);
        }
    }

    public VehiculoEntity findById(Integer id) {
        if (!useDb) {
            return inMemoryVehiculos.stream().filter(v -> v.getId().equals(id)).findFirst().orElse(null);
        }
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM vehiculos WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("DB error during findById, switching to in-memory: " + e.getMessage());
            useDb = false;
            return findById(id);
        }
        return null;
    }

    public VehiculoEntity findByPlaca(String placa) {
        if (!useDb) {
            return inMemoryVehiculos.stream().filter(v -> v.getPlaca().equalsIgnoreCase(placa)).findFirst()
                    .orElse(null);
        }
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM vehiculos WHERE placa = ?")) {
            ps.setString(1, placa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("DB error during findByPlaca, switching to in-memory: " + e.getMessage());
            useDb = false;
            return findByPlaca(placa);
        }
        return null;
    }

    public List<VehiculoEntity> findAll() {
        if (!useDb) {
            return new ArrayList<>(inMemoryVehiculos);
        }
        List<VehiculoEntity> list = new ArrayList<>();
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM vehiculos")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("DB error during findAll, switching to in-memory: " + e.getMessage());
            useDb = false;
            return findAll();
        }
        return list;
    }

    public List<VehiculoEntity> findBySpecification(Specification<VehiculoEntity> spec) {
        return spec.filterList(findAll());
    }

    public void delete(Integer id) {
        if (!useDb) {
            inMemoryVehiculos.removeIf(v -> v.getId().equals(id));
            notifyListeners();
            return;
        }
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM vehiculos WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            notifyListeners();
        } catch (SQLException e) {
            System.err.println("DB error during delete, switching to in-memory: " + e.getMessage());
            useDb = false;
            delete(id);
        }
    }

    public void deleteAll() {
        if (!useDb) {
            inMemoryVehiculos.clear();
            notifyListeners();
            return;
        }
        try (Connection c = DB.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM vehiculos");
            notifyListeners();
        } catch (SQLException e) {
            System.err.println("DB error during deleteAll, switching to in-memory: " + e.getMessage());
            useDb = false;
            deleteAll();
        }
    }

    public int count() {
        if (!useDb) {
            return inMemoryVehiculos.size();
        }
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM vehiculos")) {
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("DB error during count, switching to in-memory: " + e.getMessage());
            useDb = false;
            return count();
        }
        return 0;
    }

    public void subscribe(VehiculoChangeListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(VehiculoChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (VehiculoChangeListener l : new ArrayList<>(listeners)) {
            try {
                l.vehiculosChanged();
            } catch (Exception e) {
                // ignore listener errors
            }
        }
    }
}
