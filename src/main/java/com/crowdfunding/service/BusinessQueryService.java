package com.crowdfunding.service;

import com.crowdfunding.db.ConnectionManager;

import java.math.BigDecimal;
import java.sql.*;

/**
 * Бизнес-запросы краудфандинговой платформы.
 * Здесь демонстрируются: JOIN нескольких таблиц, GROUP BY, подзапросы, транзакции.
 */
public class BusinessQueryService {

    public void runAll() throws SQLException {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("   БИЗНЕС-ЗАПРОСЫ");
        System.out.println("=".repeat(60));

        query1_totalCollectedPerProject();
        query2_topSponsors();
        query3_authorProjectStages();
        query4_projectsAboveAverage();
        query5_commissionReport();
        demoTransaction();
    }

    // ================================================================
    //  ЗАПРОС 1: Сколько собрано по каждому проекту
    // ================================================================

    private void query1_totalCollectedPerProject() throws SQLException {
        printHeader("ЗАПРОС 1: Сумма взносов по каждому проекту");

        // JOIN: contributions → lots → projects
        // GROUP BY проект, SUM суммы взносов
        String sql = """
                SELECT
                    p.title                        AS "Проект",
                    p.target_amount                AS "Цель",
                    COALESCE(SUM(c.amount), 0)     AS "Собрано",
                    ROUND(
                        COALESCE(SUM(c.amount), 0)
                        / p.target_amount * 100, 1
                    )                              AS "Процент %"
                FROM crowdfunding.projects AS p
                LEFT JOIN crowdfunding.lots AS l        ON l.project_id = p.project_id
                LEFT JOIN crowdfunding.contributions AS c ON c.lot_id = l.lot_id
                    AND c.payment_status = 'Оплачено'
                GROUP BY p.project_id, p.title, p.target_amount
                ORDER BY "Собрано" DESC
                """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-30s %15s %15s %10s%n",
                    "Проект", "Цель (₽)", "Собрано (₽)", "Прогресс");
            System.out.println("-".repeat(75));

