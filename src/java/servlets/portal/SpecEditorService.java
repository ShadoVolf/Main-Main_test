package servlets.portal;

import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import servlets.api.JsonUtil;

import static servlets.portal.PortalUtil.closeQuietly;
import static servlets.portal.PortalUtil.firstNonEmpty;
import static servlets.portal.PortalUtil.getColumnTypes;
import static servlets.portal.PortalUtil.getTableColumns;
import static servlets.portal.PortalUtil.objDouble;
import static servlets.portal.PortalUtil.optDouble;
import static servlets.portal.PortalUtil.optInt;
import static servlets.portal.PortalUtil.safeInt;
import static servlets.portal.PortalUtil.safeStr;
import static servlets.portal.PortalUtil.strOrEmpty;
import static servlets.portal.PortalUtil.tableExists;
import static servlets.portal.PortalUtil.truncate;

/**
 * Полный редактор спецификаций (порт DashBoard_New/SpecEditor).
 *
 * Основа: CRUD по таблице specification + журналы specification_log /
 * specification_trash, справочники (korpus, resonatortype, temperatureprofile,
 * tu, measuremode, tch_measure_type) и нормы spc_map_table
 * (Parameter / Max / Min / Code — как в Make_Measure.load_spc_map).
 *
 * Секции редактора повторяют SpecEditor/constants.py SECTION_ORDER.
 */
public final class SpecEditorService {

    // ------------------------------------------------------------------
    // Секции редактора (SECTION_ORDER из DashBoard_New)
    // ------------------------------------------------------------------
    private static final String[][] SECTION_ORDER = {
        {"main", "Основное"},
        {"nu_params", "Параметры НУ"},
        {"tch_params", "Параметры ТЧХ"},
        {"extra", "Доп. параметры"},
        {"rt", "Параметры РТ"},
        {"sphere", "Радиус сферы"},
        {"quality", "Качество и характеристики"},
        {"corrections", "Корректировка"},
        {"tolerances", "Допуска"},
        {"spur", "Нежелательные резонансы"},
        {"phase", "Фазовые шумы"},
        {"options", "Опции вывода"},
        {"print", "Печать"}
    };

