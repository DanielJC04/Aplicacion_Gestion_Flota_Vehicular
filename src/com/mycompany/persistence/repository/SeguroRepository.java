package com.mycompany.persistence.repository;

import com.mycompany.model.entities.Seguro;
import com.mycompany.model.entities.VehiculoEntity;
import com.mycompany.persistence.DB;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SeguroRepository {
    private final List<Seguro> inMemory = new ArrayList<>();
    private static Integer nextId = 1;
    private boolean useDb = false;

    public SeguroRepository() {
        try (Connection c = DB.getConnection()) {
            DB.initSchema();
            useDb = true;
        } catch (Exception e) {
            useDb = false;
            System.err.println("SeguroRepository: DB unavailable, using in-memory. " + e.getMessage());
        }
    }

    private Seguro mapRow(ResultSet rs) throws SQLException {
        Seguro s = new Seguro();
        s.setId(rs.getInt("id"));
        int vid = rs.getInt("vehiculo_id");
        if (!rs.wasNull()) {
            VehiculoRepository vr = new VehiculoRepository();
            VehiculoEntity v = vr.findById(vid);
            s.setVehiculo(v);
        }
        Date fi = rs.getDate("fecha_inicio");
        if (fi != null)
            s.setFechaInicio(fi.toLocalDate());
        Date fv = rs.getDate("fecha_vencimiento");
        if (fv != null)
            s.setFechaVencimiento(fv.toLocalDate());
        s.setCompania(rs.getString("compania"));
        s.setNumeroPoliza(rs.getString("numero_poliza"));
        s.setTipo(rs.getString("tipo"));
        s.setPrima(rs.getDouble("prima"));
        s.setEstado(rs.getString("estado"));
        s.setCobertura(rs.getString("cobertura"));
        s.setLimite(rs.getDouble("limite"));
        s.setContactoAsegurador(rs.getString("contacto_asegurador"));
        s.setTelefonoAsegurador(rs.getString("telefono_asegurador"));
        return s;
    }

    public synchronized Seguro save(Seguro seguro) {
        if (!useDb) {
            if (seguro.getId() == null)
                seguro.setId(nextId++);
            inMemory.removeIf(s -> s.getId().equals(seguro.getId()));
            inMemory.add(seguro);
            return seguro;
        }

        try (Connection c = DB.getConnection()) {
            if (seguro.getId() == null) {
                String sql = "INSERT INTO seguros (vehiculo_id, compania, numero_poliza, fecha_inicio, fecha_vencimiento, tipo, prima, estado, cobertura, limite, contacto_asegurador, telefono_asegurador) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setObject(1, seguro.getVehiculo() != null ? seguro.getVehiculo().getId() : null);
                    ps.setString(2, seguro.getCompania());
                    ps.setString(3, seguro.getNumeroPoliza());
                    ps.setDate(4, seguro.getFechaInicio() != null ? Date.valueOf(seguro.getFechaInicio()) : null);
                    ps.setDate(5,
                            seguro.getFechaVencimiento() != null ? Date.valueOf(seguro.getFechaVencimiento()) : null);
                    ps.setString(6, seguro.getTipo());
                    ps.setDouble(7, seguro.getPrima());
                    ps.setString(8, seguro.getEstado());
                    ps.setString(9, seguro.getCobertura());
                    ps.setDouble(10, seguro.getLimite());
                    ps.setString(11, seguro.getContactoAsegurador());
                    ps.setString(12, seguro.getTelefonoAsegurador());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next())
                            seguro.setId(rs.getInt(1));
                    }
                }
            } else {
                String sql = "UPDATE seguros SET vehiculo_id=?, compania=?, numero_poliza=?, fecha_inicio=?, fecha_vencimiento=?, tipo=?, prima=?, estado=?, cobertura=?, limite=?, contacto_asegurador=?, telefono_asegurador=? WHERE id=?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setObject(1, seguro.getVehiculo() != null ? seguro.getVehiculo().getId() : null);
                    ps.setString(2, seguro.getCompania());
                    ps.setString(3, seguro.getNumeroPoliza());
                    ps.setDate(4, seguro.getFechaInicio() != null ? Date.valueOf(seguro.getFechaInicio()) : null);
                    ps.setDate(5,
                            seguro.getFechaVencimiento() != null ? Date.valueOf(seguro.getFechaVencimiento()) : null);
                    ps.setString(6, seguro.getTipo());
                    ps.setDouble(7, seguro.getPrima());
                    ps.setString(8, seguro.getEstado());
                    ps.setString(9, seguro.getCobertura());
                    ps.setDouble(10, seguro.getLimite());
                    ps.setString(11, seguro.getContactoAsegurador());
                    ps.setString(12, seguro.getTelefonoAsegurador());
                    ps.setInt(13, seguro.getId());
                    ps.executeUpdate();
                }
            }
            return seguro;
        } catch (SQLException e) {
            System.err.println("SeguroRepository DB error: " + e.getMessage() + ". Falling back to in-memory.");
            useDb = false;
            return save(seguro);
        }
    }

    public Seguro findById(Integer id) {
        if (!useDb)
            return inMemory.stream().filter(s -> s.getId().equals(id)).findFirst().orElse(null);
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM seguros WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("SeguroRepository findById DB error: " + e.getMessage());
            useDb = false;
            return findById(id);
        }
        return null;
    }

    public List<Seguro> findAll() {
        if (!useDb)
            return new ArrayList<>(inMemory);
        List<Seguro> list = new ArrayList<>();
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM seguros")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("SeguroRepository findAll DB error: " + e.getMessage());
            useDb = false;
            return findAll();
        }
        return list;
    }

    public List<Seguro> findByVehiculoId(Integer vehiculoId) {
        if (!useDb) {
            List<Seguro> out = new ArrayList<>();
            for (Seguro s : inMemory)
                if (s.getVehiculo() != null && s.getVehiculo().getId().equals(vehiculoId))
                    out.add(s);
            return out;
        }
        List<Seguro> list = new ArrayList<>();
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM seguros WHERE vehiculo_id = ?")) {
            ps.setInt(1, vehiculoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("SeguroRepository findByVehiculoId DB error: " + e.getMessage());
            useDb = false;
            return findByVehiculoId(vehiculoId);
        }
        return list;
    }

    public List<Seguro> findActivos() {
        if (!useDb) {
            List<Seguro> out = new ArrayList<>();
            for (Seguro s : inMemory)
                if (s.estaActivo())
                    out.add(s);
            return out;
        }
        List<Seguro> list = new ArrayList<>();
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT * FROM seguros WHERE estado = 'Activo'")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("SeguroRepository findActivos DB error: " + e.getMessage());
            useDb = false;
            return findActivos();
        }
        return list;
    }

    public List<Seguro> findProximosAVencer() {
        if (!useDb) {
            List<Seguro> out = new ArrayList<>();
            for (Seguro s : inMemory)
                if (s.estaProximoAVencer())
                    out.add(s);
            return out;
        }
        List<Seguro> list = new ArrayList<>();
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c
                        .prepareStatement("SELECT * FROM seguros WHERE fecha_vencimiento IS NOT NULL")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Seguro s = mapRow(rs);
                    if (s.estaProximoAVencer())
                        list.add(s);
                }
            }
        } catch (SQLException e) {
            System.err.println("SeguroRepository findProximosAVencer DB error: " + e.getMessage());
            useDb = false;
            return findProximosAVencer();
        }
        return list;
    }

    public void delete(Integer id) {
        if (!useDb) {
            inMemory.removeIf(s -> s.getId().equals(id));
            return;
        }
        try (Connection c = DB.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM seguros WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("SeguroRepository delete DB error: " + e.getMessage());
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
            s.executeUpdate("DELETE FROM seguros");
        } catch (SQLException e) {
            System.err.println("SeguroRepository deleteAll DB error: " + e.getMessage());
            useDb = false;
            deleteAll();
        }
    }
}
