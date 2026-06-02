package com.agency.dao;

import com.agency.db.ConnectionManager;
import com.agency.model.Inspector;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы agency.inspectors.
 */
public class InspectorDao {

    public List<Inspector> findAll() throws SQLException {
        String sql = "SELECT id, specialization, expiration_date, fcs FROM agency.inspectors ORDER BY id";
        List<Inspector> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<Inspector> findById(int id) throws SQLException {
        String sql = "SELECT id, specialization, expiration_date, fcs FROM agency.inspectors WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public int insert(Inspector i) throws SQLException {
        String sql = "INSERT INTO agency.inspectors (specialization, expiration_date, fcs) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, i.getSpecialization());
            if (i.getExpirationDate() == null) ps.setNull(2, Types.DATE);
            else ps.setDate(2, Date.valueOf(i.getExpirationDate()));
            ps.setString(3, i.getFcs());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    i.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить сгенерированный ключ");
        }
    }

    public boolean update(Inspector i) throws SQLException {
        String sql = "UPDATE agency.inspectors SET specialization=?, expiration_date=?, fcs=? WHERE id=?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, i.getSpecialization());
            if (i.getExpirationDate() == null) ps.setNull(2, Types.DATE);
            else ps.setDate(2, Date.valueOf(i.getExpirationDate()));
            ps.setString(3, i.getFcs());
            ps.setInt(4, i.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM agency.inspectors WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Inspector mapRow(ResultSet rs) throws SQLException {
        Date d = rs.getDate("expiration_date");
        return new Inspector(
                rs.getInt("id"),
                rs.getString("specialization"),
                d != null ? d.toLocalDate() : null,
                rs.getString("fcs")
        );
    }
}
