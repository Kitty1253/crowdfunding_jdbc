package com.crowdfunding;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.service.BusinessQueryService;
import com.crowdfunding.service.CrudDemoService;

public class Main {

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║   КРАУДФАНДИНГ — Java JDBC + PostgreSQL      ║");
        System.out.println("╚══════════════════════════════════════════════╝");

        try {
            System.out.println("\n[1] Проверяем подключение к БД...");
            try (var conn = ConnectionManager.getConnection()) {
                var meta = conn.getMetaData();
                System.out.println("    ✓ Подключено к: " + meta.getDatabaseProductName()
                        + " " + meta.getDatabaseProductVersion());
            }

            System.out.println("\n[2] Запускаем CRUD-демонстрацию...");
            new CrudDemoService().runAll();

            System.out.println("\n[3] Запускаем бизнес-запросы...");
            new BusinessQueryService().runAll();

            System.out.println("\n" + "=".repeat(60));
            System.out.println("   ✓ Всё выполнено успешно!");
            System.out.println("=".repeat(60));

        } catch (Exception e) {
            System.err.println("\n[ОШИБКА] " + e.getMessage());
            System.err.println("Проверь:");
            System.err.println("  1. Запущен ли PostgreSQL?");
            System.err.println("  2. Правильный ли пароль в application.properties?");
            System.err.println("  3. Выполнен ли SQL-скрипт в DBeaver?");
            e.printStackTrace();
        } finally {
            ConnectionManager.close();
        }
    }
}