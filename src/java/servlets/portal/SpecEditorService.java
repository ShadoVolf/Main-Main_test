package servlets.portal;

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
import java.util.Set;

import static servlets.portal.PortalUtil.closeQuietly;
import static servlets.portal.PortalUtil.firstNonEmpty;
import static servlets.portal.PortalUtil.getColumnTypes;
import static servlets.portal.PortalUtil.getTableColumns;
import static servlets.portal.PortalUtil.objDouble;
import static servlets.portal.PortalUtil.safeStr;
import static servlets.portal.PortalUtil.strOrEmpty;
import static servlets.portal.PortalUtil.tableExists;
import static servlets.portal.PortalUtil.truncate;

/**
 * Редактор спецификаций (порт DashBoard/SpecEditor).
 *
 * Контракт совпадает с готовым фронтендом SpecEditorView (web/assets):
 *   {
 *     id, code, name, resonatorType, korpus, freqNominalMHz, loadType,
 *     graphF, tchType, ampUnit, itTempA, itTempB, tmBegin, tmEnd,
 *     tbBegin, tbEnd, updatedAt, author,
 *     params: [ {key, section, group, label, unit, enabled, min, max, temp} ]
 *   }
 *
 * params строятся из spc_map_table (Parameter_Name / Use / Max / Min / Note_mini)
 * и значений строки specification — как Make_Measure.load_spc_map в Python:
 * параметр «включён», если колонка-флаг Use = 1; min/max берутся из колонок
 * Min/Max соответственно.
 */
public final class SpecEditorService {

    private static final String SPEC_TABLE = "specification";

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

    /** Колонка-флаг (Use) -> секция редактора. */
    private static final String[][] COLUMN_SECTION = {
        // nu_params
        {"Ft", "nu_params"}, {"R", "nu_params"}, {"Q", "nu_params"},
        {"C0", "nu_params"}, {"Cq", "nu_params"}, {"L", "nu_params"},
        {"Fmx", "nu_params"}, {"Fmn", "nu_params"}, {"Fptp", "nu_params"},
        {"Fptp_2", "nu_params"}, {"F", "nu_params"}, {"F0FL", "nu_params"},
        {"Fmaxm", "nu_params"}, {"Rmx", "nu_params"}, {"Rmn", "nu_params"},
        {"Rb", "nu_params"}, {"Rc_Rb", "nu_params"}, {"C0_C1", "nu_params"},
        {"C1_2C0", "nu_params"}, {"FtVP", "nu_params"}, {"Ftgk", "nu_params"},
        {"Rtgk", "nu_params"},
        // tch_params
        {"Tmax", "tch_params"}, {"Tmin", "tch_params"}, {"TurnOver", "tch_params"},
        {"S", "tch_params"}, {"M", "tch_params"}, {"FTx", "tch_params"},
        {"Ft1", "tch_params"}, {"Ft2", "tch_params"}, {"Ft3", "tch_params"},
        {"Ft4", "tch_params"}, {"RR", "tch_params"}, {"Rmax-Rmin", "tch_params"},
        {"RR2", "tch_params"}, {"RR3", "tch_params"}, {"RR4", "tch_params"},
        {"RR5", "tch_params"},
        // extra
        {"Old1", "extra"}, {"Old2", "extra"}, {"Old2n", "extra"}, {"Old3", "extra"},
        {"Jump", "extra"}, {"JumpP", "extra"}, {"MonoT", "extra"},
        // rt
        {"Imax", "rt"}, {"Iust", "rt"}, {"Uust_1", "rt"}, {"Uust_2", "rt"},
        {"Uust_3", "rt"}, {"DF_Time_1", "rt"}, {"DF_Time_2", "rt"}, {"DF_Time_3", "rt"},
        // spur
        {"Rsp1", "spur"}, {"Rsp2", "spur"}, {"Rsp3", "spur"},
        {"Spur_F_1_use", "spur"}, {"Spur_F_2_use", "spur"}, {"Spur_F_3_use", "spur"},
        // phase
        {"Shum", "phase"}, {"Shum1", "phase"}, {"Shum2", "phase"},
        {"Shum3", "phase"}, {"Shum4", "phase"}
    };

