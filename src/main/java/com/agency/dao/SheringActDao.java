package com.agency.dao;

import com.agency.db.ConnectionManager;
import com.agency.model.SheringAct;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы agency.shering_acts.
 * Составной PK: (id_tour, id_equipment).
 */
public class SheringActDao {

    public List<SheringAct> findAll() throws SQLException {
        String sql = "SELECT id_tour, id_equipment FROM agency.shering_acts ORDER BY id_tour, id_equipment";
        List<SheringAct> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public List<SheringAct> findByTour(int tourId) throws SQLException {
        String sql = "SELECT id_tour, id_equipment FROM agency.shering_acts WHERE id_tour = ? ORDER BY id_equipment";
        List<SheringAct> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tourId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<SheringAct> findByEquipment(int equipmentId) throws SQLException {
        String sql = "SELECT id_tour, id_equipment FROM agency.shering_acts WHERE id_equipment = ? ORDER BY id_tour";
        List<SheringAct> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, equipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<SheringAct> findByKey(int tourId, int equipmentId) throws SQLException {
        String sql = "SELECT id_tour, id_equipment FROM agency.shering_acts WHERE id_tour = ? AND id_equipment = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tourId);
            ps.setInt(2, equipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public void insert(SheringAct a) throws SQLException {
        String sql = "INSERT INTO agency.shering_acts (id_tour, id_equipment) VALUES (?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getIdTour());
            ps.setInt(2, a.getIdEquipment());
            ps.executeUpdate();
        }
    }

    public boolean delete(int tourId, int equipmentId) throws SQLException {
        String sql = "DELETE FROM agency.shering_acts WHERE id_tour = ? AND id_equipment = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tourId);
            ps.setInt(2, equipmentId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Batch-прикрепление нескольких единиц снаряжения к туру */
    public int batchInsertForTour(int tourId, List<Integer> equipmentIds) throws SQLException {
        String sql = "INSERT INTO agency.shering_acts (id_tour, id_equipment) VALUES (?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int eqId : equipmentIds) {
                ps.setInt(1, tourId);
                ps.setInt(2, eqId);
                ps.addBatch();
            }
            int[] counts = ps.executeBatch();
            int total = 0;
            for (int c : counts) total += c;
            return total;
        }
    }

    private SheringAct mapRow(ResultSet rs) throws SQLException {
        return new SheringAct(rs.getInt("id_tour"), rs.getInt("id_equipment"));
    }
}