    /**
     * Определения параметров: ключ -> {label, section, unit, minCol, maxCol, nomCol, temp}.
     * Покрывает основные параметры и TOLERANCE_GROUPS из constants.py.
     */
    private static final String[][] PARAM_DEFS = {
        // key, label, section, unit, minCol, maxCol, nomCol, temp
        {"f25", "Частота при НУ (F)", "nu_params", "ppm", "Fmin", "Fmax", "Fnom", "25"},
        {"fl25", "Частота с нагрузкой (FL)", "nu_params", "ppm", "FLmin", "FLmax", "", "25"},
        {"r25", "Динамическое сопротивление (R)", "nu_params", "Ом", "Rmin", "Rmax", "", "25"},
        {"f_t_interval", "Частота в интервале T", "nu_params", "ppm", "Fi_Real", "Fi", "", ""},
        {"tch_fptp", "Размах ТЧХ", "tch_params", "ppm", "FptpMin", "FptpMax", "", ""},
        {"tch_slope", "Наклон ТЧХ (10E-8)", "tch_params", "ppm/C", "SlopeMin", "SlopeMax", "", ""},
        {"tch_extremum", "Экстремум ТЧХ", "tch_params", "C", "Tmin", "Tmax", "", ""},
        {"c0", "Статическая ёмкость C0", "extra", "пФ", "C0min", "C0max", "", ""},
        {"cq", "Динамическая ёмкость Cq", "extra", "фФ", "Cqmin", "Cqmax", "", ""},
        {"l", "Индуктивность L", "extra", "мГн", "Lmin", "Lmax", "", ""},
        {"q", "Добротность Q", "quality", "тыс.", "Qmin", "Qmax", "", ""},
        {"rr", "Изменение сопротивления", "quality", "Ом", "RRmin", "RRmax", "", ""},
        {"rc_rb", "Отношение Rc/Rb", "quality", "-", "RcRbMin", "RcRbMax", "", ""},
        {"rmax", "Макс. сопротивление", "quality", "Ом", "RmaxMin", "RmaxMax", "", ""},
        {"sphere_radius", "Радиус сферы", "sphere", "мм", "SphereMin", "SphereMax", "", ""},
        {"correction", "Корректировка частоты", "corrections", "ppm", "CorrMin", "CorrMax", "", ""},
        {"dopusk_f", "Точность настройки", "tolerances", "ppm", "DopuskF", "DopuskF_P", "", ""},
        {"dopusk_ftgk", "Точность настройки ТГК", "tolerances", "ppm", "DopuskFtgk", "", "", ""},
        {"dopusk_r", "Сопротивление", "tolerances", "Ом", "DopuskR", "", "", ""},
        {"dopusk_q", "Добротность", "tolerances", "тыс.", "DopuskQ", "", "", ""},
        {"dopusk_c0", "Статическая ёмкость C0 (допуск)", "tolerances", "пФ", "DopuskC0", "", "", ""},
        {"dopusk_cq", "Динамическая ёмкость Cq (допуск)", "tolerances", "фФ", "DopuskCq", "", "", ""},
        {"dopusk_ft", "F(T), ppm", "tolerances", "ppm", "DopuskFT", "", "", ""},
        {"dopusk_sr", "Нежелательные резонансы (допуск)", "tolerances", "дБ", "DopuskSR", "", "", ""},
        {"dopusk_fi", "Частота в интервале T (допуск)", "tolerances", "ppm", "DopuskFi_Real", "DopuskFi", "", ""},
        {"dopusk_rr", "Изменение сопротивления (допуск)", "tolerances", "Ом", "DopuskRR", "", "", ""},
        {"dopusk_fptp", "Fptp (допуск)", "tolerances", "ppm", "DopuskFptp", "", "", ""},
        {"dopusk_slope", "Наклон (10E-8) (допуск)", "tolerances", "ppm/C", "DopuskSlope", "", "", ""},
        {"dopusk_t", "Экстремум, C (допуск)", "tolerances", "C", "DopuskT", "", "", ""},
        {"dopusk_rtgk", "Сопротивление ТГК", "tolerances", "Ом", "DopuskRtgk", "", "", ""},
        {"dopusk_rcrb", "Rc/Rb (допуск)", "tolerances", "-", "DopuskRcRb", "", "", ""},
        {"dopusk_rmax", "Макс. сопротивление (допуск)", "tolerances", "Ом", "DopuskRmax", "", "", ""},
        {"dopusk_c1_2c0", "Перестройка C1/2C0", "tolerances", "-", "DopuskC1_2C0", "", "", ""},
        {"dopusk_mono", "Монотонность", "tolerances", "ppm", "Dopusk_M", "", "", ""},
        {"spur", "Подавление нежелательных резонансов", "spur", "дБ", "SpurMin", "SpurMax", "", ""},
        {"phase_hz10", "Фазовый шум 10 Гц", "phase", "дБн/Гц", "PhHz10Min", "PhHz10Max", "", ""},
        {"phase_hz100", "Фазовый шум 100 Гц", "phase", "дБн/Гц", "PhHz100Min", "PhHz100Max", "", ""},
        {"phase_hz1k", "Фазовый шум 1000 Гц", "phase", "дБн/Гц", "PhHz1kMin", "PhHz1kMax", "", ""},
        {"phase_hz10k", "Фазовый шум 10 кГц", "phase", "дБн/Гц", "PhHz10kMin", "PhHz10kMax", "", ""},
        {"phase_hz100k", "Фазовый шум 100 кГц", "phase", "дБн/Гц", "PhHz100kMin", "PhHz100kMax", "", ""}
    };

    /** Колонки «Основного» раздела, редактируемые напрямую. */
    private static final String[][] MAIN_FIELDS = {
        {"Name", "Название"},
        {"NameR", "Тип резонатора"},
        {"Spc_Code", "Код спецификации"},
        {"Profile", "Температурный профиль"},
        {"String", "Установочный файл"},
        {"Type", "Корпус"},
        {"TypeF", "Тип F (FL)"},
        {"LoadType", "Тип измерения"},
        {"Loadvalue", "Значение ёмкости, pF"},
        {"Nominal", "Номинал"},
        {"TU", "ТУ"},
        {"Power", "Мощность, uW"},
        {"Tnastr", "Опорная T, C"},
        {"Tpar", "T пара, C"},
        {"Korpus", "Корпус"},
        {"GraphF", "График F"},
        {"TchType", "Тип ТЧХ"},
        {"AmpUnit", "Единицы уровня"}
    };

    /** Справочники редактора (как combo в DashBoard_New). */
    private static final String[][] LOOKUP_TABLES = {
        {"korpus", "Type", "Корпуса"},
        {"resonatortype", "Type", "Типы резонаторов"},
        {"temperatureprofile", "Profile", "Температурные профили"},
        {"tu", "TUName", "ТУ"},
        {"measuremode", "Mode", "Режимы измерения"},
        {"tch_measure_type", "Type", "Типы измерения ТЧХ"},
        {"spc_approx_type", "Type", "Типы аппроксимации"}
    };