    /** Колонка-флаг (Use) -> колонка температуры (T) для отображения. */
    private static final String[][] T_COLUMN = {
        {"Ft", "Tnastr"}, {"R", "Tpar"}, {"Q", "Tq"}, {"C0", "Tc0"},
        {"Cq", "Tcq"}, {"L", "Lt"}, {"S", "Tnakl"}, {"FTx", "FTxt"},
        {"Ft1", "Ft1t"}, {"Ft2", "Ft2t"}, {"Ft3", "Ft3t"}, {"Ft4", "Ft4t"},
        {"Rb", "RbT"}, {"C0_C1", "C0_C1_T"}, {"C1_2C0", "C1_2C0T"},
        {"Old1", "Told1"}, {"Old2n", "Told2"}, {"Old3", "Told3"},
        {"Shum", "ShOT"}, {"Shum1", "Sh1OT"}, {"Shum2", "Sh2OT"},
        {"Shum3", "Sh3OT"}, {"Shum4", "Sh4OT"},
        {"Imax", "Imax_T"}, {"Iust", "Iust_T"},
        {"Uust_1", "Uust_1_T"}, {"Uust_2", "Uust_2_T"}, {"Uust_3", "Uust_3_T"},
        {"DF_Time_1", "DF_Time_1_T"}, {"DF_Time_2", "DF_Time_2_T"}, {"DF_Time_3", "DF_Time_3_T"}
    };

    // ------------------------------------------------------------------
    // Журнал / корзина
    // ------------------------------------------------------------------
    public static void ensureAuxTables(Connection conn) {
        Statement st = null;
        try {
            st = conn.createStatement();
            st.executeUpdate("CREATE TABLE IF NOT EXISTS `specification_log` ("
                    + "`ID` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,"
                    + "`Action` VARCHAR(20) NOT NULL,"
                    + "`SpecName` VARCHAR(255) NOT NULL,"
                    + "`Changes` MEDIUMTEXT,"
                    + "`UserLogin` VARCHAR(255),"
                    + "`DateTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "PRIMARY KEY (`ID`),"
                    + "KEY `idx_spec` (`SpecName`),"
                    + "KEY `idx_dt` (`DateTime`)"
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
                    + "KEY `idx_spec` (`SpecName`)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        } catch (Exception ignored) {
        } finally {
            closeQuietly(st, null);
        }
    }

    private static void log(Connection conn, String action, String specName, String changes, String user) {
        PreparedStatement pst = null;
        try {
            ensureAuxTables(conn);
            pst = conn.prepareStatement("INSERT INTO `specification_log` "
                    + "(`Action`, `SpecName`, `Changes`, `UserLogin`) VALUES (?, ?, ?, ?)");
            pst.setString(1, truncate(action, 20));
            pst.setString(2, truncate(specName, 255));
            pst.setString(3, truncate(changes, 60000));
            pst.setString(4, truncate(user, 255));
            pst.executeUpdate();
        } catch (Exception ignored) {
        } finally {
            closeQuietly(null, pst, null);
        }
    }

    // ------------------------------------------------------------------
    // Справочные данные spc_map_table
    // ------------------------------------------------------------------
    private static List<Map<String, Object>> loadMapTable(Connection conn) {
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        if (!tableExists(conn, "spc_map_table")) {
            return rows;
        }
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            pst = conn.prepareStatement("SELECT `ID`, `Parameter_Name`, `Use`, `Max`, `Min`, `Note_mini`, `Code` "
                    + "FROM `spc_map_table` ORDER BY `ID`");
            rs = pst.executeQuery();
            while (rs.next()) {
                Map<String, Object> m = new HashMap<String, Object>();
                m.put("parameter", strOrEmpty(rs.getString("Parameter_Name")).trim());
                m.put("use", strOrEmpty(rs.getString("Use")).trim());
                m.put("max", strOrEmpty(rs.getString("Max")).trim());
                m.put("min", strOrEmpty(rs.getString("Min")).trim());
                m.put("label", strOrEmpty(rs.getString("Note_mini")).trim());
                m.put("code", Integer.valueOf(safeIntLocal(rs, "Code", 0)));
                rows.add(m);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, null);
        }
        return rows;
    }

