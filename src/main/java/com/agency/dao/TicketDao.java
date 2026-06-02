package com.agency.dao;

import com.agency.db.ConnectionManager;
import com.agency.model.Ticket;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы agency.tickets.
 * Составной PK: (id_tourist, id_tour).
 */
public class TicketDao {

    public List<Ticket> findAll() throws SQLException {
        String sql = "SELECT id_tourist, id_tour FROM agency.tickets ORDER BY id_tour, id_tourist";
        List<Ticket> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public List<Ticket> findByTour(int tourId) throws SQLException {
        String sql = "SELECT id_tourist, id_tour FROM agency.tickets WHERE id_tour = ? ORDER BY id_tourist";
        List<Ticket> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tourId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Ticket> findByTourist(int touristId) throws SQLException {
        String sql = "SELECT id_tourist, id_tour FROM agency.tickets WHERE id_tourist = ? ORDER BY id_tour";
        List<Ticket> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, touristId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Ticket> findByKey(int touristId, int tourId) throws SQLException {
        String sql = "SELECT id_tourist, id_tour FROM agency.tickets WHERE id_tourist = ? AND id_tour = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, touristId);
            ps.setInt(2, tourId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public void insert(Ticket t) throws SQLException {
        String sql = "INSERT INTO agency.tickets (id_tourist, id_tour) VALUES (?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, t.getIdTourist());
            ps.setInt(2, t.getIdTour());
            ps.executeUpdate();
        }
    }

    public boolean delete(int touristId, int tourId) throws SQLException {
        String sql = "DELETE FROM agency.tickets WHERE id_tourist = ? AND id_tour = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, touristId);
            ps.setInt(2, tourId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Batch-вставка списка билетов */
    public int batchInsert(List<Ticket> list) throws SQLException {
        String sql = "INSERT INTO agency.tickets (id_tourist, id_tour) VALUES (?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Ticket t : list) {
                ps.setInt(1, t.getIdTourist());
                ps.setInt(2, t.getIdTour());
                ps.addBatch();
            }
            int[] counts = ps.executeBatch();
            int total = 0;
            for (int c : counts) total += c;
            return total;
        }
    }

    private Ticket mapRow(ResultSet rs) throws SQLException {
        return new Ticket(rs.getInt("id_tourist"), rs.getInt("id_tour"));
    }
}