            while (rs.next()) {
                System.out.printf("%-30s %15.2f %15.2f %9.1f%%%n",
                        rs.getString("Проект"),
                        rs.getBigDecimal("Цель"),
                        rs.getBigDecimal("Собрано"),
                        rs.getBigDecimal("Процент %")
                );
            }
        }
    }

    // ================================================================
    //  ЗАПРОС 2: Топ спонсоров по сумме взносов
    // ================================================================

    private void query2_topSponsors() throws SQLException {
        printHeader("ЗАПРОС 2: Топ спонсоров по сумме взносов");

        String sql = """
                SELECT
                    sp.namesp               AS "Спонсор",
                    COUNT(c.contribution_id) AS "Взносов",
                    SUM(c.amount)            AS "Итого ₽"
                FROM crowdfunding.contributions AS c
                INNER JOIN crowdfunding.sponsors AS sp ON c.sponsor_id = sp.sponsor_id
                GROUP BY sp.sponsor_id, sp.namesp
                ORDER BY "Итого ₽" DESC
                LIMIT 5
                """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-30s %10s %15s%n", "Спонсор", "Взносов", "Сумма (₽)");
            System.out.println("-".repeat(60));

            while (rs.next()) {
                System.out.printf("%-30s %10d %15.2f%n",
                        rs.getString("Спонсор"),
                        rs.getInt("Взносов"),
                        rs.getBigDecimal("Итого ₽")
                );
            }
        }
    }

    // ================================================================
    //  ЗАПРОС 3: Авторы → проекты → этапы (JOIN трёх таблиц)
    // ================================================================

    private void query3_authorProjectStages() throws SQLException {
        printHeader("ЗАПРОС 3: Авторы, их проекты и этапы");

        String sql = """
                SELECT
                    a.name            AS "Автор",
                    p.title           AS "Проект",
                    ps.title          AS "Этап",
                    ps.status         AS "Статус",
                    ps.stage_date     AS "Дата"
                FROM crowdfunding.authors AS a
                INNER JOIN crowdfunding.projects AS p       ON a.author_id = p.author_id
                INNER JOIN crowdfunding.project_stages AS ps ON p.project_id = ps.project_id
                ORDER BY a.name, p.title, ps.stage_date
                """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-20s %-25s %-30s %-15s %-12s%n",
                    "Автор", "Проект", "Этап", "Статус", "Дата");
            System.out.println("-".repeat(107));

            while (rs.next()) {
                System.out.printf("%-20s %-25s %-30s %-15s %-12s%n",
                        rs.getString("Автор"),
                        rs.getString("Проект"),
                        rs.getString("Этап"),
                        rs.getString("Статус"),
                        rs.getDate("Дата")
                );
            }
        }
    }

    // ================================================================
    //  ЗАПРОС 4: Проекты с целью выше средней (подзапрос)
    // ================================================================

    private void query4_projectsAboveAverage() throws SQLException {
        printHeader("ЗАПРОС 4: Проекты с целевой суммой выше средней (подзапрос)");

        String sql = """
                SELECT title, target_amount
                FROM crowdfunding.projects
                WHERE target_amount > (
                    SELECT AVG(target_amount) FROM crowdfunding.projects
                )
                ORDER BY target_amount DESC
                """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("Проекты дороже среднего:");
            while (rs.next()) {
                System.out.printf("   %-30s — %,.2f ₽%n",
                        rs.getString("title"),
                        rs.getBigDecimal("target_amount")
                );
            }
        }
    }

    // ================================================================
    //  ЗАПРОС 5: Расчёт комиссии платформы (5%) по каждому взносу
    // ================================================================

    private void query5_commissionReport() throws SQLException {
        printHeader("ЗАПРОС 5: Отчёт по комиссиям (5% с каждого взноса)");

        String sql = """
                SELECT
                    c.contribution_id                    AS "ID",
                    sp.namesp                             AS "Спонсор",
                    p.title                               AS "Проект",
                    c.amount                              AS "Сумма взноса",
                    ROUND(c.amount * 0.05, 2)            AS "Комиссия 5%",
                    ROUND(c.amount * 0.95, 2)            AS "Автору"
                FROM crowdfunding.contributions AS c
                INNER JOIN crowdfunding.sponsors AS sp  ON c.sponsor_id = sp.sponsor_id
                INNER JOIN crowdfunding.lots     AS l   ON c.lot_id     = l.lot_id
                INNER JOIN crowdfunding.projects AS p   ON l.project_id = p.project_id
                WHERE c.payment_status = 'Оплачено'
                ORDER BY c.amount DESC
                """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-5s %-25s %-25s %12s %12s %12s%n",
                    "ID", "Спонсор", "Проект", "Взнос ₽", "Комиссия", "Автору ₽");
            System.out.println("-".repeat(98));

            BigDecimal totalCommission = BigDecimal.ZERO;
            while (rs.next()) {
                BigDecimal commission = rs.getBigDecimal("Комиссия 5%");
                totalCommission = totalCommission.add(commission);
                System.out.printf("%-5d %-25s %-25s %12.2f %12.2f %12.2f%n",
                        rs.getInt("ID"),
                        rs.getString("Спонсор"),
                        rs.getString("Проект"),
                        rs.getBigDecimal("Сумма взноса"),
                        commission,
                        rs.getBigDecimal("Автору")
                );
            }
            System.out.printf("%nИтого комиссий платформы: %.2f ₽%n", totalCommission);
        }
    }

    // ================================================================
    //  ТРАНЗАКЦИЯ: Добавление взноса с проверкой лимита количества
    // ================================================================

    /**
     * Транзакционное добавление взноса.
     * Шаг 1: проверяем что лот ещё не превышен по quantity.
     * Шаг 2: добавляем взнос.
     * Если что-то пошло не так — rollback, оба шага отменяются.
     */
    public int addContributionTransaction(int sponsorId, int lotId, BigDecimal amount)
            throws SQLException {

        String checkSql = """
                SELECT quantity,
                       (SELECT COUNT(*) FROM crowdfunding.contributions
                        WHERE lot_id = ?) AS sold
                FROM crowdfunding.lots WHERE lot_id = ?
                """;

        String insertSql = """
                INSERT INTO crowdfunding.contributions
                (sponsor_id, lot_id, amount, payment_date, payment_status)
                VALUES (?, ?, ?, NOW(), 'Оплачено')
                """;

        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                    ps.setInt(1, lotId);
                    ps.setInt(2, lotId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int quantity = rs.getInt("quantity");
                            int sold     = rs.getInt("sold");
                            boolean wasNull = rs.wasNull();
                            if (!wasNull && sold >= quantity) {
                                conn.rollback();
                                throw new SQLException(
                                    "Лот id=" + lotId + " распродан (" + sold + "/" + quantity + ")!"
                                );
                            }
                        }
                    }
                }

                // ШАГ 2: Добавляем взнос
                try (PreparedStatement ps = conn.prepareStatement(
                        insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, sponsorId);
                    ps.setInt(2, lotId);
                    ps.setBigDecimal(3, amount);
                    ps.executeUpdate();

                    conn.commit();  // ← ПОДТВЕРЖДЕНИЕ: всё ОК

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) return keys.getInt(1);
                    }
                }

            } catch (SQLException e) {
                conn.rollback();  // ← ОТКАТ при любой ошибке
                throw e;
            }
        }
        throw new SQLException("Ошибка добавления взноса");
    }

    private void demoTransaction() throws SQLException {
        printHeader("ТРАНЗАКЦИЯ: Добавление взноса с проверкой лимита");

        System.out.println(">> Добавляем взнос: спонсор=1, лот=1, сумма=1500.00");
        try {
            int id = addContributionTransaction(1, 1, new BigDecimal("1500.00"));
            System.out.println("   Взнос добавлен! id=" + id);

            // Удаляем тестовый взнос чтобы не мусорить
            try (Connection conn = ConnectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "DELETE FROM crowdfunding.contributions WHERE contribution_id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                System.out.println("   Тестовый взнос очищен.");
            }
        } catch (SQLException e) {
            System.out.println("   Ожидаемая ошибка транзакции: " + e.getMessage());
        }
    }

    private void printHeader(String title) {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("  " + title);
        System.out.println("-".repeat(60));
    }
}
