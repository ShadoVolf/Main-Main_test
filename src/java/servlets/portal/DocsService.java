package servlets.portal;

import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static servlets.portal.PortalUtil.closeQuietly;
import static servlets.portal.PortalUtil.safeInt;
import static servlets.portal.PortalUtil.safeStr;
import static servlets.portal.PortalUtil.strOrEmpty;
import static servlets.portal.PortalUtil.tableExists;
import static servlets.portal.PortalUtil.truncate;

/**
 * Модуль документации портала (порт DashBoard_New/Documentation).
 *
 * Схема таблиц повторяет Documentation/db.py (documentation + documentation_image),
 * но с другим тегом: колонка Tag отличает статьи портала ('portal') от
 * документации DashBoard_New ('dashboard') — обе доступны для чтения.
 */
public final class DocsService {

    public static final String TAG_PORTAL = "portal";
    public static final String TAG_DASHBOARD = "dashboard";

    // ------------------------------------------------------------------
    // Таблицы
    // ------------------------------------------------------------------
    public static void ensureTables(Connection conn) throws SQLException {
        Statement st = conn.createStatement();
        try {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS `documentation` ("
                    + "`ID` INT UNSIGNED NOT NULL AUTO_INCREMENT,"
                    + "`Tag` VARCHAR(50) NOT NULL DEFAULT 'portal',"
                    + "`Section` VARCHAR(100) NOT NULL DEFAULT 'Общее',"
                    + "`Title` VARCHAR(255) NOT NULL,"
                    + "`Slug` VARCHAR(150) NOT NULL,"
                    + "`Content` MEDIUMTEXT,"
                    + "`SortOrder` INT NOT NULL DEFAULT 0,"
                    + "`CreatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "`UpdatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                    + "`CreatedBy` VARCHAR(255),"
                    + "`UpdatedBy` VARCHAR(255),"
                    + "PRIMARY KEY (`ID`),"
                    + "UNIQUE KEY `uq_doc_slug` (`Slug`),"
                    + "KEY `idx_doc_section` (`Section`),"
                    + "KEY `idx_doc_tag` (`Tag`),"
                    + "KEY `idx_doc_order` (`SortOrder`)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS `documentation_image` ("
                    + "`ID` INT UNSIGNED NOT NULL AUTO_INCREMENT,"
                    + "`DocID` INT UNSIGNED NOT NULL,"
                    + "`Placeholder` VARCHAR(100) NOT NULL,"
                    + "`MimeType` VARCHAR(50) DEFAULT 'image/png',"
                    + "`Data` LONGBLOB NOT NULL,"
                    + "`Caption` VARCHAR(255),"
                    + "`CreatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "PRIMARY KEY (`ID`),"
                    + "UNIQUE KEY `uq_doc_img` (`DocID`, `Placeholder`)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            // Для таблицы, созданной ранее без Tag (совместимость со старым порталом)
            try {
                st.executeUpdate("ALTER TABLE `documentation` ADD COLUMN `Tag` VARCHAR(50) NOT NULL DEFAULT 'portal'");
            } catch (SQLException ignoreDup) {
                // колонка уже существует
            }
        } finally {
            closeQuietly(st, conn);
        }
    }

    // ------------------------------------------------------------------
    // Нормализация slug (чистая функция — тесты)
    // ------------------------------------------------------------------
    public static String normalizeSlug(String raw) {
        String s = raw == null ? "" : raw.trim().toLowerCase();
        StringBuilder sb = new StringBuilder();
        boolean lastDash = true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9');
            if (ok) {
                sb.append(c);
                lastDash = false;
            } else {
                if (!lastDash) {
                    sb.append('-');
                    lastDash = true;
                }
            }
        }
        String out = sb.toString();
        while (out.endsWith("-")) {
            out = out.substring(0, out.length() - 1);
        }
        if (out.length() == 0) {
            out = "doc-" + System.currentTimeMillis();
        }
        return out.length() > 150 ? out.substring(0, 150) : out;
    }

