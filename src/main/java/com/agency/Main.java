package com.agency;

import com.agency.dao.TourDao;
import com.agency.db.ConnectionManager;
import com.agency.db.SchemaInitializer;
import com.agency.service.BusinessQueryService;
import com.agency.service.CrudDemoService;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    private static final CrudDemoService    crudDemo = new CrudDemoService();
    private static final BusinessQueryService bizQuery = new BusinessQueryService();
    private static final TourDao             tourDao  = new TourDao();

    public static void main(String[] args) {
        System.out.println("=== JDBC Agency Demo (Java 21 · PostgreSQL · HikariCP) ===\n");

        try {
            SchemaInitializer.initialize();
            System.out.println("БД готова.\n");
        } catch (SQLException e) {
            System.err.println("Ошибка инициализации: " + e.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.print("""
                    [1] CRUD  [2] Запросы  [3] Всё  [0] Выход
                    > """);

            try {
                switch (scanner.nextLine().trim()) {
                    case "1" -> runCrudMenu(scanner);
                    case "2" -> runBusinessMenu(scanner);
                    case "3" -> runAllDemo(scanner);
                    case "0" -> running = false;
                    default  -> System.out.println("Неверный выбор.");
                }
            } catch (SQLException e) {
                System.err.println("Ошибка SQL: " + e.getMessage());
            }
        }

        System.out.println("До свидания!");
        ConnectionManager.close();
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    private static void runCrudMenu(Scanner scanner) throws SQLException {
        while (true) {
            System.out.print("""
                    [1] Create  [2] Read  [3] Update  [4] Delete
                    [5] Batch   [6] Транзакция  [7] Создать билет  [8] Всё  [0] Назад
                    > """);

            switch (scanner.nextLine().trim()) {
                case "1" -> crudDemo.demoCreate();
                case "2" -> crudDemo.demoRead();
                case "3" -> crudDemo.demoUpdate();
                case "4" -> crudDemo.demoDelete();
                case "5" -> crudDemo.demoBatchInsert();
                case "6" -> crudDemo.demoTransaction();
                case "7" -> registerTicket(scanner);
                case "8" -> runAllCrud(scanner);
                case "0" -> { return; }
                default  -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void runAllCrud(Scanner scanner) throws SQLException {
        crudDemo.demoCreate();
        crudDemo.demoRead();
        crudDemo.demoUpdate();
        crudDemo.demoDelete();
        crudDemo.demoBatchInsert();
        crudDemo.demoTransaction();
    }

    /** Создание билета: турист → тур с вводом ID пользователем */
    private static void registerTicket(Scanner scanner) throws SQLException {
        System.out.print("Введите ID туриста: ");
        String tInput = scanner.nextLine().trim();
        System.out.print("Введите ID тура: ");
        String trInput = scanner.nextLine().trim();

        int touristId, tourId;
        try {
            touristId = Integer.parseInt(tInput);
            tourId    = Integer.parseInt(trInput);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите целое число.");
            return;
        }

        try {
            tourDao.registerTourist(touristId, tourId);
            System.out.printf("Билет создан: турист #%d → тур #%d%n", touristId, tourId);
        } catch (SQLException e) {
            System.out.println("Не удалось создать билет: " + e.getMessage());
        }
        System.out.println();
    }

    // ── Бизнес-запросы ────────────────────────────────────────────────────────

    private static void runBusinessMenu(Scanner scanner) throws SQLException {
        while (true) {
            System.out.print("""
                    [1]  Туристы по предст. турам    [2]  Нагрузка инспекторов
                    [3]  Топ туристов                [4]  История туриста
                    [5]  Снаряжение по турам         [6]  Недост. документы (по ID)
                    [7]  Истекающие лицензии         [8]  Популярность типов
                    [9]  Повреждённое снаряжение     [10] Поиск по имени и фамилии
                    [11] Всё                         [0]  Назад
                    > """);

            switch (scanner.nextLine().trim()) {
                case "1"  -> bizQuery.touristsPerTour();
                case "2"  -> bizQuery.inspectorWorkload();
                case "3"  -> bizQuery.topTourists();
                case "4"  -> {
                    System.out.print("ID туриста [1]: ");
                    String v = scanner.nextLine().trim();
                    bizQuery.touristHistory(v.isEmpty() ? 1 : Integer.parseInt(v));
                }
                case "5"  -> bizQuery.equipmentPerTour();
                case "6"  -> {
                    System.out.print("ID туриста: ");
                    String v = scanner.nextLine().trim();
                    try {
                        bizQuery.touristsWithMissingDocs(Integer.parseInt(v));
                    } catch (NumberFormatException e) {
                        System.out.println("Ошибка: введите целое число.");
                    }
                }
                case "7"  -> bizQuery.expiringSoonInspectors();
                case "8"  -> bizQuery.tourTypePopularity();
                case "9"  -> bizQuery.damagedEquipmentInActiveTours();
                case "10" -> {
                    System.out.print("Имя туриста: ");
                    String name = scanner.nextLine().trim();
                    System.out.print("Фамилия туриста: ");
                    String surname = scanner.nextLine().trim();
                    bizQuery.findTouristsByNameAndSurname(name, surname);
                }
                case "11" -> runAllBusinessQueries(scanner);
                case "0"  -> { return; }
                default   -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void runAllBusinessQueries(Scanner scanner) throws SQLException {
        bizQuery.touristsPerTour();
        bizQuery.inspectorWorkload();
        bizQuery.topTourists();
        bizQuery.touristHistory(1);
        bizQuery.equipmentPerTour();
        bizQuery.touristsWithMissingDocs(1);
        bizQuery.expiringSoonInspectors();
        bizQuery.tourTypePopularity();
        bizQuery.damagedEquipmentInActiveTours();
        bizQuery.findTouristsByNameAndSurname("Иван", "Петров");
    }

    // ── Запустить всё ─────────────────────────────────────────────────────────

    private static void runAllDemo(Scanner scanner) throws SQLException {
        System.out.println("\n--- CRUD ---");
        runAllCrud(scanner);
        System.out.println("\n--- Бизнес-запросы ---");
        runAllBusinessQueries(scanner);
        System.out.println("\nГотово.");
    }
}
