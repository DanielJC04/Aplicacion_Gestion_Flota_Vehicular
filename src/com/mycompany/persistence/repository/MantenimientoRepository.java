package com.mycompany.persistence.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.mycompany.model.entities.Mantenimiento;
import com.mycompany.model.entities.VehiculoEntity;
import com.mycompany.persistence.DB;

public class MantenimientoRepository {
    private final List<Mantenimiento> inMemory = new ArrayList<>();
    private static Integer nextId = 1;
    private boolean useDb = false;

    public MantenimientoRepository() {
        try (Connection c = DB.getConnection()) {
            DB.initSchema();
            useDb = true;
        } catch (Exception e) {
            useDb = false;
            System.err.println("MantenimientoRepository: DB unavailable, using in-memory. " + e.getMessage());
        }
    }

    private Mantenimiento mapRow(ResultSet rs) throws SQLException {
        Mantenimiento m = new Mantenimiento();
        m.setId(rs.getInt("id"));
        int vid = rs.getInt("vehiculo_id");
        if (!rs.wasNull()) {
            VehiculoRepository vr = new VehiculoRepository();
            VehiculoEntity v = vr.findById(vid);
            m.setVehiculo(v);
        }
        Date fecha = rs.getDate("fecha");
        if (fecha != null)
            m.setFecha(fecha.toLocalDate());
        Date prox = rs.getDate("proximo_mantenimiento");
        if (prox != null)
            m.setProximoMantenimiento(prox.toLocalDate());
        m.setTipo(rs.getString("tipo"));
        m.setDescripcion(rs.getString("descripcion"));
        String servicios = rs.getString("servicios");
        if (servicios != null && !servicios.isEmpty()) {
            m.setServicios(new ArrayList<>(Arrays.asList(servicios.split("\\|\\|"))));
        }
        m.setCosto(rs.getDouble("costo"));
        m.setTaller(rs.getString("taller"));
        m.setResponsable(rs.getString("responsable"));
        m.setEstado(rs.getString("estado"));
        m.setKilometrajeActual(rs.getDouble("kilometraje_actual"));
        return m;
    }

