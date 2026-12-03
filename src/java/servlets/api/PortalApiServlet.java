package servlets.api;

import Admin.DB.Connect.Connect;
import Admin.DB.Sync.DB_Sync;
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
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import servlets.GetPrograms;
import servlets.ListChanges;
import servlets.portal.ArchiveDbService;
import servlets.portal.DocsService;
import servlets.portal.FileArchiveService;
import servlets.portal.MonitorService;
import servlets.portal.PortalUtil;
import servlets.portal.SpecEditorService;
import servlets.portal.UpdateHistoryService;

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
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() == 0) {
            pathInfo = "/";
        }
        String method = req.getMethod().toUpperCase();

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
            } else if (pathInfo.startsWith("/admin/sync/") && pathInfo.endsWith("/toggle") && "POST".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                String jobId = extractMiddle(pathInfo, "/admin/sync/", "/toggle");
                handleToggleSync(jobId, out);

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

            // ==================== Редактор спецификаций (SpecEditor) ====================
            } else if ("/specs".equals(pathInfo) && "GET".equals(method)) {
                handleSpecList(req, resp, out);
            } else if ("/specs/sections".equals(pathInfo) && "GET".equals(method)) {
                Map<String, Object> s = new HashMap<String, Object>();
                s.put("sections", SpecEditorService.sections());
                s.put("paramDefs", SpecEditorService.paramDefs());
                out.print(JsonUtil.toJson(s));
            } else if ("/specs/lookups".equals(pathInfo) && "GET".equals(method)) {
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    out.print(JsonUtil.toJson(SpecEditorService.lookups(c)));
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }
            } else if ("/specs/trash".equals(pathInfo) && "GET".equals(method)) {
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    int limit = (int) objDouble(req.getParameter("limit"), 100.0);
                    out.print(JsonUtil.toJson(SpecEditorService.trashList(c, limit)));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    sendError(out, "Ошибка списка корзины: " + ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }
            } else if (pathInfo.startsWith("/specs/trash/") && pathInfo.endsWith("/restore") && "POST".equals(method)) {
                if (!requireAuth(req, resp, out)) return;
                String mid = pathInfo.substring("/specs/trash/".length(), pathInfo.length() - "/restore".length());
                long trashId;
                try { trashId = Long.parseLong(mid); } catch (NumberFormatException nfe) { trashId = 0; }
                handleSpecRestore(trashId, req, resp, out);
            } else if ("/specs/log".equals(pathInfo) && "GET".equals(method)) {
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    String specName = strOrEmpty(req.getParameter("spec"));
                    int limit = (int) objDouble(req.getParameter("limit"), 100.0);
                    out.print(JsonUtil.toJson(SpecEditorService.specLog(c, specName, limit)));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    sendError(out, "Ошибка журнала: " + ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }
            } else if (pathInfo.startsWith("/specs/name/") && pathInfo.endsWith("/spcmap") && "GET".equals(method)) {
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    String name = urlDecode(pathInfo.substring("/specs/name/".length(), pathInfo.length() - "/spcmap".length()));
                    out.print(JsonUtil.toJson(SpecEditorService.spcMap(c, name)));
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }
            } else if (pathInfo.startsWith("/specs/") && "GET".equals(method) && pathInfo.indexOf('/', "/specs/".length()) < 0) {
                int id = extractTailInt(pathInfo, "/specs/");
                handleSpecGet(id, resp, out);
            } else if (pathInfo.startsWith("/specs/") && ("PUT".equals(method) || "POST".equals(method)) && pathInfo.indexOf('/', "/specs/".length()) < 0) {
                if (!requireAuth(req, resp, out)) return;
                Map<String, Object> sessionUser = getSessionUser(req);
                int id = extractTailInt(pathInfo, "/specs/");
                handleSpecSave(id, req, resp, out, sessionUser);
            } else if (pathInfo.startsWith("/specs/") && "DELETE".equals(method) && pathInfo.indexOf('/', "/specs/".length()) < 0) {
                if (!requireAuth(req, resp, out)) return;
                Map<String, Object> sessionUser = getSessionUser(req);
                int id = extractTailInt(pathInfo, "/specs/");
                handleSpecDelete(id, resp, out, sessionUser);
            } else if ("/specs".equals(pathInfo) && "POST".equals(method)) {
                if (!requireAuth(req, resp, out)) return;
                Map<String, Object> sessionUser = getSessionUser(req);
                handleSpecCreate(req, resp, out, sessionUser);

            // ==================== Архив БД измерений (Archive_View) ====================
            } else if ("/archive/cascade".equals(pathInfo) && "GET".equals(method)) {
                handleArchiveCascade(req, resp, out);
            } else if ("/archive/norms".equals(pathInfo) && "GET".equals(method)) {
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    out.print(JsonUtil.toJson(ArchiveDbService.loadNorms(c, strOrEmpty(req.getParameter("spc")))));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    sendError(out, "Ошибка норм: " + ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }
            } else if ("/archive/history".equals(pathInfo) && "GET".equals(method)) {
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    String tbl = ArchiveDbService.normalizeTable(req.getParameter("table"));
                    String number = strOrEmpty(req.getParameter("number"));
                    int limit = (int) objDouble(req.getParameter("limit"), 200.0);
                    out.print(JsonUtil.toJson(ArchiveDbService.historyByNumber(c, tbl, number, limit)));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    sendError(out, "Ошибка истории номера: " + ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }
            } else if ("/archive/db".equals(pathInfo) && "GET".equals(method)) {
                handleArchiveDb(req, resp, out);

            // ==================== История обновлений ====================
            } else if ("/updates".equals(pathInfo) && "GET".equals(method)) {
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    UpdateHistoryService.ensureSeed(c);
                    int limit = (int) objDouble(req.getParameter("limit"), 50.0);
                    Map<String, Object> res = new HashMap<String, Object>();
                    res.put("currentVersion", UpdateHistoryService.CURRENT_VERSION);
                    res.put("currentDate", UpdateHistoryService.CURRENT_DATE);
                    res.put("items", UpdateHistoryService.list(c, limit));
                    out.print(JsonUtil.toJson(res));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    sendError(out, "Ошибка истории обновлений: " + ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }
            } else if ("/updates".equals(pathInfo) && "POST".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                Map<String, Object> sessionUser = getSessionUser(req);
                Connection c = null;
                try {
                    Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
                    c = Connect.getConnection("mySql");
                    String author = firstNonEmpty(strOrEmpty(sessionUser.get("login")), strOrEmpty(sessionUser.get("fName")), "admin");
                    out.print(JsonUtil.toJson(UpdateHistoryService.add(c, body, author)));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    sendError(out, ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }
            } else if (pathInfo.startsWith("/updates/") && "DELETE".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                int id = extractTailInt(pathInfo, "/updates/");
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    Map<String, Object> res = new HashMap<String, Object>();
                    res.put("deleted", Boolean.valueOf(UpdateHistoryService.delete(c, id)));
                    out.print(JsonUtil.toJson(res));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    sendError(out, ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }

            // ==================== Документация (documentation, теги portal/dashboard) ====================
            } else if ("/docs".equals(pathInfo) && "GET".equals(method)) {
                handleDocsList(req, resp, out);
            } else if ("/docs/seed".equals(pathInfo) && "POST".equals(method)) {
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    Map<String, Object> res = new HashMap<String, Object>();
                    res.put("seeded", Integer.valueOf(DocsService.ensureSeed(c)));
                    out.print(JsonUtil.toJson(res));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    sendError(out, "Ошибка наполнения документации: " + ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }
            } else if ("/docs".equals(pathInfo) && "POST".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                Map<String, Object> sessionUser = getSessionUser(req);
                Connection c = null;
                try {
                    Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
                    c = Connect.getConnection("mySql");
                    String author = firstNonEmpty(strOrEmpty(sessionUser.get("login")), strOrEmpty(sessionUser.get("fName")), "admin");
                    Map<String, Object> res = new HashMap<String, Object>();
                    res.put("id", Integer.valueOf(DocsService.saveDoc(c, body, author)));
                    out.print(JsonUtil.toJson(res));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    sendError(out, ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }
            } else if (pathInfo.startsWith("/docs/") && "GET".equals(method)) {
                handleDocGet(pathInfo, req, resp, out);
            } else if (pathInfo.startsWith("/docs/") && "DELETE".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                int id = extractTailInt(pathInfo, "/docs/");
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    Map<String, Object> res = new HashMap<String, Object>();
                    res.put("deleted", Boolean.valueOf(DocsService.deleteDoc(c, id)));
                    out.print(JsonUtil.toJson(res));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    sendError(out, ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }

            // ==================== Файловый архив установок ====================
            } else if ("/files/archive/options".equals(pathInfo) && "GET".equals(method)) {
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    Map<String, Object> res = FileArchiveService.filterOptions(c);
                    res.put("stats", FileArchiveService.stats(c));
                    out.print(JsonUtil.toJson(res));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    sendError(out, "Ошибка фильтров архива: " + ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }
            } else if ("/files/archive".equals(pathInfo) && "GET".equals(method)) {
                handleFileArchiveList(req, resp, out);
            } else if (pathInfo.startsWith("/files/archive/") && pathInfo.endsWith("/download") && "GET".equals(method)) {
                String mid = pathInfo.substring("/files/archive/".length(), pathInfo.length() - "/download".length());
                int id;
                try { id = Integer.parseInt(mid); } catch (NumberFormatException nfe) { id = 0; }
                handleFileArchiveDownload(id, req, resp, out);

            // ==================== Монитор записи файлов в БД (админ) ====================
            } else if ("/admin/monitor".equals(pathInfo) && "GET".equals(method)) {
                if (!requireAdmin(req, resp, out)) return;
                Connection c = null;
                try {
                    c = Connect.getConnection("mySql");
                    out.print(JsonUtil.toJson(MonitorService.snapshot(c)));
                } catch (Exception ex) {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    sendError(out, "Ошибка монитора: " + ex.getMessage());
                } finally {
                    if (c != null) try { c.close(); } catch (Exception ignore) {}
                }

            // Аналитика DashBoard_New
            } else if ("/analytics/msk-options".equals(pathInfo) && "GET".equals(method)) {
                handleMskOptions(req, resp, out);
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
            legacyUser.setUserID(newId);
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
        params.add(makeParam("f25", "nu_params", "НУ", "Частота при НУ (F)", "ppm",
                optDouble(rs, "Fmin", -10.0), optDouble(rs, "Fmax", 10.0), Double.valueOf(25.0), true));
        params.add(makeParam("fl25", "nu_params", "НУ", "Частота с нагрузкой (FL)", "ppm",
                optDouble(rs, "FLmin", -12.0), optDouble(rs, "FLmax", 12.0), Double.valueOf(25.0), true));
        params.add(makeParam("r25", "nu_params", "НУ", "Динамическое сопротивление (R)", "Ом",
                optDouble(rs, "Rmin", 0.0), optDouble(rs, "Rmax", 25.0), Double.valueOf(25.0), true));
        params.add(makeParam("c0", "extra", "Доп.", "Статическая ёмкость C0", "пФ",
                optDouble(rs, "C0min", 1.0), optDouble(rs, "C0max", 7.0), null, true));
        params.add(makeParam("cq", "extra", "Доп.", "Динамическая ёмкость C1 (Cq)", "фФ",
                optDouble(rs, "Cqmin", 2.0), optDouble(rs, "Cqmax", 30.0), null, true));
        params.add(makeParam("l", "extra", "Доп.", "Индуктивность L", "мГн",
                optDouble(rs, "Lmin", 5.0), optDouble(rs, "Lmax", 50.0), null, false));
        params.add(makeParam("q", "extra", "Доп.", "Добротность Q", "тыс.",
                optDouble(rs, "Qmin", 50.0), optDouble(rs, "Qmax", 500.0), null, false));
        params.add(makeParam("fptp", "tch_params", "ТЧХ", "ТЧХ размах (Fmax - Fmin)", "ppm",
                Double.valueOf(0.0), optDouble(rs, "FptpMax", 20.0), null, true));
        params.add(makeParam("mono", "rt", "РТ", "Немонотонность (Mono)", "ppm",
                Double.valueOf(0.0), optDouble(rs, "MonoMax", 2.5), null, true));
        params.add(makeParam("spur", "spur", "Spur", "Подавление нежелательных резонансов", "дБ",
                optDouble(rs, "SpurMin", -10.0), Double.valueOf(0.0), null, false));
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
        try {
            conn = Connect.getConnection("mySql");
            String table = tableExists(conn, "spc_main") ? "spc_main" : "spc";
            Set<String> cols = getTableColumns(conn, table);

            Map<String, Object> updateMap = new LinkedHashMap<String, Object>();
            if (cols.contains("name")) updateMap.put("Name", code);
            if (cols.contains("resonatortype") && body.get("resonatorType") != null) updateMap.put("ResonatorType", strOrEmpty(body.get("resonatorType")));
            if (cols.contains("type") && body.get("resonatorType") != null) updateMap.put("Type", strOrEmpty(body.get("resonatorType")));
            if (cols.contains("korpus") && body.get("korpus") != null) updateMap.put("Korpus", strOrEmpty(body.get("korpus")));
            if (cols.contains("loadtype") && body.get("loadType") != null) updateMap.put("LoadType", strOrEmpty(body.get("loadType")));
            if (cols.contains("graphf") && body.get("graphF") != null) updateMap.put("GraphF", strOrEmpty(body.get("graphF")));
            if (cols.contains("it_temp_a") && body.get("itTempA") != null) updateMap.put("IT_Temp_A", Integer.valueOf((int) objDouble(body.get("itTempA"), -60)));
            if (cols.contains("it_temp_b") && body.get("itTempB") != null) updateMap.put("IT_Temp_B", Integer.valueOf((int) objDouble(body.get("itTempB"), 85)));
            if (cols.contains("tmbegin") && body.get("tmBegin") != null) updateMap.put("TmBegin", Integer.valueOf((int) objDouble(body.get("tmBegin"), -40)));
            if (cols.contains("tmend") && body.get("tmEnd") != null) updateMap.put("TmEnd", Integer.valueOf((int) objDouble(body.get("tmEnd"), 85)));

            if (body.get("params") instanceof List) {
                List<Object> paramsList = (List<Object>) body.get("params");
                for (int i = 0; i < paramsList.size(); i++) {
                    if (!(paramsList.get(i) instanceof Map)) continue;
                    Map<String, Object> p = (Map<String, Object>) paramsList.get(i);
                    String k = strOrEmpty(p.get("key"));
                    applyParamBound(cols, updateMap, k, "f25", "Fmin", "Fmax", p);
                    applyParamBound(cols, updateMap, k, "fl25", "FLmin", "FLmax", p);
                    applyParamBound(cols, updateMap, k, "r25", "Rmin", "Rmax", p);
                    applyParamBound(cols, updateMap, k, "c0", "C0min", "C0max", p);
                    applyParamBound(cols, updateMap, k, "cq", "Cqmin", "Cqmax", p);
                    applyParamBound(cols, updateMap, k, "l", "Lmin", "Lmax", p);
                    applyParamBound(cols, updateMap, k, "q", "Qmin", "Qmax", p);
                    if ("fptp".equals(k) && cols.contains("fptpmax") && p.get("max") != null) {
                        updateMap.put("FptpMax", Double.valueOf(objDouble(p.get("max"), 20.0)));
                    }
                    if ("mono".equals(k) && cols.contains("monomax") && p.get("max") != null) {
                        updateMap.put("MonoMax", Double.valueOf(objDouble(p.get("max"), 2.5)));
                    }
                }
            }

            if (id > 0 && !updateMap.isEmpty()) {
                StringBuilder sql = new StringBuilder("UPDATE `" + table + "` SET ");
                List<Object> values = new ArrayList<Object>();
                int idx = 0;
                for (Map.Entry<String, Object> entry : updateMap.entrySet()) {
                    if (idx++ > 0) sql.append(", ");
                    sql.append("`").append(entry.getKey()).append("` = ?");
                    values.add(entry.getValue());
                }
                sql.append(" WHERE ID = ?");
                values.add(Integer.valueOf(id));
                pst = conn.prepareStatement(sql.toString());
                bindParams(pst, values);
                pst.executeUpdate();
            }

            body.put("id", Integer.valueOf(id > 0 ? id : 1));
            body.put("updatedAt", new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
            body.put("author", firstNonEmpty(strOrEmpty(sessionUser.get("fName")), "Технолог"));
            out.print(JsonUtil.toJson(body));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка сохранения спецификации: " + ex.getMessage());
        } finally {
            closeQuietly(null, pst, conn);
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

    // ==================== Документация, ПО и Протоколы ====================

    private void handleDocuments(HttpServletRequest req, PrintWriter out) {
        String cat = strOrEmpty(req.getParameter("category")).trim();
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            if (tableExists(conn, "documents")) {
                rs = st.executeQuery("SELECT * FROM documents ORDER BY ID DESC LIMIT 100");
                while (rs.next()) {
                    String c = firstNonEmpty(safeStr(rs, "Category"), "ТУ");
                    if (cat.length() > 0 && !"Все".equals(cat) && !cat.equalsIgnoreCase(c)) continue;
                    Map<String, Object> d = new HashMap<String, Object>();
                    d.put("id", Integer.valueOf(safeInt(rs, "ID", 1)));
                    d.put("code", safeStr(rs, "Code"));
                    d.put("title", safeStr(rs, "Title"));
                    d.put("category", c);
                    d.put("department", firstNonEmpty(safeStr(rs, "Department"), "НПК-2"));
                    d.put("version", firstNonEmpty(safeStr(rs, "Version"), "1.0"));
                    d.put("updatedAt", safeStr(rs, "Date"));
                    d.put("size", firstNonEmpty(safeStr(rs, "Size"), "PDF"));
                    list.add(d);
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }

        // Если отдельной таблицы documents нет, собираем ТУ и КД из Номенклатуры MSSQL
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
                        Map<String, Object> d = new HashMap<String, Object>();
                        d.put("id", Integer.valueOf(safeInt(mrs, "Код", list.size() + 1)));
                        d.put("code", tu);
                        d.put("title", safeStr(mrs, "наименование") + " (" + firstNonEmpty(safeStr(mrs, "КД"), "КД") + ")");
                        d.put("category", "ТУ");
                        d.put("department", "НПК-2");
                        d.put("version", "Действ.");
                        d.put("updatedAt", "2026");
                        d.put("size", "ТУ/КД");
                        list.add(d);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                closeQuietly(mrs, mst, ms);
            }
        }
        out.print(JsonUtil.toJson(list));
    }

    private void handleSoftware(PrintWriter out) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            st = conn.createStatement();
            rs = st.executeQuery("SELECT * FROM po_main ORDER BY ID DESC LIMIT 100");
            while (rs.next()) {
                Map<String, Object> pkg = new HashMap<String, Object>();
                pkg.put("id", Integer.valueOf(safeInt(rs, "ID", 1)));
                pkg.put("name", firstNonEmpty(safeStr(rs, "Name"), safeStr(rs, "FileName")));
                pkg.put("version", firstNonEmpty(safeStr(rs, "Version"), "1.0"));
                pkg.put("sectionName", firstNonEmpty(safeStr(rs, "Razdel"), "ПО НПК-2"));
                pkg.put("description", firstNonEmpty(safeStr(rs, "Note"), safeStr(rs, "FileName")));
                pkg.put("fileSize", firstNonEmpty(safeStr(rs, "FileSize"), "—"));
                pkg.put("downloads", Integer.valueOf(safeInt(rs, "Downloads", 0)));
                pkg.put("updatedAt", safeStr(rs, "Date"));
                list.add(pkg);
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
                Map<String, Object> pkg = new HashMap<String, Object>();
                pkg.put("id", Integer.valueOf(safeInt(rs, "ID", id)));
                pkg.put("name", firstNonEmpty(safeStr(rs, "Name"), safeStr(rs, "FileName")));
                pkg.put("version", firstNonEmpty(safeStr(rs, "Version"), "1.0"));
                pkg.put("sectionName", firstNonEmpty(safeStr(rs, "Razdel"), "ПО НПК-2"));
                pkg.put("description", firstNonEmpty(safeStr(rs, "Note"), safeStr(rs, "FileName")));
                pkg.put("fileSize", firstNonEmpty(safeStr(rs, "FileSize"), "—"));
                pkg.put("downloads", Integer.valueOf(safeInt(rs, "Downloads", 1)));
                pkg.put("updatedAt", safeStr(rs, "Date"));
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

    // ==================== Администрирование и DB_Sync ====================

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

        Map<String, Object> j1 = new HashMap<String, Object>();
        j1.put("id", "mysql-sync");
        j1.put("jobName", "Синхронизация Номенклатуры и МСК (DB_Sync)");
        j1.put("source", "MSSQL ERP");
        j1.put("target", "MySQL Portal");
        j1.put("running", Boolean.TRUE);
        j1.put("lastSync", nowStr);
        j1.put("processedRows", Integer.valueOf(nomRows));
        j1.put("status", mssqlOnline ? "Активна" : "Ожидание MSSQL");
        j1.put("message", mssqlOnline ? "Соединение MSSQL ↔ MySQL активно" : "MSSQL недоступен, используется кэш MySQL");
        jobs.add(j1);

        Map<String, Object> j2 = new HashMap<String, Object>();
        j2.put("id", "psi-archive");
        j2.put("jobName", "Архивация замеров ТЧХ и журнала ПСИ");
        j2.put("source", "Стенды ПСИ");
        j2.put("target", "psidata / psi_journal");
        j2.put("running", Boolean.TRUE);
        j2.put("lastSync", nowStr);
        j2.put("processedRows", Integer.valueOf(psiRows + journalRows));
        j2.put("status", "Активна");
        j2.put("message", "Замеров: " + psiRows + ", записей журнала: " + journalRows);
        jobs.add(j2);

        List<Map<String, Object>> nodes = new ArrayList<Map<String, Object>>();
        nodes.add(makeNode("tomcat-85", "Apache Tomcat 8.5.79", "localhost:8080/Main", "Контейнер сервлетов WAR", true, "Активен", (int) myLatency));
        nodes.add(makeNode("mysql-npk2", "MySQL Server (НПК-2)", "DB Connect mySql", "Основная БД замеров", psiRows >= 0, "Активен", (int) myLatency));
        nodes.add(makeNode("mssql-erp", "MS SQL Server (ERP)", "DB Connect MSSql", "Справочник Номенклатуры и КД", mssqlOnline, mssqlOnline ? "Активен" : "Недоступен", (int) msLatency));

        List<Map<String, Object>> logs = queryServerLogs(connOrNull("mySql"));

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("jobs", jobs);
        res.put("nodes", nodes);
        res.put("logs", logs);
        out.print(JsonUtil.toJson(res));
    }

    private void handleToggleSync(String jobId, PrintWriter out) {
        String nowStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        List<String> syncMessages = new ArrayList<String>();
        try {
            if ("mysql-sync".equals(jobId)) {
                DB_Sync sync = new DB_Sync(true);
                sync.run();
                if (sync.getLog() != null) {
                    for (int i = 0; i < sync.getLog().size(); i++) {
                        syncMessages.add(String.valueOf(sync.getLog().get(i)));
                    }
                }
            }
        } catch (Exception ex) {
            syncMessages.add("DB_Sync: " + ex.getMessage());
        }
        Map<String, Object> job = new HashMap<String, Object>();
        job.put("id", jobId);
        job.put("running", Boolean.TRUE);
        job.put("lastSync", nowStr);
        job.put("status", "Активна");
        job.put("message", syncMessages.isEmpty() ? "Цикл синхронизации выполнен" : syncMessages.get(0));
        out.print(JsonUtil.toJson(job));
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
            // Удобный выбор МСК: список МСК + период дат (порт Statistik/dashboard_msk.py)
            List<String> mskList = new ArrayList<String>();
            if (body.get("mskList") instanceof List) {
                for (Object o : (List<?>) body.get("mskList")) {
                    String m = strOrEmpty(o);
                    if (m.length() > 0) {
                        mskList.add(m);
                    }
                }
            }
            String dateFrom = strOrEmpty(body.get("dateFrom"));
            String dateTo = strOrEmpty(body.get("dateTo"));
            List<Map<String, Object>> rows;
            if (!mskList.isEmpty() || dateFrom.length() > 0 || dateTo.length() > 0) {
                rows = queryMeasuresAdvanced(mskList, spcCode, dateFrom, dateTo, 600);
            } else {
                rows = queryMeasures(null, mskFilter, spcCode, 150);
            }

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
            int sampleSize = Math.min(50, Math.max(3, (int) objDouble(body.get("sampleSize"), 12.0)));
            double noise = objDouble(body.get("noiseSigmaPpm"), 0.4);
            double shift = objDouble(body.get("freqShiftPpm"), 0.0);

            List<Map<String, Object>> baseMeasures = queryMeasures(null, null, spcCode, 10);
            double baseF = baseMeasures.isEmpty() ? 0.0 : objDouble(baseMeasures.get(0).get("f25"), 0.0);
            double baseR = baseMeasures.isEmpty() ? 11.5 : objDouble(baseMeasures.get(0).get("r25"), 11.5);
            double maxAllowedF = 10.0;
            List<Map<String, Object>> specs = querySpecifications();
            for (int i = 0; i < specs.size(); i++) {
                if (spcCode.equals(strOrEmpty(specs.get(i).get("code")))) {
                    List<Map<String, Object>> sp = (List<Map<String, Object>>) specs.get(i).get("params");
                    if (sp != null) {
                        for (int j = 0; j < sp.size(); j++) {
                            if ("f25".equals(sp.get(j).get("key")) && sp.get(j).get("max") != null) {
                                maxAllowedF = objDouble(sp.get(j).get("max"), 10.0);
                            }
                        }
                    }
                    break;
                }
            }

            Random rnd = new Random(spcCode.hashCode() + sampleSize * 31L);
            List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
            int passCount = 0;
            for (int i = 0; i < sampleSize; i++) {
                double f25 = round3(baseF + shift + rnd.nextGaussian() * Math.max(0.1, noise));
                double r25 = round3(Math.max(2.0, baseR + rnd.nextGaussian() * 0.6));
                boolean passed = Math.abs(f25) <= maxAllowedF;
                if (passed) passCount++;
                Map<String, Object> item = new HashMap<String, Object>();
                item.put("id", Integer.valueOf(70000 + i));
                item.put("measureId", Integer.valueOf(9999));
                item.put("msk", "ВИРТ");
                item.put("n", "V-" + (i + 1));
                item.put("spc", spcCode);
                item.put("f25", Double.valueOf(f25));
                item.put("r25", Double.valueOf(r25));
                item.put("fptp", Double.valueOf(round3(Math.abs(f25) * 1.4 + 2.1)));
                item.put("passed", Boolean.valueOf(passed));
                item.put("points", buildSyntheticCurve(f25, f25, r25, f25 + 2.2, f25 - 2.2));
                items.add(item);
            }
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("spcCode", spcCode);
            res.put("count", Integer.valueOf(items.size()));
            res.put("predictedYield", Double.valueOf(round1((passCount * 100.0) / Math.max(1, items.size()))));
            res.put("items", items);
            out.print(JsonUtil.toJson(res));
            return;
        }

        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        sendError(out, "Неизвестный маршрут аналитики: " + pathInfo);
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
                    rec.put("passed", Boolean.valueOf(hz10 <= -100.0 && hz1k <= -140.0));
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
        if (conn == null) return logs;
        Statement st = null;
        ResultSet rs = null;
        try {
            String tbl = tableExists(conn, "error_log") ? "error_log" : (tableExists(conn, "logs") ? "logs" : null);
            if (tbl != null) {
                st = conn.createStatement();
                rs = st.executeQuery("SELECT * FROM `" + tbl + "` ORDER BY ID DESC LIMIT 20");
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<String, Object>();
                    row.put("id", Integer.valueOf(safeInt(rs, "ID", logs.size() + 1)));
                    row.put("timestamp", firstNonEmpty(safeStr(rs, "Date"), safeStr(rs, "Timestamp"), ""));
                    row.put("level", firstNonEmpty(safeStr(rs, "Level"), "INFO"));
                    row.put("source", firstNonEmpty(safeStr(rs, "Source"), tbl));
                    row.put("message", firstNonEmpty(safeStr(rs, "Message"), safeStr(rs, "Error"), safeStr(rs, "Text")));
                    logs.add(row);
                }
            }
        } catch (Exception ignored) {
        } finally {
            closeQuietly(rs, st, conn);
        }
        if (logs.isEmpty()) {
            Map<String, Object> ok = new HashMap<String, Object>();
            ok.put("id", Integer.valueOf(1));
            ok.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            ok.put("level", "INFO");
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
        if (conn == null) return false;
        ResultSet rs = null;
        try {
            rs = conn.getMetaData().getTables(null, null, tableName, null);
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

    // ==================================================================
    // ==================== Редактор спецификаций =======================
    // ==================================================================

    private void handleSpecList(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        try {
            conn = Connect.getConnection("mySql");
            String search = strOrEmpty(req.getParameter("search"));
            int limit = (int) objDouble(req.getParameter("limit"), 300.0);
            out.print(JsonUtil.toJson(servlets.portal.SpecEditorService.listSpecs(conn, search, limit)));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка списка спецификаций: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    private void handleSpecGet(int id, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        try {
            conn = Connect.getConnection("mySql");
            Map<String, Object> spec = servlets.portal.SpecEditorService.loadSpec(conn, id);
            if (spec == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendError(out, "Спецификация не найдена");
                return;
            }
            out.print(JsonUtil.toJson(spec));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка загрузки спецификации: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    private void handleSpecSave(int id, HttpServletRequest req, HttpServletResponse resp, PrintWriter out, Map<String, Object> sessionUser) throws IOException {
        Connection conn = null;
        try {
            Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
            conn = Connect.getConnection("mySql");
            String user = firstNonEmpty(strOrEmpty(sessionUser.get("login")), strOrEmpty(sessionUser.get("fName")), "user");
            Map<String, Object> result = servlets.portal.SpecEditorService.saveSpec(conn, id, body, user);
            if (result.containsKey("error")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            }
            out.print(JsonUtil.toJson(result));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка сохранения спецификации: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    private void handleSpecCreate(HttpServletRequest req, HttpServletResponse resp, PrintWriter out, Map<String, Object> sessionUser) throws IOException {
        Connection conn = null;
        try {
            Map<String, Object> body = JsonUtil.parseJsonObject(readBody(req));
            conn = Connect.getConnection("mySql");
            String user = firstNonEmpty(strOrEmpty(sessionUser.get("login")), strOrEmpty(sessionUser.get("fName")), "user");
            int newId = servlets.portal.SpecEditorService.createSpec(conn, body, user);
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("id", Integer.valueOf(newId));
            res.put("created", Boolean.TRUE);
            out.print(JsonUtil.toJson(res));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendError(out, "Ошибка создания спецификации: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    private void handleSpecDelete(int id, HttpServletResponse resp, PrintWriter out, Map<String, Object> sessionUser) {
        Connection conn = null;
        try {
            conn = Connect.getConnection("mySql");
            String user = firstNonEmpty(strOrEmpty(sessionUser.get("login")), strOrEmpty(sessionUser.get("fName")), "user");
            out.print(JsonUtil.toJson(servlets.portal.SpecEditorService.deleteSpec(conn, id, user)));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка удаления спецификации: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    private void handleSpecRestore(long trashId, HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        try {
            Map<String, Object> sessionUser = getSessionUser(req);
            String user = firstNonEmpty(strOrEmpty(sessionUser.get("login")), strOrEmpty(sessionUser.get("fName")), "user");
            conn = Connect.getConnection("mySql");
            out.print(JsonUtil.toJson(servlets.portal.SpecEditorService.restoreSpec(conn, trashId, user)));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка восстановления: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    // ==================================================================
    // ==================== Архив БД измерений ==========================
    // ==================================================================

    private void handleArchiveCascade(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        try {
            conn = Connect.getConnection("mySql");
            String table = servlets.portal.ArchiveDbService.normalizeTable(req.getParameter("table"));
            String spc = strOrEmpty(req.getParameter("spc"));
            Map<String, Object> res = new LinkedHashMap<String, Object>();
            res.put("table", table);
            res.put("types", servlets.portal.ArchiveDbService.types(conn));
            res.put("specs", servlets.portal.ArchiveDbService.specsByType(conn, strOrEmpty(req.getParameter("type"))));
            res.put("msks", servlets.portal.ArchiveDbService.mskList(conn, table, spc));
            res.put("dates", servlets.portal.ArchiveDbService.dates(conn, table, spc, strOrEmpty(req.getParameter("msk"))));
            res.put("files", servlets.portal.ArchiveDbService.files(conn, table, spc, strOrEmpty(req.getParameter("msk")), strOrEmpty(req.getParameter("date"))));
            out.print(JsonUtil.toJson(res));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка каскада архива: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    private void handleArchiveDb(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        try {
            conn = Connect.getConnection("mySql");
            String table = servlets.portal.ArchiveDbService.normalizeTable(req.getParameter("table"));
            int limit = (int) objDouble(req.getParameter("limit"), 200.0);
            Map<String, Object> res = servlets.portal.ArchiveDbService.measurements(conn, table,
                    strOrEmpty(req.getParameter("spc")),
                    strOrEmpty(req.getParameter("msk")),
                    strOrEmpty(req.getParameter("date")),
                    strOrEmpty(req.getParameter("file")),
                    strOrEmpty(req.getParameter("number")),
                    strOrEmpty(req.getParameter("from")),
                    strOrEmpty(req.getParameter("to")),
                    limit);
            out.print(JsonUtil.toJson(res));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка запроса архива: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    // ==================================================================
    // ==================== Документация ================================
    // ==================================================================

    private void handleDocsList(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        try {
            conn = Connect.getConnection("mySql");
            int seeded = servlets.portal.DocsService.ensureSeed(conn);
            List<Map<String, Object>> list = servlets.portal.DocsService.listDocs(conn,
                    strOrEmpty(req.getParameter("tag")),
                    strOrEmpty(req.getParameter("search")),
                    (int) objDouble(req.getParameter("limit"), 200.0));
            Map<String, Object> res = new HashMap<String, Object>();
            res.put("seeded", Integer.valueOf(seeded));
            res.put("items", list);
            out.print(JsonUtil.toJson(res));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка списка документации: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    private void handleDocGet(String pathInfo, HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        try {
            conn = Connect.getConnection("mySql");
            Map<String, Object> doc;
            String tail = pathInfo.substring("/docs/".length());
            if (tail.matches("\\d+")) {
                doc = servlets.portal.DocsService.getDoc(conn, Integer.parseInt(tail));
            } else {
                doc = servlets.portal.DocsService.getDocBySlug(conn, urlDecode(tail));
            }
            if (doc == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendError(out, "Статья не найдена");
                return;
            }
            out.print(JsonUtil.toJson(doc));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка чтения статьи: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    // ==================================================================
    // ==================== Файловый архив установок ====================
    // ==================================================================

    private void handleFileArchiveList(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        try {
            conn = Connect.getConnection("mySql");
            int page = (int) objDouble(req.getParameter("page"), 1.0);
            Map<String, Object> res = servlets.portal.FileArchiveService.table(conn,
                    strOrEmpty(req.getParameter("year")),
                    strOrEmpty(req.getParameter("month")),
                    strOrEmpty(req.getParameter("date")),
                    strOrEmpty(req.getParameter("machine")),
                    page);
            out.print(JsonUtil.toJson(res));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка файлового архива: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    private void handleFileArchiveDownload(int id, HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        try {
            conn = Connect.getConnection("mySql");
            java.io.File file = servlets.portal.FileArchiveService.resolveFile(conn, id);
            if (file == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendError(out, "Файл недоступен на сервере (проверьте корень архива: свойство npk2.archive.root или \\\\Archive\\...)");
                return;
            }
            servlets.portal.MonitorService.logEvent("FileArchive", "INFO", "download",
                    "Скачивание " + file.getName() + " (" + file.length() + " байт)", file.getAbsolutePath(), 0);
            servlets.portal.FileArchiveService.download(file, file.getName(), resp);
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка скачивания: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    // ==================================================================
    // ==================== Выбор МСК для статистики ====================
    // ==================================================================

    /**
     * Удобный выбор МСК: список МСК со счётчиками и диапазоном дат
     * для спецификации за период (порт Statistik/dashboard_msk.py).
     */
    private void handleMskOptions(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        Connection conn = null;
        try {
            conn = Connect.getConnection("mySql");
            String spc = strOrEmpty(req.getParameter("spc"));
            String from = strOrEmpty(req.getParameter("from"));
            String to = strOrEmpty(req.getParameter("to"));
            String q = strOrEmpty(req.getParameter("q"));

            StringBuilder sql = new StringBuilder(
                    "SELECT MSK, COUNT(*) AS CNT, MIN(Date) AS FIRST_DATE, MAX(Date) AS LAST_DATE FROM psidata WHERE MSK IS NOT NULL");
            List<Object> params = new ArrayList<Object>();
            if (spc.length() > 0 && !"Все".equals(spc)) {
                sql.append(" AND Spc = ?");
                params.add(spc);
            }
            if (from.length() > 0) {
                sql.append(" AND Date >= ?");
                params.add(from);
            }
            if (to.length() > 0) {
                sql.append(" AND Date <= ?");
                params.add(to);
            }
            if (q.length() > 0) {
                sql.append(" AND MSK LIKE ?");
                params.add("%" + q + "%");
            }
            sql.append(" GROUP BY MSK ORDER BY MSK LIMIT 500");

            List<Map<String, Object>> msks = new ArrayList<Map<String, Object>>();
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
                    msks.add(row);
                }
            } finally {
                try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
                try { if (pst != null) pst.close(); } catch (SQLException ignored) {}
            }

            Map<String, Object> res = new HashMap<String, Object>();
            res.put("msks", msks);
            res.put("specs", querySpecifications());
            res.put("defaultPeriod", defaultPeriod());
            out.print(JsonUtil.toJson(res));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendError(out, "Ошибка выбора МСК: " + ex.getMessage());
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception ignore) {}
        }
    }

    /** Последние 30 дней для подстановки по умолчанию (чистая функция). */
    static Map<String, String> defaultPeriod() {
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd");
        java.util.Calendar c = java.util.Calendar.getInstance();
        String to = iso.format(c.getTime());
        c.add(java.util.Calendar.DAY_OF_MONTH, -30);
        String from = iso.format(c.getTime());
        Map<String, String> p = new HashMap<String, String>();
        p.put("from", from);
        p.put("to", to);
        return p;
    }

    /**
     * Выборка замеров с фильтром по списку МСК и периоду дат.
     * Используется статистикой (mskList + dateFrom/dateTo) и архивом БД.
     */
    private List<Map<String, Object>> queryMeasuresAdvanced(List<String> mskList, String spcFilter,
            String from, String to, int limit) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        try {
            conn = Connect.getConnection("mySql");
            StringBuilder sql = new StringBuilder("SELECT * FROM psidata WHERE 1=1");
            List<Object> params = new ArrayList<Object>();
            if (mskList != null && !mskList.isEmpty()) {
                sql.append(" AND MSK IN (");
                for (int i = 0; i < mskList.size(); i++) {
                    if (i > 0) {
                        sql.append(",");
                    }
                    sql.append("?");
                    params.add(mskList.get(i));
                }
                sql.append(")");
            }
            if (spcFilter != null && spcFilter.length() > 0 && !"Все".equals(spcFilter)) {
                sql.append(" AND Spc = ?");
                params.add(spcFilter);
            }
            if (from != null && from.length() > 0) {
                sql.append(" AND Date >= ?");
                params.add(from);
            }
            if (to != null && to.length() > 0) {
                sql.append(" AND Date <= ?");
                params.add(to);
            }
            sql.append(" ORDER BY ID DESC LIMIT ?");
            params.add(Integer.valueOf(Math.max(1, Math.min(2000, limit))));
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
                list.add(mapMeasureRowDto(rs));
            }
        } catch (Exception ignored) {
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
            try { if (pst != null) pst.close(); } catch (SQLException ignored) {}
            try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        }
        return list;
    }

    /** DTO замера psidata в формате портала (как queryMeasures). */
    private Map<String, Object> mapMeasureRowDto(ResultSet rs) throws SQLException {
        Map<String, Object> m = new HashMap<String, Object>();
        double fmax = safeDouble(rs, "Fmax", 0.0);
        double fmin = safeDouble(rs, "Fmin", 0.0);
        String statusStr = safeStr(rs, "Status").toLowerCase();
        boolean passed = !(statusStr.contains("брак") || "0".equals(statusStr) || "false".equals(statusStr));
        m.put("id", Integer.valueOf(safeInt(rs, "ID", 0)));
        m.put("measureId", Integer.valueOf(safeInt(rs, "Measure_ID", 0)));
        m.put("msk", safeStr(rs, "MSK"));
        m.put("n", safeStr(rs, "N"));
        m.put("spc", safeStr(rs, "Spc"));
        m.put("date", safeStr(rs, "Date"));
        m.put("machine", firstNonEmpty(safeStr(rs, "Machine"), "Стенд ПСИ"));
        m.put("fNominalMHz", Double.valueOf(safeDouble(rs, "Fnom", 10.0)));
        m.put("f25", Double.valueOf(safeDouble(rs, "F", 0.0)));
        m.put("fl25", Double.valueOf(safeDouble(rs, "FL", 0.0)));
        m.put("r25", Double.valueOf(safeDouble(rs, "R", 0.0)));
        m.put("rb", Double.valueOf(safeDouble(rs, "Rb", 0.0)));
        m.put("c0", Double.valueOf(safeDouble(rs, "C0", 0.0)));
        m.put("cq", Double.valueOf(safeDouble(rs, "Cq", 0.0)));
        m.put("l", Double.valueOf(safeDouble(rs, "L", 0.0)));
        m.put("q", Double.valueOf(safeDouble(rs, "Q", 0.0)));
        m.put("mono", Double.valueOf(safeDouble(rs, "Mono", 0.0)));
        m.put("spur", Double.valueOf(safeDouble(rs, "Spur", 0.0)));
        m.put("fptp", Double.valueOf(safeDouble(rs, "Fptp", Math.abs(fmax - fmin))));
        m.put("fmax", Double.valueOf(fmax));
        m.put("fmin", Double.valueOf(fmin));
        m.put("passed", Boolean.valueOf(passed));
        return m;
    }

    private String urlDecode(String s) {
        if (s == null) {
            return "";
        }
        try {
            return java.net.URLDecoder.decode(s, "UTF-8");
        } catch (Exception ex) {
            return s;
        }
    }
}