    // ------------------------------------------------------------------
    // CRUD
    // ------------------------------------------------------------------
    public static List<Map<String, Object>> listDocs(Connection conn, String tag, String search, int limit) throws SQLException {
        ensureTables(conn);
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        StringBuilder sql = new StringBuilder(
                "SELECT ID, Tag, Section, Title, Slug, SortOrder, CreatedAt, UpdatedAt, CreatedBy, UpdatedBy FROM documentation WHERE 1=1");
        List<Object> params = new ArrayList<Object>();
        if (tag != null && tag.trim().length() > 0 && !"all".equalsIgnoreCase(tag)) {
            sql.append(" AND Tag = ?");
            params.add(tag.trim());
        }
        if (search != null && search.trim().length() > 0) {
            sql.append(" AND (Title LIKE ? OR Content LIKE ? OR Section LIKE ?)");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY Section, SortOrder, Title LIMIT ?");
        params.add(Integer.valueOf(Math.max(1, Math.min(500, limit))));
        PreparedStatement pst = conn.prepareStatement(sql.toString());
        ResultSet rs = null;
        try {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer) {
                    pst.setInt(i + 1, ((Integer) p).intValue());
                } else {
                    pst.setString(i + 1, String.valueOf(p));
                }
            }
            rs = pst.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<String, Object>();
                row.put("id", Integer.valueOf(safeInt(rs, "ID", 0)));
                row.put("tag", safeStr(rs, "Tag", TAG_PORTAL));
                row.put("section", safeStr(rs, "Section"));
                row.put("title", safeStr(rs, "Title"));
                row.put("slug", safeStr(rs, "Slug"));
                row.put("sortOrder", Integer.valueOf(safeInt(rs, "SortOrder", 0)));
                row.put("updatedAt", String.valueOf(rs.getTimestamp("UpdatedAt")));
                row.put("updatedBy", safeStr(rs, "UpdatedBy"));
                out.add(row);
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    public static Map<String, Object> getDoc(Connection conn, int id) throws SQLException {
        ensureTables(conn);
        PreparedStatement pst = conn.prepareStatement("SELECT * FROM documentation WHERE ID = ?");
        pst.setInt(1, id);
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            if (!rs.next()) {
                return null;
            }
            return docRow(rs);
        } finally {
            closeQuietly(rs, pst, null);
        }
    }

