package com.agency.dao;

import com.agency.db.ConnectionManager;
import com.agency.model.DocType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы agency.doc_types.
 * Составной PK: (tour, doc).
 */
public class DocTypeDao {

    public List<DocType> findAll() throws SQLException {
        String sql = "SELECT tour, doc, difficult FROM agency.doc_types ORDER BY tour, doc";
        List<DocType> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public List<DocType> findByTour(String tourName, short difficult) throws SQLException {
        String sql = "SELECT tour, doc, difficult FROM agency.doc_types WHERE tour = ? AND difficult = ? ORDER BY doc";
        List<DocType> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tourName);
            ps.setShort(2, difficult);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<DocType> findByKey(String tour, String doc) throws SQLException {
        String sql = "SELECT tour, doc, difficult FROM agency.doc_types WHERE tour = ? AND doc = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tour);
            ps.setString(2, doc);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public void insert(DocType d) throws SQLException {
        String sql = "INSERT INTO agency.doc_types (tour, doc, difficult) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getTour());
            ps.setString(2, d.getDoc());
            if (d.getDifficult() == null) ps.setNull(3, Types.SMALLINT);
            else ps.setShort(3, d.getDifficult());
            ps.executeUpdate();
        }
    }

    public boolean delete(String tour, String doc) throws SQLException {
        String sql = "DELETE FROM agency.doc_types WHERE tour = ? AND doc = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tour);
            ps.setString(2, doc);
            return ps.executeUpdate() > 0;
        }
    }

    private DocType mapRow(ResultSet rs) throws SQLException {
        short diffVal = rs.getShort("difficult");
        Short diff = rs.wasNull() ? null : diffVal;
        return new DocType(rs.getString("tour"), rs.getString("doc"), diff);
    }
}