    public synchronized Mantenimiento save(Mantenimiento mantenimiento) {
        if (!useDb) {
            if (mantenimiento.getId() == null)
                mantenimiento.setId(nextId++);
            inMemory.removeIf(m -> m.getId().equals(mantenimiento.getId()));
            inMemory.add(mantenimiento);
            return mantenimiento;
        }

        try (Connection c = DB.getConnection()) {
            if (mantenimiento.getId() == null) {
                String sql = "INSERT INTO mantenimientos (vehiculo_id, fecha, proximo_mantenimiento, tipo, descripcion, servicios, costo, taller, responsable, estado, kilometraje_actual) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setObject(1, mantenimiento.getVehiculo() != null ? mantenimiento.getVehiculo().getId() : null);
                    ps.setDate(2, mantenimiento.getFecha() != null ? Date.valueOf(mantenimiento.getFecha()) : null);
                    ps.setDate(3,
                            mantenimiento.getProximoMantenimiento() != null
                                    ? Date.valueOf(mantenimiento.getProximoMantenimiento())
                                    : null);
                    ps.setString(4, mantenimiento.getTipo());
                    ps.setString(5, mantenimiento.getDescripcion());
                    ps.setString(6,
                            mantenimiento.getServicios() != null ? String.join("||", mantenimiento.getServicios())
                                    : null);
                    ps.setDouble(7, mantenimiento.getCosto());
                    ps.setString(8, mantenimiento.getTaller());
                    ps.setString(9, mantenimiento.getResponsable());
                    ps.setString(10, mantenimiento.getEstado());
                    ps.setDouble(11, mantenimiento.getKilometrajeActual());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next())
                            mantenimiento.setId(rs.getInt(1));
                    }
                }
            } else {
                String sql = "UPDATE mantenimientos SET vehiculo_id=?, fecha=?, proximo_mantenimiento=?, tipo=?, descripcion=?, servicios=?, costo=?, taller=?, responsable=?, estado=?, kilometraje_actual=? WHERE id=?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setObject(1, mantenimiento.getVehiculo() != null ? mantenimiento.getVehiculo().getId() : null);
                    ps.setDate(2, mantenimiento.getFecha() != null ? Date.valueOf(mantenimiento.getFecha()) : null);
                    ps.setDate(3,
                            mantenimiento.getProximoMantenimiento() != null
                                    ? Date.valueOf(mantenimiento.getProximoMantenimiento())
                                    : null);
                    ps.setString(4, mantenimiento.getTipo());
                    ps.setString(5, mantenimiento.getDescripcion());
                    ps.setString(6,
                            mantenimiento.getServicios() != null ? String.join("||", mantenimiento.getServicios())
                                    : null);
                    ps.setDouble(7, mantenimiento.getCosto());
                    ps.setString(8, mantenimiento.getTaller());
                    ps.setString(9, mantenimiento.getResponsable());
                    ps.setString(10, mantenimiento.getEstado());
                    ps.setDouble(11, mantenimiento.getKilometrajeActual());
                    ps.setInt(12, mantenimiento.getId());
                    ps.executeUpdate();
                }
            }
            return mantenimiento;
        } catch (SQLException e) {
            System.err.println("MantenimientoRepository DB error: " + e.getMessage() + ". Falling back to in-memory.");
            useDb = false;
            return save(mantenimiento);
        }
    }

    public Mantenimiento findById(Integer id) {
        if (!useDb) {
            return inMemory.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
        }
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM mantenimientos WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("MantenimientoRepository findById DB error: " + e.getMessage());
            useDb = false;
            return findById(id);
        }
        return null;
    }

    public List<Mantenimiento> findAll() {
        if (!useDb)
            return new ArrayList<>(inMemory);
        List<Mantenimiento> list = new ArrayList<>();
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM mantenimientos")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("MantenimientoRepository findAll DB error: " + e.getMessage());
            useDb = false;
            return findAll();
        }
        return list;
    }

    public List<Mantenimiento> findByVehiculoId(Integer vehiculoId) {
        if (!useDb) {
            List<Mantenimiento> out = new ArrayList<>();
            for (Mantenimiento m : inMemory)
                if (m.getVehiculo() != null && m.getVehiculo().getId().equals(vehiculoId))
                    out.add(m);
            return out;
        }
        List<Mantenimiento> list = new ArrayList<>();
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM mantenimientos WHERE vehiculo_id = ?")) {
            ps.setInt(1, vehiculoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("MantenimientoRepository findByVehiculoId DB error: " + e.getMessage());
            useDb = false;
            return findByVehiculoId(vehiculoId);
        }
        return list;
    }

    public List<Mantenimiento> findProximos() {
        if (!useDb) {
            List<Mantenimiento> out = new ArrayList<>();
            for (Mantenimiento m : inMemory)
                if (m.esProximo())
                    out.add(m);
            return out;
        }
        List<Mantenimiento> list = new ArrayList<>();
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c
                        .prepareStatement("SELECT * FROM mantenimientos WHERE proximo_mantenimiento IS NOT NULL")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Mantenimiento m = mapRow(rs);
                    if (m.esProximo())
                        list.add(m);
                }
            }
        } catch (SQLException e) {
            System.err.println("MantenimientoRepository findProximos DB error: " + e.getMessage());
            useDb = false;
            return findProximos();
        }
        return list;
    }

    public void delete(Integer id) {
        if (!useDb) {
            inMemory.removeIf(m -> m.getId().equals(id));
            return;
        }
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM mantenimientos WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("MantenimientoRepository delete DB error: " + e.getMessage());
            useDb = false;
            delete(id);
        }
    }

    public void deleteAll() {
        if (!useDb) {
            inMemory.clear();
            return;
        }
        try (Connection c = DB.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM mantenimientos");
        } catch (SQLException e) {
            System.err.println("MantenimientoRepository deleteAll DB error: " + e.getMessage());
            useDb = false;
            deleteAll();
        }
    }
}
