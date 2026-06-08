package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.Author;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы crowdfunding.authors.
 * Содержит все CRUD-операции: findAll, findById, insert, update, delete.
 */
public class AuthorDao {

    // ==================== CREATE ====================

    /**
     * Вставляет нового автора в БД и возвращает его сгенерированный id.
     */
    public int insert(Author author) throws SQLException {
        String sql = "INSERT INTO crowdfunding.authors (name, email, phone) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, author.getName());
            ps.setString(2, author.getEmail());
            ps.setString(3, author.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    author.setAuthorId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Не удалось получить сгенерированный ключ для Author");
    }

    // ==================== READ ====================

    /**
     * Возвращает всех авторов из БД.
     */
    public List<Author> findAll() throws SQLException {
        String sql = "SELECT author_id, name, email, phone FROM crowdfunding.authors ORDER BY author_id";
        List<Author> result = new ArrayList<>();

        // Statement (без параметров) — подходит для SELECT * без фильтров
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    /**
     * Ищет автора по id. Возвращает Optional — может быть пустым если не найден.
     */
    public Optional<Author> findById(int id) throws SQLException {
        String sql = "SELECT author_id, name, email, phone FROM crowdfunding.authors WHERE author_id = ?";

        // PreparedStatement — всегда когда есть параметры от пользователя
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);  // подставляем id вместо ?

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    /**
     * Ищет автора по email (PreparedStatement с параметром — задание 1.2 из методички).
     */
    public Optional<Author> findByEmail(String email) throws SQLException {
        String sql = "SELECT author_id, name, email, phone FROM crowdfunding.authors WHERE email = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    // ==================== UPDATE ====================

    /**
     * Обновляет данные автора. Возвращает true если запись была обновлена.
     */
    public boolean update(Author author) throws SQLException {
        String sql = "UPDATE crowdfunding.authors SET name = ?, email = ?, phone = ? WHERE author_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, author.getName());
            ps.setString(2, author.getEmail());
            ps.setString(3, author.getPhone());
            ps.setInt(4, author.getAuthorId());
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== DELETE ====================

    /**
     * Удаляет автора по id. Возвращает true если запись была удалена.
     * ВНИМАНИЕ: нельзя удалить автора у которого есть проекты (ON DELETE RESTRICT)!
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crowdfunding.authors WHERE author_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== ВСПОМОГАТЕЛЬНЫЙ МЕТОД ====================

    /**
     * Преобразует текущую строку ResultSet в объект Author.
     * Используется во всех методах чтения, чтобы не дублировать код.
     */
    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(
                rs.getInt("author_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone")
        );
    }
}
