package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.Lot;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы crowdfunding.lots.
 */
public class LotDao {

    // ==================== CREATE ====================

    public int insert(Lot lot) throws SQLException {
        String sql = """
                INSERT INTO crowdfunding.lots
                (project_id, title, description, lot_type, price, quantity)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, lot.getProjectId());
            ps.setString(2, lot.getTitle());
            ps.setString(3, lot.getDescription());
            ps.setString(4, lot.getLotType());
            ps.setBigDecimal(5, lot.getPrice());
            // quantity может быть null
            if (lot.getQuantity() != null) {
                ps.setInt(6, lot.getQuantity());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    lot.setLotId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Не удалось получить ключ для Lot");
    }

    // ==================== READ ====================

    public List<Lot> findAll() throws SQLException {
        String sql = """
                SELECT lot_id, project_id, title, description, lot_type, price, quantity
                FROM crowdfunding.lots ORDER BY lot_id
                """;
        List<Lot> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Lot> findById(int id) throws SQLException {
        String sql = """
                SELECT lot_id, project_id, title, description, lot_type, price, quantity
                FROM crowdfunding.lots WHERE lot_id = ?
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
     * Лоты конкретного проекта.
     */
    public List<Lot> findByProjectId(int projectId) throws SQLException {
        String sql = """
                SELECT lot_id, project_id, title, description, lot_type, price, quantity
                FROM crowdfunding.lots WHERE project_id = ?
                ORDER BY lot_id
                """;
        List<Lot> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    // ==================== UPDATE ====================

    public boolean update(Lot lot) throws SQLException {
        String sql = """
                UPDATE crowdfunding.lots
                SET project_id = ?, title = ?, description = ?,
                    lot_type = ?, price = ?, quantity = ?
                WHERE lot_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lot.getProjectId());
            ps.setString(2, lot.getTitle());
            ps.setString(3, lot.getDescription());
            ps.setString(4, lot.getLotType());
            ps.setBigDecimal(5, lot.getPrice());
            if (lot.getQuantity() != null) {
                ps.setInt(6, lot.getQuantity());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.setInt(7, lot.getLotId());
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== DELETE ====================

    /**
     * ВНИМАНИЕ: нельзя удалить лот если на него есть взносы (ON DELETE RESTRICT).
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crowdfunding.lots WHERE lot_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Lot mapRow(ResultSet rs) throws SQLException {
        int qty = rs.getInt("quantity");
        return new Lot(
                rs.getInt("lot_id"),
                rs.getInt("project_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("lot_type"),
                rs.getBigDecimal("price"),
                rs.wasNull() ? null : qty
        );
    }
}