    // ------------------------------------------------------------------
    // Журнал и корзина
    // ------------------------------------------------------------------
    public static void ensureAuxTables(Connection conn) throws SQLException {
        Statement st = conn.createStatement();
        try {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS `specification_log` ("
                    + "`ID` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,"
                    + "`Action` VARCHAR(20) NOT NULL,"
                    + "`SpecName` VARCHAR(255) NOT NULL,"
                    + "`Changes` MEDIUMTEXT,"
                    + "`UserLogin` VARCHAR(255),"
                    + "`DateTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "PRIMARY KEY (`ID`),"
                    + "KEY `idx_spec` (`SpecName`),"
                    + "KEY `idx_dt` (`DateTime`),"
                    + "KEY `idx_user` (`UserLogin`)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS `specification_trash` ("
                    + "`ID` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,"
                    + "`SpecName` VARCHAR(255) NOT NULL,"
                    + "`OriginalData` LONGTEXT NOT NULL,"
                    + "`DeletedBy` VARCHAR(255),"
                    + "`DeletedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "`RestoredAt` DATETIME NULL,"
                    + "`RestoredBy` VARCHAR(255),"
                    + "PRIMARY KEY (`ID`),"
                    + "KEY `idx_spec` (`SpecName`),"
                    + "KEY `idx_del` (`DeletedAt`)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        } finally {
            closeQuietly(st, conn == null ? null : null);
        }
    }

    private static void log(Connection conn, String action, String specName, String changes, String user) {
        PreparedStatement pst = null;
        Connection c = conn;
        try {
            if (c == null) {
                c = Connect.getConnection("mySql");
            }
            ensureAuxTables(c);
            pst = c.prepareStatement("INSERT INTO `specification_log` "
                    + "(`Action`, `SpecName`, `Changes`, `UserLogin`) VALUES (?, ?, ?, ?)");
            pst.setString(1, truncate(action, 20));
            pst.setString(2, truncate(specName, 255));
            pst.setString(3, truncate(changes, 60000));
            pst.setString(4, truncate(user, 255));
            pst.executeUpdate();
        } catch (Exception ignored) {
        } finally {
            closeQuietly(null, pst, (conn == null && c != null) ? c : null);
        }
    }

    // ------------------------------------------------------------------
    // Метаданные
    // ------------------------------------------------------------------
    public static List<Map<String, Object>> sections() {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < SECTION_ORDER.length; i++) {
            Map<String, Object> s = new HashMap<String, Object>();
            s.put("key", SECTION_ORDER[i][0]);
            s.put("label", SECTION_ORDER[i][1]);
            s.put("order", Integer.valueOf(i));
            out.add(s);
        }
        return out;
    }

