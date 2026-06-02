package com.agency.service;

import com.agency.db.ConnectionManager;

import java.sql.*;

import static com.agency.service.CrudDemoService.truncate;

public class BusinessQueryService {

    // 1. Количество туристов по предстоящим турам
    public void touristsPerTour() throws SQLException {
        System.out.println("=== Количество туристов по предстоящим турам ===");
        String sql = """
                SELECT
                    t.id,
                    t.tour_name,
                    t.difficult,
                    t.start_time::DATE         AS date,
                    tt.max_num_of_tourists     AS max_tourists,
                    COUNT(tk.id_tourist)       AS registered,
                    tt.max_num_of_tourists - COUNT(tk.id_tourist) AS free_slots
                FROM agency.tours t
                JOIN agency.tour_types tt ON t.tour_name = tt.name AND t.difficult = tt.difficult
                LEFT JOIN agency.tickets tk ON tk.id_tour = t.id
                WHERE t.start_time > NOW()
                GROUP BY t.id, t.tour_name, t.difficult, t.start_time, tt.max_num_of_tourists
                ORDER BY t.start_time
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-25s %-5s %-12s %-5s %-10s %-8s%n",
                    "ID", "Тур", "Слож", "Дата", "Макс", "Записано", "Свободно");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-5d %-25s %-5d %-12s %-5d %-10d %-8d%n",
                        rs.getInt("id"),
                        truncate(rs.getString("tour_name"), 24),
                        rs.getShort("difficult"),
                        rs.getDate("date"),
                        rs.getShort("max_tourists"),
                        rs.getInt("registered"),
                        rs.getInt("free_slots"));
            }
            if (!found) System.out.println("Предстоящих туров нет");
        }
        System.out.println();
    }

    // 2. Инспекторы с количеством проведённых туров
    public void inspectorWorkload() throws SQLException {
        System.out.println("=== Нагрузка инспекторов ===");
        String sql = """
                SELECT
                    i.id,
                    i.fcs,
                    i.specialization,
                    i.expiration_date,
                    COUNT(t.id) AS tours_count
                FROM agency.inspectors i
                LEFT JOIN agency.tours t ON t.inspector_id = i.id
                GROUP BY i.id, i.fcs, i.specialization, i.expiration_date
                ORDER BY tours_count DESC
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-30s %-15s %-12s %-6s%n",
                    "ID", "ФИО", "Специализация", "Действует до", "Туров");
            while (rs.next()) {
                System.out.printf("%-5d %-30s %-15s %-12s %-6d%n",
                        rs.getInt("id"),
                        truncate(rs.getString("fcs") != null ? rs.getString("fcs") : "—", 29),
                        truncate(rs.getString("specialization"), 14),
                        rs.getDate("expiration_date") != null ? rs.getDate("expiration_date") : "—",
                        rs.getInt("tours_count"));
            }
        }
        System.out.println();
    }

    // 3. Самые активные туристы (по числу туров)
    public void topTourists() throws SQLException {
        System.out.println("=== Самые активные туристы ===");
        String sql = """
                SELECT
                    t.id,
                    t.secondname || ' ' || t.name AS full_name,
                    COUNT(tk.id_tour)             AS tours_count,
                    MIN(tr.start_time)::DATE      AS first_tour,
                    MAX(tr.start_time)::DATE      AS last_tour
                FROM agency.tourists t
                JOIN agency.tickets tk ON tk.id_tourist = t.id
                JOIN agency.tours tr ON tr.id = tk.id_tour
                GROUP BY t.id, full_name
                HAVING COUNT(tk.id_tour) >= 2
                ORDER BY tours_count DESC
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-30s %-8s %-12s %-12s%n",
                    "ID", "ФИО", "Туров", "Первый", "Последний");
            while (rs.next()) {
                System.out.printf("%-5d %-30s %-8d %-12s %-12s%n",
                        rs.getInt("id"),
                        truncate(rs.getString("full_name"), 29),
                        rs.getInt("tours_count"),
                        rs.getDate("first_tour"),
                        rs.getDate("last_tour"));
            }
        }
        System.out.println();
    }

    // 4. История туров конкретного туриста
    public void touristHistory(int touristId) throws SQLException {
        System.out.println("=== История туров туриста #" + touristId + " ===");
        String sql = """
                SELECT
                    t.secondname || ' ' || t.name AS full_name,
                    tr.id        AS tour_id,
                    tr.tour_name,
                    tr.difficult,
                    tr.start_time::DATE            AS start_date,
                    EXTRACT(EPOCH FROM tt.duration)::BIGINT AS duration_seconds,
                    tt.specialization
                FROM agency.tourists t
                JOIN agency.tickets tk ON tk.id_tourist = t.id
                JOIN agency.tours tr ON tr.id = tk.id_tour
                JOIN agency.tour_types tt ON tr.tour_name = tt.name AND tr.difficult = tt.difficult
                WHERE t.id = ?
                ORDER BY tr.start_time
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, touristId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    if (first) {
                        System.out.println("Турист: " + rs.getString("full_name"));
                        System.out.printf("%-5s %-20s %-5s %-12s %-12s %-15s%n",
                                "ID", "Тур", "Слож", "Дата", "Длитель.", "Специализация");
                        first = false;
                    }
                    System.out.printf("%-5d %-20s %-5d %-12s %-12s %-15s%n",
                            rs.getInt("tour_id"),
                            truncate(rs.getString("tour_name"), 19),
                            rs.getShort("difficult"),
                            rs.getDate("start_date"),
                            truncate(formatDuration(rs.getLong("duration_seconds")), 11),
                            truncate(rs.getString("specialization") != null ? rs.getString("specialization") : "—", 14));
                }
                if (first) System.out.println("Нет данных");
            }
        }
        System.out.println();
    }

    // 5. Снаряжение по турам с состоянием
    public void equipmentPerTour() throws SQLException {
        System.out.println("=== Снаряжение по турам ===");
        String sql = """
                SELECT
                    t.id                          AS tour_id,
                    t.tour_name,
                    t.difficult,
                    e.id                          AS equip_id,
                    e.type,
                    e.damage_procent
                FROM agency.tours t
                JOIN agency.shering_acts sa ON sa.id_tour = t.id
                JOIN agency.equipments e ON e.id = sa.id_equipment
                ORDER BY t.id, e.type
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            int lastTour = -1;
            while (rs.next()) {
                int tid = rs.getInt("tour_id");
                if (tid != lastTour) {
                    System.out.printf("%nТур #%d '%s' (ур.%d):%n",
                            tid,
                            rs.getString("tour_name"),
                            rs.getShort("difficult"));
                    System.out.printf("  %-5s %-25s %-8s%n", "ID", "Тип снаряжения", "Износ %");
                    lastTour = tid;
                }
                System.out.printf("  %-5d %-25s %-8d%n",
                        rs.getInt("equip_id"),
                        truncate(rs.getString("type"), 24),
                        rs.getShort("damage_procent"));
            }
        }
        System.out.println();
    }

    // 7. Недостающие документы для конкретного туриста
    public void touristsWithMissingDocs(int touristId) throws SQLException {
        System.out.println("=== Недостающие документы для туриста #" + touristId + " ===");

        // Сначала проверим, что турист существует
        String checkSql = """
                SELECT secondname || ' ' || name AS full_name
                FROM agency.tourists WHERE id = ?
                """;
        String fullName = null;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, touristId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) fullName = rs.getString("full_name");
            }
        }
        if (fullName == null) {
            System.out.println("Турист с ID=" + touristId + " не найден.");
            System.out.println();
            return;
        }
        System.out.println("Турист: " + fullName);

        String sql = """
                SELECT
                    tr.id                               AS tour_id,
                    tr.tour_name,
                    dt.doc                              AS required_doc
                FROM agency.tickets tk
                JOIN agency.tours tr ON tr.id = tk.id_tour
                JOIN agency.doc_types dt ON dt.tour = tr.tour_name AND dt.difficult = tr.difficult
                WHERE tk.id_tourist = ?
                  AND NOT EXISTS (
                    SELECT 1 FROM agency.doc d
                    WHERE d.id_tourist = tk.id_tourist
                      AND d.doc_type = dt.doc
                      AND (d.expiration_date IS NULL OR d.expiration_date >= CURRENT_DATE)
                )
                ORDER BY tr.id, dt.doc
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, touristId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                while (rs.next()) {
                    if (!found) {
                        System.out.printf("%-5s %-25s %-35s%n",
                                "T_ID", "Тур", "Отсутствующий документ");
                        found = true;
                    }
                    System.out.printf("%-5d %-25s %-35s%n",
                            rs.getInt("tour_id"),
                            truncate(rs.getString("tour_name"), 24),
                            truncate(rs.getString("required_doc"), 34));
                }
                if (!found) System.out.println("Все необходимые документы в наличии и действительны.");
            }
        }
        System.out.println();
    }

    // 8. Инспекторы с истекающим сроком (в ближайшие 6 месяцев)
    public void expiringSoonInspectors() throws SQLException {
        System.out.println("=== Инспекторы с истекающим удостоверением (6 мес.) ===");
        String sql = """
                SELECT
                    id,
                    fcs,
                    specialization,
                    expiration_date,
                    (expiration_date - CURRENT_DATE) AS days_left
                FROM agency.inspectors
                WHERE expiration_date BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '6 months'
                ORDER BY expiration_date
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-30s %-15s %-12s %-10s%n",
                    "ID", "ФИО", "Специализация", "Действует до", "Дней осталось");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-5d %-30s %-15s %-12s %-10d%n",
                        rs.getInt("id"),
                        truncate(rs.getString("fcs") != null ? rs.getString("fcs") : "—", 29),
                        truncate(rs.getString("specialization"), 14),
                        rs.getDate("expiration_date"),
                        rs.getInt("days_left"));
            }
            if (!found) System.out.println("Таких инспекторов нет");
        }
        System.out.println();
    }

    // 9. Популярность типов туров по числу участников
    public void tourTypePopularity() throws SQLException {
        System.out.println("=== Популярность типов туров ===");
        String sql = """
                SELECT
                    tt.name,
                    tt.difficult,
                    tt.specialization,
                    COUNT(DISTINCT t.id)          AS tours_held,
                    COUNT(tk.id_tourist)          AS total_tourists,
                    tt.max_num_of_tourists        AS capacity
                FROM agency.tour_types tt
                LEFT JOIN agency.tours t ON t.tour_name = tt.name AND t.difficult = tt.difficult
                LEFT JOIN agency.tickets tk ON tk.id_tour = t.id
                GROUP BY tt.name, tt.difficult, tt.specialization, tt.max_num_of_tourists
                ORDER BY total_tourists DESC, tours_held DESC
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-20s %-5s %-15s %-8s %-10s %-8s%n",
                    "Тип тура", "Слож", "Специализация", "Туров", "Туристов", "Лимит");
            while (rs.next()) {
                System.out.printf("%-20s %-5d %-15s %-8d %-10d %-8s%n",
                        truncate(rs.getString("name"), 19),
                        rs.getShort("difficult"),
                        truncate(rs.getString("specialization") != null ? rs.getString("specialization") : "—", 14),
                        rs.getInt("tours_held"),
                        rs.getInt("total_tourists"),
                        rs.getShort("capacity") > 0 ? rs.getShort("capacity") : "—");
            }
        }
        System.out.println();
    }

    // 10. Снаряжение с высоким износом (>= 80%), закреплённое за активными турами
    public void damagedEquipmentInActiveTours() throws SQLException {
        System.out.println("=== Повреждённое снаряжение в активных турах ===");
        String sql = """
                SELECT
                    e.id,
                    e.type,
                    e.damage_procent,
                    t.id              AS tour_id,
                    t.tour_name,
                    t.start_time::DATE AS start_date
                FROM agency.equipments e
                JOIN agency.shering_acts sa ON sa.id_equipment = e.id
                JOIN agency.tours t ON t.id = sa.id_tour
                WHERE e.damage_procent <= 80
                ORDER BY e.damage_procent, t.start_time
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-25s %-8s %-5s %-20s %-12s%n",
                    "E_ID", "Снаряжение", "Износ %", "T_ID", "Тур", "Дата");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-5d %-25s %-8d %-5d %-20s %-12s%n",
                        rs.getInt("id"),
                        truncate(rs.getString("type"), 24),
                        rs.getShort("damage_procent"),
                        rs.getInt("tour_id"),
                        truncate(rs.getString("tour_name"), 19),
                        rs.getDate("start_date"));
            }
            if (!found) System.out.println("Повреждённого снаряжения нет");
        }
        System.out.println();
    }

    // 11. Поиск туристов по имени и фамилии
    public void findTouristsByNameAndSurname(String name, String secondname) throws SQLException {
        System.out.printf("=== Поиск туристов: имя='%s', фамилия='%s' ===%n", name, secondname);
        String sql = """
                SELECT
                    t.id,
                    t.secondname,
                    t.name,
                    t.patronymic,
                    t.size,
                    COUNT(tk.id_tour) AS tours_count
                FROM agency.tourists t
                LEFT JOIN agency.tickets tk ON tk.id_tourist = t.id
                WHERE LOWER(t.name) = LOWER(?)
                  AND LOWER(t.secondname) = LOWER(?)
                GROUP BY t.id, t.secondname, t.name, t.patronymic, t.size
                ORDER BY t.id
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, secondname);
            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                while (rs.next()) {
                    if (!found) {
                        System.out.printf("%-5s %-35s %-6s %-8s%n",
                                "ID", "ФИО", "Размер", "Туров");
                        found = true;
                    }
                    String patronymic = rs.getString("patronymic");
                    String fullName = rs.getString("secondname") + " " + rs.getString("name")
                            + (patronymic != null ? " " + patronymic : "");
                    short size = rs.getShort("size");
                    System.out.printf("%-5d %-35s %-6s %-8d%n",
                            rs.getInt("id"),
                            truncate(fullName, 34),
                            rs.wasNull() ? "—" : String.valueOf(size),
                            rs.getInt("tours_count"));
                }
                if (!found) System.out.println("Туристов с таким именем и фамилией не найдено.");
            }
        }
        System.out.println();
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }

    /** Конвертирует секунды в читаемый формат: «7 дн.» или «1 дн. 06:00» */
    static String formatDuration(long seconds) {
        if (seconds <= 0) return "—";
        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        if (hours == 0 && minutes == 0) return days + " дн.";
        return String.format("%d дн. %02d:%02d", days, hours, minutes);
    }
}
