package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.ProjectStage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы crowdfunding.project_stages.
 */
public class ProjectStageDao {

    // ==================== CREATE ====================

    public int insert(ProjectStage stage) throws SQLException {
        String sql = """
                INSERT INTO crowdfunding.project_stages
                (project_id, title, stage_date, status, report)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, stage.getProjectId());
            ps.setString(2, stage.getTitle());
            ps.setDate(3, Date.valueOf(stage.getStageDate()));
            ps.setString(4, stage.getStatus());
            // report может быть null!
            if (stage.getReport() != null) {
                ps.setString(5, stage.getReport());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    stage.setStageId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Не удалось получить ключ для ProjectStage");
    }

    // ==================== READ ====================

    public List<ProjectStage> findAll() throws SQLException {
        String sql = """
                SELECT stage_id, project_id, title, stage_date, status, report
                FROM crowdfunding.project_stages
                ORDER BY stage_id
                """;
        List<ProjectStage> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<ProjectStage> findById(int id) throws SQLException {
        String sql = """
                SELECT stage_id, project_id, title, stage_date, status, report
                FROM crowdfunding.project_stages WHERE stage_id = ?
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
     * Все этапы конкретного проекта.
     */
    public List<ProjectStage> findByProjectId(int projectId) throws SQLException {
        String sql = """
                SELECT stage_id, project_id, title, stage_date, status, report
                FROM crowdfunding.project_stages
                WHERE project_id = ?
                ORDER BY stage_date
                """;
        List<ProjectStage> result = new ArrayList<>();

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

    /**
     * Этапы по статусу (например, 'Завершена', 'В работе', 'В очереди').
     */
    public List<ProjectStage> findByStatus(String status) throws SQLException {
        String sql = """
                SELECT stage_id, project_id, title, stage_date, status, report
                FROM crowdfunding.project_stages
                WHERE status = ?
                ORDER BY stage_date
                """;
        List<ProjectStage> result = new ArrayList<>();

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

    public boolean update(ProjectStage stage) throws SQLException {
        String sql = """
                UPDATE crowdfunding.project_stages
                SET project_id = ?, title = ?, stage_date = ?, status = ?, report = ?
                WHERE stage_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, stage.getProjectId());
            ps.setString(2, stage.getTitle());
            ps.setDate(3, Date.valueOf(stage.getStageDate()));
            ps.setString(4, stage.getStatus());
            if (stage.getReport() != null) {
                ps.setString(5, stage.getReport());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            ps.setInt(6, stage.getStageId());
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== DELETE ====================

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crowdfunding.project_stages WHERE stage_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private ProjectStage mapRow(ResultSet rs) throws SQLException {
        Date date = rs.getDate("stage_date");
        return new ProjectStage(
                rs.getInt("stage_id"),
                rs.getInt("project_id"),
                rs.getString("title"),
                date != null ? date.toLocalDate() : null,
                rs.getString("status"),
                rs.getString("report")   // может вернуть null — это нормально
        );
    }
}
