package com.agency.service;

import com.agency.dao.*;
import com.agency.model.*;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class CrudDemoService {

    private final TouristDao touristDao     = new TouristDao();
    private final TourTypeDao tourTypeDao   = new TourTypeDao();
    private final EquipmentDao equipmentDao = new EquipmentDao();
    private final InspectorDao inspectorDao = new InspectorDao();
    private final TourDao tourDao           = new TourDao();
    private final DocDao docDao             = new DocDao();

    // ── CREATE ────────────────────────────────────────────────────────────────

    public void demoCreate() throws SQLException {
        System.out.println("=== CREATE — Создание записей ===");

        // Создаём туриста
        Tourist t = new Tourist("Тест", "Тестов", "Тестович", (short) 42);
        int tid = touristDao.insert(t);
        System.out.printf("Создан турист: id=%d, %s%n", tid, t.getFullName());

        // Создаём тип тура
        TourType tt = new TourType("Тестовый тур", (short) 2, "Базовое",
                "Общий", Duration.ofHours(3), (short) 5);
        tourTypeDao.insert(tt);
        System.out.printf("Создан тип тура: '%s' сложность=%d%n", tt.getName(), tt.getDifficult());

        // Создаём инспектора
        Inspector insp = new Inspector("Общий", LocalDate.of(2028, 1, 1), "Демо Иван Иванович");
        int iid = inspectorDao.insert(insp);
        System.out.printf("Создан инспектор: id=%d, %s%n", iid, insp.getFcs());

        // Создаём тур на основе нового типа
        Tour tour = new Tour(iid, "Тестовый тур", (short) 2,
                LocalDateTime.of(2026, 11, 1, 9, 0));
        int tourid = tourDao.insert(tour);
        System.out.printf("Создан тур: id=%d, '%s', сложность=%d%n",
                tourid, tour.getTourName(), tour.getDifficult());

        System.out.println();
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    public void demoRead() throws SQLException {
        System.out.println("=== READ — Чтение данных ===");

        System.out.println("Все туристы:");
        System.out.printf("%-5s %-35s %-6s%n", "ID", "ФИО", "Размер");
        for (Tourist t : touristDao.findAll()) {
            System.out.printf("%-5d %-35s %-6s%n",
                    t.getId(), truncate(t.getFullName(), 34),
                    t.getSize() != null ? t.getSize() : "—");
        }

        System.out.println("\nВсе типы туров:");
        System.out.printf("%-20s %-5s %-20s %-12s %-10s%n",
                "Название", "Слож", "Специализация", "Длительность", "Макс.тур");
        for (TourType tt : tourTypeDao.findAll()) {
            System.out.printf("%-20s %-5d %-20s %-12s %-10s%n",
                    truncate(tt.getName(), 19),
                    tt.getDifficult(),
                    truncate(tt.getSpecialization() != null ? tt.getSpecialization() : "—", 19),
                    truncate(tt.getDurationFormatted(), 11),
                    tt.getMaxNumOfTourists() != null ? tt.getMaxNumOfTourists() : "—");
        }

        System.out.println("\nВсе инспекторы:");
        System.out.printf("%-5s %-30s %-20s %-12s%n", "ID", "ФИО", "Специализация", "Действует до");
        for (Inspector i : inspectorDao.findAll()) {
            System.out.printf("%-5d %-30s %-20s %-12s%n",
                    i.getId(),
                    truncate(i.getFcs() != null ? i.getFcs() : "—", 29),
                    truncate(i.getSpecialization(), 19),
                    i.getExpirationDate() != null ? i.getExpirationDate() : "—");
        }

        System.out.println("\nПоиск туриста по id=1:");
        touristDao.findById(1).ifPresentOrElse(
                t -> System.out.println(t),
                () -> System.out.println("Не найден"));

        System.out.println("\nДокументы туриста id=1:");
        List<Doc> docs = docDao.findByTourist(1);
        if (docs.isEmpty()) {
            System.out.println("Нет документов");
        } else {
            System.out.printf("%-25s %-10s %-12s%n", "Тип", "Номер", "Действует до");
            for (Doc d : docs) {
                System.out.printf("%-25s %-10d %-12s%n",
                        d.getDocType(), d.getNum(),
                        d.getExpirationDate() != null ? d.getExpirationDate() : "—");
            }
        }

        System.out.println();
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    public void demoUpdate() throws SQLException {
        System.out.println("=== UPDATE — Обновление данных ===");

        touristDao.findById(1).ifPresent(t -> {
            String old = t.getSecondname();
            t.setSecondname("Иванов-Обновлённый");
            try {
                boolean ok = touristDao.update(t);
                System.out.printf("Обновлена фамилия туриста id=1: '%s' → '%s' (успех=%b)%n",
                        old, t.getSecondname(), ok);
                // откатываем обратно
                t.setSecondname(old);
                touristDao.update(t);
            } catch (SQLException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        });

        tourTypeDao.findByKey("Горный поход", (short) 1).ifPresent(tt -> {
            Short oldMax = tt.getMaxNumOfTourists();
            tt.setMaxNumOfTourists((short) 10);
            try {
                boolean ok = tourTypeDao.update(tt);
                System.out.printf("Обновлён лимит тура 'Горный поход' ур.1: %s → %d (успех=%b)%n",
                        oldMax, tt.getMaxNumOfTourists(), ok);
                tt.setMaxNumOfTourists(oldMax);
                tourTypeDao.update(tt);
            } catch (SQLException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        });

        equipmentDao.findById(1).ifPresent(eq -> {
            Short old = eq.getDamageProcent();
            eq.setDamageProcent((short) 55);
            try {
                boolean ok = equipmentDao.update(eq);
                System.out.printf("Обновлён износ снаряжения id=1: %s%% → %d%% (успех=%b)%n",
                        old, eq.getDamageProcent(), ok);
                eq.setDamageProcent(old);
                equipmentDao.update(eq);
            } catch (SQLException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        });

        System.out.println();
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    public void demoDelete() throws SQLException {
        System.out.println("=== DELETE — Удаление данных ===");

        Tourist temp = new Tourist("Удали", "Меня", null, null);
        int tempId = touristDao.insert(temp);
        System.out.printf("Создан временный турист id=%d%n", tempId);

        boolean deleted = touristDao.delete(tempId);
        System.out.printf("Удалён турист id=%d (успех=%b)%n", tempId, deleted);

        boolean notFound = touristDao.delete(99999);
        System.out.printf("Удаление несуществующего id=99999 (успех=%b)%n", notFound);

        System.out.println();
    }

    // ── BATCH INSERT ──────────────────────────────────────────────────────────

    public void demoBatchInsert() throws SQLException {
        System.out.println("=== BATCH INSERT — Массовая вставка снаряжения ===");

        List<Equipment> batch = new java.util.ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            batch.add(new Equipment("Тестовый предмет #" + i, null, (short) 100));
        }

        long start = System.nanoTime();
        int count = equipmentDao.batchInsert(batch);
        long elapsed = (System.nanoTime() - start) / 1_000_000;

        System.out.printf("Вставлено %d единиц снаряжения за %d мс (batch)%n", count, elapsed);

        // Удаляем вставленное (они в конце таблицы)
        System.out.println("Очистка тестового снаряжения...");
        for (Equipment e : equipmentDao.findAll()) {
            if (e.getType().startsWith("Тестовый предмет")) {
                equipmentDao.delete(e.getId());
            }
        }
        System.out.println("Тестовое снаряжение удалено.");

        System.out.println();
    }

    // ── TRANSACTION ───────────────────────────────────────────────────────────

    public void demoTransaction() throws SQLException {
        System.out.println("=== TRANSACTION — Регистрация туриста на тур ===");

        // Тур 1 — «Горный поход» ур.1, лимит 12
        System.out.println("Попытка зарегистрировать туриста id=10 на тур id=1...");
        try {
            tourDao.registerTourist(10, 1);
            System.out.println("Регистрация успешна!");

            System.out.println("Повторная регистрация (дубликат PK)...");
            try {
                tourDao.registerTourist(10, 1);
            } catch (SQLException e) {
                System.out.printf("Ожидаемая ошибка дубликата: %s%n", e.getMessage());
            }

            // откатываем для чистоты демо
            try (var conn = com.agency.db.ConnectionManager.getConnection();
                 var ps = conn.prepareStatement(
                         "DELETE FROM agency.tickets WHERE id_tourist=10 AND id_tour=1")) {
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.printf("Ошибка регистрации: %s%n", e.getMessage());
        }

        System.out.println();
    }

    // ── утилита ───────────────────────────────────────────────────────────────

    public static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
