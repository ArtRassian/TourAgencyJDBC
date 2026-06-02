package com.agency.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.stream.Collectors;

/**
 * Инициализация схемы agency и заполнение тестовыми данными.
 */
public class SchemaInitializer {

    private static final Logger log = LoggerFactory.getLogger(SchemaInitializer.class);

    public static void initialize() throws SQLException {
        log.info("Инициализация схемы agency...");
        executeSqlFile("schema.sql");
        seedTestData();
        log.info("Схема agency создана и заполнена тестовыми данными");
    }

    private static void executeSqlFile(String fileName) throws SQLException {
        String sql;
        try (InputStream is = SchemaInitializer.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) throw new RuntimeException("SQL-файл не найден: " + fileName);
            sql = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            throw new RuntimeException("Ошибка чтения SQL-файла: " + fileName, e);
        }
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            log.info("Выполнен SQL-файл: {}", fileName);
        }
    }

    private static void seedTestData() throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                seedTourTypes(conn);
                seedTourists(conn);
                seedEquipments(conn);
                seedInspectors(conn);
                seedTours(conn);
                seedTickets(conn);
                seedSheringActs(conn);
                seedDocTypes(conn);
                seedDocs(conn);
                conn.commit();
                log.info("Тестовые данные загружены");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static void seedTourTypes(Connection conn) throws SQLException {
        String sql = """
                INSERT INTO agency.tour_types
                    (name, difficult, equipment_type, specialization, duration, max_num_of_tourists)
                VALUES (?, ?, ?, ?, ?::INTERVAL, ?)
                """;
        Object[][] types = {
                {"Пеший поход по Крыму",         2, "Рюкзак туристический", "Пешие походы",    "7 days",  15},
                {"Горный треккинг в Альпах",      4, "Треккинговые палки",   "Горные походы",   "14 days", 8},
                {"Велосипедный тур по Италии",    3, "Шлем велосипедный",    "Велотуризм",      "10 days", 12},
                {"Рафтинг по рекам Алтая",        5, "Рафт 6‑местный",       "Водный туризм",   "5 days",  6},
                {"Сафари в Кении",                1, "Джип экспедиционный",  "Экзотические туры","12 days", 20},
                {"Лыжный поход в Хибинах",        4, "Лыжи горные",          "Зимний туризм",   "8 days",  10},
                {"Дайвинг на Мальдивах",          3, "Акваланг",             "Подводный туризм","6 days",  8},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] t : types) {
                ps.setString(1, (String) t[0]);
                ps.setShort(2, ((Integer) t[1]).shortValue());
                ps.setString(3, (String) t[2]);
                ps.setString(4, (String) t[3]);
                ps.setString(5, (String) t[4]);
                ps.setShort(6, ((Integer) t[5]).shortValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedTourists(Connection conn) throws SQLException {
        String sql = "INSERT INTO agency.tourists (name, secondname, patronymic, size) VALUES (?, ?, ?, ?)";
        Object[][] tourists = {
                {"Иван",    "Петров",     "Сергеевич",    175},
                {"Мария",   "Сидорова",   "Александровна", 162},
                {"Алексей", "Кузнецов",   null,            180},
                {"Елена",   "Иванова",    "Дмитриевна",    168},
                {"Дмитрий", "Смирнов",    "Викторович",    178},
                {"Ольга",   "Николаева",  "Павловна",      165},
                {"Андрей",  "Васильев",   "Игоревич",      182},
                {"Наталья", "Федорова",   "Романовна",     160},
                {"Михаил",  "Морозов",    "Олегович",      176},
                {"Анна",    "Волкова",    "Геннадьевна",   163},
                {"Сергей",  "Борисов",    "Анатольевич",   179},
                {"Татьяна", "Григорьева", "Юрьевна",       167},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] t : tourists) {
                ps.setString(1, (String) t[0]);
                ps.setString(2, (String) t[1]);
                ps.setString(3, (String) t[2]);
                if (t[3] == null) ps.setNull(4, Types.SMALLINT);
                else ps.setShort(4, ((Integer) t[3]).shortValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedEquipments(Connection conn) throws SQLException {
        String sql = "INSERT INTO agency.equipments (type, size, damage_procent) VALUES (?, ?, ?)";
        Object[][] equip = {
                {"Рюкзак туристический",          80,  20},
                {"Палатка 4‑местная",              4,   10},
                {"Спальный мешок",                 190, 5},
                {"Термос 1 л",                     1,   0},
                {"Фонарик налобный",               1,   30},
                {"Компас",                         1,   0},
                {"Треккинговые палки",              140, 15},
                {"Горелка газовая",                1,   25},
                {"Кастрюля походная",              3,   5},
                {"Нож туристический",              1,   40},
                {"Коврик туристический",           180, 10},
                {"Тент от дождя",                  3,   0},
                {"Лыжи горные",                    170, 35},
                {"Термобелье",                     1,   10},
                {"Шлем велосипедный",              1,   0},
                {"Акваланг",                       1,   20},
                {"Маска для дайвинга",             1,   5},
                {"Рафт 6‑местный",                 6,   15},
                {"Спасательный жилет",             1,   8},
                {"Джип экспедиционный",            8,   45},
                {"Фотоаппарат профессиональный",   1,   0},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] e : equip) {
                ps.setString(1, (String) e[0]);
                ps.setShort(2, ((Integer) e[1]).shortValue());
                ps.setShort(3, ((Integer) e[2]).shortValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedInspectors(Connection conn) throws SQLException {
        String sql = "INSERT INTO agency.inspectors (specialization, expiration_date, fcs) VALUES (?, ?, ?)";
        Object[][] inspectors = {
                {"Горные походы",    "2025-12-31", "Иванов И.И."},
                {"Водный туризм",    "2026-06-15", "Петрова А.С."},
                {"Пешие походы",     "2025-09-20", "Сидоров В.П."},
                {"Зимний туризм",    "2026-03-10", "Николаев Д.М."},
                {"Экзотические туры","2025-11-25", "Федорова Е.Р."},
                {"Велотуризм",       "2026-08-05", "Козлов А.В."},
                {"Подводный туризм", "2026-04-18", "Морозова Т.Г."},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] i : inspectors) {
                ps.setString(1, (String) i[0]);
                ps.setDate(2, Date.valueOf((String) i[1]));
                ps.setString(3, (String) i[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedTours(Connection conn) throws SQLException {
        String sql = """
                INSERT INTO agency.tours (inspector_id, tour_name, difficult, start_time)
                VALUES (?, ?, ?, ?::TIMESTAMP)
                """;
        Object[][] tours = {
                {1, "Горный треккинг в Альпах",   4, "2025-07-15 08:00:00"},  // прошёл
                {2, "Рафтинг по рекам Алтая",     5, "2025-08-01 07:00:00"},  // прошёл
                {3, "Пеший поход по Крыму",        2, "2025-06-20 09:00:00"},  // прошёл
                {4, "Лыжный поход в Хибинах",      4, "2025-12-10 10:00:00"},  // прошёл
                {5, "Сафари в Кении",              1, "2026-07-05 06:00:00"},  // будущий
                {6, "Велосипедный тур по Италии",  3, "2026-08-12 08:30:00"},  // будущий
                {7, "Дайвинг на Мальдивах",        3, "2026-09-20 07:30:00"},  // будущий
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] t : tours) {
                ps.setInt(1, (Integer) t[0]);
                ps.setString(2, (String) t[1]);
                ps.setShort(3, ((Integer) t[2]).shortValue());
                ps.setString(4, (String) t[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedTickets(Connection conn) throws SQLException {
        String sql = "INSERT INTO agency.tickets (id_tourist, id_tour) VALUES (?, ?)";
        int[][] tickets = {
                {1, 1}, {2, 1}, {3, 1},
                {4, 2}, {5, 2},
                {6, 3}, {7, 3},
                {8, 4}, {9, 4},
                {10, 5},
                {11, 6},
                {12, 7},
                {1, 3}, {2, 5}, {3, 7},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int[] t : tickets) {
                ps.setInt(1, t[0]);
                ps.setInt(2, t[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedSheringActs(Connection conn) throws SQLException {
        String sql = "INSERT INTO agency.shering_acts (id_tour, id_equipment) VALUES (?, ?)";
        int[][] acts = {
                {1, 1}, {1, 2}, {1, 3}, {1, 5}, {1, 7},
                {2, 4}, {2, 8}, {2, 9}, {2, 10}, {2, 11},
                {3, 1}, {3, 2}, {3, 3}, {3, 6}, {3, 12},
                {4, 1}, {4, 3}, {4, 7}, {4, 8}, {4, 11},
                {5, 4}, {5, 6}, {5, 9}, {5, 10}, {5, 12},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int[] a : acts) {
                ps.setInt(1, a[0]);
                ps.setInt(2, a[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedDocTypes(Connection conn) throws SQLException {
        String sql = "INSERT INTO agency.doc_types (tour, doc, difficult) VALUES (?, ?, ?)";
        Object[][] docTypes = {
                {"Пеший поход по Крыму",      "Медицинская справка",                        2},
                {"Пеший поход по Крыму",      "Паспорт",                                    2},
                {"Горный треккинг в Альпах",  "Медицинская страховка",                      4},
                {"Горный треккинг в Альпах",  "Разрешение на восхождение",                  4},
                {"Рафтинг по рекам Алтая",    "Сертификат о прохождении курса по рафтингу", 5},
                {"Рафтинг по рекам Алтая",    "Паспорт",                                    5},
                {"Сафари в Кении",            "Виза",                                       1},
                {"Сафари в Кении",            "Прививочный сертификат",                     1},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] d : docTypes) {
                ps.setString(1, (String) d[0]);
                ps.setString(2, (String) d[1]);
                ps.setShort(3, ((Integer) d[2]).shortValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedDocs(Connection conn) throws SQLException {
        String sql = "INSERT INTO agency.doc (doc_type, num, id_tourist, expiration_date) VALUES (?, ?, ?, ?)";
        Object[][] docs = {
                {"Медицинская справка",                        1001, 1, "2025-01-15"},
                {"Паспорт",                                    2001, 1, "2030-05-20"},
                {"Медицинская страховка",                      3001, 2, "2024-12-31"},
                {"Разрешение на восхождение",                  4001, 2, "2024-08-15"},
                {"Сертификат о прохождении курса по рафтингу", 5001, 4, "2026-06-30"},
                {"Паспорт",                                    2002, 4, "2029-03-12"},
                {"Виза",                                       6001, 6, "2024-11-10"},
                {"Прививочный сертификат",                     7001, 6, "2027-02-28"},
                {"Медицинская справка",                        1002, 8, "2025-03-20"},
                {"Паспорт",                                    2003, 8, "2031-07-05"},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] d : docs) {
                ps.setString(1, (String) d[0]);
                ps.setLong(2, ((Integer) d[1]).longValue());
                ps.setInt(3, (Integer) d[2]);
                ps.setDate(4, Date.valueOf((String) d[3]));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
