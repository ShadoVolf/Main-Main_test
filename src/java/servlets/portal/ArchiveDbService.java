package servlets.portal;

import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static servlets.portal.PortalUtil.closeQuietly;
import static servlets.portal.PortalUtil.firstNonEmpty;
import static servlets.portal.PortalUtil.objDouble;
import static servlets.portal.PortalUtil.optDouble;
import static servlets.portal.PortalUtil.safeDouble;
import static servlets.portal.PortalUtil.safeInt;
import static servlets.portal.PortalUtil.safeStr;
import static servlets.portal.PortalUtil.strOrEmpty;
import static servlets.portal.PortalUtil.tableExists;

/**
 * Архив БД измерений (порт DashBoard_New/Archive_View).
 *
 * Источники данных: psidata (основная) / psidatatemp (температурная),
 * каскад фильтров как в Archive_Cascade/Archive_Data:
 * resonatortype -> specification (NameR) -> MSK (Spc) -> Date -> File -> Measure_ID.
 * Нормы: spc_map_table + строка specification (аналог load_spc_map).
 */
public final class ArchiveDbService {

    public static final String TABLE_MAIN = "psidata";
    public static final String TABLE_TEMPS = "psidatatemp";
    public static final String ALL_MSK = "Все МСК";
    public static final String ALL_DATES = "Все даты";
    public static final String ALL_FILES = "Все файлы";

    /** Допустимые таблицы просмотра (защита от SQL-инъекции через параметр table). */
    private static final List<String> ALLOWED_TABLES = Arrays.asList(TABLE_MAIN, TABLE_TEMPS);

    // ------------------------------------------------------------------
    // Каскад
    // ------------------------------------------------------------------
    public static String normalizeTable(String table) {
        String t = table == null ? TABLE_MAIN : table.trim().toLowerCase();
        return ALLOWED_TABLES.contains(t) ? t : TABLE_MAIN;
    }

