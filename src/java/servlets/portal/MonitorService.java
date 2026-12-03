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

import static servlets.portal.PortalUtil.closeQuietly;
import static servlets.portal.PortalUtil.safeInt;
import static servlets.portal.PortalUtil.safeStr;
import static servlets.portal.PortalUtil.strOrEmpty;
import static servlets.portal.PortalUtil.tableExists;
import static servlets.portal.PortalUtil.truncate;

/**
 * Реал-тайм мониторинг модулей записи файлов в БД с установок (администрирование).
 *
 * Модули-писатели: MdtWrite, WriteDataFiles, DBFWrite, MDTWrite_1,
 * WriteFiles, WriteRunsFiles, MdbWrite, KH2200_Data_Write и др.
 * События собираются в таблицу sync_monitor_events (静态 logEvent безопасен
 * и никогда не бросает исключений — не ломает запись данных).
 * Дополнительно агрегируются хвосты ErrorLog и db_sync_log.
 */
public final class MonitorService {

    public static final String LEVEL_INFO = "INFO";
    public static final String LEVEL_WARN = "WARN";
    public static final String LEVEL_ERROR = "ERROR";

    // ------------------------------------------------------------------
    // Таблица событий
    // ------------------------------------------------------------------
    public static void ensureTable(Connection conn) throws SQLException {
        Statement st = conn.createStatement();
        try {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS `sync_monitor_events` ("
                    + "`ID` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,"
                    + "`Module` VARCHAR(100) NOT NULL,"
                    + "`Level` VARCHAR(10) NOT NULL DEFAULT 'INFO',"
                    + "`Event` VARCHAR(50) NOT NULL,"
                    + "`Message` VARCHAR(1000),"
                    + "`FilePath` VARCHAR(500),"
                    + "`RowsAffected` INT NOT NULL DEFAULT 0,"
                    + "`ServerIP` VARCHAR(64),"
                    + "`CreatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "PRIMARY KEY (`ID`),"
                    + "KEY `idx_sme_module` (`Module`),"
                    + "KEY `idx_sme_time` (`CreatedAt`),"
                    + "KEY `idx_sme_level` (`Level`)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        } finally {
            closeQuietly(st, conn);
        }
    }

    /**
     * Безопасная запись события монитора. Никогда не бросает исключений,
     * чтобы не ломать основной поток записи данных. Открывает своё соединение.
     */
    public static void logEvent(String module, String level, String event, String message, String filePath, int rowsAffected) {
        Connection conn = null;
        PreparedStatement pst = null;
        try {
            conn = Connect.getConnection("mySql");
            if (conn == null) {
                return;
            }
            ensureTable(conn);
            pst = conn.prepareStatement("INSERT INTO sync_monitor_events "
                    + "(`Module`, `Level`, `Event`, `Message`, `FilePath`, `RowsAffected`, `ServerIP`) VALUES (?,?,?,?,?,?,?)");
            pst.setString(1, truncate(module == null ? "?" : module, 100));
            pst.setString(2, truncate(normalizeLevel(level), 10));
            pst.setString(3, truncate(event == null ? "" : event, 50));
            pst.setString(4, truncate(message == null ? "" : message, 1000));
            pst.setString(5, truncate(filePath == null ? "" : filePath, 500));
            pst.setInt(6, rowsAffected);
            pst.setString(7, truncate(localIp(), 64));
            pst.executeUpdate();
        } catch (Exception ignored) {
            // мониторинг не должен влиять на запись данных
        } finally {
            closeQuietly(null, pst, conn);
        }
    }

    public static String normalizeLevel(String level) {
        String l = strOrEmpty(level).toUpperCase();
        return l.equals(LEVEL_WARN) || l.equals(LEVEL_ERROR) ? l : LEVEL_INFO;
    }

    private static String localIp() {
        try {
            return java.net.InetAddress.getLocalHost().getHostAddress();
        } catch (Exception ex) {
            return "";
        }
    }

    // ------------------------------------------------------------------
    // Агрегация для /api/admin/monitor
    // ------------------------------------------------------------------
    public static Map<String, Object> snapshot(Connection conn) throws SQLException {
        ensureTable(conn);
        Map<String, Object> snap = new LinkedHashMap<String, Object>();
        snap.put("generatedAt", now());
        snap.put("modules", moduleCounters(conn));
        snap.put("recent", recentEvents(conn, 60));
        snap.put("errors", recentErrors(conn, 60));
        snap.put("dbSyncLog", dbSyncLogTail(conn, 25));
        snap.put("totals", totals(conn));
        return snap;
    }

    public static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    /** Счётчики по модулям за 24 часа: всего / ошибок / последнее событие. */
    public static List<Map<String, Object>> moduleCounters(Connection conn) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        PreparedStatement pst = conn.prepareStatement(
                "SELECT Module, COUNT(*) AS Total, "
                + "SUM(CASE WHEN Level='ERROR' THEN 1 ELSE 0 END) AS Errors, "
                + "SUM(RowsAffected) AS RowsAffected, MAX(CreatedAt) AS LastTime "
                + "FROM sync_monitor_events WHERE CreatedAt >= DATE_SUB(NOW(), INTERVAL 24 HOUR) "
                + "GROUP BY Module ORDER BY Module");
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<String, Object>();
                row.put("module", safeStr(rs, "Module"));
                row.put("total24h", Integer.valueOf(safeInt(rs, "Total", 0)));
                row.put("errors24h", Integer.valueOf(safeInt(rs, "Errors", 0)));
                row.put("rowsAffected", Integer.valueOf(safeInt(rs, "RowsAffected", 0)));
                row.put("lastTime", safeStr(rs, "LastTime"));
                out.add(row);
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    public static List<Map<String, Object>> recentEvents(Connection conn, int limit) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM sync_monitor_events ORDER BY ID DESC LIMIT ?");
        pst.setInt(1, Math.max(1, Math.min(300, limit)));
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            while (rs.next()) {
                out.add(eventRow(rs));
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    /** Хвост таблицы ErrorLog (если существует) — ошибки приложения. */
    public static List<Map<String, Object>> recentErrors(Connection conn, int limit) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM sync_monitor_events WHERE Level='ERROR' ORDER BY ID DESC LIMIT ?");
        pst.setInt(1, Math.max(1, Math.min(300, limit)));
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            while (rs.next()) {
                out.add(eventRow(rs));
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        if (tableExists(conn, "ErrorLog")) {
            PreparedStatement epst = conn.prepareStatement(
                    "SELECT Type, Program_ID, Message, Date, IP FROM ErrorLog ORDER BY ID DESC LIMIT ?");
            epst.setInt(1, Math.max(1, Math.min(100, limit)));
            ResultSet ers = null;
            try {
                ers = epst.executeQuery();
                while (ers.next()) {
                    Map<String, Object> row = new LinkedHashMap<String, Object>();
                    row.put("module", firstSafe(safeStr(ers, "Type"), "ErrorLog"));
                    row.put("level", LEVEL_ERROR);
                    row.put("event", "application");
                    row.put("message", safeStr(ers, "Message"));
                    row.put("filePath", "");
                    row.put("rowsAffected", Integer.valueOf(0));
                    row.put("serverIp", safeStr(ers, "IP"));
                    row.put("createdAt", safeStr(ers, "Date"));
                    out.add(row);
                }
            } finally {
                closeQuietly(ers, epst, null);
            }
        }
        return out;
    }

    /** Хвост лога синхронизации mySQL (db_sync_log) — контекст для админа. */
    public static List<Map<String, Object>> dbSyncLogTail(Connection conn, int limit) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        if (!tableExists(conn, "db_sync_log")) {
            return out;
        }
        PreparedStatement pst = conn.prepareStatement(
                "SELECT Main_IP, Control_IP, time, log, Detail FROM db_sync_log ORDER BY ID DESC LIMIT ?");
        pst.setInt(1, Math.max(1, Math.min(100, limit)));
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<String, Object>();
                row.put("mainIp", safeStr(rs, "Main_IP"));
                row.put("controlIp", safeStr(rs, "Control_IP"));
                row.put("time", safeStr(rs, "time"));
                row.put("log", firstSafe(safeStr(rs, "log"), ""));
                String detail = safeStr(rs, "Detail");
                row.put("detail", detail.length() > 2000 ? detail.substring(0, 2000) + "…" : detail);
                out.add(row);
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    private static Map<String, Object> totals(Connection conn) throws SQLException {
        Map<String, Object> t = new LinkedHashMap<String, Object>();
        PreparedStatement pst = conn.prepareStatement(
                "SELECT COUNT(*) AS Total, "
                + "SUM(CASE WHEN Level='ERROR' THEN 1 ELSE 0 END) AS Errors, "
                + "SUM(CASE WHEN CreatedAt >= DATE_SUB(NOW(), INTERVAL 1 HOUR) THEN 1 ELSE 0 END) AS LastHour, "
                + "SUM(RowsAffected) AS RowsAffected "
                + "FROM sync_monitor_events");
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            if (rs.next()) {
                t.put("total", Integer.valueOf(safeInt(rs, "Total", 0)));
                t.put("errors", Integer.valueOf(safeInt(rs, "Errors", 0)));
                t.put("lastHour", Integer.valueOf(safeInt(rs, "LastHour", 0)));
                t.put("rowsAffected", Integer.valueOf(safeInt(rs, "RowsAffected", 0)));
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return t;
    }

    private static Map<String, Object> eventRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<String, Object>();
        row.put("id", Long.valueOf(rs.getLong("ID")));
        row.put("module", safeStr(rs, "Module"));
        row.put("level", safeStr(rs, "Level", LEVEL_INFO));
        row.put("event", safeStr(rs, "Event"));
        row.put("message", safeStr(rs, "Message"));
        row.put("filePath", safeStr(rs, "FilePath"));
        row.put("rowsAffected", Integer.valueOf(safeInt(rs, "RowsAffected", 0)));
        row.put("serverIp", safeStr(rs, "ServerIP"));
        row.put("createdAt", String.valueOf(rs.getTimestamp("CreatedAt")));
        return row;
    }

    private static String firstSafe(String a, String b) {
        return (a != null && a.trim().length() > 0) ? a : b;
    }

    /**
     * Чистая функция агрегации для тестов: строит счётчик модуля из списка событий.
     */
    public static Map<String, Object> aggregateModule(List<Map<String, Object>> events, String module) {
        int total = 0;
        int errors = 0;
        int rows = 0;
        String lastTime = "";
        if (events != null) {
            for (Map<String, Object> e : events) {
                if (!module.equals(strOrEmpty(e.get("module")))) {
                    continue;
                }
                total++;
                if (LEVEL_ERROR.equals(strOrEmpty(e.get("level")))) {
                    errors++;
                }
                rows += (int) PortalUtil.objDouble(e.get("rowsAffected"), 0.0);
                String t = strOrEmpty(e.get("createdAt"));
                if (t.compareTo(lastTime) > 0) {
                    lastTime = t;
                }
            }
        }
        Map<String, Object> agg = new HashMap<String, Object>();
        agg.put("module", module);
        agg.put("total24h", Integer.valueOf(total));
        agg.put("errors24h", Integer.valueOf(errors));
        agg.put("rowsAffected", Integer.valueOf(rows));
        agg.put("lastTime", lastTime);
        return agg;
    }

    private MonitorService() {
    }
}
