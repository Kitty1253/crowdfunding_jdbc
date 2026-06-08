package com.crowdfunding.service;

import com.crowdfunding.dao.*;
import com.crowdfunding.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Демонстрирует полный цикл CRUD для всех таблиц краудфандинговой платформы.
 * Структура каждого блока: CREATE → READ → UPDATE → DELETE
 */
public class CrudDemoService {

    private final AuthorDao authorDao             = new AuthorDao();
    private final SponsorDao sponsorDao           = new SponsorDao();
    private final ProjectDao projectDao           = new ProjectDao();
    private final ProjectStageDao stageDao        = new ProjectStageDao();
    private final LotDao lotDao                   = new LotDao();
    private final ContributionDao contributionDao = new ContributionDao();

    /**
     * Запускает все демонстрации.
     */
    public void runAll() throws Exception {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("   ДЕМОНСТРАЦИЯ CRUD — КРАУДФАНДИНГ");
        System.out.println("=".repeat(60));

        demoAuthors();
        demoSponsors();
        demoProjects();
        demoProjectStages();
        demoLots();
        demoContributions();
    }

    // ================================================================
    //  АВТОРЫ
    // ================================================================

    private void demoAuthors() throws Exception {
        printHeader("АВТОРЫ (crowdfunding.authors)");

        // --- CREATE ---
        System.out.println(">> CREATE: добавляем нового автора");
        Author newAuthor = new Author("Тестовый Автор", "test_author@gmail.com", "+79991112233");
        int newId = authorDao.insert(newAuthor);
        System.out.println("   Создан: " + newAuthor);

        // --- READ ALL ---
        System.out.println("\n>> READ ALL: все авторы");
        List<Author> authors = authorDao.findAll();
        authors.forEach(a -> System.out.println("   " + a));

        // --- READ BY ID ---
        System.out.println("\n>> READ BY ID: автор с id=1");
        Optional<Author> found = authorDao.findById(1);
        found.ifPresentOrElse(
                a -> System.out.println("   Найден: " + a),
                () -> System.out.println("   Не найден!")
        );

        // --- READ BY EMAIL ---
        System.out.println("\n>> READ BY EMAIL: ищем 'annnaCore@gmail.com'");
        Optional<Author> byEmail = authorDao.findByEmail("annnaCore@gmail.com");
        byEmail.ifPresentOrElse(
                a -> System.out.println("   Найден по email: " + a),
                () -> System.out.println("   Не найден!")
        );

        // --- UPDATE ---
        System.out.println("\n>> UPDATE: меняем email тестового автора");
        newAuthor.setEmail("updated_test@gmail.com");
        boolean updated = authorDao.update(newAuthor);
        System.out.println("   Обновление успешно: " + updated);
        authorDao.findById(newId).ifPresent(a -> System.out.println("   После обновления: " + a));

        // --- DELETE ---
        System.out.println("\n>> DELETE: удаляем тестового автора (id=" + newId + ")");
        boolean deleted = authorDao.delete(newId);
        System.out.println("   Удаление успешно: " + deleted);
        System.out.println("   После удаления поиск: " + authorDao.findById(newId));
    }

    // ================================================================
    //  СПОНСОРЫ
    // ================================================================

    private void demoSponsors() throws Exception {
        printHeader("СПОНСОРЫ (crowdfunding.sponsors)");

        // --- CREATE ---
        System.out.println(">> CREATE: добавляем нового спонсора");
        Sponsor newSponsor = new Sponsor("Тестовый Спонсор", "test_sponsor@mail.ru", "+79998887766");
        int newId = sponsorDao.insert(newSponsor);
        System.out.println("   Создан: " + newSponsor);

        // --- READ ALL ---
        System.out.println("\n>> READ ALL: все спонсоры");
        sponsorDao.findAll().forEach(s -> System.out.println("   " + s));

        // --- UPDATE ---
        System.out.println("\n>> UPDATE: меняем телефон спонсора");
        newSponsor.setPhone("+79000000001");
        System.out.println("   Обновление успешно: " + sponsorDao.update(newSponsor));

        // --- DELETE ---
        System.out.println("\n>> DELETE: удаляем тестового спонсора");
        System.out.println("   Удаление успешно: " + sponsorDao.delete(newId));
    }

    // ================================================================
    //  ПРОЕКТЫ
    // ================================================================

    private void demoProjects() throws Exception {
        printHeader("ПРОЕКТЫ (crowdfunding.projects)");

        // --- CREATE ---
        System.out.println(">> CREATE: добавляем тестовый проект для автора id=1");
        Project newProject = new Project(
                1,
                "TestProject JDBC",
                "Тестовый проект созданный через JDBC",
                "test.pptx",
                new BigDecimal("99999.00"),
                LocalDateTime.now(),
                LocalDateTime.now().plusMonths(3)
        );
        int newId = projectDao.insert(newProject);
        System.out.println("   Создан: " + newProject);

        // --- READ ALL ---
        System.out.println("\n>> READ ALL: все проекты");
        projectDao.findAll().forEach(p -> System.out.println("   " + p));

        // --- READ BY AUTHOR ---
        System.out.println("\n>> READ BY AUTHOR ID=1: проекты автора с id=1");
        projectDao.findByAuthorId(1).forEach(p -> System.out.println("   " + p));

        // --- UPDATE ---
        System.out.println("\n>> UPDATE: меняем название тестового проекта");
        newProject.setTitle("TestProject JDBC — UPDATED");
        System.out.println("   Обновление успешно: " + projectDao.update(newProject));
        projectDao.findById(newId).ifPresent(p -> System.out.println("   После обновления: " + p));

        // --- DELETE ---
        System.out.println("\n>> DELETE: удаляем тестовый проект (каскадно удалятся этапы и лоты)");
        System.out.println("   Удаление успешно: " + projectDao.delete(newId));
    }

