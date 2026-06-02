package com.agency.dao;

import com.agency.db.ConnectionManager;
import com.agency.model.Equipment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы agency.equipments.
 */
public class EquipmentDao {

    public List<Equipment> findAll() throws SQLException {
        String sql = "SELECT id, type, size, damage_procent FROM agency.equipments ORDER BY id";
        List<Equipment> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<Equipment> findById(int id) throws SQLException {
        String sql = "SELECT id, type, size, damage_procent FROM agency.equipments WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public int insert(Equipment e) throws SQLException {
        String sql = "INSERT INTO agency.equipments (type, size, damage_procent) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getType());
            if (e.getSize() == null) ps.setNull(2, Types.SMALLINT);
            else ps.setShort(2, e.getSize());
            if (e.getDamageProcent() == null) ps.setNull(3, Types.SMALLINT);
            else ps.setShort(3, e.getDamageProcent());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    e.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить сгенерированный ключ");
        }
    }

    public boolean update(Equipment e) throws SQLException {
        String sql = "UPDATE agency.equipments SET type=?, size=?, damage_procent=? WHERE id=?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getType());
            if (e.getSize() == null) ps.setNull(2, Types.SMALLINT);
            else ps.setShort(2, e.getSize());
            if (e.getDamageProcent() == null) ps.setNull(3, Types.SMALLINT);
            else ps.setShort(3, e.getDamageProcent());
            ps.setInt(4, e.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM agency.equipments WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Batch-вставка списка снаряжения */
    public int batchInsert(List<Equipment> list) throws SQLException {
        String sql = "INSERT INTO agency.equipments (type, size, damage_procent) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Equipment e : list) {
                ps.setString(1, e.getType());
                if (e.getSize() == null) ps.setNull(2, Types.SMALLINT);
                else ps.setShort(2, e.getSize());
                if (e.getDamageProcent() == null) ps.setNull(3, Types.SMALLINT);
                else ps.setShort(3, e.getDamageProcent());
                ps.addBatch();
            }
            int[] counts = ps.executeBatch();
            int total = 0;
            for (int c : counts) total += c;
            return total;
        }
    }

    private Equipment mapRow(ResultSet rs) throws SQLException {
        short sizeVal = rs.getShort("size");
        Short size = rs.wasNull() ? null : sizeVal;
        short dmgVal = rs.getShort("damage_procent");
        Short dmg = rs.wasNull() ? null : dmgVal;
        return new Equipment(rs.getInt("id"), rs.getString("type"), size, dmg);
    }
}
