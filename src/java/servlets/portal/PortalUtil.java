package servlets.portal;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Общие утилиты серверных сервисов портала НПК-2 (Java 7, без внешних зависимостей).
 * Повторяет соглашения PortalApiServlet: безопасное чтение ResultSet, проверки таблиц.
 */
public final class PortalUtil {

    private PortalUtil() {
    }

    // ------------------------------------------------------------------
    // Безопасное чтение ResultSet
    // ------------------------------------------------------------------
    public static String safeStr(ResultSet rs, String col) {
        return safeStr(rs, col, "");
    }

    public static String safeStr(ResultSet rs, String col, String def) {
        try {
            String v = rs.getString(col);
            return v == null ? def : v.trim();
        } catch (Exception ex) {
            return def;
        }
    }

    public static int safeInt(ResultSet rs, String col, int def) {
        try {
            return rs.getInt(col);
        } catch (Exception ex) {
            return def;
        }
    }

    public static double safeDouble(ResultSet rs, String col, double def) {
        try {
            double v = rs.getDouble(col);
            return rs.wasNull() ? def : v;
        } catch (Exception ex) {
            return def;
        }
    }

    public static double objDouble(Object v, double def) {
        if (v == null) {
            return def;
        }
        if (v instanceof Number) {
            return ((Number) v).doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(v).replace(',', '.').trim());
        } catch (Exception ex) {
            return def;
        }
    }

    public static String strOrEmpty(Object v) {
        return v == null ? "" : String.valueOf(v).trim();
    }

    public static String firstNonEmpty(String a, String b) {
        return (a != null && a.trim().length() > 0) ? a : (b == null ? "" : b.trim());
    }

    public static String firstNonEmpty(String a, String b, String c) {
        String r = firstNonEmpty(a, b);
        return firstNonEmpty(r, c);
    }

    public static Double optDouble(ResultSet rs, String col, Double def) {
        try {
            double v = rs.getDouble(col);
            if (rs.wasNull()) {
                return def;
            }
            return Double.valueOf(v);
        } catch (Exception ex) {
            return def;
        }
    }

    public static Integer optInt(ResultSet rs, String col, Integer def) {
        try {
            int v = rs.getInt(col);
            if (rs.wasNull()) {
                return def;
            }
            return Integer.valueOf(v);
        } catch (Exception ex) {
            return def;
        }
    }

    // ------------------------------------------------------------------
    // Метаданные таблиц
    // ------------------------------------------------------------------
    public static boolean tableExists(Connection conn, String table) {
        ResultSet rs = null;
        try {
            DatabaseMetaData md = conn.getMetaData();
            rs = md.getTables(conn.getCatalog(), null, table, new String[]{"TABLE"});
            if (rs.next()) {
                return true;
            }
            closeQuietly(rs);
            rs = md.getTables(conn.getCatalog(), null, table.toLowerCase(), new String[]{"TABLE"});
            return rs.next();
        } catch (Exception ex) {
            return false;
        } finally {
            closeQuietly(rs);
        }
    }

    public static Set<String> getTableColumns(Connection conn, String table) {
        Set<String> cols = new HashSet<String>();
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            pst = conn.prepareStatement(
                    "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? ORDER BY ORDINAL_POSITION");
            pst.setString(1, table);
            rs = pst.executeQuery();
            while (rs.next()) {
                cols.add(rs.getString(1).trim());
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, null);
        }
        return cols;
    }

    public static Map<String, String> getColumnTypes(Connection conn, String table) {
        Map<String, String> types = new LinkedHashMap<String, String>();
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            pst = conn.prepareStatement(
                    "SELECT COLUMN_NAME, DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS "
                    + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? ORDER BY ORDINAL_POSITION");
            pst.setString(1, table);
            rs = pst.executeQuery();
            while (rs.next()) {
                types.put(rs.getString(1).trim(), String.valueOf(rs.getString(2)).toLowerCase());
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, null);
        }
        return types;
    }

    /**
     * Приводит значение к типу колонки MySQL (аналог SpecEditor logic._coerce).
     */
    public static Object coerceValue(String dataType, Object value) {
        String t = dataType == null ? "varchar" : dataType.toLowerCase();
        if (value == null) {
            return null;
        }
        String s = String.valueOf(value).trim();
        // Для строковых/нормируемых колонок пустое значение пишем как "no"
        // («норма не задана») — совместимо с get_spc_map_for_row (Python).
        if ((t.equals("char") || t.equals("varchar") || t.equals("text")
                || t.equals("tinytext") || t.equals("mediumtext") || t.equals("longtext"))
                && s.length() == 0) {
            return "no";
        }
        if (t.equals("tinyint") || t.equals("bit") || t.equals("bool") || t.equals("boolean")) {
            if (s.equalsIgnoreCase("true") || s.equals("1") || s.equalsIgnoreCase("yes") || s.equalsIgnoreCase("t")) {
                return Integer.valueOf(1);
            }
            return Integer.valueOf(0);
        }
        if (t.equals("int") || t.equals("integer") || t.equals("smallint") || t.equals("mediumint") || t.equals("bigint")) {
            try {
                return Integer.valueOf((int) Math.round(Double.parseDouble(s.replace(',', '.'))));
            } catch (Exception ex) {
                return Integer.valueOf(0);
            }
        }
        if (t.equals("float") || t.equals("double") || t.equals("decimal") || t.equals("numeric") || t.equals("real")) {
            try {
                return Double.valueOf(Double.parseDouble(s.replace(',', '.')));
            } catch (Exception ex) {
                // Пустое/«no» в числовой норме -> NULL, а не 0 (иначе искажается норма).
                return null;
            }
        }
        return s;
    }

    /**
     * Усекает строку для безопасной вставки в лог.
     */
    public static String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max);
    }

    // ------------------------------------------------------------------
    // ResultSet -> Map (для полных строк замеров)
    // ------------------------------------------------------------------
    public static Map<String, Object> rowToMap(ResultSet rs) {
        Map<String, Object> row = new LinkedHashMap<String, Object>();
        try {
            ResultSetMetaData md = rs.getMetaData();
            for (int i = 1; i <= md.getColumnCount(); i++) {
                String name = md.getColumnLabel(i);
                Object v = rs.getObject(i);
                if (v instanceof java.sql.Timestamp) {
                    row.put(name, String.valueOf(v));
                } else if (v instanceof Byte) {
                    row.put(name, Integer.valueOf(((Byte) v).intValue()));
                } else {
                    row.put(name, v);
                }
            }
        } catch (Exception ignored) {
        }
        return row;
    }

    // ------------------------------------------------------------------
    // Закрытие JDBC-ресурсов
    // ------------------------------------------------------------------
    public static void closeQuietly(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (Exception ignored) {
            }
        }
    }

    public static void closeQuietly(ResultSet rs, PreparedStatement pst, Connection conn) {
        if (rs != null) {
            try {
                rs.close();
            } catch (Exception ignored) {
            }
        }
        if (pst != null) {
            try {
                pst.close();
            } catch (Exception ignored) {
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (Exception ignored) {
            }
        }
    }

    public static void closeQuietly(java.sql.Statement st, Connection conn) {
        if (st != null) {
            try {
                st.close();
            } catch (Exception ignored) {
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (Exception ignored) {
            }
        }
    }
}