    // ================================================================
    //  ЭТАПЫ ПРОЕКТОВ
    // ================================================================

    private void demoProjectStages() throws Exception {
        printHeader("ЭТАПЫ ПРОЕКТОВ (crowdfunding.project_stages)");

        // --- READ ALL ---
        System.out.println(">> READ ALL: все этапы");
        stageDao.findAll().forEach(s -> System.out.println("   " + s));

        // --- READ BY PROJECT ---
        System.out.println("\n>> READ BY PROJECT ID=1: этапы проекта id=1");
        stageDao.findByProjectId(1).forEach(s -> System.out.println("   " + s));

        // --- READ BY STATUS ---
        System.out.println("\n>> READ BY STATUS 'Завершена':");
        stageDao.findByStatus("Завершена").forEach(s -> System.out.println("   " + s));

        // --- CREATE ---
        System.out.println("\n>> CREATE: добавляем тестовый этап для проекта id=1");
        ProjectStage newStage = new ProjectStage(
                1,
                "Тестовый этап JDBC",
                LocalDate.now(),
                "В очереди",
                null  // report пока нет
        );
        int newId = stageDao.insert(newStage);
        System.out.println("   Создан: " + newStage);

        // --- UPDATE ---
        System.out.println("\n>> UPDATE: добавляем отчёт к тестовому этапу");
        newStage.setReport("Отчёт добавлен через JDBC");
        newStage.setStatus("Завершена");
        System.out.println("   Обновление успешно: " + stageDao.update(newStage));

        // --- DELETE ---
        System.out.println("\n>> DELETE: удаляем тестовый этап");
        System.out.println("   Удаление успешно: " + stageDao.delete(newId));
    }

    // ================================================================
    //  ЛОТЫ
    // ================================================================

    private void demoLots() throws Exception {
        printHeader("ЛОТЫ (crowdfunding.lots)");

        // --- READ ALL ---
        System.out.println(">> READ ALL: все лоты");
        lotDao.findAll().forEach(l -> System.out.println("   " + l));

        // --- CREATE ---
        System.out.println("\n>> CREATE: добавляем тестовый лот для проекта id=1");
        Lot newLot = new Lot(
                1,
                "Тестовый лот JDBC",
                "Тестовое описание лота",
                "Цифровой",
                new BigDecimal("500.00"),
                10
        );
        int newId = lotDao.insert(newLot);
        System.out.println("   Создан: " + newLot);

        // --- READ BY PROJECT ---
        System.out.println("\n>> READ BY PROJECT ID=1: лоты проекта id=1");
        lotDao.findByProjectId(1).forEach(l -> System.out.println("   " + l));

        // --- UPDATE ---
        System.out.println("\n>> UPDATE: повышаем цену тестового лота на 10%");
        newLot.setPrice(newLot.getPrice().multiply(new BigDecimal("1.10")));
        System.out.println("   Обновление успешно: " + lotDao.update(newLot));
        lotDao.findById(newId).ifPresent(l -> System.out.println("   Новая цена: " + l.getPrice()));

        // --- DELETE ---
        System.out.println("\n>> DELETE: удаляем тестовый лот");
        System.out.println("   Удаление успешно: " + lotDao.delete(newId));
    }

    // ================================================================
    //  ВЗНОСЫ
    // ================================================================

    private void demoContributions() throws Exception {
        printHeader("ВЗНОСЫ (crowdfunding.contributions)");

        // --- READ ALL ---
        System.out.println(">> READ ALL: все взносы");
        contributionDao.findAll().forEach(c -> System.out.println("   " + c));

        // --- READ BY STATUS ---
        System.out.println("\n>> READ BY STATUS 'Оплачено':");
        contributionDao.findByStatus("Оплачено").forEach(c -> System.out.println("   " + c));

        // --- READ BY SPONSOR ---
        System.out.println("\n>> READ BY SPONSOR ID=1: взносы спонсора id=1");
        contributionDao.findBySponsorId(1).forEach(c -> System.out.println("   " + c));

        // --- CREATE ---
        System.out.println("\n>> CREATE: добавляем тестовый взнос (спонсор=1, лот=1)");
        Contribution newC = new Contribution(
                1, 1, new BigDecimal("1500.00"),
                LocalDateTime.now(), "В обработке"
        );
        int newId = contributionDao.insert(newC);
        System.out.println("   Создан: " + newC);

        // --- UPDATE ---
        System.out.println("\n>> UPDATE: меняем статус взноса на 'Оплачено'");
        newC.setPaymentStatus("Оплачено");
        System.out.println("   Обновление успешно: " + contributionDao.update(newC));

        // --- DELETE ---
        System.out.println("\n>> DELETE: удаляем тестовый взнос");
        System.out.println("   Удаление успешно: " + contributionDao.delete(newId));
    }

    // ---- Вспомогательный метод ----
    private void printHeader(String title) {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("  " + title);
        System.out.println("-".repeat(60));
    }
}
