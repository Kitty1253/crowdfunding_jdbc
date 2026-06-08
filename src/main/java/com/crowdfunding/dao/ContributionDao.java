package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.Contribution;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы crowdfunding.contributions.
 */
public class ContributionDao {

    // ==================== CREATE ====================

    public int insert(Contribution contribution) throws SQLException {
        String sql = """
                INSERT INTO crowdfunding.contributions
                (sponsor_id, lot_id, amount, payment_date, payment_status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, contribution.getSponsorId());
            ps.setInt(2, contribution.getLotId());
            ps.setBigDecimal(3, contribution.getAmount());
            ps.setObject(4, contribution.getPaymentDate());
            ps.setString(5, contribution.getPaymentStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    contribution.setContributionId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Не удалось получить ключ для Contribution");
    }

    // ==================== READ ====================

    public List<Contribution> findAll() throws SQLException {
        String sql = """
                SELECT contribution_id, sponsor_id, lot_id, amount, payment_date, payment_status
                FROM crowdfunding.contributions ORDER BY contribution_id
                """;
        List<Contribution> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Contribution> findById(int id) throws SQLException {
        String sql = """
                SELECT contribution_id, sponsor_id, lot_id, amount, payment_date, payment_status
                FROM crowdfunding.contributions WHERE contribution_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    /**
     * Взносы конкретного спонсора.
     */
    public List<Contribution> findBySponsorId(int sponsorId) throws SQLException {
        String sql = """
                SELECT contribution_id, sponsor_id, lot_id, amount, payment_date, payment_status
                FROM crowdfunding.contributions WHERE sponsor_id = ?
                ORDER BY payment_date DESC
                """;
        List<Contribution> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, sponsorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    /**
     * Взносы по статусу платежа.
     */
    public List<Contribution> findByStatus(String status) throws SQLException {
        String sql = """
                SELECT contribution_id, sponsor_id, lot_id, amount, payment_date, payment_status
                FROM crowdfunding.contributions WHERE payment_status = ?
                ORDER BY amount DESC
                """;
        List<Contribution> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    // ==================== UPDATE ====================

    public boolean update(Contribution c) throws SQLException {
        String sql = """
                UPDATE crowdfunding.contributions
                SET sponsor_id = ?, lot_id = ?, amount = ?,
                    payment_date = ?, payment_status = ?
                WHERE contribution_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, c.getSponsorId());
            ps.setInt(2, c.getLotId());
            ps.setBigDecimal(3, c.getAmount());
            ps.setObject(4, c.getPaymentDate());
            ps.setString(5, c.getPaymentStatus());
            ps.setInt(6, c.getContributionId());
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== DELETE ====================

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crowdfunding.contributions WHERE contribution_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Contribution mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("payment_date");
        return new Contribution(
                rs.getInt("contribution_id"),
                rs.getInt("sponsor_id"),
                rs.getInt("lot_id"),
                rs.getBigDecimal("amount"),
                ts != null ? ts.toLocalDateTime() : null,
                rs.getString("payment_status")
        );
    }
}
