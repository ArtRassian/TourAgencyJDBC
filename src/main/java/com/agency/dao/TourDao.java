package com.agency.dao;

import com.agency.db.ConnectionManager;
import com.agency.model.Tour;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы agency.tours.
 */
public class TourDao {

    public List<Tour> findAll() throws SQLException {
        String sql = "SELECT id, inspector_id, tour_name, difficult, start_time FROM agency.tours ORDER BY start_time";
        List<Tour> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public Optional<Tour> findById(int id) throws SQLException {
        String sql = "SELECT id, inspector_id, tour_name, difficult, start_time FROM agency.tours WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public int insert(Tour t) throws SQLException {
        String sql = """
                INSERT INTO agency.tours (inspector_id, tour_name, difficult, start_time)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getInspectorId());
            ps.setString(2, t.getTourName());
            ps.setShort(3, t.getDifficult());
            ps.setTimestamp(4, Timestamp.valueOf(t.getStartTime()));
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

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM agency.tours WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Записать туриста на тур (транзакционно — проверяет лимит) */
    public void registerTourist(int touristId, int tourId) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Проверяем, не превышен ли лимит участников
                String checkSql = """
                        SELECT tt.max_num_of_tourists, COUNT(tk.id_tourist) AS current_count
                        FROM agency.tours t
                        JOIN agency.tour_types tt ON t.tour_name = tt.name AND t.difficult = tt.difficult
                        LEFT JOIN agency.tickets tk ON tk.id_tour = t.id
                        WHERE t.id = ?
                        GROUP BY tt.max_num_of_tourists
                        """;
                try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                    ps.setInt(1, tourId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            short max = rs.getShort("max_num_of_tourists");
                            int current = rs.getInt("current_count");
                            if (!rs.wasNull() && current >= max) {
                                throw new SQLException("Тур заполнен: лимит " + max + " туристов достигнут");
                            }
                        }
                    }
                }
                // Вставляем билет
                String insertSql = "INSERT INTO agency.tickets (id_tourist, id_tour) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setInt(1, touristId);
                    ps.setInt(2, tourId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private Tour mapRow(ResultSet rs) throws SQLException {
        return new Tour(
                rs.getInt("id"),
                rs.getInt("inspector_id"),
                rs.getString("tour_name"),
                rs.getShort("difficult"),
                rs.getTimestamp("start_time").toLocalDateTime()
        );
    }
}