    // ------------------------------------------------------------------
    // Список / загрузка
    // ------------------------------------------------------------------
    public static List<Map<String, Object>> listSpecs(Connection conn, String search, int limit) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        if (!tableExists(conn, SPEC_TABLE)) {
            return out;
        }
        List<Map<String, Object>> mapTable = loadMapTable(conn);
        StringBuilder sql = new StringBuilder("SELECT * FROM `").append(SPEC_TABLE).append("`");
        List<Object> params = new ArrayList<Object>();
        if (search != null && search.trim().length() > 0) {
            sql.append(" WHERE `Name` LIKE ?");
            params.add("%" + search.trim() + "%");
        }
        sql.append(" ORDER BY `Name` LIMIT ?");
        params.add(Integer.valueOf(Math.max(1, limit)));

        PreparedStatement pst = conn.prepareStatement(sql.toString());
        ResultSet rs = null;
        try {
            bindSimple(pst, params);
            rs = pst.executeQuery();
            while (rs.next()) {
                out.add(buildDto(rs, mapTable));
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return out;
    }

    public static Map<String, Object> loadSpec(Connection conn, int id) throws SQLException {
        if (!tableExists(conn, SPEC_TABLE)) {
            return null;
        }
        List<Map<String, Object>> mapTable = loadMapTable(conn);
        PreparedStatement pst = conn.prepareStatement("SELECT * FROM `" + SPEC_TABLE + "` WHERE `ID` = ?");
        ResultSet rs = null;
        try {
            pst.setInt(1, id);
            rs = pst.executeQuery();
            if (!rs.next()) {
                return null;
            }
            return buildDto(rs, mapTable);
        } finally {
            closeQuietly(rs, pst, null);
        }
    }

    private static Map<String, Object> buildDto(ResultSet rs, List<Map<String, Object>> mapTable) throws SQLException {
        Map<String, Object> dto = new LinkedHashMap<String, Object>();
        String name = safeStr(rs, "Name");
        dto.put("id", Integer.valueOf(safeIntLocal(rs, "ID", 0)));
        dto.put("code", name);
        dto.put("name", name);
        dto.put("resonatorType", nullToEmpty(safeStr(rs, "NameR")));
        dto.put("korpus", nullToEmpty(safeStr(rs, "Type")));
        dto.put("freqNominalMHz", toNumObj(getVal(rs, "Nominal")));
        dto.put("loadType", nullToEmpty(safeStr(rs, "LoadType")));
        dto.put("graphF", firstNonEmpty(safeStr(rs, "GraphF"), "FS+FL"));
        dto.put("tchType", nullToEmpty(safeStr(rs, "TCHType")));
        dto.put("ampUnit", "");
        dto.put("itTempA", toIntObj(getVal(rs, "IT_Temp_A")));
        dto.put("itTempB", toIntObj(getVal(rs, "IT_Temp_B")));
        dto.put("tmBegin", toIntObj(getVal(rs, "TmBegin")));
        dto.put("tmEnd", toIntObj(getVal(rs, "TmEnd")));
        dto.put("tbBegin", toIntObj(getVal(rs, "TbBegin")));
        dto.put("tbEnd", toIntObj(getVal(rs, "TbEnd")));
        dto.put("updatedAt", nullToEmpty(safeStr(rs, "Solve_Date")));
        dto.put("author", "");

        List<Map<String, Object>> paramsOut = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < mapTable.size(); i++) {
            Map<String, Object> m = mapTable.get(i);
            String param = strOrEmpty(m.get("parameter"));
            String useCol = strOrEmpty(m.get("use"));
            if (param.length() == 0 || useCol.length() == 0) {
                continue;
            }
            // Строки со служебным Use='1' (без имени колонки) пропускаем.
            boolean flag = isFlagSet(getVal(rs, useCol));
            String minCol = strOrEmpty(m.get("min"));
            String maxCol = strOrEmpty(m.get("max"));
            String tCol = tColumnFor(useCol);

            Map<String, Object> p = new LinkedHashMap<String, Object>();
            p.put("key", param);
            p.put("section", sectionFor(useCol));
            p.put("group", sectionLabel(sectionFor(useCol)));
            String lbl = strOrEmpty(m.get("label"));
            p.put("label", lbl.length() > 0 ? lbl : param);
            p.put("unit", "");
            p.put("enabled", Boolean.valueOf(flag));
            p.put("min", minCol.length() > 0 ? toNumObj(getVal(rs, minCol)) : null);
            p.put("max", maxCol.length() > 0 ? toNumObj(getVal(rs, maxCol)) : null);
            p.put("temp", tCol.length() > 0 ? toNumObj(getVal(rs, tCol)) : null);
            paramsOut.add(p);
        }
        dto.put("params", paramsOut);
        return dto;
    }

