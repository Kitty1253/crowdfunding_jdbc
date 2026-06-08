package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.Project;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы crowdfunding.projects.
 */
public class ProjectDao {

    // ==================== CREATE ====================

    public int insert(Project project) throws SQLException {
        String sql = """
                INSERT INTO crowdfunding.projects
                (author_id, title, description, video_presentation, target_amount, start_date, end_date)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, project.getAuthorId());
            ps.setString(2, project.getTitle());
            ps.setString(3, project.getDescription());
            ps.setString(4, project.getVideoPresentation());
            ps.setBigDecimal(5, project.getTargetAmount());
            // Если дата null — передаём null в БД
            ps.setObject(6, project.getStartDate());
            ps.setObject(7, project.getEndDate());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    project.setProjectId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Не удалось получить ключ для Project");
    }

    // ==================== READ ====================

    public List<Project> findAll() throws SQLException {
        String sql = """
                SELECT project_id, author_id, title, description,
                       video_presentation, target_amount, start_date, end_date
                FROM crowdfunding.projects
                ORDER BY project_id
                """;
        List<Project> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Project> findById(int id) throws SQLException {
        String sql = """
                SELECT project_id, author_id, title, description,
                       video_presentation, target_amount, start_date, end_date
                FROM crowdfunding.projects
                WHERE project_id = ?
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
     * Проекты конкретного автора по его id.
     */
    public List<Project> findByAuthorId(int authorId) throws SQLException {
        String sql = """
                SELECT project_id, author_id, title, description,
                       video_presentation, target_amount, start_date, end_date
                FROM crowdfunding.projects
                WHERE author_id = ?
                ORDER BY project_id
                """;
        List<Project> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    // ==================== UPDATE ====================

    public boolean update(Project project) throws SQLException {
        String sql = """
                UPDATE crowdfunding.projects
                SET author_id = ?, title = ?, description = ?,
                    video_presentation = ?, target_amount = ?,
                    start_date = ?, end_date = ?
                WHERE project_id = ?
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, project.getAuthorId());
            ps.setString(2, project.getTitle());
            ps.setString(3, project.getDescription());
            ps.setString(4, project.getVideoPresentation());
            ps.setBigDecimal(5, project.getTargetAmount());
            ps.setObject(6, project.getStartDate());
            ps.setObject(7, project.getEndDate());
            ps.setInt(8, project.getProjectId());
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== DELETE ====================

    /**
     * Каскадно удаляет проект и все его этапы и лоты (ON DELETE CASCADE в DDL).
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crowdfunding.projects WHERE project_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Project mapRow(ResultSet rs) throws SQLException {
        Timestamp start = rs.getTimestamp("start_date");
        Timestamp end   = rs.getTimestamp("end_date");
        return new Project(
                rs.getInt("project_id"),
                rs.getInt("author_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("video_presentation"),
                rs.getBigDecimal("target_amount"),
                start != null ? start.toLocalDateTime() : null,
                end   != null ? end.toLocalDateTime()   : null
        );
    }
}
