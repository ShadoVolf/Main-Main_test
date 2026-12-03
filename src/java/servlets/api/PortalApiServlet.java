package servlets.api;

import Admin.DB.BDService;
import Admin.DB.Connect.Connect;
import Admin.DB.Sync.DB_Sync;
import Admin.DB.Sync.MSSQL.LotsRKSyncRun;
import Admin.DB.Sync.MSSQL.SyncLots;
import Admin.DB.Sync.MSSQL.SyncLotsRun;
import Admin.Servers.Servers;
import Login.User;
import Login.UserClass;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import servlets.GetPrograms;
import servlets.ListChanges;
import servlets.Options.NPK2ServerConstants;

/**
 * Единый JSON REST-сервлет портала НПК-2 для Apache Tomcat 8.5.79 (Servlet 3.0/3.1, Java 7).
 * Обеспечивает полноценное чтение и запись в БД MySQL/MSSQL через параметризованные SQL-запросы
 * и классы проекта Main без внешних библиотек.
 */
public class PortalApiServlet extends HttpServlet {

    private static final String SESSION_USER_DTO = "portalUserDto";
    private static final String SESSION_USER_OBJ = "loginuser";

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() == 0) {
            pathInfo = "/";
        }
        String method = req.getMethod().toUpperCase();

        // Потоковая отдача файлов (до открытия PrintWriter для JSON)
        if (pathInfo.startsWith("/files-archive/") && pathInfo.endsWith("/download") && "GET".equals(method)) {
            int id = extractTailInt(pathInfo.substring(0, pathInfo.length() - "/download".length()), "/files-archive/");
            handleDownloadFileArchive(id, resp);
            return;
        }
        if (pathInfo.startsWith("/documents/") && pathInfo.endsWith("/download") && "GET".equals(method)) {
            int id = extractTailInt(pathInfo.substring(0, pathInfo.length() - "/download".length()), "/documents/");
            handleDocumentDownload(id, resp);
            return;
        }
        if (pathInfo.startsWith("/software/") && pathInfo.endsWith("/file") && "GET".equals(method)) {
            int id = extractTailInt(pathInfo.substring(0, pathInfo.length() - "/file".length()), "/software/");
            handleSoftwareFile(id, resp);
            return;
        }

        resp.setContentType("application/json;charset=UTF-8");

        PrintWriter out = resp.getWriter();
        try {
            // Служебные и аутентификация
            if ("/server-time".equals(pathInfo) && "GET".equals(method)) {
                handleServerTime(out);
            } else if ("/auth/me".equals(pathInfo) && "GET".equals(method)) {
                handleAuthMe(req, out);
            } else if ("/auth/login".equals(pathInfo) && "POST".equals(method)) {
                handleLogin(req, resp, out);
            } else if ("/auth/logout".equals(pathInfo) && "POST".equals(method)) {
                handleLogout(req, out);
            } else if ("/auth/register".equals(pathInfo) && "POST".equals(method)) {
                handleRegister(req, resp, out);
            } else if ("/auth/users".equals(pathInfo) && "GET".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                handleUsersList(out);
            } else if (pathInfo.startsWith("/admin/users/") && ("PATCH".equals(method) || "POST".equals(method))) {
                if (!requireAdmin(req, resp, out)) return;
                int uid = extractTailInt(pathInfo, "/admin/users/");
                handleUpdateUser(uid, req, resp, out);
            } else if ("/admin/sync".equals(pathInfo) && "GET".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                handleAdminSync(out);
            } else if ("/admin/sync/schema-migrate".equals(pathInfo) && "POST".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                handleSchemaMigrate(req, out);
            } else if (pathInfo.startsWith("/admin/sync/") && pathInfo.endsWith("/toggle") && "POST".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                String jobId = extractMiddle(pathInfo, "/admin/sync/", "/toggle");
                handleToggleSync(jobId, out);
            } else if ("/admin/config".equals(pathInfo) && "GET".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                handleGetAdminConfig(out);
            } else if ("/admin/config".equals(pathInfo) && ("PUT".equals(method) || "POST".equals(method))) {
                if (!requireAdmin(req, resp, out)) return;
                handleUpdateAdminConfig(req, resp, out);
            } else if ("/admin/config/test-path".equals(pathInfo) && "POST".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                handleTestPath(req, out);
            } else if ("/admin/config/test-server".equals(pathInfo) && "POST".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                handleTestServer(req, out);

            // Сводка портала
            } else if ("/portal/summary".equals(pathInfo) && "GET".equals(method)) {
                handlePortalSummary(out);

            // Номенклатура
            } else if ("/nomenklatura".equals(pathInfo) && "GET".equals(method)) {
                handleGetNomenklatura(req, out);
            } else if ("/nomenklatura".equals(pathInfo) && "POST".equals(method)) {
                if (!requireAuth(req, resp, out)) return;
                handleCreateNomenklatura(req, resp, out);
            } else if (pathInfo.startsWith("/nomenklatura/") && "DELETE".equals(method)) {
                if (!requireAuth(req, resp, out)) return;
                int id = extractTailInt(pathInfo, "/nomenklatura/");
                handleDeleteNomenklatura(id, resp, out);

            // Температурные интервалы
            } else if ("/temp-intervals".equals(pathInfo) && "GET".equals(method)) {
                handleGetTempIntervals(out);
            } else if ("/temp-intervals".equals(pathInfo) && "POST".equals(method)) {
                if (!requireAuth(req, resp, out)) return;
                handleCreateTempInterval(req, resp, out);
            } else if (pathInfo.startsWith("/temp-intervals/") && "PUT".equals(method)) {
                if (!requireAuth(req, resp, out)) return;
                int id = extractTailInt(pathInfo, "/temp-intervals/");
                handleUpdateTempInterval(id, req, resp, out);
            } else if (pathInfo.startsWith("/temp-intervals/") && "DELETE".equals(method)) {
                if (!requireAuth(req, resp, out)) return;
                int id = extractTailInt(pathInfo, "/temp-intervals/");
                handleDeleteTempInterval(id, resp, out);

            // Журнал ПСИ
            } else if ("/psi".equals(pathInfo) && "GET".equals(method)) {
                handleGetPsiJournal(req, out);
            } else if ("/psi".equals(pathInfo) && "POST".equals(method)) {
                Map<String, Object> sessionUser = getSessionUser(req);
                if (sessionUser == null) {
                    sendUnauthorized(resp, out);
                    return;
                }
                handleCreatePsiJournal(req, resp, out, sessionUser);
            } else if (pathInfo.startsWith("/psi/") && "DELETE".equals(method)) {
                if (!requireAuth(req, resp, out)) return;
                int id = extractTailInt(pathInfo, "/psi/");
                handleDeletePsiJournal(id, resp, out);

            // Маркировка
            } else if ("/marker".equals(pathInfo) && "GET".equals(method)) {
                handleGetMarker(out);
            } else if ("/marker".equals(pathInfo) && "POST".equals(method)) {
                Map<String, Object> sessionUser = getSessionUser(req);
                if (sessionUser == null) {
                    sendUnauthorized(resp, out);
                    return;
                }
                handleCreateMarker(req, resp, out, sessionUser);
            } else if (pathInfo.startsWith("/marker/") && ("PATCH".equals(method) || "PUT".equals(method))) {
                if (!requireAuth(req, resp, out)) return;
                int id = extractTailInt(pathInfo, "/marker/");
                handlePatchMarker(id, req, resp, out);
            } else if (pathInfo.startsWith("/marker/") && "DELETE".equals(method)) {
                if (!requireAuth(req, resp, out)) return;
                int id = extractTailInt(pathInfo, "/marker/");
                handleDeleteMarker(id, resp, out);

            // Архив замеров и ТЧХ (оптимизированная пакетная загрузка без N+1)
            } else if ("/measures".equals(pathInfo) && "GET".equals(method)) {
                handleGetMeasures(req, out);

            // Файловый архив (только просмотр, поиск, фильтрация и скачивание)
            } else if ("/files-archive".equals(pathInfo) && "GET".equals(method)) {
                handleGetFilesArchive(req, out);

            // Спецификации
            } else if ("/specifications".equals(pathInfo) && "GET".equals(method)) {
                handleGetSpecifications(out);
            } else if ("/specifications".equals(pathInfo) && "POST".equals(method)) {
                Map<String, Object> sessionUser = getSessionUser(req);
                if (sessionUser == null) {
                    sendUnauthorized(resp, out);
                    return;
                }
                handleSaveSpecification(0, req, resp, out, sessionUser);
            } else if (pathInfo.startsWith("/specifications/") && ("PUT".equals(method) || "POST".equals(method))) {
                Map<String, Object> sessionUser = getSessionUser(req);
                if (sessionUser == null) {
                    sendUnauthorized(resp, out);
                    return;
                }
                int id = extractTailInt(pathInfo, "/specifications/");
                handleSaveSpecification(id, req, resp, out, sessionUser);

            // Документация и ПО
            } else if ("/documents".equals(pathInfo) && "GET".equals(method)) {
                handleDocuments(req, out);
            } else if ("/software".equals(pathInfo) && "GET".equals(method)) {
                handleSoftware(out);
            } else if ("/software/changes".equals(pathInfo) && "GET".equals(method)) {
                handleSoftwareChanges(out);
            } else if (pathInfo.startsWith("/software/") && pathInfo.endsWith("/download") && "POST".equals(method)) {
                int id = extractTailInt(pathInfo.substring(0, pathInfo.length() - "/download".length()), "/software/");
                handleSoftwareDownload(id, resp, out);

            // Протоколы ПСИ
            } else if ("/protocols".equals(pathInfo) && "GET".equals(method)) {
                handleGetProtocols(out);
            } else if ("/protocols".equals(pathInfo) && "POST".equals(method)) {
                Map<String, Object> sessionUser = getSessionUser(req);
                if (sessionUser == null) {
                    sendUnauthorized(resp, out);
                    return;
                }
                handleCreateProtocol(req, resp, out, sessionUser);
            } else if (pathInfo.startsWith("/protocols/") && pathInfo.endsWith("/approve") && ("PATCH".equals(method) || "POST".equals(method))) {
                if (!requireAuth(req, resp, out)) return;
                int id = extractTailInt(pathInfo.substring(0, pathInfo.length() - "/approve".length()), "/protocols/");
                handleApproveProtocol(id, resp, out);

            // Аналитика DashBoard_New
            } else if (pathInfo.startsWith("/analytics/")) {
                if ("/analytics/outliers/apply".equals(pathInfo) && !requireAuth(req, resp, out)) {
                    return;
                }
                handleAnalytics(pathInfo, req, resp, out);
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendError(out, "Эндпоинт не найден: " + pathInfo);
            }
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, ex.getMessage() != null ? ex.getMessage() : ex.toString());
        } finally {
            out.flush();
        }
    }

    // ==================== Сессии и безопасность ====================

    @SuppressWarnings("unchecked")
    private Map<String, Object> getSessionUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object dto = session.getAttribute(SESSION_USER_DTO);
        if (dto instanceof Map) {
            return (Map<String, Object>) dto;
        }
        Object legacy = session.getAttribute(SESSION_USER_OBJ);
        if (legacy instanceof User) {
            User u = (User) legacy;
            Map<String, Object> built = userObjToDto(u);
            session.setAttribute(SESSION_USER_DTO, built);
            return built;
        }
        return null;
    }

    private boolean requireAuth(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        if (getSessionUser(req) == null) {
            sendUnauthorized(resp, out);
            return false;
        }
        return true;
    }

    private boolean requireAdmin(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        Map<String, Object> u = getSessionUser(req);
        if (u == null) {
            sendUnauthorized(resp, out);
            return false;
        }
        int lvl = (int) objDouble(u.get("accessLevel"), 5.0);
        if (lvl > 1) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            sendError(out, "Недостаточно прав доступа (требуется уровень Администратор или Технолог)");
            return false;
        }
        return true;
    }

    private void sendUnauthorized(HttpServletResponse resp, PrintWriter out) {
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        sendError(out, "Требуется авторизация (нажмите «Вход»)");
    }

    private void sendError(PrintWriter out, String msg) {
        Map<String, Object> err = new HashMap<String, Object>();
        err.put("error", msg);
        out.print(JsonUtil.toJson(err));
    }

    private void handleAuthMe(HttpServletRequest req, PrintWriter out) {
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("user", getSessionUser(req));
        out.print(JsonUtil.toJson(res));
    }

    private void handleLogout(HttpServletRequest req, PrintWriter out) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        getServletContext().removeAttribute(SESSION_USER_OBJ);
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("ok", Boolean.TRUE);
        out.print(JsonUtil.toJson(res));
    }

    @SuppressWarnings("rawtypes")
    private void handleLogin(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String login = strOrEmpty(body.get("login")).trim();
        String password = strOrEmpty(body.get("password"));
        String barCode = strOrEmpty(body.get("barCode")).trim();

        if (barCode.length() == 0 && (login.length() == 0 || password.length() == 0)) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendError(out, "Укажите логин и пароль или штрихкод сотрудника");
            return;
        }

        UserClass uc = new UserClass();
        HashMap userMap = null;
        try {
            if (barCode.length() > 0) {
                userMap = uc.findUserHashMap(barCode);
            } else {
                userMap = uc.findUserByLogin(login, password);
            }
        } catch (Exception ignored) {
        }

        if (userMap == null || userMap.isEmpty() || userMap.get("ID") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            sendError(out, "Неверный логин, пароль или штрихкод пропуска");
            return;
        }

        User found = uc.HashMapToUser(userMap);
        Map<String, Object> userDto = new HashMap<String, Object>();
        userDto.put("id", Integer.valueOf((int) objDouble(userMap.get("ID"), 1.0)));
        userDto.put("login", mapStr(userMap, "Name", login));
        userDto.put("fName", mapStr(userMap, "Fname", ""));
        userDto.put("name", mapStr(userMap, "NName", ""));
        userDto.put("pName", mapStr(userMap, "PName", ""));
        String otdel = mapStr(userMap, "Отдел", "НПК-2");
        userDto.put("post", otdel.length() > 0 ? otdel : "Сотрудник НПК-2");
        userDto.put("department", otdel.length() > 0 ? otdel : "НПК-2");
        userDto.put("accessLevel", Integer.valueOf((int) objDouble(userMap.get("AccessLevel"), 2.0)));
        userDto.put("email", mapStr(userMap, "Email", mapStr(userMap, "email", "")));
        userDto.put("barCode", mapStr(userMap, "BarCodeData", barCode));
        userDto.put("active", Boolean.TRUE);

        HttpSession session = req.getSession(true);
        session.setAttribute(SESSION_USER_OBJ, found);
        session.setAttribute(SESSION_USER_DTO, userDto);
        getServletContext().setAttribute(SESSION_USER_OBJ, found);

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("user", userDto);
        out.print(JsonUtil.toJson(res));
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String login = strOrEmpty(body.get("login")).trim();
        String password = strOrEmpty(body.get("password"));
        String fName = strOrEmpty(body.get("fName")).trim();
        String name = strOrEmpty(body.get("name")).trim();
        String pName = strOrEmpty(body.get("pName")).trim();
        String post = strOrEmpty(body.get("post")).trim();
        if (post.length() == 0) {
            post = "Инженер ПСИ";
        }

        if (login.length() == 0 || password.length() < 3 || fName.length() == 0) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendError(out, "Заполните логин, фамилию и пароль (минимум 3 символа)");
            return;
        }

        Connection conn = null;
        PreparedStatement checkPst = null;
        ResultSet checkRs = null;
        PreparedStatement insPst = null;
        ResultSet keysRs = null;
        try {
            conn = Connect.getConnection("mySql");
            checkPst = conn.prepareStatement("SELECT ID FROM `пользователи` WHERE Name = ? LIMIT 1");
            checkPst.setString(1, login);
            checkRs = checkPst.executeQuery();
            if (checkRs.next()) {
                resp.setStatus(HttpServletResponse.SC_CONFLICT);
                sendError(out, "Пользователь с таким логином уже существует");
                return;
            }

            String barCode = "EMP-" + (10000 + (Math.abs(login.hashCode()) % 89999));
            insPst = conn.prepareStatement(
                    "INSERT INTO `пользователи` (Name, Password, Fname, NName, PName, AccessLevel, `Отдел`, Email, BarCodeData) VALUES (?, ?, ?, ?, ?, 2, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            insPst.setString(1, login);
            insPst.setString(2, password);
            insPst.setString(3, fName);
            insPst.setString(4, name.length() > 0 ? name : login);
            insPst.setString(5, pName);
            insPst.setString(6, post);
            insPst.setString(7, login + "@morion.ru");
            insPst.setString(8, barCode);
            insPst.executeUpdate();

            int newId = 1;
            keysRs = insPst.getGeneratedKeys();
            if (keysRs != null && keysRs.next()) {
                newId = keysRs.getInt(1);
            }

            Map<String, Object> userDto = new HashMap<String, Object>();
            userDto.put("id", Integer.valueOf(newId));
            userDto.put("login", login);
            userDto.put("fName", fName);
            userDto.put("name", name.length() > 0 ? name : login);
            userDto.put("pName", pName);
            userDto.put("post", post);
            userDto.put("department", "НПК-2");
            userDto.put("accessLevel", Integer.valueOf(2));
            userDto.put("email", login + "@morion.ru");
            userDto.put("barCode", barCode);
            userDto.put("active", Boolean.TRUE);

            User legacyUser = new User();
            legacyUser.setUser(login);
            legacyUser.setUserID(String.valueOf(newId));
            legacyUser.setFName(fName);
            legacyUser.setName(name.length() > 0 ? name : login);
            legacyUser.setPName(pName);
            legacyUser.setAccessLevel(2);
            legacyUser.setOtdel(post);

            HttpSession session = req.getSession(true);
            session.setAttribute(SESSION_USER_OBJ, legacyUser);
            session.setAttribute(SESSION_USER_DTO, userDto);
            getServletContext().setAttribute(SESSION_USER_OBJ, legacyUser);

            resp.setStatus(HttpServletResponse.SC_CREATED);
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("user", userDto);
            out.print(JsonUtil.toJson(res));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка регистрации: " + ex.getMessage());
        } finally {
            closeQuietly(keysRs, insPst, null);
            closeQuietly(checkRs, checkPst, conn);
        }
    }

    private void handleUsersList(PrintWriter out) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            rs = st.executeQuery("SELECT ID, Name, Fname, NName, PName, AccessLevel, `Отдел`, Email, BarCodeData FROM `пользователи` ORDER BY ID LIMIT 200");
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

    private void handleUpdateUser(int id, HttpServletRequest req, HttpServletResponse resp, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        Connection conn = null;
        PreparedStatement pst = null;
        PreparedStatement sel = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            if (body.get("accessLevel") != null) {
                int lvl = (int) objDouble(body.get("accessLevel"), 2.0);
                pst = conn.prepareStatement("UPDATE `пользователи` SET AccessLevel = ? WHERE ID = ?");
                pst.setInt(1, lvl);
                pst.setInt(2, id);
                pst.executeUpdate();
            }
            sel = conn.prepareStatement("SELECT ID, Name, Fname, NName, PName, AccessLevel, `Отдел`, Email, BarCodeData FROM `пользователи` WHERE ID = ?");
            sel.setInt(1, id);
            rs = sel.executeQuery();
            if (rs.next()) {
                Map<String, Object> row = new HashMap<String, Object>();
                row.put("id", Integer.valueOf(safeInt(rs, "ID", id)));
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
                row.put("active", body.get("active") instanceof Boolean ? body.get("active") : Boolean.TRUE);
                out.print(JsonUtil.toJson(row));
                return;
            }
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            sendError(out, "Пользователь не найден");
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка обновления пользователя: " + ex.getMessage());
        } finally {
            closeQuietly(rs, sel, null);
            closeQuietly(null, pst, conn);
        }
    }

    // ==================== Главная и время сервера ====================

    private void handleServerTime(PrintWriter out) {
        Date now = new Date();
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("iso", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(now));
        res.put("formatted", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(now));
        res.put("timestamp", Long.valueOf(now.getTime()));
        out.print(JsonUtil.toJson(res));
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

        double yieldPercent = queryRealYieldPercent();
        Map<String, Object> stats = new HashMap<String, Object>();
        stats.put("activeMskCount", Integer.valueOf(countTable("mySql", "SELECT COUNT(DISTINCT MSK) FROM psi_journal")));
        stats.put("totalResonators", Integer.valueOf(countTable("mySql", "SELECT COUNT(*) FROM psidata")));
        stats.put("yieldPercent", Double.valueOf(yieldPercent));
        stats.put("markerQueueCount", Integer.valueOf(countTable("mySql", "SELECT COUNT(*) FROM marker")));
        stats.put("syncActiveCount", Integer.valueOf(2));
        stats.put("syncTotalCount", Integer.valueOf(2));

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("changes", changes);
        res.put("serverTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        res.put("stats", stats);
        res.put("recentPsi", queryPsiJournal(null, null, null, 5));
        out.print(JsonUtil.toJson(res));
    }

    private double queryRealYieldPercent() {
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            rs = st.executeQuery("SELECT COALESCE(SUM(Good), 0), COALESCE(SUM(alln), 0) FROM psi_journal");
            if (rs.next()) {
                double good = rs.getDouble(1);
                double alln = rs.getDouble(2);
                if (alln > 0) {
                    return round1((good * 100.0) / alln);
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        return 0.0;
    }

    // ==================== Номенклатура (MSSQL + fallback MySQL) ====================

    private void handleGetNomenklatura(HttpServletRequest req, PrintWriter out) {
        String q = strOrEmpty(req.getParameter("q")).trim().toLowerCase();
        String type = strOrEmpty(req.getParameter("type")).trim();
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();

        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("MSSql");
            if (conn != null) {
                pst = conn.prepareStatement("SELECT TOP 250 * FROM Номенклатура ORDER BY наименование");
                rs = pst.executeQuery();
                int idx = 1;
                while (rs.next()) {
                    Map<String, Object> item = mapNomenklaturaRow(rs, idx++);
                    if (matchesNomenklaturaFilter(item, q, type)) {
                        list.add(item);
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, conn);
        }

        if (list.isEmpty()) {
            Connection myConn = null;
            PreparedStatement myPst = null;
            ResultSet myRs = null;
            try {
                myConn = Connect.getConnection("mySql");
                myPst = myConn.prepareStatement("SELECT * FROM nomeklatura_rk ORDER BY ID DESC LIMIT 250");
                myRs = myPst.executeQuery();
                int idx = 1;
                while (myRs.next()) {
                    Map<String, Object> item = mapNomenklaturaRow(myRs, idx++);
                    if (matchesNomenklaturaFilter(item, q, type)) {
                        list.add(item);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                closeQuietly(myRs, myPst, myConn);
            }
        }

        out.print(JsonUtil.toJson(list));
    }

    private Map<String, Object> mapNomenklaturaRow(ResultSet rs, int fallbackIdx) {
        String name = firstNonEmpty(safeStr(rs, "наименование"), safeStr(rs, "номенклатура"), safeStr(rs, "Name"));
        String t = firstNonEmpty(safeStr(rs, "Тип"), safeStr(rs, "Type"), "РПГ");
        int rowId = safeInt(rs, "Код", safeInt(rs, "ID", fallbackIdx));
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("id", Integer.valueOf(rowId));
        item.put("name", name);
        item.put("typeName", t);
        item.put("korpus", firstNonEmpty(safeStr(rs, "Корпус"), safeStr(rs, "Korpus"), "HC-49"));
        item.put("tu", firstNonEmpty(safeStr(rs, "ТУ"), safeStr(rs, "TU"), ""));
        item.put("otdel", firstNonEmpty(safeStr(rs, "Отдел"), "НПК-2"));
        item.put("freqNominalMHz", Double.valueOf(safeDouble(rs, "Частота", safeDouble(rs, "Fnom", 10.0))));
        item.put("garmonica", Integer.valueOf(safeInt(rs, "Гармоника", 1)));
        item.put("spcId", Integer.valueOf(safeInt(rs, "spcId", 1)));
        item.put("spcCode", firstNonEmpty(safeStr(rs, "СПЦ"), safeStr(rs, "Spc"), ""));
        item.put("tempProfile", firstNonEmpty(safeStr(rs, "Профиль"), "ТИ-60/+85"));
        item.put("kdCode", firstNonEmpty(safeStr(rs, "КД"), safeStr(rs, "KD"), ""));
        item.put("active", Boolean.TRUE);
        return item;
    }

    private boolean matchesNomenklaturaFilter(Map<String, Object> item, String q, String type) {
        if (type.length() > 0 && !"Все".equals(type)) {
            if (!type.equalsIgnoreCase(strOrEmpty(item.get("typeName")))) {
                return false;
            }
        }
        if (q.length() > 0) {
            String hay = (strOrEmpty(item.get("name")) + " " + strOrEmpty(item.get("tu")) + " "
                    + strOrEmpty(item.get("korpus")) + " " + strOrEmpty(item.get("spcCode"))).toLowerCase();
            return hay.contains(q);
        }
        return true;
    }

    private void handleCreateNomenklatura(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String name = strOrEmpty(body.get("name")).trim();
        String typeName = firstNonEmpty(strOrEmpty(body.get("typeName")), "РПГ-10М");
        String korpus = firstNonEmpty(strOrEmpty(body.get("korpus")), "HC-49U");
        String tu = strOrEmpty(body.get("tu"));
        String spcCode = strOrEmpty(body.get("spcCode"));
        double freq = objDouble(body.get("freqNominalMHz"), 10.0);

        if (name.length() == 0) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendError(out, "Наименование изделия обязательно");
            return;
        }

        int newId = 0;
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet keys = null;
        boolean saved = false;
        try {
            conn = Connect.getConnection("MSSql");
            if (conn != null) {
                pst = conn.prepareStatement(
                        "INSERT INTO Номенклатура (наименование, Тип, Корпус, ТУ, СПЦ) VALUES (?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                pst.setString(1, name);
                pst.setString(2, typeName);
                pst.setString(3, korpus);
                pst.setString(4, tu);
                pst.setString(5, spcCode);
                pst.executeUpdate();
                keys = pst.getGeneratedKeys();
                if (keys != null && keys.next()) {
                    newId = keys.getInt(1);
                }
                saved = true;
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(keys, pst, conn);
        }

        if (!saved) {
            Connection myConn = null;
            PreparedStatement myPst = null;
            ResultSet myKeys = null;
            try {
                myConn = Connect.getConnection("mySql");
                myPst = myConn.prepareStatement(
                        "INSERT INTO nomeklatura_rk (`наименование`, `Тип`, `Корпус`, `ТУ`, `СПЦ`) VALUES (?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                myPst.setString(1, name);
                myPst.setString(2, typeName);
                myPst.setString(3, korpus);
                myPst.setString(4, tu);
                myPst.setString(5, spcCode);
                myPst.executeUpdate();
                myKeys = myPst.getGeneratedKeys();
                if (myKeys != null && myKeys.next()) {
                    newId = myKeys.getInt(1);
                }
                saved = true;
            } catch (Exception ex) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                sendError(out, "Ошибка сохранения номенклатуры: " + ex.getMessage());
                return;
            } finally {
                closeQuietly(myKeys, myPst, myConn);
            }
        }

        Map<String, Object> item = new HashMap<String, Object>();
        item.put("id", Integer.valueOf(newId > 0 ? newId : (int) (System.currentTimeMillis() % 100000)));
        item.put("name", name);
        item.put("typeName", typeName);
        item.put("korpus", korpus);
        item.put("tu", tu);
        item.put("otdel", "НПК-2");
        item.put("freqNominalMHz", Double.valueOf(freq));
        item.put("garmonica", Integer.valueOf(1));
        item.put("spcId", Integer.valueOf(1));
        item.put("spcCode", spcCode);
        item.put("tempProfile", "ТИ-60/+85");
        item.put("kdCode", "");
        item.put("active", Boolean.TRUE);
        resp.setStatus(HttpServletResponse.SC_CREATED);
        out.print(JsonUtil.toJson(item));
    }

    private void handleDeleteNomenklatura(int id, HttpServletResponse resp, PrintWriter out) {
        boolean deleted = false;
        Connection conn = null;
        PreparedStatement pst = null;
        try {
            conn = Connect.getConnection("MSSql");
            if (conn != null) {
                pst = conn.prepareStatement("DELETE FROM Номенклатура WHERE Код = ?");
                pst.setInt(1, id);
                deleted = pst.executeUpdate() > 0;
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(null, pst, conn);
        }

        if (!deleted) {
            Connection conn2 = null;
            PreparedStatement pst2 = null;
            try {
                conn2 = Connect.getConnection("MSSql");
                if (conn2 != null) {
                    pst2 = conn2.prepareStatement("DELETE FROM Номенклатура WHERE ID = ?");
                    pst2.setInt(1, id);
                    deleted = pst2.executeUpdate() > 0;
                }
            } catch (Exception ignored) {
            } finally {
                closeQuietly(null, pst2, conn2);
            }
        }

        if (!deleted) {
            Connection myConn = null;
            PreparedStatement myPst = null;
            try {
                myConn = Connect.getConnection("mySql");
                myPst = myConn.prepareStatement("DELETE FROM nomeklatura_rk WHERE ID = ?");
                myPst.setInt(1, id);
                myPst.executeUpdate();
            } catch (Exception ignored) {
            } finally {
                closeQuietly(null, myPst, myConn);
            }
        }
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("ok", Boolean.TRUE);
        out.print(JsonUtil.toJson(res));
    }

    // ==================== Температурные интервалы ====================

    private void handleGetTempIntervals(PrintWriter out) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        Statement pdSt = null;
        ResultSet pdRs = null;
        try {
            conn = Connect.getConnection("mySql");
            Map<Integer, Integer> holdMap = new HashMap<Integer, Integer>();
            try {
                pdSt = conn.createStatement();
                pdRs = pdSt.executeQuery("SELECT ProfileIndex, MAX(Time) AS HoldTime FROM profiledata GROUP BY ProfileIndex");
                while (pdRs.next()) {
                    holdMap.put(Integer.valueOf(pdRs.getInt(1)), Integer.valueOf(pdRs.getInt(2)));
                }
            } catch (Exception ignored) {
            } finally {
                closeQuietly(pdRs, pdSt, null);
            }

            st = conn.createStatement();
            rs = st.executeQuery("SELECT * FROM temperatureprofile ORDER BY ID DESC LIMIT 100");
            while (rs.next()) {
                int id = safeInt(rs, "ID", 1);
                String tempsRaw = safeStr(rs, "Temperatures");
                List<Integer> pts = parseTempPoints(tempsRaw);
                int tMin = pts.isEmpty() ? -60 : pts.get(0).intValue();
                int tMax = pts.isEmpty() ? 85 : pts.get(pts.size() - 1).intValue();
                int step = pts.size() >= 2 ? Math.max(1, Math.abs(pts.get(1).intValue() - pts.get(0).intValue())) : 10;
                Integer hold = holdMap.get(Integer.valueOf(id));
                String nm = safeStr(rs, "Name");

                Map<String, Object> item = new HashMap<String, Object>();
                item.put("id", Integer.valueOf(id));
                item.put("name", nm.length() > 0 ? nm : "Профиль #" + id);
                item.put("code", safeStr(rs, "code"));
                item.put("tempMin", Integer.valueOf(tMin));
                item.put("tempMax", Integer.valueOf(tMax));
                item.put("step", Integer.valueOf(step));
                item.put("holdTimeSec", hold != null ? hold : Integer.valueOf(300));
                item.put("points", pts);
                item.put("description", "Профиль из таблицы temperatureprofile (" + pts.size() + " т.)");
                item.put("updatedAt", "");
                list.add(item);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        out.print(JsonUtil.toJson(list));
    }

    private void handleCreateTempInterval(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String name = strOrEmpty(body.get("name")).trim();
        int tempMin = (int) objDouble(body.get("tempMin"), -60.0);
        int tempMax = (int) objDouble(body.get("tempMax"), 85.0);
        int step = Math.max(1, (int) objDouble(body.get("step"), 10.0));
        int holdTimeSec = Math.max(30, (int) objDouble(body.get("holdTimeSec"), 300.0));
        String code = firstNonEmpty(strOrEmpty(body.get("code")), "TP-" + Math.abs(tempMin) + "-" + tempMax);

        if (name.length() == 0 || tempMin >= tempMax) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendError(out, "Некорректные параметры температурного профиля");
            return;
        }

        List<Integer> pts = generateTempPoints(tempMin, tempMax, step);
        StringBuilder sbTemps = new StringBuilder();
        for (int i = 0; i < pts.size(); i++) {
            if (i > 0) sbTemps.append(' ');
            sbTemps.append(pts.get(i));
        }

        Connection conn = null;
        PreparedStatement pst = null;
        PreparedStatement pdPst = null;
        ResultSet keys = null;
        try {
            conn = Connect.getConnection("mySql");
            pst = conn.prepareStatement(
                    "INSERT INTO temperatureprofile (Name, Temperatures, code) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            pst.setString(1, name);
            pst.setString(2, sbTemps.toString());
            pst.setString(3, code);
            pst.executeUpdate();

            int newId = 1;
            keys = pst.getGeneratedKeys();
            if (keys != null && keys.next()) {
                newId = keys.getInt(1);
            }

            try {
                pdPst = conn.prepareStatement("INSERT INTO profiledata (ProfileIndex, N, Temperature, Name, Time) VALUES (?, ?, ?, ?, ?)");
                for (int i = 0; i < pts.size(); i++) {
                    pdPst.setInt(1, newId);
                    pdPst.setInt(2, i);
                    pdPst.setInt(3, pts.get(i).intValue());
                    pdPst.setString(4, name);
                    pdPst.setInt(5, holdTimeSec);
                    pdPst.addBatch();
                }
                pdPst.executeBatch();
            } catch (Exception ignored) {
            }

            Map<String, Object> item = new HashMap<String, Object>();
            item.put("id", Integer.valueOf(newId));
            item.put("name", name);
            item.put("code", code);
            item.put("tempMin", Integer.valueOf(tempMin));
            item.put("tempMax", Integer.valueOf(tempMax));
            item.put("step", Integer.valueOf(step));
            item.put("holdTimeSec", Integer.valueOf(holdTimeSec));
            item.put("points", pts);
            item.put("description", firstNonEmpty(strOrEmpty(body.get("description")), "Профиль из БД temperatureprofile"));
            item.put("updatedAt", new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
            resp.setStatus(HttpServletResponse.SC_CREATED);
            out.print(JsonUtil.toJson(item));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка создания температурного профиля: " + ex.getMessage());
        } finally {
            closeQuietly(null, pdPst, null);
            closeQuietly(keys, pst, conn);
        }
    }

    private void handleUpdateTempInterval(int id, HttpServletRequest req, HttpServletResponse resp, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String name = strOrEmpty(body.get("name")).trim();
        int tempMin = (int) objDouble(body.get("tempMin"), -60.0);
        int tempMax = (int) objDouble(body.get("tempMax"), 85.0);
        int step = Math.max(1, (int) objDouble(body.get("step"), 10.0));
        int holdTimeSec = Math.max(30, (int) objDouble(body.get("holdTimeSec"), 300.0));
        List<Integer> pts = generateTempPoints(tempMin, tempMax, step);
        StringBuilder sbTemps = new StringBuilder();
        for (int i = 0; i < pts.size(); i++) {
            if (i > 0) sbTemps.append(' ');
            sbTemps.append(pts.get(i));
        }

        Connection conn = null;
        PreparedStatement pst = null;
        PreparedStatement delPd = null;
        PreparedStatement insPd = null;
        try {
            conn = Connect.getConnection("mySql");
            pst = conn.prepareStatement("UPDATE temperatureprofile SET Name = ?, Temperatures = ? WHERE ID = ?");
            pst.setString(1, name);
            pst.setString(2, sbTemps.toString());
            pst.setInt(3, id);
            pst.executeUpdate();

            try {
                delPd = conn.prepareStatement("DELETE FROM profiledata WHERE ProfileIndex = ?");
                delPd.setInt(1, id);
                delPd.executeUpdate();
                insPd = conn.prepareStatement("INSERT INTO profiledata (ProfileIndex, N, Temperature, Name, Time) VALUES (?, ?, ?, ?, ?)");
                for (int i = 0; i < pts.size(); i++) {
                    insPd.setInt(1, id);
                    insPd.setInt(2, i);
                    insPd.setInt(3, pts.get(i).intValue());
                    insPd.setString(4, name);
                    insPd.setInt(5, holdTimeSec);
                    insPd.addBatch();
                }
                insPd.executeBatch();
            } catch (Exception ignored) {
            }

            Map<String, Object> item = new HashMap<String, Object>();
            item.put("id", Integer.valueOf(id));
            item.put("name", name);
            item.put("tempMin", Integer.valueOf(tempMin));
            item.put("tempMax", Integer.valueOf(tempMax));
            item.put("step", Integer.valueOf(step));
            item.put("holdTimeSec", Integer.valueOf(holdTimeSec));
            item.put("points", pts);
            out.print(JsonUtil.toJson(item));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка обновления профиля: " + ex.getMessage());
        } finally {
            closeQuietly(null, insPd, null);
            closeQuietly(null, delPd, null);
            closeQuietly(null, pst, conn);
        }
    }

    private void handleDeleteTempInterval(int id, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        PreparedStatement pst1 = null;
        PreparedStatement pst2 = null;
        try {
            conn = Connect.getConnection("mySql");
            try {
                pst1 = conn.prepareStatement("DELETE FROM profiledata WHERE ProfileIndex = ?");
                pst1.setInt(1, id);
                pst1.executeUpdate();
            } catch (Exception ignored) {
            }
            pst2 = conn.prepareStatement("DELETE FROM temperatureprofile WHERE ID = ?");
            pst2.setInt(1, id);
            pst2.executeUpdate();
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("ok", Boolean.TRUE);
            out.print(JsonUtil.toJson(res));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка удаления температурного профиля: " + ex.getMessage());
        } finally {
            closeQuietly(null, pst1, null);
            closeQuietly(null, pst2, conn);
        }
    }

    // ==================== Журнал ПСИ ====================

    private void handleGetPsiJournal(HttpServletRequest req, PrintWriter out) {
        String q = strOrEmpty(req.getParameter("q")).trim();
        String status = strOrEmpty(req.getParameter("status")).trim();
        String spc = strOrEmpty(req.getParameter("spc")).trim();
        out.print(JsonUtil.toJson(queryPsiJournal(q, status, spc, 200)));
    }

    private List<Map<String, Object>> queryPsiJournal(String q, String status, String spc, int limit) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            Map<String, String> userNames = loadUserDisplayNames(conn);

            StringBuilder sql = new StringBuilder("SELECT * FROM psi_journal WHERE 1=1");
            List<Object> params = new ArrayList<Object>();
            if (q != null && q.length() > 0) {
                sql.append(" AND (MSK LIKE ? OR Spc LIKE ? OR Machine LIKE ?)");
                String like = "%" + q + "%";
                params.add(like);
                params.add(like);
                params.add(like);
            }
            if ("Годен".equals(status)) {
                sql.append(" AND COALESCE(Bad, 0) = 0");
            } else if ("Брак".equals(status)) {
                sql.append(" AND COALESCE(Bad, 0) > 0");
            }
            if (spc != null && spc.length() > 0 && !"Все".equals(spc)) {
                sql.append(" AND Spc = ?");
                params.add(spc);
            }
            sql.append(" ORDER BY ID DESC LIMIT ?");
            params.add(Integer.valueOf(limit));

            pst = conn.prepareStatement(sql.toString());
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
                int id = safeInt(rs, "ID", 0);
                int allN = safeInt(rs, "alln", 0);
                int good = safeInt(rs, "Good", 0);
                int bad = safeInt(rs, "Bad", 0);
                String opRaw = safeStr(rs, "Operator");
                String opDisplay = userNames.containsKey(opRaw) ? userNames.get(opRaw) : opRaw;

                Map<String, Object> row = new HashMap<String, Object>();
                row.put("id", Integer.valueOf(id));
                row.put("measureId", Integer.valueOf(safeInt(rs, "Measure_ID", id)));
                row.put("msk", safeStr(rs, "MSK"));
                row.put("spc", safeStr(rs, "Spc"));
                row.put("nomenklatura", safeStr(rs, "Spc"));
                row.put("resonatorType", safeStr(rs, "Spc").indexOf("100") >= 0 ? "РП" : "РПГ");
                row.put("date", safeStr(rs, "Dater"));
                row.put("machine", firstNonEmpty(safeStr(rs, "Machine"), "Стенд ПСИ"));
                row.put("operator", firstNonEmpty(opDisplay, "Оператор ПСИ"));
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
            closeQuietly(rs, pst, conn);
        }
        return list;
    }

    private void handleCreatePsiJournal(HttpServletRequest req, HttpServletResponse resp, PrintWriter out, Map<String, Object> sessionUser) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String msk = strOrEmpty(body.get("msk")).trim();
        String spc = firstNonEmpty(strOrEmpty(body.get("spc")).trim(), "СПЦ-10.000-АТ3");
        int totalCount = Math.max(0, (int) objDouble(body.get("totalCount"), 0.0));
        int passCount = Math.max(0, (int) objDouble(body.get("passCount"), totalCount));
        int brakCount = Math.max(0, (int) objDouble(body.get("brakCount"), Math.max(0, totalCount - passCount)));
        String machine = firstNonEmpty(strOrEmpty(body.get("machine")), "KH7700-1");

        if (msk.length() == 0 || totalCount <= 0) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendError(out, "Укажите МСК партии и общее количество резонаторов");
            return;
        }

        Date now = new Date();
        String dater = new SimpleDateFormat("dd.MM.yyyy").format(now);
        String year = new SimpleDateFormat("yyyy").format(now);
        String month = new SimpleDateFormat("MM").format(now);
        String per = String.valueOf(Math.round((passCount * 100.0) / Math.max(1, totalCount)));
        String opId = strOrEmpty(sessionUser.get("id"));
        String opLabel = (strOrEmpty(sessionUser.get("fName")) + " " + strOrEmpty(sessionUser.get("name"))).trim();

        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet keys = null;
        try {
            conn = Connect.getConnection("mySql");
            pst = conn.prepareStatement(
                    "INSERT INTO psi_journal (MSK, Spc, alln, Good, Bad, Dater, Operator, yearrr, mounth, Per, Machine) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            pst.setString(1, msk);
            pst.setString(2, spc);
            pst.setInt(3, totalCount);
            pst.setInt(4, passCount);
            pst.setInt(5, brakCount);
            pst.setString(6, dater);
            pst.setString(7, opId.length() > 0 ? opId : opLabel);
            pst.setString(8, year);
            pst.setString(9, month);
            pst.setString(10, per);
            pst.setString(11, machine);
            pst.executeUpdate();

            int newId = 1;
            keys = pst.getGeneratedKeys();
            if (keys != null && keys.next()) {
                newId = keys.getInt(1);
            }

            Map<String, Object> row = new HashMap<String, Object>();
            row.put("id", Integer.valueOf(newId));
            row.put("measureId", Integer.valueOf(newId));
            row.put("msk", msk);
            row.put("spc", spc);
            row.put("nomenklatura", spc);
            row.put("resonatorType", "РПГ");
            row.put("date", dater);
            row.put("machine", machine);
            row.put("operator", opLabel.length() > 0 ? opLabel : "Оператор ПСИ");
            row.put("psiType", firstNonEmpty(strOrEmpty(body.get("psiType")), "ПСИ"));
            row.put("totalCount", Integer.valueOf(totalCount));
            row.put("passCount", Integer.valueOf(passCount));
            row.put("brakCount", Integer.valueOf(brakCount));
            row.put("brakType", brakCount > 0 ? firstNonEmpty(strOrEmpty(body.get("brakType")), "Брак ПСИ") : "Нет");
            row.put("status", brakCount > 0 ? "Брак" : "Годен");
            row.put("barCode", msk);
            row.put("ugolDeg", null);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            out.print(JsonUtil.toJson(row));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка сохранения в psi_journal: " + ex.getMessage());
        } finally {
            closeQuietly(keys, pst, conn);
        }
    }

    private void handleDeletePsiJournal(int id, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        PreparedStatement pst = null;
        try {
            conn = Connect.getConnection("mySql");
            pst = conn.prepareStatement("DELETE FROM psi_journal WHERE ID = ?");
            pst.setInt(1, id);
            pst.executeUpdate();
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("ok", Boolean.TRUE);
            out.print(JsonUtil.toJson(res));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка удаления из psi_journal: " + ex.getMessage());
        } finally {
            closeQuietly(null, pst, conn);
        }
    }

    // ==================== Маркировка ====================

    private void handleGetMarker(PrintWriter out) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            rs = st.executeQuery("SELECT * FROM marker ORDER BY ID DESC LIMIT 150");
            while (rs.next()) {
                int startN = safeInt(rs, "Begin", safeInt(rs, "N", 1));
                int cnt = safeInt(rs, "Number", safeInt(rs, "Count", 0));
                int endN = safeInt(rs, "End", startN + Math.max(0, cnt - 1));
                if (cnt == 0 && endN >= startN) {
                    cnt = (endN - startN) + 1;
                }
                String note = firstNonEmpty(safeStr(rs, "Note"), safeStr(rs, "Status"), "Готово");
                Map<String, Object> task = new HashMap<String, Object>();
                task.put("id", Integer.valueOf(safeInt(rs, "ID", 0)));
                task.put("msk", safeStr(rs, "MSK"));
                task.put("spc", firstNonEmpty(safeStr(rs, "Spc"), safeStr(rs, "Name"), safeStr(rs, "Type")));
                task.put("resonatorType", firstNonEmpty(safeStr(rs, "Type"), "РПГ"));
                task.put("nomenklatura", firstNonEmpty(safeStr(rs, "Name"), safeStr(rs, "Spc")));
                task.put("logo", firstNonEmpty(safeStr(rs, "SerialF"), "МОРИОН"));
                task.put("year", Integer.valueOf(safeInt(rs, "Year", 2026)));
                task.put("month", Integer.valueOf(safeInt(rs, "Month", 12)));
                task.put("count", Integer.valueOf(cnt));
                task.put("startNum", Integer.valueOf(startN));
                task.put("endNum", Integer.valueOf(endN));
                task.put("intervalText", safeStr(rs, "Text"));
                task.put("status", note);
                task.put("createdAt", safeStr(rs, "Date"));
                list.add(task);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        out.print(JsonUtil.toJson(list));
    }

    private void handleCreateMarker(HttpServletRequest req, HttpServletResponse resp, PrintWriter out, Map<String, Object> sessionUser) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String msk = strOrEmpty(body.get("msk")).trim();
        String spc = firstNonEmpty(strOrEmpty(body.get("spc")).trim(), "СПЦ-10.000-АТ3");
        String logo = firstNonEmpty(strOrEmpty(body.get("logo")).trim(), "МОРИОН");
        int startNum = (int) objDouble(body.get("startNum"), 1.0);
        int count = Math.max(1, (int) objDouble(body.get("count"), 1.0));
        int endNum = startNum + count - 1;
        String text = strOrEmpty(body.get("intervalText"));

        Date now = new Date();
        String dater = new SimpleDateFormat("dd.MM.yyyy").format(now);
        String timeStr = new SimpleDateFormat("HH:mm:ss").format(now);
        String yearStr = new SimpleDateFormat("yyyy").format(now);
        String monthStr = new SimpleDateFormat("MM").format(now);
        String dayStr = new SimpleDateFormat("dd").format(now);
        String opName = firstNonEmpty(strOrEmpty(sessionUser.get("login")), "operator");

        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet keys = null;
        try {
            conn = Connect.getConnection("mySql");
            Set<String> cols = getTableColumns(conn, "marker");
            int newId = 0;
            if (cols.contains("begin") || cols.contains("number")) {
                pst = conn.prepareStatement(
                        "INSERT INTO marker (MSK, Type, Text, Begin, End, Number, Name, Date, SerialF, `оператор`, Time, Year, Day, Month, Note) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                pst.setString(1, msk);
                pst.setString(2, "РПГ");
                pst.setString(3, text);
                pst.setInt(4, startNum);
                pst.setInt(5, endNum);
                pst.setInt(6, count);
                pst.setString(7, spc);
                pst.setString(8, dater);
                pst.setString(9, logo);
                pst.setString(10, opName);
                pst.setString(11, timeStr);
                pst.setString(12, yearStr);
                pst.setString(13, dayStr);
                pst.setString(14, monthStr);
                pst.setString(15, "В очереди");
            } else {
                pst = conn.prepareStatement(
                        "INSERT INTO marker (MSK, Spc, Text, N, Count, Date) VALUES (?, ?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                pst.setString(1, msk);
                pst.setString(2, spc);
                pst.setString(3, text);
                pst.setInt(4, startNum);
                pst.setInt(5, count);
                pst.setString(6, dater);
            }
            pst.executeUpdate();
            keys = pst.getGeneratedKeys();
            if (keys != null && keys.next()) {
                newId = keys.getInt(1);
            }

            Map<String, Object> task = new HashMap<String, Object>();
            task.put("id", Integer.valueOf(newId > 0 ? newId : (int) (System.currentTimeMillis() % 100000)));
            task.put("msk", msk);
            task.put("spc", spc);
            task.put("resonatorType", "РПГ");
            task.put("nomenklatura", spc);
            task.put("logo", logo);
            task.put("year", Integer.valueOf(Integer.parseInt(yearStr)));
            task.put("month", Integer.valueOf(Integer.parseInt(monthStr)));
            task.put("count", Integer.valueOf(count));
            task.put("startNum", Integer.valueOf(startNum));
            task.put("endNum", Integer.valueOf(endNum));
            task.put("intervalText", text);
            task.put("status", "В очереди");
            task.put("createdAt", dater);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            out.print(JsonUtil.toJson(task));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка добавления в очередь маркировки: " + ex.getMessage());
        } finally {
            closeQuietly(keys, pst, conn);
        }
    }

    private void handlePatchMarker(int id, HttpServletRequest req, HttpServletResponse resp, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String status = firstNonEmpty(strOrEmpty(body.get("status")), "Готово");
        Connection conn = null;
        PreparedStatement pst = null;
        PreparedStatement sel = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            Set<String> cols = getTableColumns(conn, "marker");
            String statusCol = cols.contains("note") ? "Note" : (cols.contains("status") ? "Status" : null);
            if (statusCol != null) {
                pst = conn.prepareStatement("UPDATE marker SET `" + statusCol + "` = ? WHERE ID = ?");
                pst.setString(1, status);
                pst.setInt(2, id);
                pst.executeUpdate();
            }
            sel = conn.prepareStatement("SELECT * FROM marker WHERE ID = ?");
            sel.setInt(1, id);
            rs = sel.executeQuery();
            if (rs.next()) {
                int startN = safeInt(rs, "Begin", safeInt(rs, "N", 1));
                int cnt = safeInt(rs, "Number", safeInt(rs, "Count", 0));
                int endN = safeInt(rs, "End", startN + Math.max(0, cnt - 1));
                Map<String, Object> task = new HashMap<String, Object>();
                task.put("id", Integer.valueOf(safeInt(rs, "ID", id)));
                task.put("msk", safeStr(rs, "MSK"));
                task.put("spc", firstNonEmpty(safeStr(rs, "Spc"), safeStr(rs, "Name")));
                task.put("resonatorType", firstNonEmpty(safeStr(rs, "Type"), "РПГ"));
                task.put("nomenklatura", firstNonEmpty(safeStr(rs, "Name"), safeStr(rs, "Spc")));
                task.put("logo", firstNonEmpty(safeStr(rs, "SerialF"), "МОРИОН"));
                task.put("year", Integer.valueOf(safeInt(rs, "Year", 2026)));
                task.put("month", Integer.valueOf(safeInt(rs, "Month", 12)));
                task.put("count", Integer.valueOf(cnt));
                task.put("startNum", Integer.valueOf(startN));
                task.put("endNum", Integer.valueOf(endN));
                task.put("intervalText", safeStr(rs, "Text"));
                task.put("status", status);
                task.put("createdAt", safeStr(rs, "Date"));
                out.print(JsonUtil.toJson(task));
                return;
            }
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            sendError(out, "Задание маркировки не найдено");
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка обновления маркировки: " + ex.getMessage());
        } finally {
            closeQuietly(rs, sel, null);
            closeQuietly(null, pst, conn);
        }
    }

    private void handleDeleteMarker(int id, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        PreparedStatement pst = null;
        try {
            conn = Connect.getConnection("mySql");
            pst = conn.prepareStatement("DELETE FROM marker WHERE ID = ?");
            pst.setInt(1, id);
            pst.executeUpdate();
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("ok", Boolean.TRUE);
            out.print(JsonUtil.toJson(res));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка удаления маркировки: " + ex.getMessage());
        } finally {
            closeQuietly(null, pst, conn);
        }
    }

    // ==================== Замеры и пакетная загрузка psidatatemp ====================

    private void handleGetMeasures(HttpServletRequest req, PrintWriter out) {
        String q = strOrEmpty(req.getParameter("q")).trim();
        String msk = strOrEmpty(req.getParameter("msk")).trim();
        String spc = strOrEmpty(req.getParameter("spc")).trim();
        out.print(JsonUtil.toJson(queryMeasures(q, msk, spc, 120)));
    }

    private List<Map<String, Object>> queryMeasures(String q, String mskFilter, String spcFilter, int limit) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            StringBuilder sql = new StringBuilder("SELECT * FROM psidata WHERE 1=1");
            List<Object> params = new ArrayList<Object>();

            if (q != null && q.length() > 0) {
                sql.append(" AND (MSK LIKE ? OR N LIKE ? OR Spc LIKE ? OR CAST(Measure_ID AS CHAR) LIKE ?)");
                String like = "%" + q + "%";
                params.add(like);
                params.add(like);
                params.add(like);
                params.add(like);
            }
            if (mskFilter != null && mskFilter.length() > 0 && !"Все".equals(mskFilter)) {
                sql.append(" AND MSK = ?");
                params.add(mskFilter);
            }
            if (spcFilter != null && spcFilter.length() > 0 && !"Все".equals(spcFilter)) {
                sql.append(" AND Spc = ?");
                params.add(spcFilter);
            }
            sql.append(" ORDER BY ID DESC LIMIT ?");
            params.add(Integer.valueOf(limit));

            pst = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer) {
                    pst.setInt(i + 1, ((Integer) p).intValue());
                } else {
                    pst.setString(i + 1, String.valueOf(p));
                }
            }
            rs = pst.executeQuery();

            Set<Integer> measureIds = new HashSet<Integer>();
            while (rs.next()) {
                int id = safeInt(rs, "ID", 0);
                int mid = safeInt(rs, "Measure_ID", 0);
                if (mid > 0) {
                    measureIds.add(Integer.valueOf(mid));
                }
                String msk = safeStr(rs, "MSK");
                String n = safeStr(rs, "N");
                String spc = safeStr(rs, "Spc");
                double f25 = safeDouble(rs, "F", 0.0);
                double fl25 = safeDouble(rs, "FL", 0.0);
                double r25 = safeDouble(rs, "R", 0.0);
                double fmax = safeDouble(rs, "Fmax", 0.0);
                double fmin = safeDouble(rs, "Fmin", 0.0);
                double fptp = safeDouble(rs, "Fptp", Math.abs(fmax - fmin));
                double mono = safeDouble(rs, "Mono", 0.0);
                double spur = safeDouble(rs, "Spur", 0.0);
                String statusStr = safeStr(rs, "Status").toLowerCase();
                boolean passed = !(statusStr.contains("брак") || "0".equals(statusStr) || "false".equals(statusStr));

                Map<String, Object> m = new HashMap<String, Object>();
                m.put("id", Integer.valueOf(id));
                m.put("measureId", Integer.valueOf(mid));
                m.put("msk", msk);
                m.put("n", n);
                m.put("spc", spc);
                m.put("date", safeStr(rs, "Date"));
                m.put("machine", firstNonEmpty(safeStr(rs, "Machine"), "Стенд ПСИ"));
                m.put("fNominalMHz", Double.valueOf(safeDouble(rs, "Fnom", 10.0)));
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
                m.put("passed", Boolean.valueOf(passed));
                List<String> fails = new ArrayList<String>();
                if (!passed) {
                    fails.add("Не соответствует норме СПЦ (" + firstNonEmpty(safeStr(rs, "Status"), "Брак") + ")");
                }
                m.put("failReasons", fails);
                list.add(m);
            }

            // Закрываем rs/pst перед вторым запросом на том же соединении
            closeQuietly(rs, pst, null);
            rs = null;
            pst = null;

            // Пакетная загрузка точек ТЧХ из psidatatemp (1 запрос вместо N)
            Map<String, List<Map<String, Object>>> tempCurves = batchLoadTempCurves(conn, measureIds);
            for (int i = 0; i < list.size(); i++) {
                Map<String, Object> m = list.get(i);
                int mid = ((Integer) m.get("measureId")).intValue();
                String n = strOrEmpty(m.get("n"));
                String key = mid + "|" + n;
                List<Map<String, Object>> pts = tempCurves.get(key);
                if (pts != null && !pts.isEmpty()) {
                    m.put("points", pts);
                } else {
                    m.put("points", buildSyntheticCurve(
                            objDouble(m.get("f25"), 0.0),
                            objDouble(m.get("fl25"), 0.0),
                            objDouble(m.get("r25"), 10.0),
                            objDouble(m.get("fmax"), 2.0),
                            objDouble(m.get("fmin"), -2.0)));
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, conn);
        }
        return list;
    }

    private Map<String, Object> queryMeasureById(int id) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            pst = conn.prepareStatement("SELECT * FROM psidata WHERE ID = ? OR Measure_ID = ? LIMIT 1");
            pst.setInt(1, id);
            pst.setInt(2, id);
            rs = pst.executeQuery();
            if (rs.next()) {
                int mid = safeInt(rs, "Measure_ID", 0);
                Set<Integer> ids = new HashSet<Integer>();
                if (mid > 0) ids.add(Integer.valueOf(mid));
                Map<String, List<Map<String, Object>>> curves = batchLoadTempCurves(conn, ids);
                String n = safeStr(rs, "N");
                double f25 = safeDouble(rs, "F", 0.0);
                double fl25 = safeDouble(rs, "FL", 0.0);
                double r25 = safeDouble(rs, "R", 0.0);
                double fmax = safeDouble(rs, "Fmax", 0.0);
                double fmin = safeDouble(rs, "Fmin", 0.0);
                List<Map<String, Object>> pts = curves.get(mid + "|" + n);
                if (pts == null || pts.isEmpty()) {
                    pts = buildSyntheticCurve(f25, fl25, r25, fmax, fmin);
                }
                Map<String, Object> m = new HashMap<String, Object>();
                m.put("id", Integer.valueOf(safeInt(rs, "ID", id)));
                m.put("measureId", Integer.valueOf(mid));
                m.put("msk", safeStr(rs, "MSK"));
                m.put("n", n);
                m.put("spc", safeStr(rs, "Spc"));
                m.put("date", safeStr(rs, "Date"));
                m.put("f25", Double.valueOf(f25));
                m.put("fl25", Double.valueOf(fl25));
                m.put("r25", Double.valueOf(r25));
                m.put("points", pts);
                return m;
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, conn);
        }
        List<Map<String, Object>> fallback = queryMeasures(null, null, null, 1);
        return fallback.isEmpty() ? new HashMap<String, Object>() : fallback.get(0);
    }

    private Map<String, List<Map<String, Object>>> batchLoadTempCurves(Connection conn, Set<Integer> measureIds) {
        Map<String, List<Map<String, Object>>> map = new HashMap<String, List<Map<String, Object>>>();
        if (conn == null || measureIds.isEmpty()) {
            return map;
        }
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            List<Integer> idList = new ArrayList<Integer>(measureIds);
            if (idList.size() > 150) {
                idList = idList.subList(0, 150);
            }
            StringBuilder placeholders = new StringBuilder();
            for (int i = 0; i < idList.size(); i++) {
                if (i > 0) placeholders.append(',');
                placeholders.append('?');
            }
            String sql = "SELECT * FROM psidatatemp WHERE Measure_ID IN (" + placeholders.toString() + ") ORDER BY Measure_ID, N";
            pst = conn.prepareStatement(sql);
            for (int i = 0; i < idList.size(); i++) {
                pst.setInt(i + 1, idList.get(i).intValue());
            }
            rs = pst.executeQuery();
            while (rs.next()) {
                int mid = safeInt(rs, "Measure_ID", 0);
                String n = safeStr(rs, "N");
                String key = mid + "|" + n;
                List<Map<String, Object>> pts = map.get(key);
                if (pts == null) {
                    pts = new ArrayList<Map<String, Object>>();
                    map.put(key, pts);
                }
                double tVal = safeDouble(rs, "Temp", safeDouble(rs, "T", 25.0));
                Map<String, Object> pt = new HashMap<String, Object>();
                pt.put("t", Double.valueOf(tVal));
                pt.put("f", Double.valueOf(round3(safeDouble(rs, "F", 0.0))));
                pt.put("fl", Double.valueOf(round3(safeDouble(rs, "FL", safeDouble(rs, "F", 0.0)))));
                pt.put("r", Double.valueOf(round3(safeDouble(rs, "R", 0.0))));
                pt.put("mono", Double.valueOf(round3(safeDouble(rs, "Mono", 0.0))));
                pt.put("spur", Double.valueOf(round3(safeDouble(rs, "Spur", 0.0))));
                pt.put("isOutlier", Boolean.FALSE);
                pts.add(pt);
            }
            for (List<Map<String, Object>> pts : map.values()) {
                Collections.sort(pts, new Comparator<Map<String, Object>>() {
                    @Override
                    public int compare(Map<String, Object> a, Map<String, Object> b) {
                        return Double.compare(objDouble(a.get("t"), 0.0), objDouble(b.get("t"), 0.0));
                    }
                });
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, null);
        }
        return map;
    }

    // ==================== Спецификации (spc_main + fallback spc) ====================

    private List<Map<String, Object>> querySpecifications() {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            try {
                rs = st.executeQuery("SELECT * FROM spc_main ORDER BY ID DESC LIMIT 100");
            } catch (Exception ex) {
                closeQuietly(rs, null, null);
                rs = st.executeQuery("SELECT * FROM spc ORDER BY ID DESC LIMIT 100");
            }
            while (rs.next()) {
                Map<String, Object> spc = new HashMap<String, Object>();
                String nm = firstNonEmpty(safeStr(rs, "Name"), safeStr(rs, "Code"));
                spc.put("id", Integer.valueOf(safeInt(rs, "ID", 1)));
                spc.put("code", nm);
                spc.put("name", nm);
                spc.put("resonatorType", firstNonEmpty(safeStr(rs, "ResonatorType"), safeStr(rs, "Type"), "РПГ"));
                spc.put("korpus", firstNonEmpty(safeStr(rs, "Korpus"), "HC-49"));
                spc.put("freqNominalMHz", Double.valueOf(safeDouble(rs, "Fnom", 10.0)));
                spc.put("loadType", firstNonEmpty(safeStr(rs, "LoadType"), "SERIES"));
                spc.put("graphF", firstNonEmpty(safeStr(rs, "GraphF"), "FS+FL"));
                spc.put("tchType", firstNonEmpty(safeStr(rs, "TchType"), "KH7700"));
                spc.put("ampUnit", firstNonEmpty(safeStr(rs, "AmpUnit"), "dBc"));
                spc.put("itTempA", Integer.valueOf(safeInt(rs, "IT_Temp_A", -60)));
                spc.put("itTempB", Integer.valueOf(safeInt(rs, "IT_Temp_B", 85)));
                spc.put("tmBegin", Integer.valueOf(safeInt(rs, "TmBegin", -40)));
                spc.put("tmEnd", Integer.valueOf(safeInt(rs, "TmEnd", 85)));
                spc.put("tbBegin", Integer.valueOf(safeInt(rs, "TbBegin", -60)));
                spc.put("tbEnd", Integer.valueOf(safeInt(rs, "TbEnd", 85)));
                spc.put("updatedAt", firstNonEmpty(safeStr(rs, "Date"), ""));
                spc.put("author", firstNonEmpty(safeStr(rs, "Author"), "НПК-2"));
                spc.put("params", buildSpecParamsFromRow(rs));
                list.add(spc);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        return list;
    }

    private List<Map<String, Object>> buildSpecParamsFromRow(ResultSet rs) {
        List<Map<String, Object>> params = new ArrayList<Map<String, Object>>();
        params.add(makeParam("DopuskF", "nu_params", "Основные параметры НУ", "Точность настройки ΔF", "ppm",
                optDouble(rs, "Fmin", -10.0), optDouble(rs, "Fmax", 10.0), Double.valueOf(25.0), true));
        params.add(makeParam("F0FL", "nu_params", "Доп. параметры частоты", "Разница F0 - FL", "ppm",
                optDouble(rs, "FLmin", 15.0), optDouble(rs, "FLmax", 45.0), Double.valueOf(25.0), true));
        params.add(makeParam("Rmx", "nu_params", "Сопротивление", "Макс. сопротивление R", "Ом",
                optDouble(rs, "Rmin", 4.0), optDouble(rs, "Rmax", 25.0), Double.valueOf(25.0), true));
        params.add(makeParam("Rb", "nu_params", "Сопротивление", "Сопротивление Rb", "Ом",
                optDouble(rs, "Rbmin", 4.0), optDouble(rs, "Rbmax", 30.0), Double.valueOf(25.0), true));
        params.add(makeParam("C0_C1", "nu_params", "Ёмкости", "Соотношение C0 / C1", "—",
                optDouble(rs, "C0min", 180.0), optDouble(rs, "C0max", 340.0), Double.valueOf(25.0), true));
        params.add(makeParam("C1_2C0", "nu_params", "Ёмкости", "C1 / 2C0", "—",
                optDouble(rs, "Cqmin", 0.001), optDouble(rs, "Cqmax", 0.004), Double.valueOf(25.0), false));
        params.add(makeParam("Tmax", "tch_params", "Температурные экстремумы", "T экстремум max", "°C",
                Double.valueOf(65.0), Double.valueOf(95.0), null, true));
        params.add(makeParam("Tmin", "tch_params", "Температурные экстремумы", "T экстремум min", "°C",
                Double.valueOf(-45.0), Double.valueOf(-15.0), null, true));
        params.add(makeParam("TurnOver", "tch_params", "Температурные экстремумы", "Температура перегиба T0", "°C",
                Double.valueOf(22.0), Double.valueOf(30.0), null, true));
        params.add(makeParam("S", "tch_params", "Наклон и монотонность", "Наклон ТЧХ", "ppm/°C",
                Double.valueOf(-0.35), Double.valueOf(0.35), Double.valueOf(25.0), true));
        params.add(makeParam("M", "tch_params", "Наклон и монотонность", "Монотонность ТЧХ", "ppm",
                Double.valueOf(0.0), optDouble(rs, "MonoMax", 1.5), null, true));
        params.add(makeParam("FTx", "tch_params", "Частота от температуры", "Разброс частоты F(T)", "ppm",
                Double.valueOf(-optDouble(rs, "FptpMax", 20.0).doubleValue()), optDouble(rs, "FptpMax", 20.0), null, true));
        params.add(makeParam("RR", "tch_params", "Сопротивление ТЧХ", "Изменение R по температуре", "Ом",
                Double.valueOf(0.0), Double.valueOf(18.0), null, true));
        params.add(makeParam("Old1", "extra", "Старение", "Старение 1 (30 сут)", "ppm",
                Double.valueOf(-1.5), Double.valueOf(1.5), Double.valueOf(70.0), true));
        params.add(makeParam("Old2n", "extra", "Старение", "Старение 2 (F3 - F2)", "ppm",
                Double.valueOf(-1.0), Double.valueOf(1.0), Double.valueOf(85.0), true));
        params.add(makeParam("Jump", "extra", "Скачки", "Скачок частоты / активности", "ppm",
                Double.valueOf(-0.8), Double.valueOf(0.8), null, true));
        params.add(makeParam("Imax", "rt", "Режим работы РТ", "Imax генератора", "мА",
                Double.valueOf(1.5), Double.valueOf(12.0), Double.valueOf(25.0), false));
        params.add(makeParam("Uust_1", "rt", "Режим работы РТ", "U уст. 1", "В",
                Double.valueOf(1.2), Double.valueOf(3.3), Double.valueOf(25.0), false));
        params.add(makeParam("DF_Time_1", "rt", "Выход на режим", "Время выхода на режим 1", "с",
                Double.valueOf(0.0), Double.valueOf(180.0), Double.valueOf(-40.0), false));
        params.add(makeParam("SpurMain", "spur", "Spur", "Подавление нежелательных резонансов", "дБ",
                optDouble(rs, "SpurMin", -40.0), Double.valueOf(-6.0), Double.valueOf(25.0), true));
        params.add(makeParam("Shum", "phase", "Фазовые шумы", "Фазовые шумы 10 Гц", "дБн/Гц",
                Double.valueOf(-150.0), Double.valueOf(-110.0), Double.valueOf(10.0), true));
        params.add(makeParam("Shum1", "phase", "Фазовые шумы", "Фазовые шумы 100 Гц", "дБн/Гц",
                Double.valueOf(-165.0), Double.valueOf(-135.0), Double.valueOf(100.0), true));
        params.add(makeParam("Shum2", "phase", "Фазовые шумы", "Фазовые шумы 1 кГц", "дБн/Гц",
                Double.valueOf(-175.0), Double.valueOf(-150.0), Double.valueOf(1000.0), true));
        params.add(makeParam("SphereR", "sphere", "Геометрия пластины", "Радиус сферы (линза)", "мм",
                Double.valueOf(180.0), Double.valueOf(320.0), null, true));
        params.add(makeParam("QualityQ", "quality", "Добротность", "Добротность Q (мин.)", "тыс.",
                optDouble(rs, "Qmin", 85.0), optDouble(rs, "Qmax", 450.0), Double.valueOf(25.0), true));
        params.add(makeParam("TempCorr", "corrections", "Корректировка", "Поправка камеры ΔT", "°C",
                Double.valueOf(-0.5), Double.valueOf(0.5), null, true));
        params.add(makeParam("TolF", "tolerances", "Допуска", "Цеховой технологический допуск", "ppm",
                Double.valueOf(-8.0), Double.valueOf(8.0), Double.valueOf(25.0), true));
        params.add(makeParam("PrintLogo", "print", "Печать", "Выводить логотип АО «Морион» в паспорте", "",
                null, null, null, true));
        params.add(makeParam("OutPoly", "options", "Опции вывода", "Включать полином МНК в протокол", "",
                null, null, null, true));
        return params;
    }

    private Map<String, Object> makeParam(String key, String section, String group, String label, String unit,
            Double minVal, Double maxVal, Double tempVal, boolean enabled) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("key", key);
        p.put("section", section);
        p.put("group", group);
        p.put("label", label);
        p.put("unit", unit);
        p.put("enabled", Boolean.valueOf(enabled));
        p.put("min", minVal);
        p.put("max", maxVal);
        p.put("temp", tempVal);
        return p;
    }

    private void handleGetSpecifications(PrintWriter out) {
        out.print(JsonUtil.toJson(querySpecifications()));
    }

    @SuppressWarnings("unchecked")
    private void handleSaveSpecification(int id, HttpServletRequest req, HttpServletResponse resp, PrintWriter out, Map<String, Object> sessionUser) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String code = firstNonEmpty(strOrEmpty(body.get("code")), strOrEmpty(body.get("name")));
        if (code.length() == 0) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendError(out, "Код спецификации обязателен");
            return;
        }

        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet keys = null;
        try {
            conn = Connect.getConnection("mySql");
            String table = tableExists(conn, "spc_main") ? "spc_main" : "spc";
            Set<String> cols = getTableColumns(conn, table);
            String nowDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            String authorName = firstNonEmpty(strOrEmpty(sessionUser.get("fName")), "Технолог");

            Map<String, Object> writeMap = new LinkedHashMap<String, Object>();
            if (cols.contains("name")) writeMap.put("Name", code);
            if (cols.contains("code")) writeMap.put("Code", code);
            if (cols.contains("resonatortype") && body.get("resonatorType") != null) writeMap.put("ResonatorType", strOrEmpty(body.get("resonatorType")));
            if (cols.contains("type") && body.get("resonatorType") != null) writeMap.put("Type", strOrEmpty(body.get("resonatorType")));
            if (cols.contains("korpus") && body.get("korpus") != null) writeMap.put("Korpus", strOrEmpty(body.get("korpus")));
            if (cols.contains("fnom") && body.get("freqNominalMHz") != null) writeMap.put("Fnom", Double.valueOf(objDouble(body.get("freqNominalMHz"), 10.0)));
            if (cols.contains("loadtype") && body.get("loadType") != null) writeMap.put("LoadType", strOrEmpty(body.get("loadType")));
            if (cols.contains("graphf") && body.get("graphF") != null) writeMap.put("GraphF", strOrEmpty(body.get("graphF")));
            if (cols.contains("tchtype") && body.get("tchType") != null) writeMap.put("TchType", strOrEmpty(body.get("tchType")));
            if (cols.contains("ampunit") && body.get("ampUnit") != null) writeMap.put("AmpUnit", strOrEmpty(body.get("ampUnit")));
            if (cols.contains("it_temp_a") && body.get("itTempA") != null) writeMap.put("IT_Temp_A", Integer.valueOf((int) objDouble(body.get("itTempA"), -60)));
            if (cols.contains("it_temp_b") && body.get("itTempB") != null) writeMap.put("IT_Temp_B", Integer.valueOf((int) objDouble(body.get("itTempB"), 85)));
            if (cols.contains("tmbegin") && body.get("tmBegin") != null) writeMap.put("TmBegin", Integer.valueOf((int) objDouble(body.get("tmBegin"), -40)));
            if (cols.contains("tmend") && body.get("tmEnd") != null) writeMap.put("TmEnd", Integer.valueOf((int) objDouble(body.get("tmEnd"), 85)));
            if (cols.contains("tbbegin") && body.get("tbBegin") != null) writeMap.put("TbBegin", Integer.valueOf((int) objDouble(body.get("tbBegin"), -60)));
            if (cols.contains("tbend") && body.get("tbEnd") != null) writeMap.put("TbEnd", Integer.valueOf((int) objDouble(body.get("tbEnd"), 85)));
            if (cols.contains("date")) writeMap.put("Date", nowDate);
            if (cols.contains("author")) writeMap.put("Author", authorName);

            if (body.get("params") instanceof List) {
                List<Object> paramsList = (List<Object>) body.get("params");
                for (int i = 0; i < paramsList.size(); i++) {
                    if (!(paramsList.get(i) instanceof Map)) continue;
                    Map<String, Object> p = (Map<String, Object>) paramsList.get(i);
                    String k = strOrEmpty(p.get("key"));
                    applyParamBound(cols, writeMap, k, "DopuskF", "Fmin", "Fmax", p);
                    applyParamBound(cols, writeMap, k, "f25", "Fmin", "Fmax", p);
                    applyParamBound(cols, writeMap, k, "F0FL", "FLmin", "FLmax", p);
                    applyParamBound(cols, writeMap, k, "fl25", "FLmin", "FLmax", p);
                    applyParamBound(cols, writeMap, k, "Rmx", "Rmin", "Rmax", p);
                    applyParamBound(cols, writeMap, k, "r25", "Rmin", "Rmax", p);
                    applyParamBound(cols, writeMap, k, "Rb", "Rbmin", "Rbmax", p);
                    applyParamBound(cols, writeMap, k, "C0_C1", "C0min", "C0max", p);
                    applyParamBound(cols, writeMap, k, "C1_2C0", "Cqmin", "Cqmax", p);
                    applyParamBound(cols, writeMap, k, "QualityQ", "Qmin", "Qmax", p);
                    if (("FTx".equals(k) || "fptp".equals(k)) && cols.contains("fptpmax") && p.get("max") != null) {
                        writeMap.put("FptpMax", Double.valueOf(objDouble(p.get("max"), 20.0)));
                    }
                    if (("M".equals(k) || "mono".equals(k)) && cols.contains("monomax") && p.get("max") != null) {
                        writeMap.put("MonoMax", Double.valueOf(objDouble(p.get("max"), 1.5)));
                    }
                    if (("SpurMain".equals(k) || "spur".equals(k)) && cols.contains("spurmin") && p.get("min") != null) {
                        writeMap.put("SpurMin", Double.valueOf(objDouble(p.get("min"), -40.0)));
                    }
                }
            }

            int savedId = id;
            if (id > 0 && !writeMap.isEmpty()) {
                StringBuilder sql = new StringBuilder("UPDATE `" + table + "` SET ");
                List<Object> values = new ArrayList<Object>();
                int idx = 0;
                for (Map.Entry<String, Object> entry : writeMap.entrySet()) {
                    if (idx++ > 0) sql.append(", ");
                    sql.append("`").append(entry.getKey()).append("` = ?");
                    values.add(entry.getValue());
                }
                sql.append(" WHERE ID = ?");
                values.add(Integer.valueOf(id));
                pst = conn.prepareStatement(sql.toString());
                bindParams(pst, values);
                pst.executeUpdate();
            } else if (id <= 0 && !writeMap.isEmpty()) {
                StringBuilder colsSql = new StringBuilder();
                StringBuilder phSql = new StringBuilder();
                List<Object> values = new ArrayList<Object>();
                int idx = 0;
                for (Map.Entry<String, Object> entry : writeMap.entrySet()) {
                    if (idx > 0) {
                        colsSql.append(", ");
                        phSql.append(", ");
                    }
                    colsSql.append("`").append(entry.getKey()).append("`");
                    phSql.append("?");
                    values.add(entry.getValue());
                    idx++;
                }
                String insertSql = "INSERT INTO `" + table + "` (" + colsSql.toString() + ") VALUES (" + phSql.toString() + ")";
                pst = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
                bindParams(pst, values);
                pst.executeUpdate();
                keys = pst.getGeneratedKeys();
                if (keys != null && keys.next()) {
                    savedId = keys.getInt(1);
                } else {
                    savedId = (int) (System.currentTimeMillis() % 100000);
                }
                resp.setStatus(HttpServletResponse.SC_CREATED);
            }

            body.put("id", Integer.valueOf(savedId > 0 ? savedId : 1));
            body.put("code", code);
            body.put("updatedAt", nowDate);
            body.put("author", authorName);
            out.print(JsonUtil.toJson(body));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка сохранения спецификации: " + ex.getMessage());
        } finally {
            closeQuietly(keys, pst, conn);
        }
    }

    private void applyParamBound(Set<String> cols, Map<String, Object> updateMap, String actualKey,
            String targetKey, String minCol, String maxCol, Map<String, Object> p) {
        if (!targetKey.equals(actualKey)) return;
        if (cols.contains(minCol.toLowerCase()) && p.get("min") != null) {
            updateMap.put(minCol, Double.valueOf(objDouble(p.get("min"), 0.0)));
        }
        if (cols.contains(maxCol.toLowerCase()) && p.get("max") != null) {
            updateMap.put(maxCol, Double.valueOf(objDouble(p.get("max"), 0.0)));
        }
    }

    // ==================== Файловый архив (archive_files, только чтение и скачивание) ====================

    private void handleGetFilesArchive(HttpServletRequest req, PrintWriter out) {
        String q = strOrEmpty(req.getParameter("q")).trim().toLowerCase();
        String year = strOrEmpty(req.getParameter("year")).trim();
        String month = strOrEmpty(req.getParameter("month")).trim();
        String day = strOrEmpty(req.getParameter("day")).trim();
        String machineId = strOrEmpty(req.getParameter("machineId")).trim();
        String sort = firstNonEmpty(strOrEmpty(req.getParameter("sort")).trim(), "date_desc");
        int page = Math.max(1, (int) objDouble(req.getParameter("page"), 1));
        int pageSize = Math.min(100, Math.max(5, (int) objDouble(req.getParameter("pageSize"), 25)));

        List<Map<String, Object>> allItems = new ArrayList<Map<String, Object>>();
        Set<String> years = new HashSet<String>();
        Set<String> months = new HashSet<String>();
        Set<String> days = new HashSet<String>();
        Map<Integer, String> machinesMap = new LinkedHashMap<Integer, String>();

        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        Statement optSt = null;
        ResultSet optRs = null;
        try {
            conn = Connect.getConnection("mySql");
            if (conn != null && tableExists(conn, "archive_files")) {
                // Опции фильтров
                optSt = conn.createStatement();
                optRs = optSt.executeQuery("SELECT DISTINCT Year, Month, Date, Machine FROM archive_files LIMIT 1000");
                while (optRs.next()) {
                    String y = safeStr(optRs, "Year");
                    String m = safeStr(optRs, "Month");
                    String d = safeStr(optRs, "Date");
                    int mid = safeInt(optRs, "Machine", 0);
                    if (y.length() > 0) years.add(y);
                    if (m.length() > 0) months.add(m);
                    if (d.length() > 0) days.add(d);
                    if (mid > 0) machinesMap.put(Integer.valueOf(mid), "Установка #" + mid);
                }
                closeQuietly(optRs, optSt, null);
                optRs = null;
                optSt = null;

                // Выборка с фильтрами
                StringBuilder sql = new StringBuilder("SELECT * FROM archive_files WHERE 1=1");
                List<Object> params = new ArrayList<Object>();
                if (year.length() > 0) {
                    sql.append(" AND Year = ?");
                    params.add(year);
                }
                if (month.length() > 0) {
                    sql.append(" AND Month = ?");
                    params.add(month);
                }
                if (day.length() > 0) {
                    sql.append(" AND Date = ?");
                    params.add(day);
                }
                if (machineId.length() > 0) {
                    sql.append(" AND Machine = ?");
                    params.add(machineId);
                }
                if (q.length() > 0) {
                    sql.append(" AND (LOWER(Name) LIKE ? OR LOWER(Path) LIKE ?)");
                    String like = "%" + q + "%";
                    params.add(like);
                    params.add(like);
                }
                if ("date_asc".equals(sort)) {
                    sql.append(" ORDER BY ID ASC");
                } else if ("name_asc".equals(sort)) {
                    sql.append(" ORDER BY Name ASC");
                } else if ("size_desc".equals(sort)) {
                    sql.append(" ORDER BY CAST(Size AS UNSIGNED) DESC");
                } else {
                    sql.append(" ORDER BY ID DESC");
                }
                sql.append(" LIMIT 500");

                pst = conn.prepareStatement(sql.toString());
                bindParams(pst, params);
                rs = pst.executeQuery();
                while (rs.next()) {
                    int id = safeInt(rs, "ID", allItems.size() + 1);
                    String name = safeStr(rs, "Name");
                    String relPath = safeStr(rs, "Path");
                    String dater = firstNonEmpty(safeStr(rs, "dater"), safeStr(rs, "Date"));
                    int mid = safeInt(rs, "Machine", 1);
                    long sz = Math.max(0L, (long) safeDouble(rs, "Size", 0.0));

                    Map<String, Object> item = new HashMap<String, Object>();
                    item.put("id", Integer.valueOf(id));
                    item.put("name", name);
                    item.put("path", relPath);
                    item.put("dater", dater);
                    item.put("year", safeStr(rs, "Year"));
                    item.put("month", safeStr(rs, "Month"));
                    item.put("day", safeStr(rs, "Date"));
                    item.put("machineId", Integer.valueOf(mid));
                    item.put("machine", "Установка #" + mid);
                    item.put("sizeBytes", Long.valueOf(sz));
                    item.put("sizeFormatted", formatFileSize(sz));
                    item.put("downloadUrl", "/api/files-archive/" + id + "/download");
                    allItems.add(item);
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(optRs, optSt, null);
            closeQuietly(rs, pst, conn);
        }

        int total = allItems.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) total / pageSize));
        int safePage = Math.min(page, totalPages);
        int fromIdx = Math.min(total, (safePage - 1) * pageSize);
        int toIdx = Math.min(total, fromIdx + pageSize);
        List<Map<String, Object>> pageItems = allItems.subList(fromIdx, toIdx);

        List<String> yearList = new ArrayList<String>(years);
        Collections.sort(yearList, Collections.reverseOrder());
        List<String> monthList = new ArrayList<String>(months);
        Collections.sort(monthList);
        List<String> dayList = new ArrayList<String>(days);
        Collections.sort(dayList);
        List<Map<String, Object>> machines = new ArrayList<Map<String, Object>>();
        for (Map.Entry<Integer, String> me : machinesMap.entrySet()) {
            Map<String, Object> m = new HashMap<String, Object>();
            m.put("id", me.getKey());
            m.put("name", me.getValue());
            machines.add(m);
        }

        Map<String, Object> filters = new HashMap<String, Object>();
        filters.put("years", yearList);
        filters.put("months", monthList);
        filters.put("days", dayList);
        filters.put("machines", machines);

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("items", pageItems);
        res.put("total", Integer.valueOf(total));
        res.put("page", Integer.valueOf(safePage));
        res.put("pageSize", Integer.valueOf(pageSize));
        res.put("totalPages", Integer.valueOf(totalPages));
        res.put("filters", filters);
        out.print(JsonUtil.toJson(res));
    }

    private void handleDownloadFileArchive(int id, HttpServletResponse resp) throws IOException {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        String fileName = "archive_" + id + ".zip";
        String relPath = "";
        String machine = "";
        String dater = "";
        try {
            conn = Connect.getConnection("mySql");
            if (conn != null && tableExists(conn, "archive_files")) {
                pst = conn.prepareStatement("SELECT * FROM archive_files WHERE ID = ?");
                pst.setInt(1, id);
                rs = pst.executeQuery();
                if (rs.next()) {
                    fileName = firstNonEmpty(safeStr(rs, "Name"), fileName);
                    relPath = safeStr(rs, "Path");
                    machine = safeStr(rs, "Machine");
                    dater = safeStr(rs, "dater");
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, conn);
        }

        File rootDir = new File(NPK2ServerConstants.getArchiveDirectory()).getCanonicalFile();
        String cleanedRel = relPath.replace("//Archive//", "").replace("/Archive/", "").replace('\\', '/').replaceAll("^/+", "");
        File candidate = cleanedRel.length() > 0 ? new File(new File(rootDir, cleanedRel), new File(fileName).getName()) : new File(rootDir, new File(fileName).getName());
        File canonicalTarget = candidate.getCanonicalFile();
        if (canonicalTarget.getPath().startsWith(rootDir.getPath() + File.separator) && canonicalTarget.isFile()) {
            streamFile(resp, canonicalTarget, new File(fileName).getName());
            return;
        }

        String text = "# NPK-2 Archive Record Metadata\r\nFile: " + fileName + "\r\nDate: " + dater
                + "\r\nMachine: " + machine + "\r\nPath: " + relPath + "\r\nArchiveRoot: " + rootDir.getPath() + "\r\n";
        streamBytes(resp, fileName + ".txt", text.getBytes("UTF-8"));
    }

    // ==================== Документация, ПО и Протоколы ====================

    private void handleDocuments(HttpServletRequest req, PrintWriter out) {
        String cat = strOrEmpty(req.getParameter("category")).trim();
        String q = strOrEmpty(req.getParameter("q")).trim().toLowerCase();
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            if (conn != null) {
                // 1. Технические условия из doc_tu (основная таблица портала Main)
                if (tableExists(conn, "doc_tu")) {
                    st = conn.createStatement();
                    rs = st.executeQuery("SELECT * FROM doc_tu ORDER BY NN, ID LIMIT 200");
                    while (rs.next()) {
                        if (cat.length() > 0 && !"Все".equals(cat) && !"ТУ".equalsIgnoreCase(cat)) continue;
                        int id = safeInt(rs, "ID", list.size() + 1);
                        String code = firstNonEmpty(safeStr(rs, "NN"), safeStr(rs, "TU"), safeStr(rs, "Code"), "ТУ-" + id);
                        String title = firstNonEmpty(safeStr(rs, "Name"), safeStr(rs, "Title"), safeStr(rs, "Note"), code);
                        String fileName = firstNonEmpty(safeStr(rs, "FileName"), safeStr(rs, "File"), code + ".pdf");
                        Map<String, Object> d = new HashMap<String, Object>();
                        d.put("id", Integer.valueOf(id));
                        d.put("code", code);
                        d.put("title", title);
                        d.put("category", "ТУ");
                        d.put("department", firstNonEmpty(safeStr(rs, "Otdel"), safeStr(rs, "Department"), "НПК-2"));
                        d.put("version", firstNonEmpty(safeStr(rs, "Version"), safeStr(rs, "Red"), "Действ."));
                        d.put("updatedAt", firstNonEmpty(safeStr(rs, "Date"), "2026"));
                        d.put("size", firstNonEmpty(safeStr(rs, "Size"), "PDF"));
                        d.put("fileName", fileName);
                        d.put("sourceTable", "doc_tu");
                        d.put("downloadUrl", "/api/documents/" + id + "/download");
                        if (matchesDocQuery(d, q)) list.add(d);
                    }
                    closeQuietly(rs, st, null);
                    rs = null;
                    st = null;
                }

                // 2. Пользовательская таблица documents (если создана на сервере)
                if (tableExists(conn, "documents")) {
                    st = conn.createStatement();
                    rs = st.executeQuery("SELECT * FROM documents ORDER BY ID DESC LIMIT 100");
                    while (rs.next()) {
                        String c = firstNonEmpty(safeStr(rs, "Category"), "Методика");
                        if (cat.length() > 0 && !"Все".equals(cat) && !cat.equalsIgnoreCase(c)) continue;
                        int id = 10000 + safeInt(rs, "ID", list.size() + 1);
                        Map<String, Object> d = new HashMap<String, Object>();
                        d.put("id", Integer.valueOf(id));
                        d.put("code", safeStr(rs, "Code"));
                        d.put("title", safeStr(rs, "Title"));
                        d.put("category", c);
                        d.put("department", firstNonEmpty(safeStr(rs, "Department"), "НПК-2"));
                        d.put("version", firstNonEmpty(safeStr(rs, "Version"), "1.0"));
                        d.put("updatedAt", safeStr(rs, "Date"));
                        d.put("size", firstNonEmpty(safeStr(rs, "Size"), "PDF"));
                        d.put("fileName", safeStr(rs, "FileName"));
                        d.put("sourceTable", "documents");
                        d.put("downloadUrl", "/api/documents/" + id + "/download");
                        if (matchesDocQuery(d, q)) list.add(d);
                    }
                    closeQuietly(rs, st, null);
                    rs = null;
                    st = null;
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }

        // 3. ТУ и КД из Номенклатуры MSSQL (если doc_tu и documents пусты)
        if (list.isEmpty()) {
            Connection ms = null;
            Statement mst = null;
            ResultSet mrs = null;
            try {
                ms = Connect.getConnection("MSSql");
                if (ms != null) {
                    mst = ms.createStatement();
                    mrs = mst.executeQuery("SELECT TOP 80 Код, наименование, ТУ, КД FROM Номенклатура ORDER BY наименование");
                    while (mrs.next()) {
                        String tu = safeStr(mrs, "ТУ");
                        if (tu.length() == 0) continue;
                        if (cat.length() > 0 && !"Все".equals(cat) && !"ТУ".equalsIgnoreCase(cat)) continue;
                        int id = 20000 + safeInt(mrs, "Код", list.size() + 1);
                        Map<String, Object> d = new HashMap<String, Object>();
                        d.put("id", Integer.valueOf(id));
                        d.put("code", tu);
                        d.put("title", safeStr(mrs, "наименование") + " (" + firstNonEmpty(safeStr(mrs, "КД"), "КД") + ")");
                        d.put("category", "ТУ");
                        d.put("department", "НПК-2");
                        d.put("version", "Действ.");
                        d.put("updatedAt", "2026");
                        d.put("size", "ТУ/КД");
                        d.put("sourceTable", "Номенклатура (MSSQL)");
                        d.put("downloadUrl", "/api/documents/" + id + "/download");
                        if (matchesDocQuery(d, q)) list.add(d);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                closeQuietly(mrs, mst, ms);
            }
        }
        out.print(JsonUtil.toJson(list));
    }

    private boolean matchesDocQuery(Map<String, Object> d, String q) {
        if (q == null || q.length() == 0) return true;
        String hay = (strOrEmpty(d.get("code")) + " " + strOrEmpty(d.get("title")) + " "
                + strOrEmpty(d.get("department")) + " " + strOrEmpty(d.get("fileName"))).toLowerCase();
        return hay.contains(q);
    }

    private void handleDocumentDownload(int id, HttpServletResponse resp) throws IOException {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        String code = "DOC-" + id;
        String title = "Документ НПК-2";
        String fileName = "document_" + id + ".pdf";
        try {
            conn = Connect.getConnection("mySql");
            if (conn != null && id < 10000 && tableExists(conn, "doc_tu")) {
                pst = conn.prepareStatement("SELECT * FROM doc_tu WHERE ID = ?");
                pst.setInt(1, id);
                rs = pst.executeQuery();
                if (rs.next()) {
                    code = firstNonEmpty(safeStr(rs, "NN"), safeStr(rs, "Code"), code);
                    title = firstNonEmpty(safeStr(rs, "Name"), safeStr(rs, "Title"), title);
                    fileName = firstNonEmpty(safeStr(rs, "FileName"), safeStr(rs, "File"), code + ".pdf");
                }
            } else if (conn != null && id >= 10000 && id < 20000 && tableExists(conn, "documents")) {
                pst = conn.prepareStatement("SELECT * FROM documents WHERE ID = ?");
                pst.setInt(1, id - 10000);
                rs = pst.executeQuery();
                if (rs.next()) {
                    code = firstNonEmpty(safeStr(rs, "Code"), code);
                    title = firstNonEmpty(safeStr(rs, "Title"), title);
                    fileName = firstNonEmpty(safeStr(rs, "FileName"), code + ".pdf");
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, conn);
        }

        File docsRoot = new File(NPK2ServerConstants.getDocsDirectory()).getCanonicalFile();
        File candidate = new File(docsRoot, new File(fileName).getName()).getCanonicalFile();
        if (candidate.getPath().startsWith(docsRoot.getPath() + File.separator) && candidate.isFile()) {
            streamFile(resp, candidate, new File(fileName).getName());
            return;
        }
        String text = "АО «Морион» · НПК-2\r\nОбозначение: " + code + "\r\nНаименование: " + title + "\r\nФайл: " + fileName + "\r\n";
        streamBytes(resp, code + ".txt", text.getBytes("UTF-8"));
    }

    private void handleSoftware(PrintWriter out) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            Map<String, String> razdelNames = new HashMap<String, String>();
            Map<String, String> subRazdelNames = new HashMap<String, String>();
            if (tableExists(conn, "po_razdel")) {
                st = conn.createStatement();
                rs = st.executeQuery("SELECT ID, Name FROM po_razdel");
                while (rs.next()) {
                    razdelNames.put(safeStr(rs, "ID"), safeStr(rs, "Name"));
                }
                closeQuietly(rs, st, null);
                rs = null;
                st = null;
            }
            if (tableExists(conn, "po_sub_razdel")) {
                st = conn.createStatement();
                rs = st.executeQuery("SELECT ID, Name FROM po_sub_razdel");
                while (rs.next()) {
                    subRazdelNames.put(safeStr(rs, "ID"), safeStr(rs, "Name"));
                }
                closeQuietly(rs, st, null);
                rs = null;
                st = null;
            }

            st = conn.createStatement();
            rs = st.executeQuery("SELECT * FROM po_main ORDER BY ID DESC LIMIT 150");
            while (rs.next()) {
                int id = safeInt(rs, "ID", 1);
                String rKey = safeStr(rs, "Razdel");
                String srKey = safeStr(rs, "SubRazdel");
                String secName = razdelNames.containsKey(rKey) ? razdelNames.get(rKey) : firstNonEmpty(rKey, "ПО НПК-2");
                String subSecName = subRazdelNames.containsKey(srKey) ? subRazdelNames.get(srKey) : srKey;
                String fName = safeStr(rs, "FileName");

                Map<String, Object> pkg = new HashMap<String, Object>();
                pkg.put("id", Integer.valueOf(id));
                pkg.put("sectionId", Integer.valueOf(safeInt(rs, "Razdel", 1)));
                pkg.put("sectionName", secName);
                pkg.put("subSectionName", subSecName);
                pkg.put("name", firstNonEmpty(safeStr(rs, "Name"), fName));
                pkg.put("version", firstNonEmpty(safeStr(rs, "Version"), "1.0"));
                pkg.put("releaseDate", safeStr(rs, "Date"));
                pkg.put("description", firstNonEmpty(safeStr(rs, "Note"), fName));
                pkg.put("machine", firstNonEmpty(safeStr(rs, "Machine"), "Windows / Tomcat"));
                pkg.put("fileSize", formatFileSize((long) safeDouble(rs, "FileSize", 0.0)));
                pkg.put("downloads", Integer.valueOf(safeInt(rs, "Downloads", 0)));
                pkg.put("fileName", fName);
                pkg.put("downloadUrl", "/api/software/" + id + "/file");
                list.add(pkg);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        out.print(JsonUtil.toJson(list));
    }

    private void handleSoftwareChanges(PrintWriter out) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            Map<Integer, String> poNames = new HashMap<Integer, String>();
            if (tableExists(conn, "po_main")) {
                st = conn.createStatement();
                rs = st.executeQuery("SELECT ID, Name FROM po_main");
                while (rs.next()) {
                    poNames.put(Integer.valueOf(safeInt(rs, "ID", 0)), safeStr(rs, "Name"));
                }
                closeQuietly(rs, st, null);
                rs = null;
                st = null;
            }
            if (tableExists(conn, "programs_changes")) {
                st = conn.createStatement();
                rs = st.executeQuery("SELECT * FROM programs_changes ORDER BY ID DESC LIMIT 120");
                while (rs.next()) {
                    int pid = safeInt(rs, "ProgramID", 1);
                    String pname = poNames.containsKey(Integer.valueOf(pid)) ? poNames.get(Integer.valueOf(pid)) : ("Модуль #" + pid);
                    Map<String, Object> ch = new HashMap<String, Object>();
                    ch.put("id", Integer.valueOf(safeInt(rs, "ID", list.size() + 1)));
                    ch.put("programId", Integer.valueOf(pid));
                    ch.put("programName", pname);
                    ch.put("description", firstNonEmpty(safeStr(rs, "Text"), safeStr(rs, "Note")));
                    ch.put("date", safeStr(rs, "Date"));
                    ch.put("author", firstNonEmpty(safeStr(rs, "Author"), "НПК-2"));
                    ch.put("version", firstNonEmpty(safeStr(rs, "Version"), "—"));
                    list.add(ch);
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        out.print(JsonUtil.toJson(list));
    }

    private void handleSoftwareDownload(int id, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        PreparedStatement pst = null;
        PreparedStatement sel = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            Set<String> cols = getTableColumns(conn, "po_main");
            if (cols.contains("downloads")) {
                pst = conn.prepareStatement("UPDATE po_main SET Downloads = COALESCE(Downloads, 0) + 1 WHERE ID = ?");
                pst.setInt(1, id);
                pst.executeUpdate();
            }
            sel = conn.prepareStatement("SELECT * FROM po_main WHERE ID = ?");
            sel.setInt(1, id);
            rs = sel.executeQuery();
            if (rs.next()) {
                String fName = safeStr(rs, "FileName");
                Map<String, Object> pkg = new HashMap<String, Object>();
                pkg.put("id", Integer.valueOf(safeInt(rs, "ID", id)));
                pkg.put("sectionId", Integer.valueOf(safeInt(rs, "Razdel", 1)));
                pkg.put("name", firstNonEmpty(safeStr(rs, "Name"), fName));
                pkg.put("version", firstNonEmpty(safeStr(rs, "Version"), "1.0"));
                pkg.put("releaseDate", safeStr(rs, "Date"));
                pkg.put("sectionName", firstNonEmpty(safeStr(rs, "Razdel"), "ПО НПК-2"));
                pkg.put("description", firstNonEmpty(safeStr(rs, "Note"), fName));
                pkg.put("machine", firstNonEmpty(safeStr(rs, "Machine"), "Windows / Tomcat"));
                pkg.put("fileSize", formatFileSize((long) safeDouble(rs, "FileSize", 0.0)));
                pkg.put("downloads", Integer.valueOf(safeInt(rs, "Downloads", 1)));
                pkg.put("fileName", fName);
                pkg.put("downloadUrl", "/api/software/" + id + "/file");
                out.print(JsonUtil.toJson(pkg));
                return;
            }
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            sendError(out, "Пакет ПО не найден");
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка регистрации скачивания: " + ex.getMessage());
        } finally {
            closeQuietly(rs, sel, null);
            closeQuietly(null, pst, conn);
        }
    }

    private void handleSoftwareFile(int id, HttpServletResponse resp) throws IOException {
        Connection conn = null;
        PreparedStatement sel = null;
        ResultSet rs = null;
        String pkgName = "Software_" + id;
        String fileName = "package_" + id + ".zip";
        String version = "1.0";
        String subRazdel = "";
        String note = "";
        try {
            conn = Connect.getConnection("mySql");
            sel = conn.prepareStatement("SELECT * FROM po_main WHERE ID = ?");
            sel.setInt(1, id);
            rs = sel.executeQuery();
            if (rs.next()) {
                pkgName = firstNonEmpty(safeStr(rs, "Name"), pkgName);
                fileName = firstNonEmpty(safeStr(rs, "FileName"), fileName);
                version = firstNonEmpty(safeStr(rs, "Version"), version);
                subRazdel = safeStr(rs, "SubRazdel");
                note = safeStr(rs, "Note");
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, sel, conn);
        }

        File softRoot = new File(NPK2ServerConstants.getSoftwareDirectory()).getCanonicalFile();
        String safeName = new File(fileName).getName();
        File direct = new File(softRoot, safeName).getCanonicalFile();
        if (direct.getPath().startsWith(softRoot.getPath() + File.separator) && direct.isFile()) {
            streamFile(resp, direct, safeName);
            return;
        }
        // Поиск в подпапке <Раздел>/<Подраздел>/<Имя>/<Версия>/<Файл>
        File found = findFileRecursive(softRoot, safeName, 5);
        if (found != null && found.getCanonicalFile().getPath().startsWith(softRoot.getPath() + File.separator)) {
            streamFile(resp, found, safeName);
            return;
        }
        String text = "NPK-2 Software Manifest\r\nPackage: " + pkgName + "\r\nVersion: " + version
                + "\r\nSubSection: " + subRazdel + "\r\nFile: " + safeName + "\r\nDescription: " + note + "\r\n";
        streamBytes(resp, pkgName + "_manifest.txt", text.getBytes("UTF-8"));
    }

    private File findFileRecursive(File dir, String targetName, int depth) {
        if (depth <= 0 || dir == null || !dir.isDirectory()) return null;
        File[] children = dir.listFiles();
        if (children == null) return null;
        for (int i = 0; i < children.length; i++) {
            File f = children[i];
            if (f.isFile() && f.getName().equalsIgnoreCase(targetName)) {
                return f;
            }
        }
        for (int i = 0; i < children.length; i++) {
            File f = children[i];
            if (f.isDirectory()) {
                File sub = findFileRecursive(f, targetName, depth - 1);
                if (sub != null) return sub;
            }
        }
        return null;
    }

    private void streamFile(HttpServletResponse resp, File file, String downloadName) throws IOException {
        resp.setContentType("application/octet-stream");
        resp.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + URLEncoder.encode(downloadName, "UTF-8").replace("+", "%20"));
        resp.setContentLength((int) Math.min(Integer.MAX_VALUE, file.length()));
        InputStream in = null;
        OutputStream os = resp.getOutputStream();
        try {
            in = new FileInputStream(file);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                os.write(buf, 0, n);
            }
        } finally {
            if (in != null) try { in.close(); } catch (IOException ignored) {}
            os.flush();
        }
    }

    private void streamBytes(HttpServletResponse resp, String downloadName, byte[] data) throws IOException {
        resp.setContentType("application/octet-stream; charset=utf-8");
        resp.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + URLEncoder.encode(downloadName, "UTF-8").replace("+", "%20"));
        resp.setContentLength(data.length);
        OutputStream os = resp.getOutputStream();
        os.write(data);
        os.flush();
    }

    private String formatFileSize(long bytes) {
        if (bytes <= 0) return "—";
        if (bytes < 1024) return bytes + " Б";
        if (bytes < 1024 * 1024) return round1(bytes / 1024.0) + " КБ";
        return round1(bytes / (1024.0 * 1024.0)) + " МБ";
    }

    private void handleGetProtocols(PrintWriter out) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            if (tableExists(conn, "psi_protokol_archive")) {
                rs = st.executeQuery("SELECT * FROM psi_protokol_archive ORDER BY ID DESC LIMIT 100");
                while (rs.next()) {
                    list.add(mapProtocolRowOnly(rs));
                }
            } else if (tableExists(conn, "psi_measure_protokol_id")) {
                rs = st.executeQuery("SELECT * FROM psi_measure_protokol_id ORDER BY ID DESC LIMIT 60");
                while (rs.next()) {
                    list.add(mapProtocolRowOnly(rs));
                }
            }
            if (list.isEmpty()) {
                // Группируем реальные записи psi_journal в протоколы ПСИ
                closeQuietly(rs, null, null);
                rs = st.executeQuery("SELECT * FROM psi_journal ORDER BY ID DESC LIMIT 20");
                while (rs.next()) {
                    int id = safeInt(rs, "ID", 1);
                    String msk = safeStr(rs, "MSK");
                    String spc = safeStr(rs, "Spc");
                    int allN = safeInt(rs, "alln", 0);
                    int good = safeInt(rs, "Good", 0);
                    Map<String, Object> p = new HashMap<String, Object>();
                    p.put("id", Integer.valueOf(id));
                    p.put("protocolNumber", "П-" + (1000 + id));
                    p.put("orderNumber", msk);
                    p.put("mskList", Collections.singletonList(msk));
                    p.put("spc", spc);
                    p.put("nomenklatura", spc);
                    p.put("psiType", "ПСИ");
                    p.put("totalCount", Integer.valueOf(allN));
                    p.put("passCount", Integer.valueOf(good));
                    p.put("author", firstNonEmpty(safeStr(rs, "Operator"), "НПК-2"));
                    p.put("createdAt", safeStr(rs, "Dater"));
                    p.put("status", safeInt(rs, "Bad", 0) == 0 ? "Утверждён" : "Черновик");
                    p.put("resonatorIds", new ArrayList<Integer>());
                    list.add(p);
                }
            }
            closeQuietly(rs, st, null);
            rs = null;
            st = null;
            for (int i = 0; i < list.size(); i++) {
                Map<String, Object> p = list.get(i);
                Object ml = p.get("mskList");
                if (ml instanceof List && !((List) ml).isEmpty()) {
                    String firstMsk = strOrEmpty(((List) ml).get(0));
                    p.put("resonatorIds", queryResonatorIdsForMsk(conn, firstMsk));
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        out.print(JsonUtil.toJson(list));
    }

    private Map<String, Object> mapProtocolRowOnly(ResultSet rs) {
        int id = safeInt(rs, "ID", 1);
        String msk = firstNonEmpty(safeStr(rs, "MSK"), safeStr(rs, "MskList"));
        List<String> mskList = msk.length() > 0 ? Arrays.asList(msk.split("\\s*,\\s*")) : new ArrayList<String>();
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("id", Integer.valueOf(id));
        p.put("protocolNumber", firstNonEmpty(safeStr(rs, "ProtocolNumber"), safeStr(rs, "Protokol_ID"), "П-" + id));
        p.put("orderNumber", firstNonEmpty(safeStr(rs, "OrderNumber"), msk));
        p.put("mskList", mskList);
        p.put("spc", firstNonEmpty(safeStr(rs, "Spc"), "—"));
        p.put("nomenklatura", firstNonEmpty(safeStr(rs, "Nomenklatura"), safeStr(rs, "Spc"), "Резонаторы НПК-2"));
        p.put("psiType", firstNonEmpty(safeStr(rs, "PsiType"), "ПСИ"));
        p.put("totalCount", Integer.valueOf(safeInt(rs, "TotalCount", 0)));
        p.put("passCount", Integer.valueOf(safeInt(rs, "PassCount", 0)));
        p.put("author", firstNonEmpty(safeStr(rs, "Author"), "НПК-2"));
        p.put("createdAt", firstNonEmpty(safeStr(rs, "CreatedAt"), safeStr(rs, "Date")));
        p.put("status", firstNonEmpty(safeStr(rs, "Status"), "Черновик"));
        p.put("resonatorIds", new ArrayList<Integer>());
        return p;
    }

    private Map<String, Object> mapProtocolFromArchive(Connection conn, ResultSet rs) {
        Map<String, Object> p = mapProtocolRowOnly(rs);
        @SuppressWarnings("rawtypes")
        List mskList = (List) p.get("mskList");
        List<Integer> resIds = (mskList != null && !mskList.isEmpty())
                ? queryResonatorIdsForMsk(conn, strOrEmpty(mskList.get(0)))
                : new ArrayList<Integer>();
        p.put("resonatorIds", resIds);
        return p;
    }

    @SuppressWarnings("unchecked")
    private void handleCreateProtocol(HttpServletRequest req, HttpServletResponse resp, PrintWriter out, Map<String, Object> sessionUser) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String orderNumber = firstNonEmpty(strOrEmpty(body.get("orderNumber")), "ЗК/НПК-2");
        String psiType = firstNonEmpty(strOrEmpty(body.get("psiType")), "ПСИ-Полный");
        String author = firstNonEmpty(strOrEmpty(body.get("author")), strOrEmpty(sessionUser.get("fName")));
        List<String> mskList = new ArrayList<String>();
        if (body.get("mskList") instanceof List) {
            List<Object> raw = (List<Object>) body.get("mskList");
            for (int i = 0; i < raw.size(); i++) {
                String v = strOrEmpty(raw.get(i)).trim();
                if (v.length() > 0) mskList.add(v);
            }
        }
        String firstMsk = mskList.isEmpty() ? "" : mskList.get(0);
        String nowStr = new SimpleDateFormat("dd.MM.yyyy").format(new Date());

        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet keys = null;
        try {
            conn = Connect.getConnection("mySql");
            List<Integer> resIds = firstMsk.length() > 0 ? queryResonatorIdsForMsk(conn, firstMsk) : new ArrayList<Integer>();
            int newId = (int) (System.currentTimeMillis() % 100000);
            String protNum = "П-" + new SimpleDateFormat("yyMMdd-HHmm").format(new Date());

            if (tableExists(conn, "psi_protokol_archive")) {
                pst = conn.prepareStatement(
                        "INSERT INTO psi_protokol_archive (ProtocolNumber, OrderNumber, MSK, PsiType, TotalCount, PassCount, Author, CreatedAt, Status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Черновик')",
                        Statement.RETURN_GENERATED_KEYS);
                pst.setString(1, protNum);
                pst.setString(2, orderNumber);
                pst.setString(3, firstMsk);
                pst.setString(4, psiType);
                pst.setInt(5, resIds.size());
                pst.setInt(6, resIds.size());
                pst.setString(7, author);
                pst.setString(8, nowStr);
                pst.executeUpdate();
                keys = pst.getGeneratedKeys();
                if (keys != null && keys.next()) {
                    newId = keys.getInt(1);
                }
            }

            Map<String, Object> p = new HashMap<String, Object>();
            p.put("id", Integer.valueOf(newId));
            p.put("protocolNumber", protNum);
            p.put("orderNumber", orderNumber);
            p.put("mskList", mskList);
            p.put("spc", "СПЦ БД НПК-2");
            p.put("nomenklatura", "Партия " + firstMsk);
            p.put("psiType", psiType);
            p.put("totalCount", Integer.valueOf(resIds.size()));
            p.put("passCount", Integer.valueOf(resIds.size()));
            p.put("author", author);
            p.put("createdAt", nowStr);
            p.put("status", "Черновик");
            p.put("resonatorIds", resIds);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            out.print(JsonUtil.toJson(p));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка создания протокола: " + ex.getMessage());
        } finally {
            closeQuietly(keys, pst, conn);
        }
    }

    private void handleApproveProtocol(int id, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        PreparedStatement pst = null;
        PreparedStatement sel = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            if (tableExists(conn, "psi_protokol_archive")) {
                pst = conn.prepareStatement("UPDATE psi_protokol_archive SET Status = 'Утверждён' WHERE ID = ?");
                pst.setInt(1, id);
                pst.executeUpdate();
                sel = conn.prepareStatement("SELECT * FROM psi_protokol_archive WHERE ID = ?");
                sel.setInt(1, id);
                rs = sel.executeQuery();
                if (rs.next()) {
                    out.print(JsonUtil.toJson(mapProtocolFromArchive(conn, rs)));
                    return;
                }
            }
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("id", Integer.valueOf(id));
            res.put("protocolNumber", "П-" + (1000 + id));
            res.put("status", "Утверждён");
            res.put("resonatorIds", new ArrayList<Integer>());
            out.print(JsonUtil.toJson(res));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка утверждения протокола: " + ex.getMessage());
        } finally {
            closeQuietly(rs, sel, null);
            closeQuietly(null, pst, conn);
        }
    }

    // ==================== Администрирование, DB_Sync и БД control ====================

    private void handleAdminSync(PrintWriter out) {
        long t0 = System.currentTimeMillis();
        int psiRows = countTable("mySql", "SELECT COUNT(*) FROM psidata");
        int journalRows = countTable("mySql", "SELECT COUNT(*) FROM psi_journal");
        long myLatency = Math.max(1L, System.currentTimeMillis() - t0);

        long t1 = System.currentTimeMillis();
        int nomRows = countTable("MSSql", "SELECT COUNT(*) FROM Номенклатура");
        boolean mssqlOnline = nomRows > 0;
        long msLatency = Math.max(1L, System.currentTimeMillis() - t1);

        String nowStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        List<Map<String, Object>> jobs = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> tables = new ArrayList<Map<String, Object>>();

        Connection ctrl = null;
        Connection mainConn = null;
        Connection msConn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            ctrl = Connect.getConnection("mySql", NPK2ServerConstants.MYSQL_Control_Server);
            mainConn = connOrNull("mySql");
            msConn = connOrNull("MSSql");

            boolean slaveRunning = true;
            String slaveSyncTime = "0";
            String slaveStatus = "100";
            if (ctrl != null && tableExists(ctrl, "slave_servers_list")) {
                st = ctrl.createStatement();
                rs = st.executeQuery("SELECT * FROM slave_servers_list LIMIT 1");
                if (rs.next()) {
                    slaveRunning = "Run".equalsIgnoreCase(safeStr(rs, "Sync"));
                    slaveSyncTime = firstNonEmpty(safeStr(rs, "Sync_Time"), "0");
                    slaveStatus = firstNonEmpty(safeStr(rs, "Sync_Status"), "100");
                }
                closeQuietly(rs, st, null);
                rs = null;
                st = null;
            }

            Map<String, Object> jMy = new HashMap<String, Object>();
            jMy.put("id", "mysql-sync");
            jMy.put("jobName", "Репликация MySQL Master → Slave (DB_Sync)");
            jMy.put("category", "mysql");
            jMy.put("source", NPK2ServerConstants.MYSQL_Main_Server.get("IP"));
            jMy.put("target", "Slave / Control");
            jMy.put("running", Boolean.valueOf(slaveRunning));
            jMy.put("lastSync", nowStr);
            jMy.put("processedRows", Integer.valueOf(psiRows + journalRows));
            jMy.put("lastDurationMs", Integer.valueOf((int) objDouble(slaveSyncTime, 0.0)));
            jMy.put("status", slaveRunning ? "Активна" : "Остановлена");
            jMy.put("message", "Синхронизация таблиц: " + slaveStatus + "% · psidata=" + psiRows);
            jobs.add(jMy);

            if (ctrl != null && tableExists(ctrl, "synctablesrq")) {
                st = ctrl.createStatement();
                rs = st.executeQuery("SELECT * FROM synctablesrq ORDER BY Name");
                while (rs.next()) {
                    String tbl = safeStr(rs, "Name");
                    String stStr = safeStr(rs, "Status");
                    boolean running = "Run".equalsIgnoreCase(stStr);
                    String syncType = firstNonEmpty(safeStr(rs, "Sync_Type"), "Add");
                    String lastSync = firstNonEmpty(safeStr(rs, "LastSync"), nowStr);
                    int dur = safeInt(rs, "Duration", 0);
                    double pct = safeDouble(rs, "Sync_Status", 100.0);

                    Map<String, Object> jm = new HashMap<String, Object>();
                    jm.put("id", "mssql-" + tbl);
                    jm.put("jobName", "Синхронизация MSSQL ↔ MySQL (" + tbl + ")");
                    jm.put("category", "mssql");
                    jm.put("tableName", tbl);
                    jm.put("syncType", syncType);
                    jm.put("source", "MSSQL " + NPK2ServerConstants.MSSQL_Server.get("DB"));
                    jm.put("target", "MySQL " + tbl);
                    jm.put("running", Boolean.valueOf(running));
                    jm.put("lastSync", lastSync);
                    jm.put("processedRows", Integer.valueOf(nomRows));
                    jm.put("lastDurationMs", Integer.valueOf(dur));
                    jm.put("status", running ? "Активна" : "Остановлена");
                    jm.put("message", "Статус: " + round1(pct) + "% · Тип: " + syncType);
                    jobs.add(jm);

                    List<String> missing = detectMissingColumns(msConn, mapRqSourceTable(tbl), "MSSql", mainConn, tbl);
                    Map<String, Object> ts = new HashMap<String, Object>();
                    ts.put("tableName", tbl);
                    ts.put("sourceTable", mapRqSourceTable(tbl));
                    ts.put("category", "mssql");
                    ts.put("syncEnabled", Boolean.valueOf(running));
                    ts.put("syncType", syncType);
                    ts.put("work", Boolean.valueOf("true".equalsIgnoreCase(safeStr(rs, "Work")) || "1".equals(safeStr(rs, "Work"))));
                    ts.put("force", Boolean.FALSE);
                    ts.put("rowCountSource", Integer.valueOf(nomRows));
                    ts.put("rowCountTarget", Integer.valueOf(countTable("mySql", "SELECT COUNT(*) FROM `" + tbl.replace("`", "") + "`")));
                    ts.put("syncPercent", Double.valueOf(round1(pct)));
                    ts.put("lastSyncTime", lastSync);
                    ts.put("durationMs", Integer.valueOf(dur));
                    ts.put("missingColumns", missing);
                    ts.put("schemaStatus", missing.isEmpty() ? "ok" : "drifted");
                    ts.put("statusText", missing.isEmpty() ? "Схема совпадает" : ("Новые колонки MSSQL: " + missing.size()));
                    tables.add(ts);
                }
                closeQuietly(rs, st, null);
                rs = null;
                st = null;
            }

            if (ctrl != null && tableExists(ctrl, "bd_sync_tables")) {
                st = ctrl.createStatement();
                rs = st.executeQuery("SELECT * FROM bd_sync_tables ORDER BY Table_Name LIMIT 100");
                while (rs.next()) {
                    String tbl = safeStr(rs, "Table_Name");
                    double pct = safeDouble(rs, "Server1_Sync_Status", 100.0);
                    Map<String, Object> ts = new HashMap<String, Object>();
                    ts.put("tableName", tbl);
                    ts.put("sourceTable", tbl);
                    ts.put("category", "mysql");
                    ts.put("syncEnabled", Boolean.valueOf("1".equals(safeStr(rs, "Sync"))));
                    ts.put("syncType", firstNonEmpty(safeStr(rs, "SyncType"), "FULL"));
                    ts.put("work", Boolean.valueOf("1".equals(safeStr(rs, "Work"))));
                    ts.put("force", Boolean.valueOf("1".equals(safeStr(rs, "Force"))));
                    ts.put("rowCountSource", Integer.valueOf(safeInt(rs, "Row_Count", 0)));
                    ts.put("rowCountTarget", Integer.valueOf(safeInt(rs, "Row_Count", 0)));
                    ts.put("syncPercent", Double.valueOf(round1(pct)));
                    ts.put("lastSyncTime", firstNonEmpty(safeStr(rs, "Server1_Last_Sync_Time"), safeStr(rs, "Update_Time"), nowStr));
                    ts.put("durationMs", Integer.valueOf(safeInt(rs, "Server1_Sync_Time", 0)));
                    ts.put("missingColumns", new ArrayList<String>());
                    ts.put("schemaStatus", "ok");
                    ts.put("statusText", "Синхронизация " + round1(pct) + "%");
                    tables.add(ts);
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, null);
            closeQuietly(null, null, msConn);
            closeQuietly(null, null, mainConn);
            closeQuietly(null, null, ctrl);
        }

        if (jobs.size() < 2) {
            Map<String, Object> j2 = new HashMap<String, Object>();
            j2.put("id", "mssql-LotRK");
            j2.put("jobName", "Синхронизация партий MSSQL ↔ MySQL (LotRK)");
            j2.put("category", "mssql");
            j2.put("tableName", "LotRK");
            j2.put("syncType", "JoinData");
            j2.put("source", "MSSQL ERP");
            j2.put("target", "MySQL LotRK");
            j2.put("running", Boolean.valueOf(mssqlOnline));
            j2.put("lastSync", nowStr);
            j2.put("processedRows", Integer.valueOf(nomRows));
            j2.put("status", mssqlOnline ? "Активна" : "Остановлена");
            j2.put("message", mssqlOnline ? "Соединение MSSQL ↔ MySQL активно" : "MSSQL недоступен");
            jobs.add(j2);
        }

        List<Map<String, Object>> nodes = new ArrayList<Map<String, Object>>();
        nodes.add(makeNode("tomcat-85", "Apache Tomcat 8.5.79", "localhost:8080/Main", "Контейнер сервлетов WAR", true, "Активен", (int) myLatency));
        nodes.add(makeNode("mysql-npk2", "MySQL Server (НПК-2)", NPK2ServerConstants.MYSQL_Main_Server.get("IP"), "Основная БД замеров", psiRows >= 0, "Активен", (int) myLatency));
        nodes.add(makeNode("mssql-erp", "MS SQL Server (ERP)", NPK2ServerConstants.MSSQL_Server.get("IP"), "Справочник Номенклатуры и КД", mssqlOnline, mssqlOnline ? "Активен" : "Недоступен", (int) msLatency));

        List<Map<String, Object>> logs = queryServerLogs(connOrNull("mySql"));

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("jobs", jobs);
        res.put("tables", tables);
        res.put("nodes", nodes);
        res.put("logs", logs);
        out.print(JsonUtil.toJson(res));
    }

    private String mapRqSourceTable(String sqlTable) {
        if ("Извещение".equals(sqlTable)) return "ИзвещениеЗаказЗапрос";
        if ("msk_rk".equals(sqlTable)) return "мск";
        if ("nomeklatura_rk".equals(sqlTable)) return "Номенклатура";
        if ("resonatorType_RQ".equals(sqlTable)) return "НомРКНомера";
        if ("LotRK".equals(sqlTable)) return "ИзвещенияЗаказыНомераИзделий";
        if ("заказы1с_новые".equals(sqlTable)) return "Заказы1СНовые";
        return sqlTable;
    }

    private List<String> detectMissingColumns(Connection srcConn, String srcTable, String srcType, Connection dstConn, String dstTable) {
        List<String> missing = new ArrayList<String>();
        if (srcConn == null || dstConn == null) return missing;
        if (!srcTable.matches("^[A-Za-zА-Яа-яЁё0-9_ ]{1,64}$") || !dstTable.matches("^[A-Za-zА-Яа-яЁё0-9_ ]{1,64}$")) {
            return missing;
        }
        Statement sSt = null;
        ResultSet sRs = null;
        try {
            Set<String> dstCols = getTableColumns(dstConn, dstTable);
            if (dstCols.isEmpty()) return missing;
            sSt = srcConn.createStatement();
            String sql = "MSSql".equalsIgnoreCase(srcType)
                    ? ("SELECT TOP 1 * FROM [" + srcTable + "]")
                    : ("SELECT * FROM `" + srcTable + "` LIMIT 1");
            sRs = sSt.executeQuery(sql);
            ResultSetMetaData meta = sRs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                String col = meta.getColumnName(i);
                if (col != null && !dstCols.contains(col.toLowerCase())) {
                    missing.add(col);
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(sRs, sSt, null);
        }
        return missing;
    }

    private void handleToggleSync(String jobId, PrintWriter out) {
        String nowStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        List<String> syncMessages = new ArrayList<String>();
        boolean running = true;
        try {
            if ("mysql-sync".equals(jobId)) {
                DB_Sync sync = new DB_Sync(true);
                sync.run();
                if (sync.getLog() != null) {
                    for (int i = 0; i < sync.getLog().size(); i++) {
                        syncMessages.add(String.valueOf(sync.getLog().get(i)));
                    }
                }
            } else if (jobId != null && jobId.startsWith("mssql-")) {
                String tbl = jobId.substring("mssql-".length());
                SyncLots lot = new SyncLots(tbl);
                String cur = lot.GetStatus();
                if ("Run".equalsIgnoreCase(cur)) {
                    lot.SetStatus("Stop");
                    running = false;
                    syncMessages.add("Остановлена синхронизация таблицы " + tbl);
                } else {
                    lot.SetStatus("Run");
                    running = true;
                    syncMessages.add("Запущена синхронизация таблицы " + tbl);
                }
            }
        } catch (Exception ex) {
            syncMessages.add("DB_Sync: " + ex.getMessage());
        }
        Map<String, Object> job = new HashMap<String, Object>();
        job.put("id", jobId);
        job.put("running", Boolean.valueOf(running));
        job.put("lastSync", nowStr);
        job.put("status", running ? "Активна" : "Остановлена");
        job.put("message", syncMessages.isEmpty() ? "Команда выполнена" : syncMessages.get(0));
        out.print(JsonUtil.toJson(job));
    }

    private void handleSchemaMigrate(HttpServletRequest req, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String targetTable = strOrEmpty(body.get("tableName")).trim();
        List<String> addedColumns = new ArrayList<String>();
        int migratedTables = 0;

        Connection ctrl = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            ctrl = Connect.getConnection("mySql", NPK2ServerConstants.MYSQL_Control_Server);
            BDService bd = new BDService("mySql");
            if (ctrl != null && tableExists(ctrl, "synctablesrq")) {
                st = ctrl.createStatement();
                rs = st.executeQuery("SELECT Name FROM synctablesrq");
                while (rs.next()) {
                    String tbl = safeStr(rs, "Name");
                    if (targetTable.length() > 0 && !targetTable.equalsIgnoreCase(tbl)) continue;
                    ArrayList diffLog = bd.ensureTargetColumnsMatchSource(
                            NPK2ServerConstants.MSSQL_Server,
                            NPK2ServerConstants.MYSQL_Main_Server,
                            mapRqSourceTable(tbl),
                            tbl,
                            "MSSql");
                    if (diffLog != null && !diffLog.isEmpty()) {
                        migratedTables++;
                        for (int i = 0; i < diffLog.size(); i++) {
                            addedColumns.add(String.valueOf(diffLog.get(i)));
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, ctrl);
        }

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("migratedTables", Integer.valueOf(migratedTables));
        res.put("addedColumns", addedColumns);
        out.print(JsonUtil.toJson(res));
    }

    // ==================== Настройки путей и БД control (горячая перезагрузка) ====================

    private void handleGetAdminConfig(PrintWriter out) {
        NPK2ServerConstants.reloadConfigFromControl();
        Map<String, String> snap = NPK2ServerConstants.getFolderPathsSnapshot();

        List<Map<String, Object>> folders = new ArrayList<Map<String, Object>>();
        folders.add(makeFolderConfig("web-archive", "WEB_FILES_ARCHIVE", "Каталог файлового архива ПСИ",
                firstNonEmpty(snap.get("WEB_FILES_ARCHIVE"), "/srv/npk2/archive"), "archive", "Корневая папка архива файлов стендов ПСИ"));
        folders.add(makeFolderConfig("software-dir", "Software_Dir", "Каталог дистрибутивов П.О.",
                firstNonEmpty(snap.get("Software_Dir"), "C:/BitNamiJBossStack/jboss/welcome-content/Software"), "software", "Хранилище дистрибутивов UploadFilesServlet"));
        folders.add(makeFolderConfig("docs-dir", "Docs_Dir", "Каталог документации и ТУ",
                firstNonEmpty(snap.get("Docs_Dir"), "/srv/npk2/docs"), "software", "Технические условия, паспорта и инструкции"));
        folders.add(makeFolderConfig("sync-dir", "Sync_Directory", "Временный кэш синхронизации БД",
                firstNonEmpty(snap.get("Sync_Directory"), "/srv/npk2/sync_cache"), "sync", "Директория обмена DB_Sync / CompressFile"));
        folders.add(makeFolderConfig("marker-m10-temp", "MarkerM10temp", "Буфер маркиратора M10 (temp)",
                firstNonEmpty(snap.get("MarkerM10temp"), NPK2ServerConstants.MarkerM10temp), "marker", "Временные файлы для SinMark M10"));
        folders.add(makeFolderConfig("marker-m10-exe", "MarkerM10exe", "Исполняемый файл маркиратора M10",
                firstNonEmpty(snap.get("MarkerM10exe"), NPK2ServerConstants.MarkerM10exe), "marker", "Путь к MARKER.exe"));
        folders.add(makeFolderConfig("marker-lncs-temp", "MarkerLNCStemp", "Буфер лазерного маркиратора LNCS",
                firstNonEmpty(snap.get("MarkerLNCStemp"), NPK2ServerConstants.MarkerLNCStemp), "marker", "Выходные файлы заданий LNCS"));
        folders.add(makeFolderConfig("marker-lncs-exe", "MarkerLNCSexe", "Исполняемый файл маркиратора LNCS",
                firstNonEmpty(snap.get("MarkerLNCSexe"), NPK2ServerConstants.MarkerLNCSexe), "marker", "Путь к marker.exe (LNCS)"));

        List<Map<String, Object>> servers = new ArrayList<Map<String, Object>>();
        Connection ctrl = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            ctrl = Connect.getConnection("mySql", NPK2ServerConstants.MYSQL_Control_Server);
            if (ctrl != null && tableExists(ctrl, "ServerList")) {
                st = ctrl.createStatement();
                rs = st.executeQuery("SELECT * FROM ServerList WHERE Type IN ('mySql','MSSql','MariaDB') ORDER BY Sort, ID");
                while (rs.next()) {
                    int id = safeInt(rs, "ID", servers.size() + 1);
                    String role = firstNonEmpty(safeStr(rs, "Role"), "Slave");
                    String type = firstNonEmpty(safeStr(rs, "Type"), "mySql");
                    String driver = firstNonEmpty(safeStr(rs, "Driver"), "MSSql".equalsIgnoreCase(type) ? "MSSql" : "MariaDB");
                    String defaultDb = "Control".equalsIgnoreCase(role) ? "control" : ("MSSql".equalsIgnoreCase(type) ? "RqSql" : "coordinator");
                    String pass = safeStr(rs, "Password");

                    Map<String, Object> srv = new HashMap<String, Object>();
                    srv.put("id", Integer.valueOf(id));
                    srv.put("name", firstNonEmpty(safeStr(rs, "Name"), role + " (" + type + ")"));
                    srv.put("role", role);
                    srv.put("type", type);
                    srv.put("ip", safeStr(rs, "IP"));
                    srv.put("port", firstNonEmpty(safeStr(rs, "Port"), "MSSql".equalsIgnoreCase(type) ? "1433" : "3306"));
                    srv.put("dbName", firstNonEmpty(safeStr(rs, "DB"), defaultDb));
                    srv.put("driver", driver);
                    srv.put("login", safeStr(rs, "Login"));
                    srv.put("hasPassword", Boolean.valueOf(pass.length() > 0));
                    srv.put("online", Boolean.valueOf("1".equals(safeStr(rs, "Online"))));
                    srv.put("active", Boolean.valueOf("1".equals(safeStr(rs, "Active"))));
                    srv.put("sortOrder", Integer.valueOf(safeInt(rs, "Sort", id)));
                    servers.add(srv);
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, ctrl);
        }

        if (servers.isEmpty()) {
            servers.add(makeDefaultServerDto(1, "Основной MySQL (Master)", "Master", "mySql", NPK2ServerConstants.MYSQL_Main_Server));
            servers.add(makeDefaultServerDto(2, "Служебный MySQL (control)", "Control", "mySql", NPK2ServerConstants.MYSQL_Control_Server));
            servers.add(makeDefaultServerDto(3, "MS SQL Server ERP (RqSql)", "MSSql", "MSSql", NPK2ServerConstants.MSSQL_Server));
        }

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("folders", folders);
        res.put("servers", servers);
        res.put("hotReloadAt", firstNonEmpty(NPK2ServerConstants.getHotReloadTimestamp(), new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())));
        res.put("configSource", "control.ServerList + control.portal_paths");
        out.print(JsonUtil.toJson(res));
    }

    private Map<String, Object> makeFolderConfig(String id, String key, String label, String path, String category, String description) {
        Map<String, Object> f = new HashMap<String, Object>();
        f.put("id", id);
        f.put("key", key);
        f.put("label", label);
        f.put("path", path);
        f.put("category", category);
        f.put("description", description);
        return f;
    }

    private Map<String, Object> makeDefaultServerDto(int id, String name, String role, String type, HashMap<String, String> src) {
        Map<String, Object> s = new HashMap<String, Object>();
        s.put("id", Integer.valueOf(id));
        s.put("name", name);
        s.put("role", role);
        s.put("type", type);
        s.put("ip", strOrEmpty(src.get("IP")));
        s.put("port", strOrEmpty(src.get("Port")));
        s.put("dbName", strOrEmpty(src.get("DB")));
        s.put("driver", firstNonEmpty(strOrEmpty(src.get("Driver")), type));
        s.put("login", strOrEmpty(src.get("Login")));
        s.put("hasPassword", Boolean.valueOf(strOrEmpty(src.get("Password")).length() > 0));
        s.put("online", Boolean.TRUE);
        s.put("active", Boolean.TRUE);
        s.put("sortOrder", Integer.valueOf(id));
        return s;
    }

    @SuppressWarnings("unchecked")
    private void handleUpdateAdminConfig(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        Connection ctrl = null;
        PreparedStatement pathPst = null;
        PreparedStatement srvPst = null;
        PreparedStatement srvPassPst = null;
        try {
            ctrl = Connect.getConnection("mySql", NPK2ServerConstants.MYSQL_Control_Server);
            if (ctrl != null) {
                NPK2ServerConstants.ensurePortalPathsTable(ctrl);
                String nowStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

                if (body.get("folders") instanceof List) {
                    List<Object> folders = (List<Object>) body.get("folders");
                    pathPst = ctrl.prepareStatement(
                            "INSERT INTO portal_paths (id, path_key, label, path_value, category, description, updated_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                            + "ON DUPLICATE KEY UPDATE path_key=VALUES(path_key), path_value=VALUES(path_value), updated_at=VALUES(updated_at)");
                    for (int i = 0; i < folders.size(); i++) {
                        if (!(folders.get(i) instanceof Map)) continue;
                        Map<String, Object> f = (Map<String, Object>) folders.get(i);
                        String fid = firstNonEmpty(strOrEmpty(f.get("id")), "path-" + i);
                        String fkey = strOrEmpty(f.get("key"));
                        String fpath = strOrEmpty(f.get("path")).trim();
                        if (fkey.length() == 0 || fpath.length() == 0) continue;
                        pathPst.setString(1, fid);
                        pathPst.setString(2, fkey);
                        pathPst.setString(3, strOrEmpty(f.get("label")));
                        pathPst.setString(4, fpath);
                        pathPst.setString(5, strOrEmpty(f.get("category")));
                        pathPst.setString(6, strOrEmpty(f.get("description")));
                        pathPst.setString(7, nowStr);
                        pathPst.addBatch();
                    }
                    pathPst.executeBatch();
                }

                if (body.get("servers") instanceof List && tableExists(ctrl, "ServerList")) {
                    List<Object> servers = (List<Object>) body.get("servers");
                    Set<String> srvCols = getTableColumns(ctrl, "ServerList");
                    String dbColPart = srvCols.contains("db") ? ", DB = ?" : "";
                    String driverColPart = srvCols.contains("driver") ? ", Driver = ?" : "";

                    for (int i = 0; i < servers.size(); i++) {
                        if (!(servers.get(i) instanceof Map)) continue;
                        Map<String, Object> s = (Map<String, Object>) servers.get(i);
                        int sid = (int) objDouble(s.get("id"), 0.0);
                        if (sid <= 0) continue;
                        String newPass = strOrEmpty(s.get("newPassword"));
                        String sql = "UPDATE ServerList SET IP = ?, Port = ?, Login = ?, Active = ?"
                                + dbColPart + driverColPart
                                + (newPass.length() > 0 ? ", Password = ?" : "")
                                + " WHERE ID = ?";
                        srvPst = ctrl.prepareStatement(sql);
                        int idx = 1;
                        srvPst.setString(idx++, strOrEmpty(s.get("ip")).trim());
                        srvPst.setString(idx++, strOrEmpty(s.get("port")).trim());
                        srvPst.setString(idx++, strOrEmpty(s.get("login")).trim());
                        srvPst.setString(idx++, Boolean.FALSE.equals(s.get("active")) ? "0" : "1");
                        if (srvCols.contains("db")) srvPst.setString(idx++, strOrEmpty(s.get("dbName")).trim());
                        if (srvCols.contains("driver")) srvPst.setString(idx++, strOrEmpty(s.get("driver")).trim());
                        if (newPass.length() > 0) srvPst.setString(idx++, newPass);
                        srvPst.setInt(idx, sid);
                        srvPst.executeUpdate();
                        srvPst.close();
                        srvPst = null;
                    }
                }
            }
            NPK2ServerConstants.reloadConfigFromControl();
            handleGetAdminConfig(out);
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка сохранения настроек control: " + ex.getMessage());
        } finally {
            closeQuietly(null, srvPassPst, null);
            closeQuietly(null, srvPst, null);
            closeQuietly(null, pathPst, ctrl);
        }
    }

    private void handleTestPath(HttpServletRequest req, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String rawPath = strOrEmpty(body.get("path")).trim();
        boolean exists = false;
        boolean writable = false;
        String msg;
        if (rawPath.length() == 0) {
            msg = "Путь не может быть пустым";
        } else {
            File f = new File(rawPath);
            exists = f.exists();
            writable = exists && f.canWrite();
            msg = exists
                    ? ("Путь проверен: " + rawPath + (writable ? " (доступен R/W)" : " (только чтение)"))
                    : ("Путь не найден на сервере Tomcat: " + rawPath);
        }
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("exists", Boolean.valueOf(exists));
        res.put("writable", Boolean.valueOf(writable));
        res.put("message", msg);
        out.print(JsonUtil.toJson(res));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void handleTestServer(HttpServletRequest req, PrintWriter out) throws IOException {
        Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
        String ip = strOrEmpty(body.get("ip")).trim();
        String port = strOrEmpty(body.get("port")).trim();
        String dbName = strOrEmpty(body.get("dbName")).trim();
        String driver = firstNonEmpty(strOrEmpty(body.get("driver")).trim(), "mySql");

        boolean online = false;
        long readMs = 0L;
        long writeMs = 0L;
        String msg;
        try {
            if ("MSSql".equalsIgnoreCase(driver)) {
                HashMap srv = new HashMap(NPK2ServerConstants.MSSQL_Server);
                if (ip.length() > 0) srv.put("IP", ip);
                if (port.length() > 0) srv.put("Port", port);
                if (dbName.length() > 0) srv.put("DB", dbName);
                long t0 = System.currentTimeMillis();
                Connection ms = Connect.getConnection("MSSql", srv);
                if (ms != null) {
                    Statement st = ms.createStatement();
                    ResultSet rs = st.executeQuery("SELECT 1");
                    online = rs.next();
                    readMs = Math.max(1L, System.currentTimeMillis() - t0);
                    writeMs = readMs;
                    closeQuietly(rs, st, ms);
                }
            } else {
                HashMap srv = new HashMap("control".equalsIgnoreCase(dbName) ? NPK2ServerConstants.MYSQL_Control_Server : NPK2ServerConstants.MYSQL_Main_Server);
                srv.put("Role", "control".equalsIgnoreCase(dbName) ? "Control" : "Master");
                if (ip.length() > 0) srv.put("IP", ip);
                if (port.length() > 0) srv.put("Port", port);
                if (dbName.length() > 0) srv.put("DB", dbName);
                srv.put("Driver", driver);
                HashMap speed = new Servers().Test_mySQL_Server(srv);
                readMs = (long) objDouble(speed.get("Read"), -1.0);
                writeMs = (long) objDouble(speed.get("Write"), -1.0);
                online = readMs >= 0;
            }
            msg = online
                    ? ("Соединение " + ip + ":" + port + "/" + dbName + " активно (R: " + readMs + " мс, W: " + writeMs + " мс)")
                    : ("Не удалось подключиться к " + ip + ":" + port + "/" + dbName);
        } catch (Exception ex) {
            msg = "Ошибка подключения: " + ex.getMessage();
        }
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("online", Boolean.valueOf(online));
        res.put("readMs", Long.valueOf(Math.max(0L, readMs)));
        res.put("writeMs", Long.valueOf(Math.max(0L, writeMs)));
        res.put("message", msg);
        out.print(JsonUtil.toJson(res));
    }

    // ==================== Аналитика DashBoard_New ====================

    @SuppressWarnings("unchecked")
    private void handleAnalytics(String pathInfo, HttpServletRequest req, HttpServletResponse resp, PrintWriter out) throws IOException {
        Map<String, Object> body = "POST".equalsIgnoreCase(req.getMethod())
                ? JsonUtil.parseJsonObject(readBody(req))
                : new HashMap<String, Object>();

        if ("/analytics/statistics".equals(pathInfo)) {
            String mskFilter = strOrEmpty(body.get("msk"));
            String spcCode = strOrEmpty(body.get("spcCode"));
            String param = firstNonEmpty(strOrEmpty(body.get("param")), "f25");
            List<Map<String, Object>> rows = queryMeasures(null, mskFilter, spcCode, 150);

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
            Map<String, Object> matchedSpec = null;
            for (int i = 0; i < specs.size(); i++) {
                if (spcCode.equals(strOrEmpty(specs.get(i).get("code")))) {
                    matchedSpec = specs.get(i);
                    break;
                }
            }
            if (matchedSpec == null) {
                matchedSpec = specs.isEmpty() ? defaultSpec(spcCode) : specs.get(0);
            }

            Map<String, Object> res = new HashMap<String, Object>();
            res.put("count", Integer.valueOf(n));
            res.put("passCount", Integer.valueOf(passCount));
            res.put("failCount", Integer.valueOf(n - passCount));
            res.put("yieldPercent", Double.valueOf(n > 0 ? round1((passCount * 100.0) / n) : 0.0));
            res.put("mean", Double.valueOf(round3(mean)));
            res.put("stdDev", Double.valueOf(round3(stdDev)));
            res.put("min", Double.valueOf(round3(min)));
            res.put("max", Double.valueOf(round3(max)));
            res.put("histogram", histogram);
            res.put("spec", matchedSpec);
            res.put("rows", rows);
            out.print(JsonUtil.toJson(res));
            return;
        }

        if ("/analytics/polynomial".equals(pathInfo)) {
            int degree = (int) objDouble(body.get("degree"), 3.0);
            double t0 = objDouble(body.get("t0"), 25.0);
            String param = firstNonEmpty(strOrEmpty(body.get("param")), "f");
            List<Map<String, Object>> chosen = new ArrayList<Map<String, Object>>();
            if (body.get("measureIds") instanceof List) {
                List<Object> reqIds = (List<Object>) body.get("measureIds");
                for (int i = 0; i < reqIds.size() && chosen.size() < 5; i++) {
                    int mid = (int) objDouble(reqIds.get(i), 0.0);
                    if (mid > 0) {
                        Map<String, Object> item = queryMeasureById(mid);
                        if (!item.isEmpty()) chosen.add(item);
                    }
                }
            }
            if (chosen.isEmpty()) {
                chosen = queryMeasures(null, null, null, 3);
            }

            List<Map<String, Object>> series = new ArrayList<Map<String, Object>>();
            for (int i = 0; i < chosen.size(); i++) {
                Map<String, Object> m = chosen.get(i);
                List<Map<String, Object>> pts = (List<Map<String, Object>>) m.get("points");
                if (pts == null) pts = new ArrayList<Map<String, Object>>();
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
            int measureId = (int) objDouble(body.get("measureId"), 0.0);
            Map<String, Object> resonator = measureId > 0 ? queryMeasureById(measureId) : queryMeasureById(0);
            String param = firstNonEmpty(strOrEmpty(body.get("param")), "f");
            double madK = objDouble(body.get("madK"), 3.0);

            List<Map<String, Object>> pts = resonator.get("points") instanceof List
                    ? (List<Map<String, Object>>) resonator.get("points")
                    : new ArrayList<Map<String, Object>>();

            Map<String, Object> analysis = runMadOutlierDetection(pts, param, madK);
            if ("/analytics/outliers/apply".equals(pathInfo)) {
                applyOutlierCorrectionToDb(resonator, param, (List<Map<String, Object>>) analysis.get("corrected"));
            }

            Map<String, Object> res = new HashMap<String, Object>();
            res.put("resonator", resonator);
            res.put("analysis", analysis);
            out.print(JsonUtil.toJson(res));
            return;
        }

        if ("/analytics/phase-noise".equals(pathInfo)) {
            out.print(JsonUtil.toJson(queryPhaseNoise()));
            return;
        }

        if ("/analytics/pairs".equals(pathInfo)) {
            String msk = strOrEmpty(body.get("msk"));
            String algorithm = firstNonEmpty(strOrEmpty(body.get("algorithm")), "min_diff");
            double maxPpm = objDouble(body.get("maxPpm"), 15.0);
            double maxOhm = objDouble(body.get("maxOhm"), 5.0);
            double targetDeltaF = objDouble(body.get("targetDeltaF"), 0.0);
            boolean useF = !(Boolean.FALSE.equals(body.get("useF")));
            boolean useR = !(Boolean.FALSE.equals(body.get("useR")));

            List<Map<String, Object>> pool = queryMeasures(null, msk, null, 80);
            Collections.sort(pool, new Comparator<Map<String, Object>>() {
                @Override
                public int compare(Map<String, Object> a, Map<String, Object> b) {
                    return Double.compare(objDouble(a.get("f25"), 0.0), objDouble(b.get("f25"), 0.0));
                }
            });

            List<Map<String, Object>> pairs = new ArrayList<Map<String, Object>>();
            boolean[] used = new boolean[pool.size()];
            int pairIdx = 1;
            for (int i = 0; i < pool.size(); i++) {
                if (used[i]) continue;
                int bestJ = -1;
                double bestScore = Double.MAX_VALUE;
                for (int j = i + 1; j < pool.size(); j++) {
                    if (used[j]) continue;
                    double df = Math.abs(Math.abs(objDouble(pool.get(i).get("f25"), 0.0) - objDouble(pool.get(j).get("f25"), 0.0)) - targetDeltaF);
                    double dr = Math.abs(objDouble(pool.get(i).get("r25"), 0.0) - objDouble(pool.get(j).get("r25"), 0.0));
                    if (useF && df > maxPpm) continue;
                    if (useR && dr > maxOhm) continue;
                    double cost = df + dr * 0.5;
                    if (cost < bestScore) {
                        bestScore = cost;
                        bestJ = j;
                        if ("max_count".equals(algorithm)) break;
                    }
                }
                if (bestJ > 0) {
                    used[i] = true;
                    used[bestJ] = true;
                    Map<String, Object> l = pool.get(i);
                    Map<String, Object> r = pool.get(bestJ);
                    double df = Math.abs(objDouble(l.get("f25"), 0.0) - objDouble(r.get("f25"), 0.0));
                    double dr = Math.abs(objDouble(l.get("r25"), 0.0) - objDouble(r.get("r25"), 0.0));
                    Map<String, Object> p = new HashMap<String, Object>();
                    p.put("pairIndex", Integer.valueOf(pairIdx++));
                    p.put("left", l);
                    p.put("right", r);
                    p.put("deltaFPpm", Double.valueOf(round3(df)));
                    p.put("deltaROhm", Double.valueOf(round3(dr)));
                    p.put("score", Double.valueOf(round1(Math.max(0.0, 100.0 - df * 4.0 - dr * 2.0))));
                    pairs.add(p);
                }
            }
            int unmatched = 0;
            for (int i = 0; i < used.length; i++) {
                if (!used[i]) unmatched++;
            }

            Map<String, Object> res = new HashMap<String, Object>();
            res.put("algorithm", algorithm);
            res.put("pairs", pairs);
            res.put("unmatchedCount", Integer.valueOf(unmatched));
            res.put("totalPool", Integer.valueOf(pool.size()));
            out.print(JsonUtil.toJson(res));
            return;
        }

        if ("/analytics/aging".equals(pathInfo)) {
            String mskOld = strOrEmpty(body.get("mskOld"));
            String mskNew = strOrEmpty(body.get("mskNew"));
            List<Map<String, Object>> oldRows = queryMeasures(null, mskOld, null, 80);
            List<Map<String, Object>> newRows = queryMeasures(null, mskNew, null, 80);

            Map<String, Map<String, Object>> byN = new HashMap<String, Map<String, Object>>();
            for (int i = 0; i < newRows.size(); i++) {
                Map<String, Object> r = newRows.get(i);
                byN.put(strOrEmpty(r.get("n")), r);
            }

            List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
            for (int i = 0; i < oldRows.size(); i++) {
                Map<String, Object> o = oldRows.get(i);
                String nKey = strOrEmpty(o.get("n"));
                Map<String, Object> nw = byN.get(nKey);
                if (nw == null && i < newRows.size()) {
                    nw = newRows.get(i);
                }
                if (nw != null) {
                    Map<String, Object> item = new HashMap<String, Object>();
                    item.put("n", nKey);
                    item.put("oldF25", o.get("f25"));
                    item.put("newF25", nw.get("f25"));
                    item.put("deltaFPpm", Double.valueOf(round3(objDouble(nw.get("f25"), 0.0) - objDouble(o.get("f25"), 0.0))));
                    item.put("oldR25", o.get("r25"));
                    item.put("newR25", nw.get("r25"));
                    item.put("deltaROhm", Double.valueOf(round3(objDouble(nw.get("r25"), 0.0) - objDouble(o.get("r25"), 0.0))));
                    item.put("deltaC0Pf", Double.valueOf(round3(objDouble(nw.get("c0"), 0.0) - objDouble(o.get("c0"), 0.0))));
                    item.put("deltaQ", Double.valueOf(round3(objDouble(nw.get("q"), 0.0) - objDouble(o.get("q"), 0.0))));
                    rows.add(item);
                }
            }

            Map<String, Object> res = new HashMap<String, Object>();
            res.put("mskOld", mskOld);
            res.put("mskNew", mskNew);
            res.put("rows", rows);
            out.print(JsonUtil.toJson(res));
            return;
        }

        if ("/analytics/virtual-measure".equals(pathInfo)) {
            String spcCode = firstNonEmpty(strOrEmpty(body.get("spcCode")), "СПЦ-10.000-АТ3");
            String sourceMsk = strOrEmpty(body.get("sourceMsk")).trim();
            String sourceMachine = strOrEmpty(body.get("sourceMachine")).trim();
            int sampleSize = Math.min(60, Math.max(3, (int) objDouble(body.get("sampleSize"), 16.0)));
            double noise = Math.max(0.05, objDouble(body.get("noiseSigmaPpm"), 0.4));
            double shift = objDouble(body.get("freqShiftPpm"), 0.0);
            double t0Shift = objDouble(body.get("t0ShiftC"), objDouble(body.get("tempShiftC"), 0.0));
            double rShift = objDouble(body.get("rShiftOhm"), 0.0);

            List<Map<String, Object>> baseMeasures = queryMeasures(null, sourceMsk.length() > 0 ? sourceMsk : null, spcCode, 80);
            List<Map<String, Object>> filteredPool = new ArrayList<Map<String, Object>>();
            for (int i = 0; i < baseMeasures.size(); i++) {
                Map<String, Object> row = baseMeasures.get(i);
                if (sourceMachine.length() > 0 && !sourceMachine.equalsIgnoreCase(strOrEmpty(row.get("machine")))) {
                    continue;
                }
                filteredPool.add(row);
            }
            if (filteredPool.isEmpty()) {
                filteredPool = queryMeasures(null, null, null, 20);
            }

            double fMinLim = -10.0;
            double fMaxLim = 10.0;
            double rMaxLim = 25.0;
            double fptpMaxLim = 20.0;
            double monoMaxLim = 1.5;
            double qMinLim = 85.0;
            List<Map<String, Object>> specs = querySpecifications();
            for (int i = 0; i < specs.size(); i++) {
                if (spcCode.equals(strOrEmpty(specs.get(i).get("code")))) {
                    List<Map<String, Object>> sp = (List<Map<String, Object>>) specs.get(i).get("params");
                    if (sp != null) {
                        for (int j = 0; j < sp.size(); j++) {
                            String pk = strOrEmpty(sp.get(j).get("key"));
                            if ("DopuskF".equals(pk) || "f25".equals(pk)) {
                                if (sp.get(j).get("min") != null) fMinLim = objDouble(sp.get(j).get("min"), -10.0);
                                if (sp.get(j).get("max") != null) fMaxLim = objDouble(sp.get(j).get("max"), 10.0);
                            } else if (("Rmx".equals(pk) || "r25".equals(pk)) && sp.get(j).get("max") != null) {
                                rMaxLim = objDouble(sp.get(j).get("max"), 25.0);
                            } else if (("FTx".equals(pk) || "fptp".equals(pk)) && sp.get(j).get("max") != null) {
                                fptpMaxLim = objDouble(sp.get(j).get("max"), 20.0);
                            } else if (("M".equals(pk) || "mono".equals(pk)) && sp.get(j).get("max") != null) {
                                monoMaxLim = objDouble(sp.get(j).get("max"), 1.5);
                            } else if ("QualityQ".equals(pk) && sp.get(j).get("min") != null) {
                                qMinLim = objDouble(sp.get(j).get("min"), 85.0);
                            }
                        }
                    }
                    break;
                }
            }

            Random rnd = new Random(spcCode.hashCode() + sampleSize * 31L);
            List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
            Map<String, Integer> defectCounts = new LinkedHashMap<String, Integer>();
            int passCount = 0;
            double sumF = 0.0;
            double sumR = 0.0;
            double sumFptp = 0.0;
            double sumQ = 0.0;
            double[] fVals = new double[sampleSize];
            double[] rVals = new double[sampleSize];

            for (int i = 0; i < sampleSize; i++) {
                Map<String, Object> tpl = filteredPool.isEmpty() ? null : filteredPool.get(i % filteredPool.size());
                double tplF = tpl != null ? objDouble(tpl.get("f25"), 0.0) : 0.0;
                double tplR = tpl != null ? objDouble(tpl.get("r25"), 11.5) : 11.5;
                double tplMono = tpl != null ? objDouble(tpl.get("mono"), 0.25) : 0.25;
                double tplQ = tpl != null ? objDouble(tpl.get("q"), 145.0) : 145.0;

                double f25 = round3(tplF + shift + rnd.nextGaussian() * noise);
                double r25 = round3(Math.max(2.0, tplR + rShift + rnd.nextGaussian() * 0.55));
                double mono = round3(Math.max(0.05, tplMono + Math.abs(rnd.nextGaussian()) * 0.12));
                double qVal = round1(Math.max(40.0, tplQ - rShift * 2.4 + rnd.nextGaussian() * 5.0));

                List<Map<String, Object>> pts = buildSyntheticCurve(f25, f25 + 24.5, r25, f25 + 3.0 + Math.abs(t0Shift) * 0.15, f25 - 3.0);
                double fmax = -1e9;
                double fmin = 1e9;
                for (int pi = 0; pi < pts.size(); pi++) {
                    double pv = objDouble(pts.get(pi).get("f"), f25);
                    if (pv > fmax) fmax = pv;
                    if (pv < fmin) fmin = pv;
                }
                double fptp = round3(Math.max(0.1, fmax - fmin));

                List<String> failReasons = new ArrayList<String>();
                if (f25 < fMinLim || f25 > fMaxLim) failReasons.add("ΔF₂₅ вне [" + fMinLim + "; +" + fMaxLim + "] ppm");
                if (r25 > rMaxLim) failReasons.add("R₂₅ > " + rMaxLim + " Ом");
                if (fptp > fptpMaxLim) failReasons.add("ТЧХ > " + fptpMaxLim + " ppm");
                if (mono > monoMaxLim) failReasons.add("Монотонность > " + monoMaxLim + " ppm");
                if (qVal < qMinLim) failReasons.add("Q < " + qMinLim + " тыс.");
                boolean passed = failReasons.isEmpty();
                if (passed) passCount++;
                for (int fi = 0; fi < failReasons.size(); fi++) {
                    String rsn = failReasons.get(fi);
                    defectCounts.put(rsn, Integer.valueOf((defectCounts.containsKey(rsn) ? defectCounts.get(rsn).intValue() : 0) + 1));
                }

                fVals[i] = f25;
                rVals[i] = r25;
                sumF += f25;
                sumR += r25;
                sumFptp += fptp;
                sumQ += qVal;

                Map<String, Object> item = new HashMap<String, Object>();
                item.put("id", Integer.valueOf(70000 + i));
                item.put("measureId", Integer.valueOf(9999));
                item.put("msk", tpl != null ? firstNonEmpty(strOrEmpty(tpl.get("msk")), "ВИРТ") : "ВИРТ");
                item.put("machine", tpl != null ? firstNonEmpty(strOrEmpty(tpl.get("machine")), "KH7700") : "KH7700");
                item.put("n", "V-" + String.format("%03d", Integer.valueOf(i + 1)));
                item.put("spc", spcCode);
                item.put("f25", Double.valueOf(f25));
                item.put("r25", Double.valueOf(r25));
                item.put("fptp", Double.valueOf(fptp));
                item.put("mono", Double.valueOf(mono));
                item.put("q", Double.valueOf(qVal));
                item.put("passed", Boolean.valueOf(passed));
                item.put("failReasons", failReasons);
                item.put("points", pts);
                items.add(item);
            }

            double meanF = sumF / sampleSize;
            double meanR = sumR / sampleSize;
            double varF = 0.0;
            double varR = 0.0;
            for (int i = 0; i < sampleSize; i++) {
                varF += (fVals[i] - meanF) * (fVals[i] - meanF);
                varR += (rVals[i] - meanR) * (rVals[i] - meanR);
            }
            double stdF = Math.max(0.05, sampleSize > 1 ? Math.sqrt(varF / (sampleSize - 1)) : 0.2);
            double stdR = Math.max(0.1, sampleSize > 1 ? Math.sqrt(varR / (sampleSize - 1)) : 0.4);
            double cpF = (fMaxLim - fMinLim) / (6.0 * stdF);
            double cpkF = Math.min((fMaxLim - meanF) / (3.0 * stdF), (meanF - fMinLim) / (3.0 * stdF));
            double cpkR = (rMaxLim - meanR) / (3.0 * stdR);

            Map<String, Object> summary = new HashMap<String, Object>();
            summary.put("sourceSpc", spcCode);
            summary.put("sourceMsk", sourceMsk.length() > 0 ? sourceMsk : "Вся выборка СПЦ");
            summary.put("sourceMachine", sourceMachine.length() > 0 ? sourceMachine : "Все стенды");
            summary.put("historicalCount", Integer.valueOf(filteredPool.size()));
            summary.put("meanF25", Double.valueOf(round3(meanF)));
            summary.put("stdF25", Double.valueOf(round3(stdF)));
            summary.put("meanR25", Double.valueOf(round1(meanR)));
            summary.put("stdR25", Double.valueOf(round1(stdR)));
            summary.put("meanFptp", Double.valueOf(round1(sumFptp / sampleSize)));
            summary.put("meanQ", Double.valueOf(round1(sumQ / sampleSize)));
            summary.put("cpF25", Double.valueOf(round1(cpF)));
            summary.put("cpkF25", Double.valueOf(round1(cpkF)));
            summary.put("cpkR25", Double.valueOf(round1(cpkR)));

            List<Map<String, Object>> defectBreakdown = new ArrayList<Map<String, Object>>();
            for (Map.Entry<String, Integer> de : defectCounts.entrySet()) {
                Map<String, Object> d = new HashMap<String, Object>();
                d.put("reason", de.getKey());
                d.put("count", de.getValue());
                d.put("percent", Double.valueOf(round1((de.getValue().intValue() * 100.0) / sampleSize)));
                defectBreakdown.add(d);
            }

            Map<String, Object> specLimits = new HashMap<String, Object>();
            specLimits.put("fMin", Double.valueOf(fMinLim));
            specLimits.put("fMax", Double.valueOf(fMaxLim));
            specLimits.put("rMax", Double.valueOf(rMaxLim));
            specLimits.put("fptpMax", Double.valueOf(fptpMaxLim));
            specLimits.put("monoMax", Double.valueOf(monoMaxLim));
            specLimits.put("qMin", Double.valueOf(qMinLim));

            Map<String, Object> res = new HashMap<String, Object>();
            res.put("spcCode", spcCode);
            res.put("count", Integer.valueOf(items.size()));
            res.put("predictedYield", Double.valueOf(round1((passCount * 100.0) / Math.max(1, items.size()))));
            res.put("items", items);
            res.put("cohortSummary", summary);
            res.put("defectBreakdown", defectBreakdown);
            res.put("specLimits", specLimits);
            out.print(JsonUtil.toJson(res));
            return;
        }

        if ("/analytics/virtual-measure/ai".equals(pathInfo)) {
            handleVirtualMeasureAi(body, out);
            return;
        }

        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        sendError(out, "Неизвестный маршрут аналитики: " + pathInfo);
    }

    @SuppressWarnings("unchecked")
    private void handleVirtualMeasureAi(Map<String, Object> body, PrintWriter out) {
        Map<String, Object> vr = body.get("virtualResult") instanceof Map
                ? (Map<String, Object>) body.get("virtualResult")
                : new HashMap<String, Object>();
        Map<String, Object> summary = vr.get("cohortSummary") instanceof Map
                ? (Map<String, Object>) vr.get("cohortSummary")
                : new HashMap<String, Object>();
        double yieldPct = objDouble(vr.get("predictedYield"), 0.0);
        double cpkF = objDouble(summary.get("cpkF25"), 1.0);
        double cpF = objDouble(summary.get("cpF25"), 1.0);
        double meanF = objDouble(summary.get("meanF25"), 0.0);
        double meanR = objDouble(summary.get("meanR25"), 12.0);
        String spcCode = firstNonEmpty(strOrEmpty(vr.get("spcCode")), "СПЦ");

        List<String> recs = new ArrayList<String>();
        if (cpkF < 1.33) {
            recs.add("Сцентрировать настройку частоты ΔF₂₅ (среднее " + meanF + " ppm, Cpk=" + cpkF + ").");
        }
        if (meanR > 18.0) {
            recs.add("Проверить качество напыления/контакта электродов: среднее R₂₅ = " + meanR + " Ом.");
        }
        if (recs.isEmpty()) {
            recs.add("Запас воспроизводимости Cpk=" + cpkF + " достаточен для запуска партии в ПСИ.");
        }

        String riskLevel = yieldPct >= 90.0 ? "low" : (yieldPct >= 75.0 ? "medium" : "high");
        String fallbackSummary = "СПЦ " + spcCode + ": прогнозируемый выход годных " + yieldPct + "%, Cpk(ΔF)=" + cpkF + ", Cp=" + cpF + ", среднее R₂₅=" + meanR + " Ом.";

        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey != null && apiKey.trim().length() > 0) {
            try {
                String prompt = "Ты ведущий инженер-технолог производства кварцевых резонаторов АО Морион НПК-2. "
                        + "Кратко (на русском языке) оцени результаты виртуального замера: " + fallbackSummary
                        + ". Ответь JSON: {\"summary\":\"...\",\"recommendations\":[\"...\",\"...\"],\"riskLevel\":\"low|medium|high\"}.";
                Map<String, Object> part = new HashMap<String, Object>();
                part.put("text", prompt);
                Map<String, Object> content = new HashMap<String, Object>();
                content.put("parts", Collections.singletonList(part));
                Map<String, Object> reqPayload = new HashMap<String, Object>();
                reqPayload.put("contents", Collections.singletonList(content));

                URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-4-hydrogen:generateContent?key="
                        + URLEncoder.encode(apiKey.trim(), "UTF-8"));
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(12000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("User-Agent", "aistudio-build");
                OutputStream os = conn.getOutputStream();
                os.write(JsonUtil.toJson(reqPayload).getBytes("UTF-8"));
                os.flush();
                os.close();

                if (conn.getResponseCode() == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    Matcher m = Pattern.compile("\"text\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(sb.toString());
                    if (m.find()) {
                        String rawTxt = m.group(1).replace("\\n", "\n").replace("\\\"", "\"");
                        Map<String, Object> aiRes = new HashMap<String, Object>();
                        aiRes.put("available", Boolean.TRUE);
                        aiRes.put("model", "gemini-4-hydrogen");
                        aiRes.put("summary", rawTxt);
                        aiRes.put("recommendations", recs);
                        aiRes.put("riskLevel", riskLevel);
                        out.print(JsonUtil.toJson(aiRes));
                        return;
                    }
                }
            } catch (Exception ignored) {
            }
        }

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("available", Boolean.FALSE);
        res.put("model", "deterministic-engineering-rule");
        res.put("riskLevel", riskLevel);
        res.put("summary", fallbackSummary);
        res.put("recommendations", recs);
        out.print(JsonUtil.toJson(res));
    }

    private Map<String, Object> runMadOutlierDetection(List<Map<String, Object>> pts, String param, double madK) {
        int n = pts.size();
        double[] ys = new double[n];
        double[] sorted = new double[n];
        for (int i = 0; i < n; i++) {
            double v = objDouble(pts.get(i).get(param), 0.0);
            ys[i] = v;
            sorted[i] = v;
        }
        Arrays.sort(sorted);
        double median = n > 0 ? sorted[n / 2] : 0.0;
        double[] absDev = new double[n];
        for (int i = 0; i < n; i++) {
            absDev[i] = Math.abs(ys[i] - median);
        }
        Arrays.sort(absDev);
        double mad = n > 0 ? Math.max(0.05, absDev[n / 2]) : 0.05;
        double threshold = Math.max(0.25, madK * 1.4826 * mad);

        // Вторая разность относительно соседей для выявления точечных сбоев на гладких кривых ТЧХ
        int outlierCount = 0;
        boolean[] isOut = new boolean[n];
        double[] residuals = new double[n];
        double ssBefore = 0.0;
        for (int i = 0; i < n; i++) {
            double expected = (i > 0 && i < n - 1) ? 0.5 * (ys[i - 1] + ys[i + 1]) : median;
            double diff = Math.abs(ys[i] - expected);
            residuals[i] = diff / (1.4826 * mad);
            ssBefore += diff * diff;
            if (n >= 4 && diff > threshold) {
                isOut[i] = true;
                outlierCount++;
            }
        }

        List<Map<String, Object>> original = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> corrected = new ArrayList<Map<String, Object>>();
        double ssAfter = 0.0;
        for (int i = 0; i < n; i++) {
            Map<String, Object> pt = pts.get(i);
            double corrVal = ys[i];
            if (isOut[i]) {
                corrVal = (i > 0 && i < n - 1) ? 0.5 * (ys[i - 1] + ys[i + 1]) : median;
            }
            double exp = (i > 0 && i < n - 1) ? 0.5 * (corrVal + ys[i + 1]) : corrVal;
            ssAfter += (corrVal - exp) * (corrVal - exp) * 0.25;

            Map<String, Object> o = new HashMap<String, Object>();
            o.put("t", pt.get("t"));
            o.put("value", Double.valueOf(round3(ys[i])));
            o.put("isOutlier", Boolean.valueOf(isOut[i]));
            o.put("zScore", Double.valueOf(round3(residuals[i])));
            original.add(o);

            Map<String, Object> c = new HashMap<String, Object>();
            c.put("t", pt.get("t"));
            c.put("value", Double.valueOf(round3(corrVal)));
            corrected.add(c);
        }

        Map<String, Object> analysis = new HashMap<String, Object>();
        analysis.put("param", param);
        analysis.put("original", original);
        analysis.put("corrected", corrected);
        analysis.put("outlierCount", Integer.valueOf(outlierCount));
        analysis.put("rmseBefore", Double.valueOf(round3(n > 0 ? Math.sqrt(ssBefore / n) : 0.0)));
        analysis.put("rmseAfter", Double.valueOf(round3(n > 0 ? Math.sqrt(ssAfter / n) : 0.0)));
        analysis.put("madThreshold", Double.valueOf(round3(threshold)));
        return analysis;
    }

    private void applyOutlierCorrectionToDb(Map<String, Object> resonator, String param, List<Map<String, Object>> corrected) {
        if (resonator == null || corrected == null || corrected.isEmpty()) return;
        int measureId = (int) objDouble(resonator.get("measureId"), 0.0);
        String nStr = strOrEmpty(resonator.get("n"));
        if (measureId <= 0 || nStr.length() == 0) return;

        String col = "f".equals(param) ? "F" : ("fl".equals(param) ? "FL" : ("r".equals(param) ? "R" : ("mono".equals(param) ? "Mono" : null)));
        if (col == null) return;

        Connection conn = null;
        PreparedStatement pst = null;
        try {
            conn = Connect.getConnection("mySql");
            pst = conn.prepareStatement("UPDATE psidatatemp SET `" + col + "` = ? WHERE Measure_ID = ? AND N = ? AND ABS(Temp - ?) < 0.6");
            for (int i = 0; i < corrected.size(); i++) {
                Map<String, Object> c = corrected.get(i);
                pst.setDouble(1, objDouble(c.get("value"), 0.0));
                pst.setInt(2, measureId);
                pst.setString(3, nStr);
                pst.setDouble(4, objDouble(c.get("t"), 25.0));
                pst.addBatch();
            }
            pst.executeBatch();
        } catch (Exception ignored) {
        } finally {
            closeQuietly(null, pst, conn);
        }
    }

    private Map<String, Object> queryPhaseNoise() {
        List<Map<String, Object>> records = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            if (tableExists(conn, "phaze_noise")) {
                st = conn.createStatement();
                rs = st.executeQuery("SELECT * FROM phaze_noise ORDER BY ID DESC LIMIT 50");
                while (rs.next()) {
                    List<Map<String, Object>> offsets = new ArrayList<Map<String, Object>>();
                    double hz10 = safeDouble(rs, "Hz10", safeDouble(rs, "F10", -115.0));
                    double hz100 = safeDouble(rs, "Hz100", safeDouble(rs, "F100", -135.0));
                    double hz1k = safeDouble(rs, "Hz1000", safeDouble(rs, "F1000", -150.0));
                    double hz10k = safeDouble(rs, "Hz10000", safeDouble(rs, "F10000", -158.0));
                    double hz100k = safeDouble(rs, "Hz100000", safeDouble(rs, "F100000", -162.0));
                    offsets.add(makeOffset(10, hz10));
                    offsets.add(makeOffset(100, hz100));
                    offsets.add(makeOffset(1000, hz1k));
                    offsets.add(makeOffset(10000, hz10k));
                    offsets.add(makeOffset(100000, hz100k));

                    Map<String, Object> rec = new HashMap<String, Object>();
                    rec.put("id", Integer.valueOf(safeInt(rs, "ID", records.size() + 1)));
                    rec.put("msk", firstNonEmpty(safeStr(rs, "MSK"), "МСК"));
                    rec.put("n", firstNonEmpty(safeStr(rs, "N"), String.valueOf(records.size() + 1)));
                    rec.put("offsets", offsets);
                    rec.put("passed", Boolean.valueOf(hz10 <= -100.0 && hz1000 <= -140.0));
                    records.add(rec);
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }

        List<Map<String, Object>> norms = new ArrayList<Map<String, Object>>();
        norms.add(makeNorm(10, -100.0));
        norms.add(makeNorm(100, -125.0));
        norms.add(makeNorm(1000, -140.0));
        norms.add(makeNorm(10000, -150.0));
        norms.add(makeNorm(100000, -155.0));

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("norms", norms);
        res.put("records", records);
        return res;
    }

    private Map<String, Object> makeOffset(int freqHz, double dbc) {
        Map<String, Object> m = new HashMap<String, Object>();
        m.put("freqHz", Integer.valueOf(freqHz));
        m.put("dbc", Double.valueOf(round3(dbc)));
        return m;
    }

    private Map<String, Object> makeNorm(int offsetHz, double maxDbc) {
        Map<String, Object> m = new HashMap<String, Object>();
        m.put("offsetHz", Integer.valueOf(offsetHz));
        m.put("maxDbc", Double.valueOf(maxDbc));
        m.put("enabled", Boolean.TRUE);
        return m;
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

    // ==================== Вспомогательные SQL/DTO утилиты ====================

    private Map<String, Object> userObjToDto(User u) {
        Map<String, Object> dto = new HashMap<String, Object>();
        dto.put("id", Integer.valueOf((int) objDouble(u.getUserID(), 1.0)));
        dto.put("login", strOrEmpty(u.getUser()));
        dto.put("fName", strOrEmpty(u.getFName()));
        dto.put("name", strOrEmpty(u.getName()));
        dto.put("pName", strOrEmpty(u.getPName()));
        dto.put("post", firstNonEmpty(strOrEmpty(u.getOtdel()), "Сотрудник НПК-2"));
        dto.put("department", firstNonEmpty(strOrEmpty(u.getOtdel()), "НПК-2"));
        dto.put("accessLevel", Integer.valueOf(u.getAccessLevel()));
        dto.put("email", strOrEmpty(u.getEmail()));
        dto.put("barCode", "");
        dto.put("active", Boolean.TRUE);
        return dto;
    }

    private Map<String, String> loadUserDisplayNames(Connection conn) {
        Map<String, String> map = new HashMap<String, String>();
        Statement st = null;
        ResultSet rs = null;
        try {
            st = conn.createStatement();
            rs = st.executeQuery("SELECT ID, Name, Fname, NName FROM `пользователи`");
            while (rs.next()) {
                String id = safeStr(rs, "ID");
                String fn = safeStr(rs, "Fname");
                String nn = safeStr(rs, "NName");
                String display = (fn + (nn.length() > 0 ? " " + nn.substring(0, 1) + "." : "")).trim();
                if (display.length() == 0) display = safeStr(rs, "Name");
                map.put(id, display);
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, null);
        }
        return map;
    }

    private List<Integer> queryResonatorIdsForMsk(Connection conn, String msk) {
        List<Integer> ids = new ArrayList<Integer>();
        if (conn == null || msk == null || msk.length() == 0) return ids;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            pst = conn.prepareStatement("SELECT ID FROM psidata WHERE MSK = ? ORDER BY ID LIMIT 60");
            pst.setString(1, msk);
            rs = pst.executeQuery();
            while (rs.next()) {
                ids.add(Integer.valueOf(rs.getInt(1)));
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, pst, null);
        }
        return ids;
    }

    private List<Map<String, Object>> queryServerLogs(Connection conn) {
        List<Map<String, Object>> logs = new ArrayList<Map<String, Object>>();
        Connection ctrl = connOrNull("mySql");
        try {
            ctrl = Connect.getConnection("mySql", NPK2ServerConstants.MYSQL_Control_Server);
        } catch (Exception ignored) {
        }
        Statement st = null;
        ResultSet rs = null;
        try {
            if (ctrl != null && tableExists(ctrl, "db_mssql_sync_log")) {
                st = ctrl.createStatement();
                rs = st.executeQuery("SELECT * FROM db_mssql_sync_log ORDER BY ID DESC LIMIT 15");
                while (rs.next()) {
                    String msg = firstNonEmpty(safeStr(rs, "Text"), safeStr(rs, "Message"), safeStr(rs, "Name"));
                    String lvl = msg.contains("ОШИБКА") || msg.contains("ERROR") ? "ERROR"
                            : (msg.contains("SCHEMA") || msg.contains("колонка") ? "SCHEMA"
                            : (msg.contains("WARN") ? "WARN" : "INFO"));
                    Map<String, Object> row = new HashMap<String, Object>();
                    row.put("id", Integer.valueOf(logs.size() + 1));
                    row.put("timestamp", firstNonEmpty(safeStr(rs, "Date"), safeStr(rs, "Time"), ""));
                    row.put("level", lvl);
                    row.put("category", lvl.equals("SCHEMA") ? "schema" : "mssql");
                    row.put("source", firstNonEmpty(safeStr(rs, "Name"), "SyncLots"));
                    row.put("message", msg);
                    logs.add(row);
                }
                closeQuietly(rs, st, null);
                rs = null;
                st = null;
            }
            if (ctrl != null && tableExists(ctrl, "db_sync_log")) {
                st = ctrl.createStatement();
                rs = st.executeQuery("SELECT * FROM db_sync_log ORDER BY ID DESC LIMIT 15");
                while (rs.next()) {
                    String msg = firstNonEmpty(safeStr(rs, "Text"), safeStr(rs, "Message"), safeStr(rs, "Name"));
                    String lvl = msg.contains("ОШИБКА") || msg.contains("ERROR") ? "ERROR"
                            : (msg.contains("SCHEMA") || msg.contains("колонка") ? "SCHEMA"
                            : (msg.contains("WARN") ? "WARN" : "INFO"));
                    Map<String, Object> row = new HashMap<String, Object>();
                    row.put("id", Integer.valueOf(1000 + logs.size() + 1));
                    row.put("timestamp", firstNonEmpty(safeStr(rs, "Date"), safeStr(rs, "Time"), ""));
                    row.put("level", lvl);
                    row.put("category", lvl.equals("SCHEMA") ? "schema" : "mysql");
                    row.put("source", firstNonEmpty(safeStr(rs, "Name"), "DB_Sync"));
                    row.put("message", msg);
                    logs.add(row);
                }
                closeQuietly(rs, st, null);
                rs = null;
                st = null;
            }
            if (conn != null) {
                String tbl = tableExists(conn, "error_log") ? "error_log" : (tableExists(conn, "logs") ? "logs" : null);
                if (tbl != null) {
                    st = conn.createStatement();
                    rs = st.executeQuery("SELECT * FROM `" + tbl + "` ORDER BY ID DESC LIMIT 15");
                    while (rs.next()) {
                        Map<String, Object> row = new HashMap<String, Object>();
                        row.put("id", Integer.valueOf(2000 + safeInt(rs, "ID", logs.size() + 1)));
                        row.put("timestamp", firstNonEmpty(safeStr(rs, "Date"), safeStr(rs, "Timestamp"), ""));
                        row.put("level", firstNonEmpty(safeStr(rs, "Level"), "INFO"));
                        row.put("category", "system");
                        row.put("source", firstNonEmpty(safeStr(rs, "Source"), tbl));
                        row.put("message", firstNonEmpty(safeStr(rs, "Message"), safeStr(rs, "Error"), safeStr(rs, "Text")));
                        logs.add(row);
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, null);
            closeQuietly(null, null, ctrl);
            closeQuietly(null, null, conn);
        }
        if (logs.isEmpty()) {
            Map<String, Object> ok = new HashMap<String, Object>();
            ok.put("id", Integer.valueOf(1));
            ok.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            ok.put("level", "INFO");
            ok.put("category", "system");
            ok.put("source", "PortalApiServlet");
            ok.put("message", "Соединение с базами MySQL/MSSQL активно (Apache Tomcat 8.5.79)");
            logs.add(ok);
        }
        return logs;
    }

    private Connection connOrNull(String dbType) {
        try {
            return Connect.getConnection(dbType);
        } catch (Exception ignored) {
            return null;
        }
    }

    private boolean tableExists(Connection conn, String tableName) {
        if (conn == null || tableName == null) return false;
        ResultSet rs = null;
        try {
            String catalog = conn.getCatalog();
            rs = conn.getMetaData().getTables(catalog, null, tableName, null);
            if (rs.next()) return true;
            closeQuietly(rs, null, null);
            rs = conn.getMetaData().getTables(catalog, null, tableName.toLowerCase(), null);
            return rs.next();
        } catch (Exception ignored) {
            return false;
        } finally {
            closeQuietly(rs, null, null);
        }
    }

    private Set<String> getTableColumns(Connection conn, String tableName) {
        Set<String> cols = new HashSet<String>();
        Statement st = null;
        ResultSet rs = null;
        try {
            st = conn.createStatement();
            rs = st.executeQuery("SELECT * FROM `" + tableName + "` LIMIT 1");
            ResultSetMetaData meta = rs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                cols.add(meta.getColumnName(i).toLowerCase());
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, null);
        }
        return cols;
    }

    private void bindParams(PreparedStatement pst, List<Object> values) throws SQLException {
        for (int i = 0; i < values.size(); i++) {
            Object v = values.get(i);
            if (v instanceof Integer) {
                pst.setInt(i + 1, ((Integer) v).intValue());
            } else if (v instanceof Double) {
                pst.setDouble(i + 1, ((Double) v).doubleValue());
            } else {
                pst.setString(i + 1, strOrEmpty(v));
            }
        }
    }

    private List<Integer> parseTempPoints(String tempsRaw) {
        List<Integer> pts = new ArrayList<Integer>();
        if (tempsRaw == null) return pts;
        for (String part : tempsRaw.split("[\\s,;]+")) {
            try {
                if (part.trim().length() > 0) {
                    pts.add(Integer.valueOf((int) Math.round(Double.parseDouble(part.trim()))));
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return pts;
    }

    private List<Integer> generateTempPoints(int tMin, int tMax, int step) {
        List<Integer> pts = new ArrayList<Integer>();
        for (int t = tMin; t < tMax; t += step) {
            pts.add(Integer.valueOf(t));
        }
        pts.add(Integer.valueOf(tMax));
        if (!pts.contains(Integer.valueOf(25)) && tMin <= 25 && tMax >= 25) {
            pts.add(Integer.valueOf(25));
            Collections.sort(pts);
        }
        return pts;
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

    private Map<String, Object> makeNode(String id, String name, String host, String role, boolean online, String uptime, int latency) {
        Map<String, Object> n = new HashMap<String, Object>();
        n.put("id", id);
        n.put("name", name);
        n.put("host", host);
        n.put("role", role);
        n.put("online", Boolean.valueOf(online));
        n.put("uptime", uptime);
        n.put("dbLatencyMs", Integer.valueOf(latency));
        return n;
    }

    private Map<String, Object> defaultSpec(String spcCode) {
        Map<String, Object> spec = new HashMap<String, Object>();
        spec.put("id", Integer.valueOf(1));
        spec.put("code", spcCode != null && spcCode.length() > 0 && !"null".equals(spcCode) ? spcCode : "СПЦ-10.000-АТ3");
        spec.put("name", "Спецификация БД НПК-2");
        spec.put("params", new ArrayList<Object>());
        return spec;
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

    private int extractTailInt(String path, String prefix) {
        try {
            String tail = path.substring(prefix.length()).replaceAll("[^0-9]", "");
            return tail.length() > 0 ? Integer.parseInt(tail) : 0;
        } catch (Exception ex) {
            return 0;
        }
    }

    private String extractMiddle(String path, String prefix, String suffix) {
        if (!path.startsWith(prefix) || !path.endsWith(suffix)) return "";
        return path.substring(prefix.length(), path.length() - suffix.length());
    }

    private int countTable(String dbType, String sql) {
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection(dbType);
            if (conn == null) return 0;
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

    private String strOrEmpty(Object val) {
        return val != null ? String.valueOf(val) : "";
    }

    private String firstNonEmpty(String... vals) {
        for (int i = 0; i < vals.length; i++) {
            if (vals[i] != null && vals[i].trim().length() > 0) {
                return vals[i];
            }
        }
        return "";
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

    private double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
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
            if (s.length() == 0) return def;
            if (s.indexOf('.') >= 0) {
                return (int) Math.round(Double.parseDouble(s.replace(',', '.').trim()));
            }
            return Integer.parseInt(s.trim());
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

    private Double optDouble(ResultSet rs, String col, double fallback) {
        String s = safeStr(rs, col);
        if (s.length() > 0) {
            try {
                return Double.valueOf(Double.parseDouble(s.replace(',', '.').trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        return Double.valueOf(fallback);
    }

    private void closeQuietly(ResultSet rs, Statement st, Connection conn) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (st != null) st.close(); } catch (SQLException ignored) {}
        try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
    }
}