    public static List<Map<String, Object>> paramDefs() {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < PARAM_DEFS.length; i++) {
            Map<String, Object> p = new HashMap<String, Object>();
            p.put("key", PARAM_DEFS[i][0]);
            p.put("label", PARAM_DEFS[i][1]);
            p.put("section", PARAM_DEFS[i][2]);
            p.put("unit", PARAM_DEFS[i][3]);
            p.put("minCol", PARAM_DEFS[i][4]);
            p.put("maxCol", PARAM_DEFS[i][5]);
            p.put("nomCol", PARAM_DEFS[i][6]);
            out.add(p);
        }
        return out;
    }

    /** Имя таблицы спецификаций: specification -> spc_main -> spc. */
    public static String specTable(Connection conn) {
        if (tableExists(conn, "specification")) {
            return "specification";
        }
        if (tableExists(conn, "spc_main")) {
            return "spc_main";
        }
        return "spc";
    }

    // ------------------------------------------------------------------
    // Список / загрузка
    // ------------------------------------------------------------------
    public static List<Map<String, Object>> listSpecs(Connection conn, String search, int limit) throws SQLException {
        String table = specTable(conn);
        Set<String> cols = getTableColumns(conn, table);
        StringBuilder sql = new StringBuilder("SELECT ID");
        String nameCol = cols.contains("Name") ? "Name" : (cols.contains("name") ? "name" : null);
        if (nameCol != null) {
            sql.append(", `").append(nameCol).append("`");
        }
        if (cols.contains("NameR")) {
            sql.append(", NameR");
        }
        if (cols.contains("Type")) {
            sql.append(", Type");
        }
        if (cols.contains("Spc_Code")) {
            sql.append(", Spc_Code");
        }
        if (cols.contains("LoadType")) {
            sql.append(", LoadType");
        }
        if (cols.contains("TU")) {
            sql.append(", TU");
        }
        if (cols.contains("Nominal")) {
            sql.append(", Nominal");
        }
        sql.append(" FROM `").append(table).append("`");
        List<Object> params = new ArrayList<Object>();
        if (search != null && search.trim().length() > 0 && nameCol != null) {
            sql.append(" WHERE `").append(nameCol).append("` LIKE ?");
            params.add("%" + search.trim() + "%");
        }
        sql.append(" ORDER BY ID DESC LIMIT ?");
        params.add(Integer.valueOf(limit));

        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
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
                String nm = nameCol != null ? safeStr(rs, nameCol) : "";
                row.put("code", firstNonEmpty(safeStr(rs, "Spc_Code"), nm));
                row.put("name", nm);
                if (cols.contains("NameR")) {
                    row.put("resonatorType", safeStr(rs, "NameR"));
                } else if (cols.contains("Type")) {
                    row.put("resonatorType", safeStr(rs, "Type"));
                }
                if (cols.contains("LoadType")) {
                    row.put("loadType", safeStr(rs, "LoadType"));
                }
                if (cols.contains("TU")) {
                    row.put("tu", safeStr(rs, "TU"));
                }
                if (cols.contains("Nominal")) {
                    row.put("nominal", safeStr(rs, "Nominal"));
                }
                out.add(row);
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    /** Полная спецификация: все колонки строки + params[] + norms[]. */
    public static Map<String, Object> loadSpec(Connection conn, int id) throws SQLException {
        String table = specTable(conn);
        Map<String, String> types = getColumnTypes(conn, table);
        PreparedStatement pst = conn.prepareStatement("SELECT * FROM `" + table + "` WHERE ID = ?");
        ResultSet rs = null;
        try {
            pst.setInt(1, id);
            rs = pst.executeQuery();
            if (!rs.next()) {
                return null;
            }
            return buildFullSpec(conn, rs, types);
        } finally {
            closeQuietly(rs, pst, null);
        }
    }

    public static Map<String, Object> loadSpecByName(Connection conn, String name) throws SQLException {
        String table = specTable(conn);
        Set<String> cols = getTableColumns(conn, table);
        String nameCol = cols.contains("Name") ? "Name" : "name";
        Map<String, String> types = getColumnTypes(conn, table);
        PreparedStatement pst = conn.prepareStatement("SELECT * FROM `" + table + "` WHERE `" + nameCol + "` = ? LIMIT 1");
        ResultSet rs = null;
        try {
            pst.setString(1, name);
            rs = pst.executeQuery();
            if (!rs.next()) {
                return null;
            }
            return buildFullSpec(conn, rs, types);
        } finally {
            closeQuietly(rs, pst, null);
        }
    }

    private static Map<String, Object> buildFullSpec(Connection conn, ResultSet rs, Map<String, String> types) throws SQLException {
        Map<String, Object> spec = PortalUtil.rowToMap(rs);
        Set<String> cols = types.keySet();
        spec.put("id", Integer.valueOf(safeInt(rs, "ID", 0)));
        spec.put("code", firstNonEmpty(safeStr(rs, "Spc_Code"), safeStr(rs, "Name")));
        spec.put("name", safeStr(rs, "Name"));
        spec.put("resonatorType", firstNonEmpty(safeStr(rs, "NameR"), safeStr(rs, "Type")));
        spec.put("loadType", safeStr(rs, "LoadType"));

        // params[] — по определениям, только колонки, реально существующие в таблице
        List<Map<String, Object>> params = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < PARAM_DEFS.length; i++) {
            String[] d = PARAM_DEFS[i];
            String minCol = d[4].length() > 0 ? d[4] : null;
            String maxCol = d[5].length() > 0 ? d[5] : null;
            boolean hasMin = minCol != null && cols.contains(minCol);
            boolean hasMax = maxCol != null && cols.contains(maxCol);
            if (!hasMin && !hasMax) {
                continue;
            }
            Map<String, Object> p = new HashMap<String, Object>();
            p.put("key", d[0]);
            p.put("label", d[1]);
            p.put("section", d[2]);
            p.put("unit", d[3]);
            p.put("enabled", Boolean.TRUE);
            p.put("min", hasMin ? optDouble(rs, minCol, null) : null);
            p.put("max", hasMax ? optDouble(rs, maxCol, null) : null);
            params.add(p);
        }
        spec.put("params", params);

        // main[] — редактируемые поля основного раздела
        List<Map<String, Object>> mainFields = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < MAIN_FIELDS.length; i++) {
            String col = MAIN_FIELDS[i][0];
            if (!cols.contains(col)) {
                continue;
            }
            Map<String, Object> f = new HashMap<String, Object>();
            f.put("column", col);
            f.put("label", MAIN_FIELDS[i][1]);
            Object v = rs.getObject(col);
            f.put("value", v == null ? "" : String.valueOf(v));
            f.put("type", types.containsKey(col) ? types.get(col) : "varchar");
            mainFields.add(f);
        }
        spec.put("mainFields", mainFields);
        return spec;
    }

    // ------------------------------------------------------------------
    // Сохранение
    // ------------------------------------------------------------------
    /** Сохраняет спецификацию: динамически строит UPDATE по существующим колонкам. */
    public static Map<String, Object> saveSpec(Connection conn, int id, Map<String, Object> body, String user) throws SQLException {
        String table = specTable(conn);
        Map<String, String> types = getColumnTypes(conn, table);
        Set<String> cols = types.keySet();

        Map<String, Object> updates = new LinkedHashMap<String, Object>();
        List<String> changeDesc = new ArrayList<String>();

        // 1. Params[] -> min/max/nom колонки
        if (body.get("params") instanceof List) {
            List<?> params = (List<?>) body.get("params");
            for (Object o : params) {
                if (!(o instanceof Map)) {
                    continue;
                }
                Map<?, ?> p = (Map<?, ?>) o;
                String key = strOrEmpty(p.get("key"));
                for (int i = 0; i < PARAM_DEFS.length; i++) {
                    String[] d = PARAM_DEFS[i];
                    if (!d[0].equals(key)) {
                        continue;
                    }
                    applyBound(cols, updates, changeDesc, key, d[4], p.get("min"), types);
                    applyBound(cols, updates, changeDesc, key, d[5], p.get("max"), types);
                    if (d[6].length() > 0 && cols.contains(d[6]) && p.get("nominal") != null) {
                        updates.put(d[6], PortalUtil.coerceValue(types.get(d[6]), p.get("nominal")));
                        changeDesc.add(d[6] + "=" + p.get("nominal"));
                    }
                }
            }
        }

        // 2. MainFields[] -> прямые значения колонок
        if (body.get("mainFields") instanceof List) {
            List<?> fields = (List<?>) body.get("mainFields");
            for (Object o : fields) {
                if (!(o instanceof Map)) {
                    continue;
                }
                Map<?, ?> f = (Map<?, ?>) o;
                String col = strOrEmpty(f.get("column"));
                if (col.length() == 0 || "ID".equalsIgnoreCase(col) || !cols.contains(col)) {
                    continue;
                }
                updates.put(col, PortalUtil.coerceValue(types.get(col), f.get("value")));
                changeDesc.add(col + "=" + truncate(strOrEmpty(f.get("value")), 100));
            }
        }

        // 3. Прямые поля тела (code -> Name и т.п.)
        applyMainField(cols, updates, changeDesc, "code", "Name", body, types);
        applyMainField(cols, updates, changeDesc, "name", "Name", body, types);
        applyMainField(cols, updates, changeDesc, "resonatorType", cols.contains("NameR") ? "NameR" : "Type", body, types);
        applyMainField(cols, updates, changeDesc, "loadType", "LoadType", body, types);
        applyMainField(cols, updates, changeDesc, "korpus", "Korpus", body, types);
        applyMainField(cols, updates, changeDesc, "tu", "TU", body, types);
        applyMainField(cols, updates, changeDesc, "profile", "Profile", body, types);

        // Валидация min <= max
        String validationError = validateBounds(body);
        if (validationError != null) {
            Map<String, Object> err = new HashMap<String, Object>();
            err.put("error", validationError);
            return err;
        }

        if (updates.isEmpty()) {
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("id", Integer.valueOf(id));
            res.put("updated", Integer.valueOf(0));
            res.put("message", "Нет изменяемых полей для текущей схемы таблицы");
            return res;
        }

        StringBuilder sql = new StringBuilder("UPDATE `").append(table).append("` SET ");
        List<Object> values = new ArrayList<Object>();
        int idx = 0;
        for (Map.Entry<String, Object> e : updates.entrySet()) {
            if (idx++ > 0) {
                sql.append(", ");
            }
            sql.append("`").append(e.getKey()).append("` = ?");
            values.add(e.getValue());
        }
        sql.append(" WHERE ID = ?");
        values.add(Integer.valueOf(id));

        PreparedStatement pst = conn.prepareStatement(sql.toString());
        try {
            for (int i = 0; i < values.size(); i++) {
                Object v = values.get(i);
                if (v instanceof Integer) {
                    pst.setInt(i + 1, ((Integer) v).intValue());
                } else if (v instanceof Double) {
                    pst.setDouble(i + 1, ((Double) v).doubleValue());
                } else if (v == null) {
                    pst.setNull(i + 1, java.sql.Types.VARCHAR);
                } else {
                    pst.setString(i + 1, String.valueOf(v));
                }
            }
            int n = pst.executeUpdate();
            String specName = firstNonEmpty(strOrEmpty(body.get("name")), strOrEmpty(body.get("code")), "ID=" + id);
            log(conn, "UPDATE", specName, truncate(join(changeDesc, "; "), 60000), user);
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("id", Integer.valueOf(id));
            res.put("updated", Integer.valueOf(n));
            res.put("columnsChanged", Integer.valueOf(updates.size()));
            res.put("updatedAt", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
            res.put("author", user);
            return res;
        } finally {
            closeQuietly(null, pst, null);
        }
    }

    private static void applyBound(Set<String> cols, Map<String, Object> updates, List<String> desc,
            String key, String col, Object value, Map<String, String> types) {
        if (col == null || col.length() == 0 || !cols.contains(col)) {
            return;
        }
        updates.put(col, PortalUtil.coerceValue(types.get(col), value));
        desc.add(col + "=" + truncate(strOrEmpty(value), 100));
    }

    private static void applyMainField(Set<String> cols, Map<String, Object> updates, List<String> desc,
            String bodyKey, String col, Map<String, Object> body, Map<String, String> types) {
        if (!cols.contains(col) || !body.containsKey(bodyKey)) {
            return;
        }
        Object v = body.get(bodyKey);
        if (v == null) {
            return;
        }
        updates.put(col, PortalUtil.coerceValue(types.get(col), v));
        desc.add(col + "=" + truncate(strOrEmpty(v), 100));
    }

    /** Чистая функция: проверка min<=max у params — для тестов и API. */
    public static String validateBounds(Map<String, Object> body) {
        if (body == null || !(body.get("params") instanceof List)) {
            return null;
        }
        List<?> params = (List<?>) body.get("params");
        for (Object o : params) {
            if (!(o instanceof Map)) {
                continue;
            }
            Map<?, ?> p = (Map<?, ?>) o;
            Object enabled = p.get("enabled");
            if (enabled != null && !Boolean.parseBoolean(String.valueOf(enabled))) {
                continue;
            }
            if (p.get("min") == null || p.get("max") == null) {
                continue;
            }
            double min = objDouble(p.get("min"), Double.NaN);
            double max = objDouble(p.get("max"), Double.NaN);
            if (Double.isNaN(min) || Double.isNaN(max)) {
                continue;
            }
            if (min > max) {
                String label = strOrEmpty(p.get("label"));
                return "Ошибка в «" + (label.length() > 0 ? label : strOrEmpty(p.get("key"))) + "»: min ("
                        + min + ") больше max (" + max + ")";
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Создание / удаление / корзина
    // ------------------------------------------------------------------
    /** Создаёт новую спецификацию (минимум: Name). Возвращает ID. */
    public static int createSpec(Connection conn, Map<String, Object> body, String user) throws SQLException {
        String table = specTable(conn);
        Map<String, String> types = getColumnTypes(conn, table);
        String name = firstNonEmpty(strOrEmpty(body.get("name")), strOrEmpty(body.get("code")));
        if (name.length() == 0) {
            throw new SQLException("Название спецификации обязательно");
        }
        // Проверка уникальности
        PreparedStatement chk = conn.prepareStatement("SELECT ID FROM `" + table + "` WHERE `Name` = ? LIMIT 1");
        chk.setString(1, name);
        ResultSet chkRs = chk.executeQuery();
        boolean dup = chkRs.next();
        closeQuietly(chkRs, chk, null);
        if (dup) {
            throw new SQLException("Спецификация с названием '" + name + "' уже существует");
        }

        Map<String, Object> updates = new LinkedHashMap<String, Object>();
        if (types.containsKey("Name")) {
            updates.put("Name", name);
        }
        if (types.containsKey("Spc_Code") && body.get("code") != null) {
            updates.put("Spc_Code", strOrEmpty(body.get("code")));
        }
        if (types.containsKey("NameR") && body.get("resonatorType") != null) {
            updates.put("NameR", strOrEmpty(body.get("resonatorType")));
        }
        if (types.containsKey("LoadType") && body.get("loadType") != null) {
            updates.put("LoadType", strOrEmpty(body.get("loadType")));
        }
        if (types.containsKey("Author")) {
            updates.put("Author", truncate(user, 100));
        }
        if (types.containsKey("Date")) {
            updates.put("Date", new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        }

        StringBuilder colsSql = new StringBuilder();
        StringBuilder qs = new StringBuilder();
        List<Object> values = new ArrayList<Object>();
        for (Map.Entry<String, Object> e : updates.entrySet()) {
            if (colsSql.length() > 0) {
                colsSql.append(", ");
                qs.append(", ");
            }
            colsSql.append("`").append(e.getKey()).append("`");
            qs.append("?");
            values.add(e.getValue());
        }
        PreparedStatement pst = conn.prepareStatement("INSERT INTO `" + table + "` (" + colsSql + ") VALUES (" + qs + ")");
        ResultSet keys = null;
        try {
            for (int i = 0; i < values.size(); i++) {
                Object v = values.get(i);
                if (v instanceof Integer) {
                    pst.setInt(i + 1, ((Integer) v).intValue());
                } else if (v instanceof Double) {
                    pst.setDouble(i + 1, ((Double) v).doubleValue());
                } else {
                    pst.setString(i + 1, String.valueOf(v));
                }
            }
            pst.executeUpdate();
            int newId = 0;
            keys = pst.getGeneratedKeys();
            if (keys != null && keys.next()) {
                newId = keys.getInt(1);
            }
            log(conn, "CREATE", name, "Создана спецификация", user);
            return newId;
        } finally {
            closeQuietly(keys, pst, null);
        }
    }

    /** Удаляет спецификацию -> корзина specification_trash (полная копия строки JSON). */
    public static Map<String, Object> deleteSpec(Connection conn, int id, String user) throws SQLException {
        String table = specTable(conn);
        Map<String, Object> full = loadSpec(conn, id);
        if (full == null) {
            throw new SQLException("Спецификация ID=" + id + " не найдена");
        }
        String name = strOrEmpty(full.get("name"));
        String json = JsonUtil.toJson(full);

        PreparedStatement ins = conn.prepareStatement("INSERT INTO `specification_trash` "
                + "(`SpecName`, `OriginalData`, `DeletedBy`) VALUES (?, ?, ?)");
        try {
            ins.setString(1, truncate(name, 255));
            ins.setString(2, json);
            ins.setString(3, truncate(user, 255));
            ins.executeUpdate();
        } finally {
            closeQuietly(null, ins, null);
        }
        PreparedStatement del = conn.prepareStatement("DELETE FROM `" + table + "` WHERE ID = ?");
        try {
            del.setInt(1, id);
            del.executeUpdate();
        } finally {
            closeQuietly(null, del, null);
        }
        log(conn, "DELETE", name, "Перемещена в корзину (ID=" + id + ")", user);
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("deleted", Boolean.TRUE);
        res.put("name", name);
        return res;
    }

    /** Восстановление из корзины: вставляет сохранённую копию строки. */
    public static Map<String, Object> restoreSpec(Connection conn, long trashId, String user) throws SQLException {
        PreparedStatement sel = conn.prepareStatement(
                "SELECT ID, SpecName, OriginalData, RestoredAt FROM specification_trash WHERE ID = ?");
        sel.setLong(1, trashId);
        ResultSet rs = sel.executeQuery();
        String json = null;
        String name = null;
        try {
            if (!rs.next()) {
                throw new SQLException("Запись корзины не найдена");
            }
            json = rs.getString("OriginalData");
            name = rs.getString("SpecName");
            if (rs.getTimestamp("RestoredAt") != null) {
                throw new SQLException("Спецификация уже восстановлена");
            }
        } finally {
            closeQuietly(rs, sel, null);
        }
        Map<String, Object> row = JsonUtil.parseJsonObject(json);
        String table = specTable(conn);
        Map<String, String> types = getColumnTypes(conn, table);
        StringBuilder colsSql = new StringBuilder();
        StringBuilder qs = new StringBuilder();
        List<Object> values = new ArrayList<Object>();
        for (Map.Entry<String, Object> e : row.entrySet()) {
            String col = e.getKey();
            if ("ID".equalsIgnoreCase(col) || "params".equals(col) || "mainFields".equals(col)
                    || "code".equals(col) || "resonatorType".equals(col) || "loadType".equals(col)) {
                continue;
            }
            if (!types.containsKey(col)) {
                continue;
            }
            if (colsSql.length() > 0) {
                colsSql.append(", ");
                qs.append(", ");
            }
            colsSql.append("`").append(col).append("`");
            qs.append("?");
            values.add(e.getValue() == null ? null : PortalUtil.coerceValue(types.get(col), e.getValue()));
        }
        if (colsSql.length() == 0) {
            throw new SQLException("Нечего восстанавливать: копия не содержит известных колонок");
        }
        PreparedStatement pst = conn.prepareStatement("INSERT INTO `" + table + "` (" + colsSql + ") VALUES (" + qs + ")");
        try {
            for (int i = 0; i < values.size(); i++) {
                Object v = values.get(i);
                if (v instanceof Integer) {
                    pst.setInt(i + 1, ((Integer) v).intValue());
                } else if (v instanceof Double) {
                    pst.setDouble(i + 1, ((Double) v).doubleValue());
                } else if (v == null) {
                    pst.setNull(i + 1, java.sql.Types.VARCHAR);
                } else {
                    pst.setString(i + 1, String.valueOf(v));
                }
            }
            pst.executeUpdate();
        } finally {
            closeQuietly(null, pst, null);
        }
        PreparedStatement upd = conn.prepareStatement(
                "UPDATE specification_trash SET RestoredAt = CURRENT_TIMESTAMP, RestoredBy = ? WHERE ID = ?");
        try {
            upd.setString(1, truncate(user, 255));
            upd.setLong(2, trashId);
            upd.executeUpdate();
        } finally {
            closeQuietly(null, upd, null);
        }
        log(conn, "RESTORE", name == null ? "?" : name, "Восстановлена из корзины (trash ID=" + trashId + ")", user);
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("restored", Boolean.TRUE);
        res.put("name", name);
        return res;
    }

    // ------------------------------------------------------------------
    // Журнал / корзина — списки
    // ------------------------------------------------------------------
    public static List<Map<String, Object>> specLog(Connection conn, String specName, int limit) throws SQLException {
        ensureAuxTables(conn);
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        StringBuilder sql = new StringBuilder("SELECT * FROM specification_log");
        List<Object> params = new ArrayList<Object>();
        if (specName != null && specName.trim().length() > 0) {
            sql.append(" WHERE SpecName = ?");
            params.add(specName.trim());
        }
        sql.append(" ORDER BY ID DESC LIMIT ?");
        params.add(Integer.valueOf(Math.max(1, limit)));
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
                row.put("id", Long.valueOf(rs.getLong("ID")));
                row.put("action", safeStr(rs, "Action"));
                row.put("specName", safeStr(rs, "SpecName"));
                row.put("changes", safeStr(rs, "Changes"));
                row.put("user", safeStr(rs, "UserLogin"));
                row.put("dateTime", String.valueOf(rs.getTimestamp("DateTime")));
                out.add(row);
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    public static List<Map<String, Object>> trashList(Connection conn, int limit) throws SQLException {
        ensureAuxTables(conn);
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        PreparedStatement pst = conn.prepareStatement(
                "SELECT ID, SpecName, DeletedBy, DeletedAt, RestoredAt, RestoredBy, LENGTH(OriginalData) AS DataSize "
                + "FROM specification_trash ORDER BY ID DESC LIMIT ?");
        pst.setInt(1, Math.max(1, limit));
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<String, Object>();
                row.put("id", Long.valueOf(rs.getLong("ID")));
                row.put("specName", safeStr(rs, "SpecName"));
                row.put("deletedBy", safeStr(rs, "DeletedBy"));
                row.put("deletedAt", String.valueOf(rs.getTimestamp("DeletedAt")));
                Object restored = rs.getTimestamp("RestoredAt");
                row.put("restoredAt", restored == null ? null : String.valueOf(restored));
                row.put("restoredBy", safeStr(rs, "RestoredBy"));
                row.put("dataSize", Integer.valueOf(safeInt(rs, "DataSize", 0)));
                out.add(row);
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Нормы (spc_map_table) и справочники
    // ------------------------------------------------------------------
    /** Нормы спецификации: spc_map_table (Parameter/Max/Min/Code) или построение из строки. */
    public static List<Map<String, Object>> spcMap(Connection conn, String specName) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        if (tableExists(conn, "spc_map_table")) {
            PreparedStatement pst = conn.prepareStatement("SELECT * FROM spc_map_table ORDER BY ID");
            ResultSet rs = null;
            try {
                rs = pst.executeQuery();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<String, Object>();
                    row.put("parameter", safeStr(rs, "Parameter"));
                    row.put("max", optDouble(rs, "Max", null));
                    row.put("min", optDouble(rs, "Min", null));
                    row.put("code", safeStr(rs, "Code"));
                    out.add(row);
                }
            } finally {
                closeQuietly(rs, pst, null);
            }
        }
        if (out.isEmpty() && specName != null && specName.trim().length() > 0) {
            Map<String, Object> spec = loadSpecByName(conn, specName.trim());
            if (spec != null && spec.get("params") instanceof List) {
                List<?> params = (List<?>) spec.get("params");
                for (Object o : params) {
                    if (!(o instanceof Map)) {
                        continue;
                    }
                    Map<?, ?> p = (Map<?, ?>) o;
                    Map<String, Object> n = new HashMap<String, Object>();
                    n.put("parameter", strOrEmpty(p.get("key")));
                    n.put("max", p.get("max"));
                    n.put("min", p.get("min"));
                    n.put("code", strOrEmpty(p.get("section")));
                    out.add(n);
                }
            }
        }
        return out;
    }

    /** Справочники редактора. Отсутствующие таблицы/колонки пропускаются. */
    public static Map<String, Object> lookups(Connection conn) throws SQLException {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        for (int i = 0; i < LOOKUP_TABLES.length; i++) {
            String table = LOOKUP_TABLES[i][0];
            String col = LOOKUP_TABLES[i][1];
            String key = LOOKUP_TABLES[i][2];
            if (!tableExists(conn, table)) {
                continue;
            }
            Set<String> cols = getTableColumns(conn, table);
            String realCol = null;
            if (cols.contains(col)) {
                realCol = col;
            } else {
                for (String c : cols) {
                    if (c.equalsIgnoreCase(col) || c.equalsIgnoreCase("Name") || c.equalsIgnoreCase("Type")) {
                        realCol = c;
                        break;
                    }
                }
            }
            if (realCol == null) {
                continue;
            }
            PreparedStatement pst = conn.prepareStatement("SELECT DISTINCT `" + realCol + "` FROM `" + table
                    + "` WHERE `" + realCol + "` IS NOT NULL ORDER BY 1 LIMIT 500");
            ResultSet rs = null;
            try {
                rs = pst.executeQuery();
                List<String> vals = new ArrayList<String>();
                while (rs.next()) {
                    String v = rs.getString(1);
                    if (v != null && v.trim().length() > 0) {
                        vals.add(v.trim());
                    }
                }
                if (!vals.isEmpty()) {
                    out.put(key, vals);
                }
            } finally {
                closeQuietly(rs, pst, null);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Вспомогательное
    // ------------------------------------------------------------------
    private static String join(List<String> parts, String sep) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                sb.append(sep);
            }
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    private SpecEditorService() {
    }
}
