package com.agency.dao;

import com.agency.db.ConnectionManager;
import com.agency.model.Doc;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO для таблицы agency.doc.
 * Составной PK: (doc_type, num).
 */
public class DocDao {

    public List<Doc> findByTourist(int touristId) throws SQLException {
        String sql = """
                SELECT doc_type, num, id_tourist, expiration_date
                FROM agency.doc
                WHERE id_tourist = ?
                ORDER BY doc_type
                """;
        List<Doc> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, touristId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public void insert(Doc d) throws SQLException {
        String sql = "INSERT INTO agency.doc (doc_type, num, id_tourist, expiration_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getDocType());
            ps.setLong(2, d.getNum());
            ps.setInt(3, d.getIdTourist());
            if (d.getExpirationDate() == null) ps.setNull(4, Types.DATE);
            else ps.setDate(4, Date.valueOf(d.getExpirationDate()));
            ps.executeUpdate();
        }
    }

    public boolean delete(String docType, long num) throws SQLException {
        String sql = "DELETE FROM agency.doc WHERE doc_type=? AND num=?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, docType);
            ps.setLong(2, num);
            return ps.executeUpdate() > 0;
        }
    }

    private Doc mapRow(ResultSet rs) throws SQLException {
        Date d = rs.getDate("expiration_date");
        return new Doc(
                rs.getString("doc_type"),
                rs.getLong("num"),
                rs.getInt("id_tourist"),
                d != null ? d.toLocalDate() : null
        );
    }
}