    // ------------------------------------------------------------------
    // Сохранение / создание
    // ------------------------------------------------------------------
    public static Map<String, Object> saveSpec(Connection conn, int id, Map<String, Object> body, String user) throws SQLException {
        Map<String, String> types = getColumnTypes(conn, SPEC_TABLE);
        Map<String, Object> updates = new LinkedHashMap<String, Object>();
        List<String> changeDesc = new ArrayList<String>();

        collectUpdates(conn, body, types, updates, changeDesc);

        String newName = firstNonEmpty(strOrEmpty(body.get("code")), strOrEmpty(body.get("name")));
        if (newName.length() > 0 && types.containsKey("Name")) {
            updates.put("Name", newName);
            changeDesc.add("Name=" + truncate(newName, 100));
        }

        if (updates.isEmpty()) {
            Map<String, Object> e = new HashMap<String, Object>();
            e.put("error", "Нет полей для сохранения");
            return e;
        }

        StringBuilder sql = new StringBuilder("UPDATE `").append(SPEC_TABLE).append("` SET ");
        List<Object> values = new ArrayList<Object>();
        int idx = 0;
        for (Map.Entry<String, Object> e : updates.entrySet()) {
            if (idx++ > 0) {
                sql.append(", ");
            }
            sql.append("`").append(e.getKey()).append("` = ?");
            values.add(e.getValue());
        }
        sql.append(" WHERE `ID` = ?");
        values.add(Integer.valueOf(id));

        PreparedStatement pst = conn.prepareStatement(sql.toString());
        try {
            bindParams(pst, values);
            pst.executeUpdate();
        } finally {
            closeQuietly(null, pst, null);
        }
        log(conn, "UPDATE", firstNonEmpty(newName, "ID=" + id), joinLines(changeDesc), user);
        return loadSpec(conn, id);
    }

