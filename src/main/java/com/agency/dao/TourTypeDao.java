package com.agency.dao;

import com.agency.db.ConnectionManager;
import com.agency.model.TourType;

import java.sql.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы agency.tour_types.
 * Составной PK: (name, difficult).
 * duration хранится как INTERVAL в БД; в Java представлен как java.time.Duration.
 */
public class TourTypeDao {

    private static final String SELECT_COLS = """
            SELECT name, difficult, equipment_type, specialization,
                   EXTRACT(EPOCH FROM duration)::BIGINT AS duration_seconds,
                   max_num_of_tourists
            """;

    public List<TourType> findAll() throws SQLException {
        String sql = SELECT_COLS + "FROM agency.tour_types ORDER BY name, difficult";
        List<TourType> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<TourType> findByKey(String name, short difficult) throws SQLException {
        String sql = SELECT_COLS + "FROM agency.tour_types WHERE name = ? AND difficult = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setShort(2, difficult);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public void insert(TourType t) throws SQLException {
        String sql = """
                INSERT INTO agency.tour_types
                    (name, difficult, equipment_type, specialization, duration, max_num_of_tourists)
                VALUES (?, ?, ?, ?, (? || ' seconds')::INTERVAL, ?)
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getName());
            ps.setShort(2, t.getDifficult());
            ps.setString(3, t.getEquipmentType());
            ps.setString(4, t.getSpecialization());
            ps.setLong(5, t.getDuration() != null ? t.getDuration().getSeconds() : 0);
            if (t.getMaxNumOfTourists() == null) ps.setNull(6, Types.SMALLINT);
            else ps.setShort(6, t.getMaxNumOfTourists());
            ps.executeUpdate();
        }
    }

    public boolean update(TourType t) throws SQLException {
        String sql = """
                UPDATE agency.tour_types
                SET equipment_type=?, specialization=?,
                    duration=(? || ' seconds')::INTERVAL, max_num_of_tourists=?
                WHERE name=? AND difficult=?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getEquipmentType());
            ps.setString(2, t.getSpecialization());
            ps.setLong(3, t.getDuration() != null ? t.getDuration().getSeconds() : 0);
            if (t.getMaxNumOfTourists() == null) ps.setNull(4, Types.SMALLINT);
            else ps.setShort(4, t.getMaxNumOfTourists());
            ps.setString(5, t.getName());
            ps.setShort(6, t.getDifficult());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String name, short difficult) throws SQLException {
        String sql = "DELETE FROM agency.tour_types WHERE name=? AND difficult=?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setShort(2, difficult);
            return ps.executeUpdate() > 0;
        }
    }

    private TourType mapRow(ResultSet rs) throws SQLException {
        short maxVal = rs.getShort("max_num_of_tourists");
        Short max = rs.wasNull() ? null : maxVal;
        long seconds = rs.getLong("duration_seconds");
        Duration duration = rs.wasNull() ? null : Duration.ofSeconds(seconds);
        return new TourType(
                rs.getString("name"),
                rs.getShort("difficult"),
                rs.getString("equipment_type"),
                rs.getString("specialization"),
                duration,
                max
        );
    }
}
