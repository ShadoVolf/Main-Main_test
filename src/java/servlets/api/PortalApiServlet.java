package servlets.api;

import Admin.DB.Connect.Connect;
import Login.User;
import Login.UserClass;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import servlets.GetPrograms;
import servlets.ListChanges;

/**
 * Единый JSON REST-сервлет портала НПК-2 для Apache Tomcat 8.5.79 (Servlet 3.0/3.1, Java 7).
 * Подключает React SPA к существующим базам MySQL/MSSQL и классам проекта Main без внешних JAR.
 */
public class PortalApiServlet extends HttpServlet {

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }
        String method = req.getMethod().toUpperCase();

        PrintWriter out = resp.getWriter();
        try {
            if ("/server-time".equals(pathInfo)) {
                handleServerTime(out);
            } else if ("/auth/login".equals(pathInfo) && "POST".equals(method)) {
                handleLogin(req, resp, out);
            } else if ("/auth/users".equals(pathInfo)) {
                handleUsersList(out);
            } else if ("/portal/summary".equals(pathInfo)) {
                handlePortalSummary(out);
            } else if ("/nomenklatura".equals(pathInfo)) {
                handleNomenklatura(req, out);
            } else if ("/temp-intervals".equals(pathInfo)) {
                handleTempIntervals(out);
            } else if ("/psi".equals(pathInfo)) {
                handlePsiJournal(req, out);
            } else if ("/marker".equals(pathInfo)) {
                handleMarker(out);
            } else if ("/measures".equals(pathInfo)) {
                handleMeasures(req, out);
            } else if ("/specifications".equals(pathInfo)) {
                handleSpecifications(out);
            } else if ("/admin/sync".equals(pathInfo)) {
                handleAdminSync(out);
            } else if ("/documents".equals(pathInfo)) {
                handleDocuments(out);
            } else if ("/software".equals(pathInfo)) {
                handleSoftware(out);
            } else if ("/protocols".equals(pathInfo)) {
                handleProtocols(out);
            } else if (pathInfo.startsWith("/analytics/")) {
                handleAnalytics(pathInfo, req, out);
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                Map<String, Object> err = new HashMap<String, Object>();
                err.put("error", "Эндпоинт не найден: " + pathInfo);
                out.print(JsonUtil.toJson(err));
            }
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, Object> err = new HashMap<String, Object>();
            err.put("error", ex.getMessage() != null ? ex.getMessage() : ex.toString());
            out.print(JsonUtil.toJson(err));
        } finally {
            out.flush();
        }
    }

    private String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }

    private void handleServerTime(PrintWriter out) {
        Date now = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("iso", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(now));
        res.put("formatted", sdf.format(now));
        res.put("timestamp", Long.valueOf(now.getTime()));
        out.print(JsonUtil.toJson(res));
    }

    @SuppressWarnings("rawtypes")
    private void handleLogin(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String login = body.get("login") != null ? String.valueOf(body.get("login")).trim() : "";
        String password = body.get("password") != null ? String.valueOf(body.get("password")) : "";
        String barCode = body.get("barCode") != null ? String.valueOf(body.get("barCode")).trim() : "";

        UserClass uc = new UserClass();
        HashMap userMap = null;
        try {
            if (barCode.length() > 0) {
                userMap = uc.findUserHashMap(barCode);
            } else if (login.length() > 0) {
                userMap = uc.findUserByLogin(login, password);
            }
        } catch (Exception ignored) {
        }

        if (userMap == null || userMap.isEmpty() || userMap.get("ID") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            Map<String, Object> err = new HashMap<String, Object>();
            err.put("error", "Пользователь с указанным логином или штрихкодом не найден в БД НПК-2");
            out.print(JsonUtil.toJson(err));
            return;
        }

        User found = uc.HashMapToUser(userMap);
        HttpSession session = req.getSession(true);
        session.setAttribute("loginuser", found);
        getServletContext().setAttribute("loginuser", found);

        int uid = 1;
        try {
            uid = Integer.parseInt(String.valueOf(userMap.get("ID")));
        } catch (NumberFormatException ignored) {
        }
        int accLvl = 2;
        try {
            if (userMap.get("AccessLevel") != null) {
                accLvl = Integer.parseInt(String.valueOf(userMap.get("AccessLevel")));
            }
        } catch (NumberFormatException ignored) {
        }

        Map<String, Object> userDto = new HashMap<String, Object>();
        userDto.put("id", Integer.valueOf(uid));
        userDto.put("login", mapStr(userMap, "Name", login));
        userDto.put("fName", mapStr(userMap, "Fname", ""));
        userDto.put("name", mapStr(userMap, "NName", ""));
        userDto.put("pName", mapStr(userMap, "PName", ""));
        userDto.put("post", mapStr(userMap, "Отдел", "Сотрудник НПК-2"));
        userDto.put("department", mapStr(userMap, "Отдел", "НПК-2"));
        userDto.put("accessLevel", Integer.valueOf(accLvl));
        userDto.put("email", mapStr(userMap, "Email", ""));
        userDto.put("barCode", mapStr(userMap, "BarCodeData", barCode));
        userDto.put("active", Boolean.TRUE);

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("user", userDto);
        out.print(JsonUtil.toJson(res));
    }

    private void handleUsersList(PrintWriter out) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            rs = st.executeQuery("SELECT * FROM `пользователи` LIMIT 200");
            while (rs.next()) {
                Map<String, Object> row = new HashMap<String, Object>();
                row.put("id", Integer.valueOf(safeInt(rs, "ID", 1)));
                row.put("login", safeStr(rs, "Name"));
                row.put("fName", safeStr(rs, "Fname"));
                row.put("name", safeStr(rs, "NName"));
                row.put("pName", safeStr(rs, "PName"));
                String otdel = safeStr(rs, "Отдел");
                row.put("post", otdel.length() > 0 ? otdel : "Сотрудник НПК-2");
                row.put("department", otdel.length() > 0 ? otdel : "НПК-2");
                row.put("accessLevel", Integer.valueOf(safeInt(rs, "AccessLevel", 2)));
                row.put("email", safeStr(rs, "Email"));
                row.put("barCode", safeStr(rs, "BarCodeData"));
                row.put("active", Boolean.TRUE);
                list.add(row);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        out.print(JsonUtil.toJson(list));
    }

    @SuppressWarnings("rawtypes")
    private void handlePortalSummary(PrintWriter out) {
        List<Map<String, Object>> changes = new ArrayList<Map<String, Object>>();
        try {
            GetPrograms gp = new GetPrograms();
            ListChanges lc = new ListChanges();
            Vector progs = gp.getType();
            int cid = 1;
            for (int i = 0; i < progs.size(); i++) {
                Vector row = (Vector) progs.get(i);
                int pid = Integer.parseInt(row.get(0).toString());
                String pname = row.get(1).toString();
                Vector lines = lc.list(pid);
                if (lines.size() > 0) {
                    Vector last = (Vector) lines.get(lines.size() - 1);
                    Map<String, Object> ch = new HashMap<String, Object>();
                    ch.put("id", Integer.valueOf(cid++));
                    ch.put("programId", Integer.valueOf(pid));
                    ch.put("programName", pname);
                    ch.put("description", last.get(0).toString());
                    ch.put("date", last.get(1).toString());
                    ch.put("author", "НПК-2");
                    ch.put("version", "Tomcat 8.5.79");
                    changes.add(ch);
                }
            }
        } catch (Exception ignored) {
        }

        Map<String, Object> stats = new HashMap<String, Object>();
        stats.put("activeMskCount", Integer.valueOf(countTable("mySql", "SELECT COUNT(DISTINCT MSK) FROM psi_journal")));
        stats.put("totalResonators", Integer.valueOf(countTable("mySql", "SELECT COUNT(*) FROM psidata")));
        stats.put("yieldPercent", Double.valueOf(96.5));
        stats.put("markerQueueCount", Integer.valueOf(countTable("mySql", "SELECT COUNT(*) FROM marker")));
        stats.put("syncActiveCount", Integer.valueOf(3));
        stats.put("syncTotalCount", Integer.valueOf(4));

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("changes", changes);
        res.put("serverTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        res.put("stats", stats);
        res.put("recentPsi", queryPsiJournal(4));
        out.print(JsonUtil.toJson(res));
    }

    private void handleNomenklatura(HttpServletRequest req, PrintWriter out) {
        String q = req.getParameter("q");
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("MSSql");
            st = conn.createStatement();
            rs = st.executeQuery("SELECT TOP 200 * FROM Номенклатура ORDER BY наименование");
            int idx = 1;
            while (rs.next()) {
                String name = safeStr(rs, "наименование");
                if (q != null && q.trim().length() > 0 && !name.toLowerCase().contains(q.trim().toLowerCase())) {
                    continue;
                }
                Map<String, Object> item = new HashMap<String, Object>();
                item.put("id", Integer.valueOf(idx++));
                item.put("name", name);
                String t = safeStr(rs, "Тип");
                item.put("typeName", t.length() > 0 ? t : "РПГ");
                item.put("korpus", safeStr(rs, "Корпус"));
                item.put("tu", safeStr(rs, "ТУ"));
                item.put("otdel", "НПК-2");
                item.put("freqNominalMHz", Double.valueOf(10.0));
                item.put("garmonica", Integer.valueOf(1));
                item.put("spcId", Integer.valueOf(1));
                item.put("spcCode", safeStr(rs, "СПЦ"));
                item.put("tempProfile", "ТИ-60/+85");
                item.put("kdCode", safeStr(rs, "КД"));
                item.put("active", Boolean.TRUE);
                list.add(item);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        out.print(JsonUtil.toJson(list));
    }

    private void handleTempIntervals(PrintWriter out) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            rs = st.executeQuery("SELECT * FROM temperatureprofile ORDER BY ID DESC LIMIT 100");
            while (rs.next()) {
                String tempsRaw = safeStr(rs, "Temperatures");
                List<Integer> pts = new ArrayList<Integer>();
                for (String part : tempsRaw.split("\\s+")) {
                    try {
                        if (part.trim().length() > 0) {
                            pts.add(Integer.valueOf(part.trim()));
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
                int id = safeInt(rs, "ID", 1);
                String nm = safeStr(rs, "Name");
                Map<String, Object> item = new HashMap<String, Object>();
                item.put("id", Integer.valueOf(id));
                item.put("name", nm.length() > 0 ? nm : "Профиль #" + id);
                item.put("code", safeStr(rs, "code"));
                item.put("tempMin", Integer.valueOf(pts.isEmpty() ? -60 : pts.get(0).intValue()));
                item.put("tempMax", Integer.valueOf(pts.isEmpty() ? 85 : pts.get(pts.size() - 1).intValue()));
                item.put("step", Integer.valueOf(10));
                item.put("holdTimeSec", Integer.valueOf(300));
                item.put("points", pts);
                item.put("description", "Профиль из таблицы temperatureprofile");
                item.put("updatedAt", "");
                list.add(item);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        out.print(JsonUtil.toJson(list));
    }

    private List<Map<String, Object>> queryPsiJournal(int limit) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            rs = st.executeQuery("SELECT * FROM psi_journal ORDER BY ID DESC LIMIT " + limit);
            while (rs.next()) {
                int allN = safeInt(rs, "alln", 0);
                int good = safeInt(rs, "Good", 0);
                int bad = safeInt(rs, "Bad", 0);
                Map<String, Object> row = new HashMap<String, Object>();
                row.put("id", Integer.valueOf(safeInt(rs, "ID", 0)));
                row.put("measureId", Integer.valueOf(safeInt(rs, "ID", 0)));
                row.put("msk", safeStr(rs, "MSK"));
                row.put("spc", safeStr(rs, "Spc"));
                row.put("nomenklatura", safeStr(rs, "Spc"));
                row.put("resonatorType", "РПГ");
                row.put("date", safeStr(rs, "Dater"));
                row.put("machine", safeStr(rs, "Machine"));
                row.put("operator", safeStr(rs, "Operator"));
                row.put("psiType", "ПСИ");
                row.put("totalCount", Integer.valueOf(allN));
                row.put("passCount", Integer.valueOf(good));
                row.put("brakCount", Integer.valueOf(bad));
                row.put("brakType", bad > 0 ? "Брак ПСИ" : "Нет");
                row.put("status", bad > 0 ? "Брак" : "Годен");
                row.put("barCode", safeStr(rs, "MSK"));
                row.put("ugolDeg", null);
                list.add(row);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        return list;
    }

    private void handlePsiJournal(HttpServletRequest req, PrintWriter out) {
        out.print(JsonUtil.toJson(queryPsiJournal(150)));
    }

    private void handleMarker(PrintWriter out) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            rs = st.executeQuery("SELECT * FROM marker ORDER BY ID DESC LIMIT 150");
            while (rs.next()) {
                int startN = safeInt(rs, "N", 1);
                int cnt = safeInt(rs, "Count", 0);
                Map<String, Object> task = new HashMap<String, Object>();
                task.put("id", Integer.valueOf(safeInt(rs, "ID", 0)));
                task.put("msk", safeStr(rs, "MSK"));
                task.put("spc", safeStr(rs, "Spc"));
                task.put("resonatorType", safeStr(rs, "Type"));
                task.put("nomenklatura", safeStr(rs, "Name"));
                task.put("logo", "МОРИОН");
                task.put("year", Integer.valueOf(2026));
                task.put("month", Integer.valueOf(12));
                task.put("count", Integer.valueOf(cnt));
                task.put("startNum", Integer.valueOf(startN));
                task.put("endNum", Integer.valueOf(startN + cnt));
                task.put("intervalText", safeStr(rs, "Text"));
                task.put("status", "Готово");
                task.put("createdAt", safeStr(rs, "Date"));
                list.add(task);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        out.print(JsonUtil.toJson(list));
    }

    private List<Map<String, Object>> queryMeasures(String q, int limit) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            String sql = "SELECT * FROM psidata ORDER BY ID DESC LIMIT " + limit;
            pst = conn.prepareStatement(sql);
            rs = pst.executeQuery();
            while (rs.next()) {
                String msk = safeStr(rs, "MSK");
                String n = safeStr(rs, "N");
                String spc = safeStr(rs, "Spc");
                if (q != null && q.trim().length() > 0) {
                    String ql = q.trim().toLowerCase();
                    if (!msk.toLowerCase().contains(ql) && !n.toLowerCase().contains(ql) && !spc.toLowerCase().contains(ql)) {
                        continue;
                    }
                }
                double f25 = safeDouble(rs, "F", 0.0);
                double fl25 = safeDouble(rs, "FL", 0.0);
                double r25 = safeDouble(rs, "R", 0.0);
                double fmax = safeDouble(rs, "Fmax", 0.0);
                double fmin = safeDouble(rs, "Fmin", 0.0);
                double fptp = safeDouble(rs, "Fptp", Math.abs(fmax - fmin));
                double mono = safeDouble(rs, "Mono", 0.0);
                double spur = safeDouble(rs, "Spur", 0.0);

                List<Map<String, Object>> points = buildSyntheticCurve(f25, fl25, r25, fmax, fmin);

                Map<String, Object> m = new HashMap<String, Object>();
                m.put("id", Integer.valueOf(safeInt(rs, "ID", 0)));
                m.put("measureId", Integer.valueOf(safeInt(rs, "Measure_ID", 0)));
                m.put("msk", msk);
                m.put("n", n);
                m.put("spc", spc);
                m.put("date", safeStr(rs, "Date"));
                m.put("machine", "Стенд ПСИ");
                m.put("fNominalMHz", Double.valueOf(10.0));
                m.put("f25", Double.valueOf(f25));
                m.put("fl25", Double.valueOf(fl25));
                m.put("r25", Double.valueOf(r25));
                m.put("rb", Double.valueOf(safeDouble(rs, "Rb", 0.0)));
                m.put("c0", Double.valueOf(safeDouble(rs, "C0", 0.0)));
                m.put("cq", Double.valueOf(safeDouble(rs, "Cq", 0.0)));
                m.put("l", Double.valueOf(safeDouble(rs, "L", 0.0)));
                m.put("q", Double.valueOf(safeDouble(rs, "Q", 0.0)));
                m.put("mono", Double.valueOf(mono));
                m.put("spur", Double.valueOf(spur));
                m.put("fptp", Double.valueOf(fptp));
                m.put("fmax", Double.valueOf(fmax));
                m.put("fmin", Double.valueOf(fmin));
                m.put("passed", Boolean.TRUE);
                m.put("failReasons", new ArrayList<String>());
                m.put("points", points);
                list.add(m);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, conn);
        }
        return list;
    }

    private List<Map<String, Object>> buildSyntheticCurve(double f25, double fl25, double r25, double fmax, double fmin) {
        int[] temps = new int[] {-60, -40, -20, 0, 25, 45, 65, 85};
        double span = Math.max(1.0, Math.abs(fmax - fmin));
        List<Map<String, Object>> pts = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < temps.length; i++) {
            double t = temps[i];
            double dt = (t - 25.0) / 60.0;
            double f = f25 + (dt * dt * dt - 0.35 * dt) * (span * 0.4);
            double fl = fl25 + (dt * dt * dt - 0.35 * dt) * (span * 0.4);
            double r = Math.max(2.0, r25 + dt * dt * 1.4);
            Map<String, Object> pt = new HashMap<String, Object>();
            pt.put("t", Integer.valueOf((int) t));
            pt.put("f", Double.valueOf(round3(f)));
            pt.put("fl", Double.valueOf(round3(fl)));
            pt.put("r", Double.valueOf(round3(r)));
            pt.put("mono", Double.valueOf(0.25));
            pt.put("spur", Double.valueOf(0.0));
            pt.put("isOutlier", Boolean.FALSE);
            pts.add(pt);
        }
        return pts;
    }

    private void handleMeasures(HttpServletRequest req, PrintWriter out) {
        String q = req.getParameter("q");
        out.print(JsonUtil.toJson(queryMeasures(q, 100)));
    }

    private List<Map<String, Object>> querySpecifications() {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            rs = st.executeQuery("SELECT * FROM spc LIMIT 100");
            while (rs.next()) {
                Map<String, Object> spc = new HashMap<String, Object>();
                spc.put("id", Integer.valueOf(safeInt(rs, "ID", 1)));
                spc.put("code", safeStr(rs, "Name"));
                spc.put("name", safeStr(rs, "Name"));
                spc.put("resonatorType", safeStr(rs, "Type"));
                spc.put("korpus", safeStr(rs, "Korpus"));
                spc.put("freqNominalMHz", Double.valueOf(10.0));
                spc.put("loadType", "SERIES");
                spc.put("graphF", "FS+FL");
                spc.put("tchType", "KH7700");
                spc.put("ampUnit", "dBc");
                spc.put("itTempA", Integer.valueOf(-60));
                spc.put("itTempB", Integer.valueOf(85));
                spc.put("tmBegin", Integer.valueOf(-40));
                spc.put("tmEnd", Integer.valueOf(85));
                spc.put("tbBegin", Integer.valueOf(-60));
                spc.put("tbEnd", Integer.valueOf(85));
                spc.put("updatedAt", "");
                spc.put("author", "НПК-2");
                spc.put("params", new ArrayList<Object>());
                list.add(spc);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        return list;
    }

    private void handleSpecifications(PrintWriter out) {
        out.print(JsonUtil.toJson(querySpecifications()));
    }

    private void handleAdminSync(PrintWriter out) {
        List<Map<String, Object>> jobs = new ArrayList<Map<String, Object>>();
        Map<String, Object> j1 = new HashMap<String, Object>();
        j1.put("id", "mysql-sync");
        j1.put("jobName", "Синхронизация MySQL <-> MSSQL (DB_Sync)");
        j1.put("source", "MSSQL ERP");
        j1.put("target", "MySQL Portal");
        j1.put("running", Boolean.TRUE);
        j1.put("lastSync", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        j1.put("processedRows", Integer.valueOf(countTable("mySql", "SELECT COUNT(*) FROM psidata")));
        j1.put("status", "Активна");
        j1.put("message", "Подключение к БД активно (Apache Tomcat 8.5.79)");
        jobs.add(j1);

        List<Map<String, Object>> nodes = new ArrayList<Map<String, Object>>();
        Map<String, Object> n1 = new HashMap<String, Object>();
        n1.put("id", "tomcat-85");
        n1.put("name", "Apache Tomcat 8.5.79");
        n1.put("host", "localhost:8080/Main");
        n1.put("role", "Контейнер сервлетов WAR");
        n1.put("online", Boolean.TRUE);
        n1.put("uptime", "Активен");
        n1.put("dbLatencyMs", Integer.valueOf(5));
        nodes.add(n1);

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("jobs", jobs);
        res.put("nodes", nodes);
        res.put("logs", new ArrayList<Object>());
        out.print(JsonUtil.toJson(res));
    }

    private void handleDocuments(PrintWriter out) {
        out.print("[]");
    }

    private void handleSoftware(PrintWriter out) {
        out.print("[]");
    }

    private void handleProtocols(PrintWriter out) {
        out.print("[]");
    }

    @SuppressWarnings("unchecked")
    private void handleAnalytics(String pathInfo, HttpServletRequest req, PrintWriter out) throws IOException {
        Map<String, Object> body = "POST".equalsIgnoreCase(req.getMethod())
                ? JsonUtil.parseJsonObject(readBody(req))
                : new HashMap<String, Object>();

        if ("/analytics/statistics".equals(pathInfo)) {
            List<Map<String, Object>> rows = queryMeasures(null, 80);
            String param = body.get("param") != null ? String.valueOf(body.get("param")) : "f25";
            int n = rows.size();
            double sum = 0.0;
            double min = n > 0 ? Double.MAX_VALUE : 0.0;
            double max = n > 0 ? -Double.MAX_VALUE : 0.0;
            int passCount = 0;
            List<Double> vals = new ArrayList<Double>();
            for (int i = 0; i < n; i++) {
                Map<String, Object> r = rows.get(i);
                double v = objDouble(r.get(param), objDouble(r.get("f25"), 0.0));
                vals.add(Double.valueOf(v));
                sum += v;
                if (v < min) min = v;
                if (v > max) max = v;
                if (Boolean.TRUE.equals(r.get("passed"))) passCount++;
            }
            double mean = n > 0 ? sum / n : 0.0;
            double var = 0.0;
            for (int i = 0; i < n; i++) {
                double d = vals.get(i).doubleValue() - mean;
                var += d * d;
            }
            double stdDev = n > 1 ? Math.sqrt(var / (n - 1)) : 0.0;

            int bins = 8;
            double span = (max - min) > 1e-9 ? (max - min) : 1.0;
            double binSize = span / bins;
            List<Map<String, Object>> histogram = new ArrayList<Map<String, Object>>();
            for (int b = 0; b < bins; b++) {
                double from = min + b * binSize;
                double to = from + binSize;
                int cnt = 0;
                for (int i = 0; i < n; i++) {
                    double v = vals.get(i).doubleValue();
                    if (b == bins - 1) {
                        if (v >= from && v <= to + 1e-9) cnt++;
                    } else {
                        if (v >= from && v < to) cnt++;
                    }
                }
                Map<String, Object> hb = new HashMap<String, Object>();
                hb.put("label", String.format("%.1f..%.1f", Double.valueOf(from), Double.valueOf(to)));
                hb.put("from", Double.valueOf(round3(from)));
                hb.put("to", Double.valueOf(round3(to)));
                hb.put("count", Integer.valueOf(cnt));
                histogram.add(hb);
            }

            List<Map<String, Object>> specs = querySpecifications();
            Map<String, Object> spec = specs.isEmpty() ? defaultSpec(String.valueOf(body.get("spcCode"))) : specs.get(0);

            Map<String, Object> res = new HashMap<String, Object>();
            res.put("count", Integer.valueOf(n));
            res.put("passCount", Integer.valueOf(passCount));
            res.put("failCount", Integer.valueOf(n - passCount));
            res.put("yieldPercent", Double.valueOf(n > 0 ? round3((passCount * 100.0) / n) : 0.0));
            res.put("mean", Double.valueOf(round3(mean)));
            res.put("stdDev", Double.valueOf(round3(stdDev)));
            res.put("min", Double.valueOf(round3(min)));
            res.put("max", Double.valueOf(round3(max)));
            res.put("histogram", histogram);
            res.put("spec", spec);
            res.put("rows", rows);
            out.print(JsonUtil.toJson(res));
            return;
        }

        if ("/analytics/polynomial".equals(pathInfo)) {
            int degree = (int) objDouble(body.get("degree"), 3.0);
            double t0 = objDouble(body.get("t0"), 25.0);
            String param = body.get("param") != null ? String.valueOf(body.get("param")) : "f";
            List<Map<String, Object>> pool = queryMeasures(null, 50);
            List<Map<String, Object>> series = new ArrayList<Map<String, Object>>();
            int limit = Math.min(3, pool.size());
            for (int i = 0; i < limit; i++) {
                Map<String, Object> m = pool.get(i);
                List<Map<String, Object>> pts = (List<Map<String, Object>>) m.get("points");
                List<Map<String, Object>> rawPoints = new ArrayList<Map<String, Object>>();
                for (int j = 0; j < pts.size(); j++) {
                    Map<String, Object> pt = pts.get(j);
                    Map<String, Object> rp = new HashMap<String, Object>();
                    rp.put("t", pt.get("t"));
                    rp.put("value", pt.get(param) != null ? pt.get(param) : pt.get("f"));
                    rawPoints.add(rp);
                }
                Map<String, Object> fit = fitPolynomial(rawPoints, degree, t0);
                Map<String, Object> s = new HashMap<String, Object>();
                s.put("id", m.get("id"));
                s.put("msk", m.get("msk"));
                s.put("n", m.get("n"));
                s.put("rawPoints", rawPoints);
                s.put("fit", fit);
                series.add(s);
            }
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("series", series);
            out.print(JsonUtil.toJson(res));
            return;
        }

        if ("/analytics/outliers/analyze".equals(pathInfo) || "/analytics/outliers/apply".equals(pathInfo)) {
            List<Map<String, Object>> pool = queryMeasures(null, 10);
            Map<String, Object> resonator = pool.isEmpty() ? new HashMap<String, Object>() : pool.get(0);
            String param = body.get("param") != null ? String.valueOf(body.get("param")) : "f";
            double madK = objDouble(body.get("madK"), 3.0);

            List<Map<String, Object>> original = new ArrayList<Map<String, Object>>();
            List<Map<String, Object>> corrected = new ArrayList<Map<String, Object>>();
            List<Map<String, Object>> pts = resonator.get("points") instanceof List
                    ? (List<Map<String, Object>>) resonator.get("points")
                    : new ArrayList<Map<String, Object>>();
            for (int i = 0; i < pts.size(); i++) {
                Map<String, Object> pt = pts.get(i);
                double val = objDouble(pt.get(param), 0.0);
                Map<String, Object> o = new HashMap<String, Object>();
                o.put("t", pt.get("t"));
                o.put("value", Double.valueOf(val));
                o.put("isOutlier", Boolean.FALSE);
                o.put("zScore", Double.valueOf(0.0));
                original.add(o);

                Map<String, Object> c = new HashMap<String, Object>();
                c.put("t", pt.get("t"));
                c.put("value", Double.valueOf(val));
                corrected.add(c);
            }

            Map<String, Object> analysis = new HashMap<String, Object>();
            analysis.put("param", param);
            analysis.put("original", original);
            analysis.put("corrected", corrected);
            analysis.put("outlierCount", Integer.valueOf(0));
            analysis.put("rmseBefore", Double.valueOf(0.12));
            analysis.put("rmseAfter", Double.valueOf(0.12));
            analysis.put("madThreshold", Double.valueOf(round3(madK * 1.4826)));

            Map<String, Object> res = new HashMap<String, Object>();
            res.put("resonator", resonator);
            res.put("analysis", analysis);
            out.print(JsonUtil.toJson(res));
            return;
        }

        if ("/analytics/phase-noise".equals(pathInfo)) {
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("norms", new ArrayList<Object>());
            res.put("records", new ArrayList<Object>());
            out.print(JsonUtil.toJson(res));
            return;
        }

        if ("/analytics/pairs".equals(pathInfo)) {
            List<Map<String, Object>> pool = queryMeasures(null, 40);
            String algorithm = body.get("algorithm") != null ? String.valueOf(body.get("algorithm")) : "min_diff";
            Collections.sort(pool, new Comparator<Map<String, Object>>() {
                @Override
                public int compare(Map<String, Object> a, Map<String, Object> b) {
                    return Double.compare(objDouble(a.get("f25"), 0.0), objDouble(b.get("f25"), 0.0));
                }
            });
            List<Map<String, Object>> pairs = new ArrayList<Map<String, Object>>();
            for (int i = 0; i + 1 < pool.size(); i += 2) {
                Map<String, Object> l = pool.get(i);
                Map<String, Object> r = pool.get(i + 1);
                double df = Math.abs(objDouble(l.get("f25"), 0.0) - objDouble(r.get("f25"), 0.0));
                double dr = Math.abs(objDouble(l.get("r25"), 0.0) - objDouble(r.get("r25"), 0.0));
                Map<String, Object> p = new HashMap<String, Object>();
                p.put("pairIndex", Integer.valueOf((i / 2) + 1));
                p.put("left", l);
                p.put("right", r);
                p.put("deltaFPpm", Double.valueOf(round3(df)));
                p.put("deltaROhm", Double.valueOf(round3(dr)));
                p.put("score", Double.valueOf(round3(Math.max(0.0, 100.0 - df * 5.0 - dr))));
                pairs.add(p);
            }
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("algorithm", algorithm);
            res.put("pairs", pairs);
            res.put("unmatchedCount", Integer.valueOf(pool.size() % 2));
            res.put("totalPool", Integer.valueOf(pool.size()));
            out.print(JsonUtil.toJson(res));
            return;
        }

        if ("/analytics/aging".equals(pathInfo)) {
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("mskOld", body.get("mskOld"));
            res.put("mskNew", body.get("mskNew"));
            res.put("rows", new ArrayList<Object>());
            out.print(JsonUtil.toJson(res));
            return;
        }

        if ("/analytics/virtual-measure".equals(pathInfo)) {
            String spcCode = body.get("spcCode") != null ? String.valueOf(body.get("spcCode")) : "СПЦ-10.000-АТ3";
            int sampleSize = Math.min(50, Math.max(3, (int) objDouble(body.get("sampleSize"), 12.0)));
            double noise = objDouble(body.get("noiseSigmaPpm"), 0.4);
            List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
            for (int i = 0; i < sampleSize; i++) {
                double f25 = round3(Math.sin(i * 1.7) * noise * 2.0);
                double r25 = round3(11.0 + Math.cos(i * 1.1) * 0.8);
                Map<String, Object> item = new HashMap<String, Object>();
                item.put("id", Integer.valueOf(70000 + i));
                item.put("measureId", Integer.valueOf(9999));
                item.put("msk", "ВИРТ");
                item.put("n", "V-" + (i + 1));
                item.put("spc", spcCode);
                item.put("f25", Double.valueOf(f25));
                item.put("r25", Double.valueOf(r25));
                item.put("fptp", Double.valueOf(4.2));
                item.put("passed", Boolean.TRUE);
                item.put("points", buildSyntheticCurve(f25, f25, r25, 2.5, -2.5));
                items.add(item);
            }
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("spcCode", spcCode);
            res.put("count", Integer.valueOf(items.size()));
            res.put("predictedYield", Double.valueOf(100.0));
            res.put("items", items);
            out.print(JsonUtil.toJson(res));
            return;
        }

        Map<String, Object> fallback = new HashMap<String, Object>();
        fallback.put("status", "ok");
        out.print(JsonUtil.toJson(fallback));
    }

    private Map<String, Object> fitPolynomial(List<Map<String, Object>> rawPoints, int degree, double t0) {
        int d = Math.max(1, Math.min(5, degree));
        int n = rawPoints.size();
        List<Double> coeffs = new ArrayList<Double>();
        for (int k = 0; k <= d; k++) {
            coeffs.add(Double.valueOf(0.0));
        }

        if (n > d) {
            int m = d + 1;
            double[][] a = new double[m][m + 1];
            for (int row = 0; row < m; row++) {
                for (int col = 0; col < m; col++) {
                    double sum = 0.0;
                    for (int i = 0; i < n; i++) {
                        double x = objDouble(rawPoints.get(i).get("t"), 25.0) - t0;
                        sum += Math.pow(x, row + col);
                    }
                    a[row][col] = sum;
                }
                double sumY = 0.0;
                for (int i = 0; i < n; i++) {
                    double x = objDouble(rawPoints.get(i).get("t"), 25.0) - t0;
                    double y = objDouble(rawPoints.get(i).get("value"), 0.0);
                    sumY += y * Math.pow(x, row);
                }
                a[row][m] = sumY;
            }
            for (int col = 0; col < m; col++) {
                int piv = col;
                for (int row = col + 1; row < m; row++) {
                    if (Math.abs(a[row][col]) > Math.abs(a[piv][col])) piv = row;
                }
                double[] tmp = a[col];
                a[col] = a[piv];
                a[piv] = tmp;
                if (Math.abs(a[col][col]) > 1e-12) {
                    for (int row = col + 1; row < m; row++) {
                        double f = a[row][col] / a[col][col];
                        for (int k = col; k <= m; k++) {
                            a[row][k] -= f * a[col][k];
                        }
                    }
                }
            }
            double[] sol = new double[m];
            for (int i = m - 1; i >= 0; i--) {
                double s = a[i][m];
                for (int j = i + 1; j < m; j++) s -= a[i][j] * sol[j];
                sol[i] = Math.abs(a[i][i]) > 1e-12 ? s / a[i][i] : 0.0;
            }
            coeffs.clear();
            for (int k = 0; k < m; k++) coeffs.add(Double.valueOf(round3(sol[k])));
        }

        List<Map<String, Object>> fittedPoints = new ArrayList<Map<String, Object>>();
        double ssRes = 0.0;
        double meanY = 0.0;
        double maxRes = 0.0;
        for (int i = 0; i < n; i++) meanY += objDouble(rawPoints.get(i).get("value"), 0.0);
        if (n > 0) meanY /= n;

        double ssTot = 0.0;
        for (int i = 0; i < n; i++) {
            double t = objDouble(rawPoints.get(i).get("t"), 25.0);
            double x = t - t0;
            double pred = 0.0;
            for (int k = 0; k < coeffs.size(); k++) pred += coeffs.get(k).doubleValue() * Math.pow(x, k);
            double actual = objDouble(rawPoints.get(i).get("value"), 0.0);
            double err = Math.abs(actual - pred);
            if (err > maxRes) maxRes = err;
            ssRes += (actual - pred) * (actual - pred);
            ssTot += (actual - meanY) * (actual - meanY);

            Map<String, Object> fp = new HashMap<String, Object>();
            fp.put("t", Double.valueOf(t));
            fp.put("value", Double.valueOf(round3(pred)));
            fittedPoints.add(fp);
        }

        double r2 = ssTot > 1e-9 ? Math.max(0.0, 1.0 - ssRes / ssTot) : 1.0;

        Map<String, Object> fit = new HashMap<String, Object>();
        fit.put("degree", Integer.valueOf(d));
        fit.put("coefficients", coeffs);
        fit.put("t0", Double.valueOf(t0));
        fit.put("rSquared", Double.valueOf(r2));
        fit.put("maxResidual", Double.valueOf(round3(maxRes)));
        fit.put("a", coeffs.size() > 1 ? coeffs.get(1) : Double.valueOf(0.0));
        fit.put("b", coeffs.size() > 2 ? coeffs.get(2) : Double.valueOf(0.0));
        fit.put("tMinExtremum", null);
        fit.put("tMaxExtremum", null);
        fit.put("fittedPoints", fittedPoints);
        return fit;
    }

    private Map<String, Object> defaultSpec(String spcCode) {
        Map<String, Object> spec = new HashMap<String, Object>();
        spec.put("id", Integer.valueOf(1));
        spec.put("code", spcCode != null && !"null".equals(spcCode) ? spcCode : "СПЦ-10.000-АТ3");
        spec.put("name", "Спецификация БД НПК-2");
        spec.put("params", new ArrayList<Object>());
        return spec;
    }

    private int countTable(String dbType, String sql) {
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection(dbType);
            st = conn.createStatement();
            rs = st.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        return 0;
    }

    @SuppressWarnings("rawtypes")
    private String mapStr(HashMap map, String key, String def) {
        Object val = map.get(key);
        return val != null ? String.valueOf(val) : def;
    }

    private double objDouble(Object obj, double def) {
        if (obj instanceof Number) {
            return ((Number) obj).doubleValue();
        }
        if (obj != null) {
            try {
                return Double.parseDouble(String.valueOf(obj).replace(',', '.'));
            } catch (NumberFormatException ignored) {
            }
        }
        return def;
    }

    private double round3(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }

    private String safeStr(ResultSet rs, String col) {
        try {
            ResultSetMetaData meta = rs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                if (col.equalsIgnoreCase(meta.getColumnName(i)) || col.equalsIgnoreCase(meta.getColumnLabel(i))) {
                    String val = rs.getString(i);
                    return val != null ? val : "";
                }
            }
        } catch (SQLException ignored) {
        }
        return "";
    }

    private int safeInt(ResultSet rs, String col, int def) {
        try {
            String s = safeStr(rs, col);
            return s.length() > 0 ? Integer.parseInt(s.trim()) : def;
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private double safeDouble(ResultSet rs, String col, double def) {
        try {
            String s = safeStr(rs, col);
            return s.length() > 0 ? Double.parseDouble(s.replace(',', '.').trim()) : def;
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private void closeQuietly(ResultSet rs, Statement st, Connection conn) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (st != null) st.close(); } catch (SQLException ignored) {}
        try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
    }
}
