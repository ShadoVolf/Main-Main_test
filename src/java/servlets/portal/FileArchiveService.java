package servlets.portal;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static servlets.portal.PortalUtil.closeQuietly;
import static servlets.portal.PortalUtil.safeInt;
import static servlets.portal.PortalUtil.safeStr;
import static servlets.portal.PortalUtil.tableExists;

/**
 * Файловый архив установок (восстановление страницы старого сервера).
 *
 * Таблица archive_files: Name, Size, MD5, dater, Year, Date, Month, Path, Machine.
 * Скачивание: файл лежит на диске по пути Path + Name (//Archive//<folder>/<mask>.zip).
 * Логика фильтров как в исходном ArchiveData/ArchiveFiltr (Год -> Месяц -> Дата ->
 * Установка, постранично по 200 записей), реализация — сервис + REST API.
 */
public final class FileArchiveService {

    public static final int PAGE_SIZE = 200;

    // ------------------------------------------------------------------
    // Списки фильтров (каскад как в старом ArchiveData)
    // ------------------------------------------------------------------
    public static Map<String, Object> filterOptions(Connection conn) throws SQLException {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("years", distinct(conn, "Year"));
        out.put("machines", distinct(conn, "Machine"));
        return out;
    }

    private static List<String> distinct(Connection conn, String col) throws SQLException {
        List<String> out = new ArrayList<String>();
        if (!tableExists(conn, "archive_files")) {
            return out;
        }
        PreparedStatement pst = conn.prepareStatement(
                "SELECT DISTINCT `" + col + "` FROM archive_files WHERE `" + col + "` IS NOT NULL ORDER BY 1 DESC LIMIT 200");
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

    // ------------------------------------------------------------------
    // Постраничная таблица
    // ------------------------------------------------------------------
    public static Map<String, Object> table(Connection conn, String year, String month, String date,
            String machine, int page) throws SQLException {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        result.put("rows", rows);
        result.put("pages", Integer.valueOf(0));
        result.put("page", Integer.valueOf(Math.max(1, page)));
        if (!tableExists(conn, "archive_files")) {
            result.put("error", "Таблица archive_files отсутствует в базе");
            return result;
        }

        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> params = new ArrayList<Object>();
        appendEq(where, params, "Year", year);
        appendEq(where, params, "Month", month);
        appendEq(where, params, "Date", date);
        appendEq(where, params, "Machine", machine);

        // всего страниц (как PageCount.getPageCount(filtr, 200))
        int total = 0;
        PreparedStatement cnt = conn.prepareStatement("SELECT COUNT(*) FROM archive_files" + where);
        ResultSet crs = null;
        try {
            for (int i = 0; i < params.size(); i++) {
                cnt.setString(i + 1, String.valueOf(params.get(i)));
            }
            crs = cnt.executeQuery();
            if (crs.next()) {
                total = crs.getInt(1);
            }
        } finally {
            closeQuietly(crs, cnt, null);
        }
        int pages = (total + PAGE_SIZE - 1) / PAGE_SIZE;
        result.put("total", Integer.valueOf(total));
        result.put("pages", Integer.valueOf(pages));

        int p = Math.max(1, page);
        if (p > pages && pages > 0) {
            p = pages;
        }
        PreparedStatement pst = conn.prepareStatement(
                "SELECT * FROM archive_files" + where + " ORDER BY ID DESC LIMIT ? OFFSET ?");
        ResultSet rs = null;
        try {
            int idx = 1;
            for (int i = 0; i < params.size(); i++) {
                pst.setString(idx++, String.valueOf(params.get(i)));
            }
            pst.setInt(idx++, PAGE_SIZE);
            pst.setInt(idx, (p - 1) * PAGE_SIZE);
            rs = pst.executeQuery();
            while (rs.next()) {
                rows.add(mapRow(rs));
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        result.put("page", Integer.valueOf(p));
        return result;
    }

    private static void appendEq(StringBuilder where, List<Object> params, String col, String value) {
        if (value == null || value.trim().length() == 0 || "Все".equals(value)) {
            return;
        }
        where.append(" AND `").append(col).append("` = ?");
        params.add(value.trim());
    }

    private static Map<String, Object> mapRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<String, Object>();
        row.put("id", Integer.valueOf(safeInt(rs, "ID", 0)));
        row.put("name", safeStr(rs, "Name"));
        row.put("size", safeStr(rs, "Size"));
        row.put("md5", safeStr(rs, "MD5"));
        row.put("dater", safeStr(rs, "dater"));
        row.put("year", safeStr(rs, "Year"));
        row.put("month", safeStr(rs, "Month"));
        row.put("date", safeStr(rs, "Date"));
        row.put("machine", safeStr(rs, "Machine"));
        row.put("path", safeStr(rs, "Path"));
        row.put("downloadable", Boolean.valueOf(resolveFile(rs) != null));
        return row;
    }

    // ------------------------------------------------------------------
    // Разрешение пути файла (чистая логика — покрыта тестами)
    // ------------------------------------------------------------------
    /**
     * Строит локальный путь из колонок Path и Name. Возвращает null, если путь
     * небезопасен (path traversal) или пуст. Поддерживает UNC-пути //Archive//...
     */
    public static String buildFilePath(String pathCol, String nameCol) {
        String path = pathCol == null ? "" : pathCol.trim();
        String name = nameCol == null ? "" : nameCol.trim();
        if (name.length() == 0) {
            return null;
        }
        // защита от traversal: имя файла не должно содержать разделителей и ..
        if (name.contains("..") || name.contains("/") || name.contains("\\")) {
            return null;
        }
        if (path.contains("..")) {
            return null;
        }
        // //Archive//folder или \\Archive\folder -> части пути без пустых элементов
        String[] parts = path.replace("\\", "/").split("/");
        StringBuilder dir = new StringBuilder();
        for (String part : parts) {
            if (part.trim().length() > 0) {
                if (dir.length() > 0) {
                    dir.append('/');
                }
                dir.append(part.trim());
            }
        }
        String dirStr = dir.toString();
        if (dirStr.length() == 0) {
            return name;
        }
        return dirStr + "/" + name;
    }

    /** Ищет файл по базе (Path+Name) и возможным корням архива. */
    public static File resolveFile(Connection conn, int id) throws SQLException {
        PreparedStatement pst = conn.prepareStatement("SELECT Name, Path FROM archive_files WHERE ID = ?");
        pst.setInt(1, id);
        ResultSet rs = null;
        String relative;
        try {
            rs = pst.executeQuery();
            if (!rs.next()) {
                return null;
            }
            relative = buildFilePath(rs.getString("Path"), rs.getString("Name"));
            if (relative == null) {
                return null;
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return locateFile(relative);
    }

    /**
     * Ищет относительный путь в вероятных корнях файлового архива:
     * 1) системное свойство npk2.archive.root;
     * 2) //Archive/<rel> (UNC как в исходных данных);
     * 3) <user.dir>/<rel>;
     * 4) <catalina.base>/Archive/<rel>.
     */
    public static File locateFile(String relative) {
        if (relative == null || relative.trim().length() == 0) {
            return null;
        }
        String rel = relative.replace("\\", "/");
        List<String> roots = new ArrayList<String>();
        String sysRoot = System.getProperty("npk2.archive.root");
        if (sysRoot != null && sysRoot.trim().length() > 0) {
            roots.add(sysRoot);
        }
        roots.add("Archive");
        roots.add(System.getProperty("user.dir", "."));
        String catalina = System.getProperty("catalina.base");
        if (catalina != null && catalina.trim().length() > 0) {
            roots.add(catalina + "/Archive");
        }
        for (int i = 0; i < roots.size(); i++) {
            String root = roots.get(i);
            if (root == null) {
                continue;
            }
            File f = new File(root, rel);
            if (f.isFile() && f.canRead()) {
                return f;
            }
        }
        // UNC-путь как есть (//Archive/folder/file.zip)
        File unc = new File("/" + rel);
        if (unc.isFile() && unc.canRead()) {
            return unc;
        }
        return null;
    }

    public static File resolveFile(ResultSet rs) {
        try {
            String rel = buildFilePath(rs.getString("Path"), rs.getString("Name"));
            return rel == null ? null : locateFile(rel);
        } catch (Exception ex) {
            return null;
        }
    }

    // ------------------------------------------------------------------
    // Стриминг скачивания
    // ------------------------------------------------------------------
    public static void download(File file, String downloadName, javax.servlet.http.HttpServletResponse resp) throws IOException {
        resp.setContentType("application/zip");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + sanitizeDownloadName(downloadName) + "\"");
        if (file.length() <= Integer.MAX_VALUE) {
            resp.setContentLength((int) file.length());
        }
        FileInputStream in = null;
        OutputStream out = null;
        try {
            in = new FileInputStream(file);
            out = resp.getOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            out.flush();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    /** Чистит имя скачиваемого файла (только безопасные символы). */
    public static String sanitizeDownloadName(String name) {
        if (name == null || name.trim().length() == 0) {
            return "archive.zip";
        }
        String s = name.trim().replaceAll("[^A-Za-z0-9._\\-А-Яа-яЁё]", "_");
        if (s.contains("..")) {
            s = s.replace("..", "_");
        }
        return s.length() > 150 ? s.substring(s.length() - 150) : s;
    }

    /** Краткая статистика архива для шапки страницы. */
    public static Map<String, Object> stats(Connection conn) throws SQLException {
        Map<String, Object> t = new HashMap<String, Object>();
        if (!tableExists(conn, "archive_files")) {
            t.put("total", Integer.valueOf(0));
            t.put("machines", Integer.valueOf(0));
            return t;
        }
        PreparedStatement pst = conn.prepareStatement(
                "SELECT COUNT(*) AS Total, COUNT(DISTINCT Machine) AS Machines, MAX(dater) AS LastDater FROM archive_files");
        ResultSet rs = null;
        try {
            rs = pst.executeQuery();
            if (rs.next()) {
                t.put("total", Integer.valueOf(safeInt(rs, "Total", 0)));
                t.put("machines", Integer.valueOf(safeInt(rs, "Machines", 0)));
                t.put("lastDater", safeStr(rs, "LastDater"));
            }
        } finally {
            closeQuietly(rs, pst, null);
        }
        return t;
    }

    private FileArchiveService() {
    }
}