    public static List<String> types(Connection conn) throws SQLException {
        if (!tableExists(conn, "resonatortype")) {
            return new ArrayList<String>();
        }
        PreparedStatement pst = conn.prepareStatement("SELECT Type FROM resonatortype ORDER BY Type");
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            List<String> out = new ArrayList<String>();
            while (rs.next()) {
                String v = rs.getString(1);
                if (v != null && v.trim().length() > 0) {
                    out.add(v.trim());
                }
            }
            return out;
        } finally {
            closeQuietly(rs, pst, null);
        }
    }

    public static List<String> specsByType(Connection conn, String type) throws SQLException {
        List<String> out = new ArrayList<String>();
        if (!tableExists(conn, "specification")) {
            return out;
        }
        PreparedStatement pst = conn.prepareStatement(
                "SELECT Name FROM specification WHERE NameR = ? ORDER BY Name");
        pst.setString(1, type == null ? "" : type.trim());
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            while (rs.next()) {
                String v = rs.getString(1);
                if (v != null && v.trim().length() > 0) {
                    out.add(v.trim());
                }
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    public static List<Map<String, Object>> mskList(Connection conn, String table, String spc) throws SQLException {
        table = normalizeTable(table);
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        if (!tableExists(conn, table)) {
            return out;
        }
        StringBuilder sql = new StringBuilder(
                "SELECT MSK, COUNT(*) AS CNT, MIN(Date) AS FIRST_DATE, MAX(Date) AS LAST_DATE FROM `")
                .append(table).append("` WHERE MSK IS NOT NULL");
        List<Object> params = new ArrayList<Object>();
        if (spc != null && spc.trim().length() > 0 && !ALL_MSK.equals(spc)) {
            sql.append(" AND Spc = ?");
            params.add(spc.trim());
        }
        sql.append(" GROUP BY MSK ORDER BY MSK");
        PreparedStatement pst = conn.prepareStatement(sql.toString());
        ResultSet rs = null;
        try {
            for (int i = 0; i < params.size(); i++) {
                pst.setString(i + 1, String.valueOf(params.get(i)));
            }
            rs = pst.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<String, Object>();
                row.put("msk", safeStr(rs, "MSK"));
                row.put("count", Integer.valueOf(safeInt(rs, "CNT", 0)));
                row.put("firstDate", safeStr(rs, "FIRST_DATE"));
                row.put("lastDate", safeStr(rs, "LAST_DATE"));
                out.add(row);
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    public static List<String> dates(Connection conn, String table, String spc, String msk) throws SQLException {
        table = normalizeTable(table);
        List<String> out = new ArrayList<String>();
        if (!tableExists(conn, table)) {
            return out;
        }
        StringBuilder sql = new StringBuilder("SELECT DISTINCT Date FROM `").append(table).append("` WHERE Date IS NOT NULL");
        List<Object> params = new ArrayList<Object>();
        appendFilter(sql, params, "Spc", spc);
        appendFilter(sql, params, "MSK", msk, ALL_MSK);
        sql.append(" ORDER BY Date DESC LIMIT 500");
        PreparedStatement pst = conn.prepareStatement(sql.toString());
        ResultSet rs = null;
        try {
            bind(pst, params);
            rs = pst.executeQuery();
            while (rs.next()) {
                String v = rs.getString(1);
                if (v != null && v.trim().length() > 0) {
                    out.add(v.trim());
                }
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    public static List<String> files(Connection conn, String table, String spc, String msk, String date) throws SQLException {
        table = normalizeTable(table);
        List<String> out = new ArrayList<String>();
        if (!tableExists(conn, table)) {
            return out;
        }
        StringBuilder sql = new StringBuilder("SELECT DISTINCT File FROM `").append(table).append("` WHERE File IS NOT NULL");
        List<Object> params = new ArrayList<Object>();
        appendFilter(sql, params, "Spc", spc);
        appendFilter(sql, params, "MSK", msk, ALL_MSK);
        appendFilter(sql, params, "Date", date, ALL_DATES);
        sql.append(" ORDER BY File LIMIT 500");
        PreparedStatement pst = conn.prepareStatement(sql.toString());
        ResultSet rs = null;
        try {
            bind(pst, params);
            rs = pst.executeQuery();
            while (rs.next()) {
                String v = rs.getString(1);
                if (v != null && v.trim().length() > 0) {
                    out.add(v.trim());
                }
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Построение WHERE (чистая логика — покрывается тестами)
    // ------------------------------------------------------------------
    static void appendFilter(StringBuilder sql, List<Object> params, String col, String value) {
        appendFilter(sql, params, col, value, null);
    }

    static void appendFilter(StringBuilder sql, List<Object> params, String col, String value, String sentinel) {
        if (value == null || value.trim().length() == 0 || (sentinel != null && sentinel.equals(value))) {
            return;
        }
        sql.append(" AND ").append(col).append(" = ?");
        params.add(value.trim());
    }

    static void appendDateRange(StringBuilder sql, List<Object> params, String from, String to) {
        if (from != null && from.trim().length() > 0) {
            sql.append(" AND Date >= ?");
            params.add(from.trim());
        }
        if (to != null && to.trim().length() > 0) {
            sql.append(" AND Date <= ?");
            params.add(to.trim());
        }
    }

    static void bind(PreparedStatement pst, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object p = params.get(i);
            if (p instanceof Integer) {
                pst.setInt(i + 1, ((Integer) p).intValue());
            } else {
                pst.setString(i + 1, String.valueOf(p));
            }
        }
    }

    // ------------------------------------------------------------------
    // Замеры
    // ------------------------------------------------------------------
    public static Map<String, Object> measurements(Connection conn, String table, String spc, String msk,
            String date, String file, String number, String from, String to, int limit) throws SQLException {
        table = normalizeTable(table);
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        result.put("table", table);
        result.put("total", Integer.valueOf(0));
        if (!tableExists(conn, table)) {
            result.put("rows", rows);
            result.put("error", "Таблица " + table + " отсутствует в базе");
            return result;
        }

        StringBuilder sql = new StringBuilder("SELECT * FROM `").append(table).append("` WHERE 1=1");
        List<Object> params = new ArrayList<Object>();
        appendFilter(sql, params, "Spc", spc);
        appendFilter(sql, params, "MSK", msk, ALL_MSK);
        appendFilter(sql, params, "Date", date, ALL_DATES);
        appendFilter(sql, params, "File", file, ALL_FILES);
        appendFilter(sql, params, "N", number);
        appendDateRange(sql, params, from, to);
        sql.append(" ORDER BY ID DESC LIMIT ?");
        params.add(Integer.valueOf(Math.max(1, Math.min(2000, limit))));

        List<Map<String, Object>> norms = loadNorms(conn, spc);
        PreparedStatement pst = conn.prepareStatement(sql.toString());
        ResultSet rs = null;
        try {
            bind(pst, params);
            rs = pst.executeQuery();
            while (rs.next()) {
                rows.add(mapMeasureRow(rs, norms));
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        result.put("rows", rows);
        result.put("total", Integer.valueOf(rows.size()));
        result.put("norms", norms);
        return result;
    }

    /** История номера N: все замеры по датам. */
    public static List<Map<String, Object>> historyByNumber(Connection conn, String table, String number, int limit) throws SQLException {
        table = normalizeTable(table);
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        if (!tableExists(conn, table) || number == null || number.trim().length() == 0) {
            return rows;
        }
        PreparedStatement pst = conn.prepareStatement("SELECT * FROM `" + table
                + "` WHERE N = ? ORDER BY Date DESC, ID DESC LIMIT ?");
        pst.setString(1, number.trim());
        pst.setInt(2, Math.max(1, Math.min(1000, limit)));
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            while (rs.next()) {
                rows.add(mapMeasureRow(rs, null));
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return rows;
    }

    /** Строка замера -> DTO с приведёнными типами и статусом допусков. */
    public static Map<String, Object> mapMeasureRow(ResultSet rs, List<Map<String, Object>> norms) throws SQLException {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("id", Integer.valueOf(safeInt(rs, "ID", 0)));
        m.put("measureId", Integer.valueOf(safeInt(rs, "Measure_ID", 0)));
        m.put("msk", safeStr(rs, "MSK"));
        m.put("n", safeStr(rs, "N"));
        m.put("spc", safeStr(rs, "Spc"));
        m.put("date", safeStr(rs, "Date"));
        m.put("file", safeStr(rs, "File"));
        m.put("machine", firstNonEmpty(safeStr(rs, "Machine"), "Стенд ПСИ"));
        m.put("fNominalMHz", Double.valueOf(safeDouble(rs, "Fnom", 10.0)));
        m.put("f25", Double.valueOf(safeDouble(rs, "F", 0.0)));
        m.put("fl25", Double.valueOf(safeDouble(rs, "FL", 0.0)));
        m.put("r25", Double.valueOf(safeDouble(rs, "R", 0.0)));
        m.put("c0", Double.valueOf(safeDouble(rs, "C0", 0.0)));
        m.put("cq", Double.valueOf(safeDouble(rs, "Cq", 0.0)));
        m.put("l", Double.valueOf(safeDouble(rs, "L", 0.0)));
        m.put("q", Double.valueOf(safeDouble(rs, "Q", 0.0)));
        m.put("fmax", Double.valueOf(safeDouble(rs, "Fmax", 0.0)));
        m.put("fmin", Double.valueOf(safeDouble(rs, "Fmin", 0.0)));
        m.put("fptp", Double.valueOf(safeDouble(rs, "Fptp", Math.abs(safeDouble(rs, "Fmax", 0.0) - safeDouble(rs, "Fmin", 0.0)))));
        m.put("mono", Double.valueOf(safeDouble(rs, "Mono", 0.0)));
        m.put("spur", Double.valueOf(safeDouble(rs, "Spur", 0.0)));
        String statusStr = safeStr(rs, "Status").toLowerCase();
        boolean passed = !(statusStr.contains("брак") || "0".equals(statusStr) || "false".equals(statusStr));
        m.put("passed", Boolean.valueOf(passed));

        if (norms != null && !norms.isEmpty()) {
            List<Map<String, Object>> checks = evaluateNorms(norms, m);
            m.put("checks", checks);
            boolean allOk = passed;
            for (Map<String, Object> c : checks) {
                if (!Boolean.TRUE.equals(c.get("ok"))) {
                    allOk = false;
                    break;
                }
            }
            m.put("normsPassed", Boolean.valueOf(allOk));
        }
        return m;
    }

    /**
     * Оценка замера по нормам (чистая функция — покрыта тестами).
     * Нормы: [{parameter, min, max}]. Значения берутся из DTO замера.
     */
    public static List<Map<String, Object>> evaluateNorms(List<Map<String, Object>> norms, Map<String, Object> measure) {
        List<Map<String, Object>> checks = new ArrayList<Map<String, Object>>();
        if (norms == null || norms.isEmpty()) {
            return checks;
        }
        for (Map<String, Object> n : norms) {
            String param = strOrEmpty(n.get("parameter"));
            Object minObj = n.get("min");
            Object maxObj = n.get("max");
            if (param.length() == 0 || (minObj == null && maxObj == null)) {
                continue;
            }
            double value = measureValue(measure, param);
            if (Double.isNaN(value)) {
                continue; // параметра нет в замере — не проверяем
            }
            boolean ok = true;
            if (minObj != null) {
                double min = objDouble(minObj, Double.NaN);
                if (!Double.isNaN(min) && value < min) {
                    ok = false;
                }
            }
            if (maxObj != null) {
                double max = objDouble(maxObj, Double.NaN);
                if (!Double.isNaN(max) && value > max) {
                    ok = false;
                }
            }
            Map<String, Object> c = new LinkedHashMap<String, Object>();
            c.put("parameter", param);
            c.put("value", Double.valueOf(value));
            c.put("min", minObj);
            c.put("max", maxObj);
            c.put("ok", Boolean.valueOf(ok));
            checks.add(c);
        }
        return checks;
    }

    /** Сопоставление кода параметра с полями DTO замера. */
    static double measureValue(Map<String, Object> measure, String param) {
        String p = param.trim().toLowerCase();
        if (p.equals("f25") || p.equals("f") || p.contains("частота")) {
            return objDouble(measure.get("f25"), Double.NaN);
        }
        if (p.equals("fl25") || p.equals("fl")) {
            return objDouble(measure.get("fl25"), Double.NaN);
        }
        if (p.equals("r25") || p.equals("r")) {
            return objDouble(measure.get("r25"), Double.NaN);
        }
        if (p.equals("c0")) {
            return objDouble(measure.get("c0"), Double.NaN);
        }
        if (p.equals("cq") || p.equals("c1")) {
            return objDouble(measure.get("cq"), Double.NaN);
        }
        if (p.equals("l")) {
            return objDouble(measure.get("l"), Double.NaN);
        }
        if (p.equals("q")) {
            return objDouble(measure.get("q"), Double.NaN);
        }
        if (p.equals("fptp") || p.contains("размах")) {
            return objDouble(measure.get("fptp"), Double.NaN);
        }
        if (p.equals("mono") || p.contains("монотон")) {
            return objDouble(measure.get("mono"), Double.NaN);
        }
        if (p.equals("spur") || p.contains("резонанс")) {
            return objDouble(measure.get("spur"), Double.NaN);
        }
        // прямой ключ DTO
        if (measure.containsKey(p)) {
            return objDouble(measure.get(p), Double.NaN);
        }
        return Double.NaN;
    }

    /**
     * Нормы для спецификации: spc_map_table + строка specification,
     * приведённые к единому виду {parameter, min, max}.
     */
    public static List<Map<String, Object>> loadNorms(Connection conn, String spc) throws SQLException {
        List<Map<String, Object>> norms = new ArrayList<Map<String, Object>>();
        if (spc == null || spc.trim().length() == 0) {
            return norms;
        }
        if (tableExists(conn, "spc_map_table")) {
            PreparedStatement pst = conn.prepareStatement("SELECT Parameter, Max, Min, Code FROM spc_map_table ORDER BY ID");
            ResultSet rs = null;
            try {
                rs = pst.executeQuery();
                while (rs.next()) {
                    Map<String, Object> n = new LinkedHashMap<String, Object>();
                    n.put("parameter", safeStr(rs, "Parameter"));
                    n.put("max", optDouble(rs, "Max", null));
                    n.put("min", optDouble(rs, "Min", null));
                    n.put("code", safeStr(rs, "Code"));
                    norms.add(n);
                }
            } finally {
                closeQuietly(rs, pst, null);
            }
        }
        if (norms.isEmpty() && tableExists(conn, "specification")) {
            PreparedStatement pst = conn.prepareStatement("SELECT * FROM specification WHERE Name = ? LIMIT 1");
            pst.setString(1, spc.trim());
            ResultSet rs = null;
            try {
                rs = pst.executeQuery();
                if (rs.next()) {
                    Set<String> cols = PortalUtil.getTableColumns(conn, "specification");
                    addColNorm(norms, cols, rs, "Fmin", "Fmax", "f25");
                    addColNorm(norms, cols, rs, "FLmin", "FLmax", "fl25");
                    addColNorm(norms, cols, rs, "Rmin", "Rmax", "r25");
                    addColNorm(norms, cols, rs, "C0min", "C0max", "c0");
                    addColNorm(norms, cols, rs, "Cqmin", "Cqmax", "cq");
                    addColNorm(norms, cols, rs, "Lmin", "Lmax", "l");
                    addColNorm(norms, cols, rs, "Qmin", "Qmax", "q");
                    addColNorm(norms, cols, rs, "FptpMin", "FptpMax", "fptp");
                    addColNorm(norms, cols, rs, "MonoMin", "MonoMax", "mono");
                    addColNorm(norms, cols, rs, "SpurMin", "SpurMax", "spur");
                }
            } finally {
                closeQuietly(rs, pst, null);
            }
        }
        return norms;
    }

    private static void addColNorm(List<Map<String, Object>> norms, Set<String> cols, ResultSet rs,
            String minCol, String maxCol, String param) throws SQLException {
        Double min = cols.contains(minCol) ? optDouble(rs, minCol, null) : null;
        Double max = cols.contains(maxCol) ? optDouble(rs, maxCol, null) : null;
        if (min == null && max == null) {
            return;
        }
        Map<String, Object> n = new HashMap<String, Object>();
        n.put("parameter", param);
        n.put("min", min);
        n.put("max", max);
        norms.add(n);
    }

    private ArchiveDbService() {
    }
}