    public static Map<String, Object> getDocBySlug(Connection conn, String slug) throws SQLException {
        ensureTables(conn);
        PreparedStatement pst = conn.prepareStatement("SELECT * FROM documentation WHERE Slug = ? LIMIT 1");
        pst.setString(1, slug);
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            if (!rs.next()) {
                return null;
            }
            return docRow(rs);
        } finally {
            closeQuietly(rs, pst, null);
        }
    }

    private static Map<String, Object> docRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<String, Object>();
        row.put("id", Integer.valueOf(safeInt(rs, "ID", 0)));
        row.put("tag", safeStr(rs, "Tag", TAG_PORTAL));
        row.put("section", safeStr(rs, "Section"));
        row.put("title", safeStr(rs, "Title"));
        row.put("slug", safeStr(rs, "Slug"));
        row.put("content", rs.getString("Content") == null ? "" : rs.getString("Content"));
        row.put("sortOrder", Integer.valueOf(safeInt(rs, "SortOrder", 0)));
        row.put("createdAt", String.valueOf(rs.getTimestamp("CreatedAt")));
        row.put("updatedAt", String.valueOf(rs.getTimestamp("UpdatedAt")));
        row.put("createdBy", safeStr(rs, "CreatedBy"));
        row.put("updatedBy", safeStr(rs, "UpdatedBy"));
        return row;
    }

    /** Создание/обновление статьи. Возвращает ID. */
    public static int saveDoc(Connection conn, Map<String, Object> body, String user) throws SQLException {
        ensureTables(conn);
        String title = strOrEmpty(body.get("title"));
        if (title.length() == 0) {
            throw new SQLException("Заголовок статьи обязателен");
        }
        String section = strOrEmpty(body.get("section")).length() > 0 ? strOrEmpty(body.get("section")) : "Общее";
        String tag = strOrEmpty(body.get("tag")).length() > 0 ? strOrEmpty(body.get("tag")) : TAG_PORTAL;
        String slug = normalizeSlug(strOrEmpty(body.get("slug")).length() > 0 ? strOrEmpty(body.get("slug")) : title);
        String content = body.get("content") == null ? "" : String.valueOf(body.get("content"));
        int sortOrder = (int) PortalUtil.objDouble(body.get("sortOrder"), 0.0);

        int existingId = (int) PortalUtil.objDouble(body.get("id"), 0.0);
        PreparedStatement pst;
        if (existingId > 0) {
            pst = conn.prepareStatement("UPDATE documentation SET Tag=?, Section=?, Title=?, Slug=?, Content=?, SortOrder=?, UpdatedBy=? WHERE ID=?");
            pst.setString(1, truncate(tag, 50));
            pst.setString(2, truncate(section, 100));
            pst.setString(3, truncate(title, 255));
            pst.setString(4, truncate(slug, 150));
            pst.setString(5, truncate(content, 15000000));
            pst.setInt(6, sortOrder);
            pst.setString(7, truncate(user, 255));
            pst.setInt(8, existingId);
            pst.executeUpdate();
            closeQuietly(null, pst, null);
            return existingId;
        }
        // уникальность slug
        PreparedStatement chk = conn.prepareStatement("SELECT ID FROM documentation WHERE Slug=? LIMIT 1");
        chk.setString(1, slug);
        ResultSet rs = chk.executeQuery();
        boolean dup = rs.next();
        closeQuietly(rs, chk, null);
        if (dup) {
            slug = normalizeSlug(slug + "-" + System.currentTimeMillis());
        }
        pst = conn.prepareStatement("INSERT INTO documentation (Tag, Section, Title, Slug, Content, SortOrder, CreatedBy, UpdatedBy) VALUES (?,?,?,?,?,?,?,?)");
        pst.setString(1, truncate(tag, 50));
        pst.setString(2, truncate(section, 100));
        pst.setString(3, truncate(title, 255));
        pst.setString(4, truncate(slug, 150));
        pst.setString(5, truncate(content, 15000000));
        pst.setInt(6, sortOrder);
        pst.setString(7, truncate(user, 255));
        pst.setString(8, truncate(user, 255));
        pst.executeUpdate();
        closeQuietly(null, pst, null);
        return getDocIdBySlug(conn, slug);
    }

    public static boolean deleteDoc(Connection conn, int id) throws SQLException {
        ensureTables(conn);
        PreparedStatement pst = conn.prepareStatement("DELETE FROM documentation WHERE ID = ?");
        pst.setInt(1, id);
        int n = pst.executeUpdate();
        closeQuietly(null, pst, null);
        return n > 0;
    }

    private static int getDocIdBySlug(Connection conn, String slug) throws SQLException {
        PreparedStatement pst = conn.prepareStatement("SELECT ID FROM documentation WHERE Slug=? LIMIT 1");
        pst.setString(1, slug);
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } finally {
            closeQuietly(rs, pst, null);
        }
    }

    // ------------------------------------------------------------------
    // Начальное наполнение (статьи о модулях портала + DashBoard_New)
    // ------------------------------------------------------------------
    public static final String[][] SEED_ARTICLES = {
        {"portal", "Модули", "Редактор спецификаций", "spec-editor",
         "# Редактор спецификаций (SpecEditor)\n\n"
         + "Порт модуля DashBoard_New/SpecEditor. Редактирует таблицу `specification`:\n"
         + "секции (Основное, Параметры НУ, ТЧХ, РТ, Допуска, Фазовые шумы и др.),\n"
         + "справочники, нормы spc_map_table. Все изменения пишутся в журнал\n"
         + "`specification_log`, удалённые спецификации восстанавливаются из корзины\n"
         + "`specification_trash`.\n\n"
         + "## Как работать\n\n"
         + "1. Выберите спецификацию в списке слева.\n"
         + "2. Отредактируйте параметры по секциям; min не должен превышать max.\n"
         + "3. Нажмите «Сохранить СПЦ» — изменение попадёт в журнал с вашим логином.\n"},
        {"portal", "Модули", "Архив БД измерений", "archive-db",
         "# Архив БД (Archive_View)\n\n"
         + "Порт модуля DashBoard_New/Archive_View: каскадный выбор\n"
         + "тип резонатора -> спецификация -> МСК -> дата -> файл -> замеры\n"
         + "по таблицам `psidata` (основная) и `psidatatemp` (температурная).\n"
         + "Для каждого замера оцениваются нормы спецификации (spc_map_table),\n"
         + "статус «Годен/Брак», доступна история номера N за все даты.\n"},
        {"portal", "Модули", "Протоколы ПСИ", "protocols",
         "# Доступные протоколы\n\n"
         + "Формы протоколов собраны из Archive_View и Protocol_Manager:\n"
         + "каскад дат и файлов, список сформированных протоколов ПСИ,\n"
         + "утверждение протоколов и привязка МСК.\n"},
        {"portal", "Модули", "Файловый архив", "file-archive",
         "# Файловый архив установок\n\n"
         + "Восстановленная страница старого сервера: таблица `archive_files`\n"
         + "с фильтрами Год -> Месяц -> Дата -> Установка (200 записей на страницу).\n"
         + "Для каждой записи доступно скачивание ZIP-архива измерений напрямую\n"
         + "с установки.\n"},
        {"portal", "Администрирование", "Монитор записи в БД", "monitor",
         "# Dashboard мониторинга (администрирование)\n\n"
         + "Страница /monitor.jsp в реальном времени (опрос каждые 5 секунд)\n"
         + "показывает работу модулей записи файлов в БД с установок:\n"
         + "MdtWrite, WriteDataFiles, DBFWrite, MDTWrite_1, WriteFiles.\n"
         + "Счётчики за 24 часа, последние события, ошибки, хвост лога\n"
         + "синхронизации db_sync_log.\n"},
        {"portal", "Администрирование", "История обновлений", "update-history",
         "# История обновлений\n\n"
         + "Страница /updates.jsp: список версий портала и модулей с датами\n"
         + "и описанием изменений. Администратор добавляет записи через форму\n"
         + "на той же странице (таблица update_history).\n"},
        {"dashboard", "DashBoard_New", "О программе DashBoard_New", "dashboard-about",
         "# DashBoard_New\n\n"
         + "Десктопная платформа контроля резонаторов (Python/PySide): измерения НУ,\n"
         + "ТЧХ, РТ, фазовых шумов, редактор спецификаций, архив измерений,\n"
         + "менеджер протоколов, статистика и документация.\n"
         + "Серверные модули портала НПК-2 повторяют структуру данных DashBoard_New:\n"
         + "таблицы specification, spc_map_table, psidata, psidatatemp и другие,\n"
         + "поэтому оба приложения работают с одной базой.\n"},
        {"dashboard", "DashBoard_New", "Документация Statistik", "dashboard-statistik",
         "# Statistik (DashBoard_New)\n\n"
         + "Групповой анализ измерений МСК: выбор нескольких МСК, спецификации\n"
         + "и параметра (F25, FL25, R25, C0, Cq, L, Q, ТЧХ), гистограммы,\n"
         + "СКО, контроль допусков. На портале модуль доступен в разделе\n"
         + "«Статистика» с удобным выбором МСК за период и по спецификации.\n"},
        {"dashboard", "DashBoard_New", "Документация SpecEditor", "dashboard-speceditor",
         "# SpecEditor (DashBoard_New)\n\n"
         + "Секции редактора: Основное, Параметры НУ, Параметры ТЧХ, Доп. параметры,\n"
         + "Параметры РТ, Радиус сферы, Качество, Корректировка, Допуска\n"
         + "(18 групп Dopusk*), Нежелательные резонансы, Фазовые шумы, Опции\n"
         + "вывода, Печать. Журнал действий и корзина позволяют откатывать\n"
         + "изменения и восстанавливать удалённые спецификации.\n"}
    };

    /** Идемпотентное наполнение: статья создаётся только при отсутствии slug. */
    public static int ensureSeed(Connection conn) throws SQLException {
        ensureTables(conn);
        int created = 0;
        for (int i = 0; i < SEED_ARTICLES.length; i++) {
            String[] a = SEED_ARTICLES[i];
            PreparedStatement chk = conn.prepareStatement("SELECT ID FROM documentation WHERE Slug=? LIMIT 1");
            chk.setString(1, a[3]);
            ResultSet rs = chk.executeQuery();
            boolean exists = rs.next();
            closeQuietly(rs, chk, null);
            if (!exists) {
                PreparedStatement pst = conn.prepareStatement(
                        "INSERT INTO documentation (Tag, Section, Title, Slug, Content, SortOrder, CreatedBy, UpdatedBy) VALUES (?,?,?,?,?,?,?,?)");
                pst.setString(1, a[0]);
                pst.setString(2, a[1]);
                pst.setString(3, a[2]);
                pst.setString(4, a[3]);
                pst.setString(5, a[4]);
                pst.setInt(6, i);
                pst.setString(7, "seed");
                pst.setString(8, "seed");
                pst.executeUpdate();
                closeQuietly(null, pst, null);
                created++;
            }
        }
        return created;
    }

    private DocsService() {
    }
}