    public static Map<String, Object> createSpec(Connection conn, Map<String, Object> body, String user) throws SQLException {
        Map<String, String> types = getColumnTypes(conn, SPEC_TABLE);
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        List<String> dummy = new ArrayList<String>();
        collectUpdates(conn, body, types, data, dummy);

        String name = firstNonEmpty(strOrEmpty(body.get("code")), strOrEmpty(body.get("name")));
        if (name.length() == 0) {
            throw new SQLException("Название спецификации обязательно");
        }
        if (types.containsKey("Name")) {
            data.put("Name", name);
        }

        // уникальность
        PreparedStatement chk = conn.prepareStatement("SELECT `ID` FROM `" + SPEC_TABLE + "` WHERE `Name` = ? LIMIT 1");
        ResultSet chkRs = null;
        try {
            chk.setString(1, name);
            chkRs = chk.executeQuery();
            if (chkRs.next()) {
                throw new SQLException("Спецификация с названием '" + name + "' уже существует");
            }
        } finally {
            closeQuietly(chkRs, chk, null);
        }

        StringBuilder colsSql = new StringBuilder();
        StringBuilder qs = new StringBuilder();
        List<Object> values = new ArrayList<Object>();
        for (Map.Entry<String, Object> e : data.entrySet()) {
            if (colsSql.length() > 0) {
                colsSql.append(", ");
                qs.append(", ");
            }
            colsSql.append("`").append(e.getKey()).append("`");
            qs.append("?");
            values.add(e.getValue());
        }
        PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO `" + SPEC_TABLE + "` (" + colsSql + ") VALUES (" + qs + ")",
                Statement.RETURN_GENERATED_KEYS);
        ResultSet keys = null;
        int newId = 0;
        try {
            bindParams(pst, values);
            pst.executeUpdate();
            keys = pst.getGeneratedKeys();
            if (keys != null && keys.next()) {
                newId = keys.getInt(1);
            }
        } finally {
            closeQuietly(keys, pst, null);
        }
        log(conn, "CREATE", name, "Создана спецификация", user);
        return loadSpec(conn, newId);
    }

    /** Собирает карту "колонка -> значение" из DTO-тела запроса. */
    private static void collectUpdates(Connection conn, Map<String, Object> body, Map<String, String> types,
            Map<String, Object> out, List<String> changeDesc) {
        putMain(out, types, "NameR", body.get("resonatorType"), changeDesc);
        putMain(out, types, "Type", body.get("korpus"), changeDesc);
        putMain(out, types, "Nominal", body.get("freqNominalMHz"), changeDesc);
        putMain(out, types, "LoadType", body.get("loadType"), changeDesc);
        putMain(out, types, "GraphF", body.get("graphF"), changeDesc);
        putMain(out, types, "TCHType", body.get("tchType"), changeDesc);
        putMain(out, types, "IT_Temp_A", body.get("itTempA"), changeDesc);
        putMain(out, types, "IT_Temp_B", body.get("itTempB"), changeDesc);
        putMain(out, types, "TmBegin", body.get("tmBegin"), changeDesc);
        putMain(out, types, "TmEnd", body.get("tmEnd"), changeDesc);
        putMain(out, types, "TbBegin", body.get("tbBegin"), changeDesc);
        putMain(out, types, "TbEnd", body.get("tbEnd"), changeDesc);

        Object paramsObj = body.get("params");
        if (!(paramsObj instanceof List)) {
            return;
        }
        // карта: parameter -> строка spc_map_table
        List<Map<String, Object>> mapTable = loadMapTable(conn);
        Map<String, Map<String, Object>> byParam = new HashMap<String, Map<String, Object>>();
        for (int i = 0; i < mapTable.size(); i++) {
            Map<String, Object> m = mapTable.get(i);
            byParam.put(strOrEmpty(m.get("parameter")), m);
        }

        List<?> list = (List<?>) paramsObj;
        for (int i = 0; i < list.size(); i++) {
            if (!(list.get(i) instanceof Map)) {
                continue;
            }
            Map<?, ?> p = (Map<?, ?>) list.get(i);
            String key = strOrEmpty(p.get("key"));
            Map<String, Object> m = byParam.get(key);
            if (m == null) {
                continue;
            }
            String useCol = strOrEmpty(m.get("use"));
            String minCol = strOrEmpty(m.get("min"));
            String maxCol = strOrEmpty(m.get("max"));

            // enabled -> колонка-флаг = 1/0
            if (useCol.length() > 0 && types.containsKey(useCol)) {
                boolean enabled = asBool(p.get("enabled"));
                out.put(useCol, Integer.valueOf(enabled ? 1 : 0));
            }
            // min -> колонка Min
            if (minCol.length() > 0 && types.containsKey(minCol) && p.containsKey("min")) {
                Object v = normalizeNum(p.get("min"));
                out.put(minCol, PortalUtil.coerceValue(types.get(minCol), v == null ? "no" : v));
            }
            // max -> колонка Max
            if (maxCol.length() > 0 && types.containsKey(maxCol) && p.containsKey("max")) {
                Object v = normalizeNum(p.get("max"));
                out.put(maxCol, PortalUtil.coerceValue(types.get(maxCol), v == null ? "no" : v));
            }
            // temp -> колонка T (если редактор прислал)
            String tCol = tColumnFor(useCol);
            if (tCol.length() > 0 && types.containsKey(tCol) && p.containsKey("temp")) {
                Object v = normalizeNum(p.get("temp"));
                if (v != null) {
                    out.put(tCol, PortalUtil.coerceValue(types.get(tCol), v));
                }
            }
        }
    }

    private static void putMain(Map<String, Object> out, Map<String, String> types, String col,
            Object value, List<String> changeDesc) {
        if (!types.containsKey(col) || value == null) {
            return;
        }
        Object v = normalizeNum(value);
        out.put(col, PortalUtil.coerceValue(types.get(col), v));
        changeDesc.add(col + "=" + truncate(strOrEmpty(v), 100));
    }

    // ------------------------------------------------------------------
    // Удаление -> корзина
    // ------------------------------------------------------------------
    public static Map<String, Object> deleteSpec(Connection conn, int id, String user) throws SQLException {
        ensureAuxTables(conn);
        Map<String, Object> full = loadSpec(conn, id);
        if (full == null) {
            throw new SQLException("Спецификация ID=" + id + " не найдена");
        }
        String name = strOrEmpty(full.get("name"));

        PreparedStatement sel = conn.prepareStatement("SELECT * FROM `" + SPEC_TABLE + "` WHERE `ID` = ?");
        ResultSet rs = null;
        String json = "{}";
        try {
            sel.setInt(1, id);
            rs = sel.executeQuery();
            if (rs.next()) {
                json = servlets.api.JsonUtil.toJson(PortalUtil.rowToMap(rs));
            }
        } finally {
            closeQuietly(rs, sel, null);
        }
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
        PreparedStatement del = conn.prepareStatement("DELETE FROM `" + SPEC_TABLE + "` WHERE `ID` = ?");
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

    // ------------------------------------------------------------------
    // Нормы для PSI-аналитики: [{parameter,max,min,code}] (только включённые)
    // ------------------------------------------------------------------
    public static List<Map<String, Object>> normsFor(Connection conn, int id) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        Map<String, Object> dto = loadSpec(conn, id);
        if (dto == null || !(dto.get("params") instanceof List)) {
            return out;
        }
        List<?> params = (List<?>) dto.get("params");
        for (int i = 0; i < params.size(); i++) {
            Map<?, ?> p = (Map<?, ?>) params.get(i);
            if (!asBool(p.get("enabled"))) {
                continue;
            }
            Map<String, Object> n = new LinkedHashMap<String, Object>();
            n.put("parameter", strOrEmpty(p.get("key")));
            n.put("min", p.get("min"));
            n.put("max", p.get("max"));
            n.put("code", "");
            out.add(n);
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Справочники
    // ------------------------------------------------------------------
    public static Map<String, Object> lookups(Connection conn) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("resonatorTypes", distinct(conn, "resonatortype", "Type"));
        out.put("korpus", distinct(conn, "korpus", "Korpus"));
        out.put("profiles", distinct(conn, "temperatureprofile", "Name"));
        out.put("tu", distinct(conn, "tu", "TUName"));
        out.put("measureModes", distinct(conn, "measuremode", "ModeName"));
        out.put("tchTypes", distinct(conn, "tch_measure_type", "Name"));
        out.put("approxTypes", distinct(conn, "spc_approx_type", "Name"));
        out.put("intervalTypes", distinct(conn, "spc_interval_type", "Name"));
        out.put("printTypes", distinct(conn, "print", "Name"));
        return out;
    }

    private static List<String> distinct(Connection conn, String table, String col) {
        List<String> vals = new ArrayList<String>();
        if (!tableExists(conn, table)) {
            return vals;
        }
        Set<String> cols = getTableColumns(conn, table);
        String real = null;
        for (String c : cols) {
            if (c.equalsIgnoreCase(col)) {
                real = c;
                break;
            }
        }
        if (real == null) {
            return vals;
        }
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            pst = conn.prepareStatement("SELECT DISTINCT `" + real + "` FROM `" + table
                    + "` WHERE `" + real + "` IS NOT NULL ORDER BY 1 LIMIT 1000");
            rs = pst.executeQuery();
            while (rs.next()) {
                String v = rs.getString(1);
                if (v != null && v.trim().length() > 0) {
                    vals.add(v.trim());
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, null);
        }
        return vals;
    }

    // ------------------------------------------------------------------
    // Вспомогательное
    // ------------------------------------------------------------------
    private static String sectionFor(String col) {
        for (int i = 0; i < COLUMN_SECTION.length; i++) {
            if (COLUMN_SECTION[i][0].equalsIgnoreCase(col)) {
                return COLUMN_SECTION[i][1];
            }
        }
        return "other";
    }

    private static String sectionLabel(String key) {
        for (int i = 0; i < SECTION_ORDER.length; i++) {
            if (SECTION_ORDER[i][0].equals(key)) {
                return SECTION_ORDER[i][1];
            }
        }
        return "Прочее";
    }

    private static String tColumnFor(String useCol) {
        for (int i = 0; i < T_COLUMN.length; i++) {
            if (T_COLUMN[i][0].equalsIgnoreCase(useCol)) {
                return T_COLUMN[i][1];
            }
        }
        return "";
    }

    private static Object getVal(ResultSet rs, String col) {
        if (col == null || col.length() == 0) {
            return null;
        }
        try {
            return rs.getObject(col);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static boolean isFlagSet(Object v) {
        if (v == null) {
            return false;
        }
        if (v instanceof Boolean) {
            return ((Boolean) v).booleanValue();
        }
        String s = String.valueOf(v).trim();
        if (s.equalsIgnoreCase("true")) {
            return true;
        }
        try {
            return Double.parseDouble(s) != 0.0;
        } catch (Exception ignored) {
        }
        return false;
    }

    private static boolean asBool(Object v) {
        if (v == null) {
            return false;
        }
        if (v instanceof Boolean) {
            return ((Boolean) v).booleanValue();
        }
        String s = String.valueOf(v).trim();
        return s.equalsIgnoreCase("true") || s.equals("1") || s.equalsIgnoreCase("yes");
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static Integer toIntObj(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number) {
            return Integer.valueOf(((Number) v).intValue());
        }
        String s = String.valueOf(v).trim();
        if (s.length() == 0 || s.equalsIgnoreCase("no")) {
            return null;
        }
        try {
            return Integer.valueOf((int) Math.round(Double.parseDouble(s.replace(',', '.'))));
        } catch (Exception ex) {
            return null;
        }
    }

    private static Object toNumObj(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Number) {
            double d = ((Number) v).doubleValue();
            return Double.valueOf(d);
        }
        String s = String.valueOf(v).trim();
        if (s.length() == 0 || s.equalsIgnoreCase("no")) {
            return null;
        }
        try {
            return Double.valueOf(Double.parseDouble(s.replace(',', '.')));
        } catch (Exception ex) {
            return null;
        }
    }

    /** Приводит число к строке без хвоста ".0" (для CHAR-колонок норм). */
    private static Object normalizeNum(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof Boolean) {
            return v;
        }
        if (v instanceof Integer || v instanceof Long) {
            return String.valueOf(((Number) v).longValue());
        }
        if (v instanceof Number) {
            double d = ((Number) v).doubleValue();
            if (d == Math.rint(d)) {
                return String.valueOf((long) d);
            }
            return String.valueOf(d);
        }
        return v;
    }

    private static void bindSimple(PreparedStatement pst, List<Object> values) throws SQLException {
        for (int i = 0; i < values.size(); i++) {
            Object p = values.get(i);
            if (p instanceof Integer) {
                pst.setInt(i + 1, ((Integer) p).intValue());
            } else {
                pst.setString(i + 1, String.valueOf(p));
            }
        }
    }

    private static void bindParams(PreparedStatement pst, List<Object> values) throws SQLException {
        for (int i = 0; i < values.size(); i++) {
            Object v = values.get(i);
            if (v == null) {
                pst.setNull(i + 1, java.sql.Types.NULL);
            } else if (v instanceof Integer) {
                pst.setInt(i + 1, ((Integer) v).intValue());
            } else if (v instanceof Double) {
                pst.setDouble(i + 1, ((Double) v).doubleValue());
            } else if (v instanceof Long) {
                pst.setLong(i + 1, ((Long) v).longValue());
            } else {
                pst.setString(i + 1, String.valueOf(v));
            }
        }
    }

    private static int safeIntLocal(ResultSet rs, String col, int def) {
        try {
            Object v = rs.getObject(col);
            if (v == null) {
                return def;
            }
            if (v instanceof Number) {
                return ((Number) v).intValue();
            }
            return (int) Math.round(Double.parseDouble(String.valueOf(v).replace(',', '.').trim()));
        } catch (Exception ex) {
            return def;
        }
    }

    private static String joinLines(List<String> parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    private SpecEditorService() {
    }
}
