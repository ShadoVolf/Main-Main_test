package servlets.portal;

import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static servlets.portal.PortalUtil.closeQuietly;
import static servlets.portal.PortalUtil.safeInt;
import static servlets.portal.PortalUtil.safeStr;
import static servlets.portal.PortalUtil.strOrEmpty;
import static servlets.portal.PortalUtil.truncate;

/**
 * История обновлений портала и модулей.
 * Таблица update_history: версии с датами и описанием изменений,
 * администратор добавляет записи (аналог Update.py: version_/update_date
 * и таблицы softversion в DashBoard_New).
 */
public final class UpdateHistoryService {

    /** Версия портала из DashBoard_New Update.py. */
    public static final String CURRENT_VERSION = "1.9.8";
    public static final String CURRENT_DATE = "03.12.2026";

    private static final Pattern VERSION_RE = Pattern.compile("^\\d+(\\.\\d+){1,3}([-.][A-Za-z0-9]+)?$");

    public static void ensureTable(Connection conn) throws SQLException {
        Statement st = conn.createStatement();
        try {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS `update_history` ("
                    + "`ID` INT UNSIGNED NOT NULL AUTO_INCREMENT,"
                    + "`Version` VARCHAR(50) NOT NULL,"
                    + "`ReleaseDate` DATE NULL,"
                    + "`Module` VARCHAR(100) NOT NULL DEFAULT 'Портал',"
                    + "`Title` VARCHAR(255) NOT NULL,"
                    + "`Description` MEDIUMTEXT,"
                    + "`Author` VARCHAR(255),"
                    + "`CreatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "PRIMARY KEY (`ID`),"
                    + "KEY `idx_uh_version` (`Version`),"
                    + "KEY `idx_uh_date` (`ReleaseDate`)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        } finally {
            closeQuietly(st, conn);
        }
    }

    // ------------------------------------------------------------------
    // Валидация (чистые функции — тесты)
    // ------------------------------------------------------------------
    public static boolean isValidVersion(String version) {
        return version != null && VERSION_RE.matcher(version.trim()).matches();
    }

    /** Сравнение версий: 1 -> 2 больше, -1 -> меньше, 0 -> равны. */
    public static int compareVersions(String a, String b) {
        String[] pa = (a == null ? "0" : a.trim()).split("[-.]");
        String[] pb = (b == null ? "0" : b.trim()).split("[-.]");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            long va = part(pa, i);
            long vb = part(pb, i);
            if (va != vb) {
                return va < vb ? -1 : 1;
            }
        }
        return 0;
    }

    private static long part(String[] arr, int idx) {
        if (idx >= arr.length) {
            return 0;
        }
        String s = arr[idx];
        StringBuilder digits = new StringBuilder();
        for (int i = 0; i < s.length() && Character.isDigit(s.charAt(i)); i++) {
            digits.append(s.charAt(i));
        }
        if (digits.length() == 0) {
            return 0;
        }
        try {
            return Long.parseLong(digits.toString());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    // ------------------------------------------------------------------
    // CRUD
    // ------------------------------------------------------------------
    public static List<Map<String, Object>> list(Connection conn, int limit) throws SQLException {
        ensureTable(conn);
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM update_history ORDER BY COALESCE(ReleaseDate, DATE(CreatedAt)) DESC, ID DESC LIMIT ?");
        pst.setInt(1, Math.max(1, Math.min(200, limit)));
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<String, Object>();
                row.put("id", Integer.valueOf(safeInt(rs, "ID", 0)));
                row.put("version", safeStr(rs, "Version"));
                row.put("releaseDate", safeStr(rs, "ReleaseDate"));
                row.put("module", safeStr(rs, "Module", "Портал"));
                row.put("title", safeStr(rs, "Title"));
                row.put("description", safeStr(rs, "Description"));
                row.put("author", safeStr(rs, "Author"));
                row.put("createdAt", String.valueOf(rs.getTimestamp("CreatedAt")));
                out.add(row);
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    public static Map<String, Object> add(Connection conn, Map<String, Object> body, String user) throws SQLException {
        ensureTable(conn);
        String version = strOrEmpty(body.get("version"));
        if (!isValidVersion(version)) {
            throw new SQLException("Некорректная версия (ожидается вид 1.9.8): " + version);
        }
        String title = strOrEmpty(body.get("title"));
        if (title.length() == 0) {
            throw new SQLException("Заголовок обновления обязателен");
        }
        PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO update_history (Version, ReleaseDate, Module, Title, Description, Author) VALUES (?,?,?,?,?,?)");
        try {
            pst.setString(1, truncate(version, 50));
            String date = strOrEmpty(body.get("releaseDate"));
            if (date.length() > 0) {
                try {
                    java.sql.Date d;
                    if (date.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) {
                        d = new java.sql.Date(new SimpleDateFormat("dd.MM.yyyy").parse(date).getTime());
                    } else {
                        d = java.sql.Date.valueOf(date.substring(0, 10));
                    }
                    pst.setDate(2, d);
                } catch (Exception ex) {
                    pst.setDate(2, new java.sql.Date(new Date().getTime()));
                }
            } else {
                pst.setDate(2, new java.sql.Date(new Date().getTime()));
            }
            pst.setString(3, truncate(strOrEmpty(body.get("module")).length() > 0 ? strOrEmpty(body.get("module")) : "Портал", 100));
            pst.setString(4, truncate(title, 255));
            pst.setString(5, truncate(strOrEmpty(body.get("description")), 60000));
            pst.setString(6, truncate(user, 255));
            pst.executeUpdate();
        } finally {
            closeQuietly(null, pst, null);
        }
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("added", Boolean.TRUE);
        res.put("version", version);
        return res;
    }

    public static boolean delete(Connection conn, int id) throws SQLException {
        ensureTable(conn);
        PreparedStatement pst = conn.prepareStatement("DELETE FROM update_history WHERE ID = ?");
        pst.setInt(1, id);
        int n = pst.executeUpdate();
        closeQuietly(null, pst, null);
        return n > 0;
    }

    /** Идемпотентный посев текущей версии портала. */
    public static void ensureSeed(Connection conn) throws SQLException {
        ensureTable(conn);
        PreparedStatement chk = conn.prepareStatement("SELECT ID FROM update_history WHERE Version = ? LIMIT 1");
        chk.setString(1, CURRENT_VERSION);
        ResultSet rs = chk.executeQuery();
        boolean exists = rs.next();
        closeQuietly(rs, chk, null);
        if (!exists) {
            Map<String, Object> seed = new HashMap<String, Object>();
            seed.put("version", CURRENT_VERSION);
            seed.put("releaseDate", CURRENT_DATE);
            seed.put("module", "Портал НПК-2");
            seed.put("title", "SpecEditor, Архив БД, Протоколы, Документация, История обновлений, Файловый архив, Монитор записи");
            seed.put("description", "Портированы модули DashBoard_New: редактор спецификаций (секции, справочники, журнал и корзина), "
                    + "архив БД измерений (psidata/psidatatemp, каскадные фильтры, нормы), формы протоколов ПСИ, "
                    + "модуль документации (таблица documentation с тегами portal/dashboard), история обновлений, "
                    + "восстановлен файловый архив установок со скачиванием, добавлен реал-тайм монитор записи файлов в БД.");
            seed.put("author", "НПК-2");
            try {
                add(conn, seed, "seed");
            } catch (SQLException ignore) {
            }
        }
    }

    private UpdateHistoryService() {
    }
}
