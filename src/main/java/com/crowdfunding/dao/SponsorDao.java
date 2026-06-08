package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.Sponsor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы crowdfunding.sponsors.
 */
public class SponsorDao {

    // ==================== CREATE ====================

    public int insert(Sponsor sponsor) throws SQLException {
        String sql = "INSERT INTO crowdfunding.sponsors (namesp, emailsp, phonesp) VALUES (?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, sponsor.getName());
            ps.setString(2, sponsor.getEmail());
            ps.setString(3, sponsor.getPhone());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    sponsor.setSponsorId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Не удалось получить ключ для Sponsor");
    }

    // ==================== READ ====================

    public List<Sponsor> findAll() throws SQLException {
        String sql = "SELECT sponsor_id, namesp, emailsp, phonesp FROM crowdfunding.sponsors ORDER BY sponsor_id";
        List<Sponsor> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Sponsor> findById(int id) throws SQLException {
        String sql = "SELECT sponsor_id, namesp, emailsp, phonesp FROM crowdfunding.sponsors WHERE sponsor_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    // ==================== UPDATE ====================

    public boolean update(Sponsor sponsor) throws SQLException {
        String sql = "UPDATE crowdfunding.sponsors SET namesp = ?, emailsp = ?, phonesp = ? WHERE sponsor_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sponsor.getName());
            ps.setString(2, sponsor.getEmail());
            ps.setString(3, sponsor.getPhone());
            ps.setInt(4, sponsor.getSponsorId());
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== DELETE ====================

    /**
     * ВНИМАНИЕ: нельзя удалить спонсора у которого есть взносы (ON DELETE RESTRICT)!
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crowdfunding.sponsors WHERE sponsor_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Sponsor mapRow(ResultSet rs) throws SQLException {
        return new Sponsor(
                rs.getInt("sponsor_id"),
                rs.getString("namesp"),
                rs.getString("emailsp"),
                rs.getString("phonesp")
        );
    }
}
