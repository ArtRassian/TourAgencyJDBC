package com.agency.dao;

import com.agency.db.ConnectionManager;
import com.agency.model.Tourist;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы agency.tourists.
 * Демонстрирует: PreparedStatement, RETURN_GENERATED_KEYS, полный CRUD.
 */
public class TouristDao {

    public List<Tourist> findAll() throws SQLException {
        String sql = "SELECT id, name, secondname, patronymic, size FROM agency.tourists ORDER BY id";
        List<Tourist> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<Tourist> findById(int id) throws SQLException {
        String sql = "SELECT id, name, secondname, patronymic, size FROM agency.tourists WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public int insert(Tourist t) throws SQLException {
        String sql = "INSERT INTO agency.tourists (name, secondname, patronymic, size) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getSecondname());
            ps.setString(3, t.getPatronymic());
            if (t.getSize() == null) ps.setNull(4, Types.SMALLINT);
            else ps.setShort(4, t.getSize());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    t.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить сгенерированный ключ");
        }
    }

    public boolean update(Tourist t) throws SQLException {
        String sql = "UPDATE agency.tourists SET name=?, secondname=?, patronymic=?, size=? WHERE id=?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getSecondname());
            ps.setString(3, t.getPatronymic());
            if (t.getSize() == null) ps.setNull(4, Types.SMALLINT);
            else ps.setShort(4, t.getSize());
            ps.setInt(5, t.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM agency.tourists WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Tourist mapRow(ResultSet rs) throws SQLException {
        short sizeVal = rs.getShort("size");
        Short size = rs.wasNull() ? null : sizeVal;
        return new Tourist(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("secondname"),
                rs.getString("patronymic"),
                size
        );
    }
}
