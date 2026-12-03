/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Options;

import Admin.DB.Connect.Connect;
import Admin.DB.Read.GetElementsArray;
import Admin.Servers.Servers;
import Utils.Utility;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.LogError;

/**
 * Конфигурация серверов БД и системных директорий портала НПК-2.
 * Поддерживает динамическую перезагрузку на лету из служебной БД MySQL control.
 * @author User
 */
public class NPK2ServerConstants {
   public static final String FTP_PATH = "/FTPROOT";

   // Основной MySQL сервер
   public static final HashMap<String, String> MYSQL_Main_Server = new HashMap<String, String>();
   static {
       MYSQL_Main_Server.put("IP", "MES1");
       MYSQL_Main_Server.put("DB", "coordinator");
       MYSQL_Main_Server.put("Login", "xampp");
       MYSQL_Main_Server.put("Password", "43FPa!29S8HQeAW");
       MYSQL_Main_Server.put("Port", "3306");
       MYSQL_Main_Server.put("Driver", "MariaDB");
   }

   // Контрольный MySQL сервер (control)
   public static final HashMap<String, String> MYSQL_Control_Server = new HashMap<String, String>();
   static {
       MYSQL_Control_Server.put("IP", "MES1");
       MYSQL_Control_Server.put("DB", "control");
       MYSQL_Control_Server.put("Login", "xampp");
       MYSQL_Control_Server.put("Password", "43FPa!29S8HQeAW");
       MYSQL_Control_Server.put("Port", "3306");
       MYSQL_Control_Server.put("Driver", "MariaDB");
   }

   // Сервер MSSQL
   public static final HashMap<String, String> MSSQL_Server = new HashMap<String, String>();
   static {
       MSSQL_Server.put("IP", "SQL4\\SQLAPPS");
       MSSQL_Server.put("DB", "RqSql");
       MSSQL_Server.put("Login", "msql");
       MSSQL_Server.put("Password", "MkndKfEquAqDexj");
       MSSQL_Server.put("Port", "1433");
       MSSQL_Server.put("Driver", "MSSql");
   }

   public static final String USER_DEFAULT_ACCESS_LEVEL = "8";
   public static volatile boolean LOG_ERRORS_DB = true;
   public static volatile boolean LOG_ERRORS_MAIL = true;
   public static volatile String MAIL_SERVER_IP = "172.16.20.20";
   public static final String EMAIL = "Application.Server@npk2.morion";

   public static volatile String MarkerM10exe = "C:\\SinMark\\MARKER.exe";
   public static volatile String MarkerM10temp = "C:\\\\temp\\\\";
   public static volatile String MarkerLNCSexe = "C:\\marker\\marker.exe";
   public static volatile String MarkerLNCStemp = "C://marker//files//";

   public static final String[] W2200Tables = {"Configuration", "Crystal Measurements", "General Storage", "Run Information", "Setup File Headers", "Setup Measurements", "Temperature Table"};
   public static final String[] TTS100Tables = {"ProductionTest", "MeasResults"};
   public static final String[] mySQL_Separator = {"`", "`"};
   public static final String[] MSSQL_Separator = {"[", "]"};
   public static final String[] ControlServerTablesList = {"bd_sync_tables", "db_mssql_sync_log", "db_sync_log", "slave_servers_list", "synctablesrq", "test"};

   private static ArrayList BlockTables;
   private static HashMap SERVER_DIRECTORY;
   private static volatile boolean controlLoaded = false;
   private static volatile String hotReloadAt = "";

   private static final Map<String, String> FOLDER_PATHS = new ConcurrentHashMap<String, String>();
   static {
       FOLDER_PATHS.put("WEB_FILES_ARCHIVE", "/srv/npk2/archive");
       FOLDER_PATHS.put("Software_Dir", "C:/BitNamiJBossStack/jboss/welcome-content/Software");
       FOLDER_PATHS.put("Docs_Dir", "/srv/npk2/docs");
       FOLDER_PATHS.put("Sync_Directory", "/srv/npk2/sync_cache");
       FOLDER_PATHS.put("MarkerM10temp", MarkerM10temp);
       FOLDER_PATHS.put("MarkerM10exe", MarkerM10exe);
       FOLDER_PATHS.put("MarkerLNCStemp", MarkerLNCStemp);
       FOLDER_PATHS.put("MarkerLNCSexe", MarkerLNCSexe);
   }

   /**
    * Возвращает рабочие директории сервера
    */
   public static synchronized HashMap get_SERVER_DIRECTORY() {
       if (SERVER_DIRECTORY != null && !SERVER_DIRECTORY.isEmpty()) {
           return SERVER_DIRECTORY;
       }
       Servers ser = new Servers();
       HashMap loaded = ser.getSyncDirectory();
       if (loaded == null) {
           loaded = new HashMap();
       }
       if (!loaded.containsKey("WEB_FILES_ARCHIVE")) {
           loaded.put("WEB_FILES_ARCHIVE", getArchiveDirectory());
       }
       if (!loaded.containsKey("SYNC_FILES_ACHIVE_DIRECTORY")) {
           loaded.put("SYNC_FILES_ACHIVE_DIRECTORY", getSyncDirectoryPath());
       }
       SERVER_DIRECTORY = loaded;
       return SERVER_DIRECTORY;
   }

   public static synchronized void set_SERVER_DIRECTORY() {
       SERVER_DIRECTORY = null;
       get_SERVER_DIRECTORY();
   }

   public static String getFolderPath(String key, String fallback) {
       if (!controlLoaded) {
           reloadConfigFromControl();
       }
       String v = FOLDER_PATHS.get(key);
       return (v != null && v.trim().length() > 0) ? v.trim() : fallback;
   }

   public static String getArchiveDirectory() {
       return getFolderPath("WEB_FILES_ARCHIVE", "/srv/npk2/archive");
   }

   public static String getSoftwareDirectory() {
       return getFolderPath("Software_Dir", "C:/BitNamiJBossStack/jboss/welcome-content/Software");
   }

   public static String getDocsDirectory() {
       return getFolderPath("Docs_Dir", "/srv/npk2/docs");
   }

   public static String getSyncDirectoryPath() {
       return getFolderPath("Sync_Directory", "/srv/npk2/sync_cache");
   }

   public static String getHotReloadTimestamp() {
       return hotReloadAt;
   }

   public static Map<String, String> getFolderPathsSnapshot() {
       if (!controlLoaded) {
           reloadConfigFromControl();
       }
       return new HashMap<String, String>(FOLDER_PATHS);
   }

   /**
    * Горячая перезагрузка путей к папкам и подключений к БД из служебной БД control.
    */
   public static synchronized void reloadConfigFromControl() {
       controlLoaded = true;
       Connection ctrl = null;
       Statement st = null;
       ResultSet rs = null;
       try {
           ctrl = Connect.getConnection("mySql", MYSQL_Control_Server);
           if (ctrl == null) {
               return;
           }
           ensurePortalPathsTable(ctrl);

           st = ctrl.createStatement();
           rs = st.executeQuery("SELECT path_key, path_value FROM portal_paths");
           while (rs.next()) {
               String k = rs.getString("path_key");
               String v = rs.getString("path_value");
               if (k != null && v != null && v.trim().length() > 0) {
                   FOLDER_PATHS.put(k.trim(), v.trim());
               }
           }
           rs.close();
           rs = null;

           // Синхронизируем с servers_options (если заданы пути)
           try {
               rs = st.executeQuery("SELECT * FROM servers_options LIMIT 1");
               if (rs.next()) {
                   putIfColNotEmpty(rs, "WEB_FILES_ARCHIVE", "WEB_FILES_ARCHIVE");
                   putIfColNotEmpty(rs, "SYNC_FILES_ACHIVE_DIRECTORY", "Sync_Directory");
                   putIfColNotEmpty(rs, "Software_Dir", "Software_Dir");
                   putIfColNotEmpty(rs, "Docs_Dir", "Docs_Dir");
               }
               rs.close();
               rs = null;
           } catch (SQLException ignored) {
           }

           // Обновляем параметры активных серверов БД на лету из ServerList
           try {
               rs = st.executeQuery("SELECT * FROM ServerList WHERE Online = '1'");
               while (rs.next()) {
                   String role = safeRs(rs, "Role");
                   String type = safeRs(rs, "Type");
                   String ip = safeRs(rs, "IP");
                   String port = safeRs(rs, "Port");
                   String login = safeRs(rs, "Login");
                   String pass = safeRs(rs, "Password");
                   String driver = safeRs(rs, "Driver");
                   String dbName = safeRs(rs, "DB");
                   if ("Master".equalsIgnoreCase(role) && !"MSSql".equalsIgnoreCase(type)) {
                       synchronized (MYSQL_Main_Server) {
                           if (ip.length() > 0) MYSQL_Main_Server.put("IP", ip);
                           if (port.length() > 0) MYSQL_Main_Server.put("Port", port);
                           if (login.length() > 0) MYSQL_Main_Server.put("Login", login);
                           if (pass.length() > 0) MYSQL_Main_Server.put("Password", pass);
                           if (driver.length() > 0) MYSQL_Main_Server.put("Driver", driver);
                           if (dbName.length() > 0) MYSQL_Main_Server.put("DB", dbName);
                       }
                   } else if ("Control".equalsIgnoreCase(role)) {
                       synchronized (MYSQL_Control_Server) {
                           if (ip.length() > 0) MYSQL_Control_Server.put("IP", ip);
                           if (port.length() > 0) MYSQL_Control_Server.put("Port", port);
                           if (login.length() > 0) MYSQL_Control_Server.put("Login", login);
                           if (pass.length() > 0) MYSQL_Control_Server.put("Password", pass);
                           if (driver.length() > 0) MYSQL_Control_Server.put("Driver", driver);
                       }
                   } else if ("MSSql".equalsIgnoreCase(role) || "MSSql".equalsIgnoreCase(type)) {
                       synchronized (MSSQL_Server) {
                           if (ip.length() > 0) MSSQL_Server.put("IP", ip);
                           if (port.length() > 0) MSSQL_Server.put("Port", port);
                           if (login.length() > 0) MSSQL_Server.put("Login", login);
                           if (pass.length() > 0) MSSQL_Server.put("Password", pass);
                           if (dbName.length() > 0) MSSQL_Server.put("DB", dbName);
                       }
                   }
               }
           } catch (SQLException ignored) {
           }

           if (FOLDER_PATHS.containsKey("MarkerM10exe")) MarkerM10exe = FOLDER_PATHS.get("MarkerM10exe");
           if (FOLDER_PATHS.containsKey("MarkerM10temp")) MarkerM10temp = FOLDER_PATHS.get("MarkerM10temp");
           if (FOLDER_PATHS.containsKey("MarkerLNCSexe")) MarkerLNCSexe = FOLDER_PATHS.get("MarkerLNCSexe");
           if (FOLDER_PATHS.containsKey("MarkerLNCStemp")) MarkerLNCStemp = FOLDER_PATHS.get("MarkerLNCStemp");

           if (SERVER_DIRECTORY == null) {
               SERVER_DIRECTORY = new HashMap();
           }
           SERVER_DIRECTORY.put("WEB_FILES_ARCHIVE", getArchiveDirectory());
           SERVER_DIRECTORY.put("SYNC_FILES_ACHIVE_DIRECTORY", getSyncDirectoryPath());
           hotReloadAt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
       } catch (Exception ignored) {
       } finally {
           try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
           try { if (st != null) st.close(); } catch (SQLException ignored) {}
           try { if (ctrl != null) ctrl.close(); } catch (SQLException ignored) {}
       }
   }

   public static void ensurePortalPathsTable(Connection ctrl) throws SQLException {
       Statement st = null;
       try {
           st = ctrl.createStatement();
           st.executeUpdate(
               "CREATE TABLE IF NOT EXISTS portal_paths ("
               + "id VARCHAR(64) PRIMARY KEY, "
               + "path_key VARCHAR(64) NOT NULL, "
               + "label VARCHAR(255), "
               + "path_value VARCHAR(512) NOT NULL, "
               + "category VARCHAR(64), "
               + "description VARCHAR(512), "
               + "updated_at VARCHAR(32)"
               + ")"
           );
       } finally {
           if (st != null) st.close();
       }
   }

   private static void putIfColNotEmpty(ResultSet rs, String col, String targetKey) {
       String val = safeRs(rs, col);
       if (val.length() > 0) {
           FOLDER_PATHS.put(targetKey, val);
       }
   }

   private static String safeRs(ResultSet rs, String col) {
       try {
           String v = rs.getString(col);
           return v != null ? v.trim() : "";
       } catch (SQLException ignored) {
           return "";
       }
   }

   protected static void ErrorSend(String Mes) {
       LogError log = new LogError();
       log.ErrorLog(Mes);
       log.ErrorMail(Mes);
   }

   /**
    * Получает список паттернов для блокировки синхронизируемых таблиц
    */
   public static ArrayList getBlokTables() {
       if (BlockTables == null) {
           BlockTables = new ArrayList();
           if (BlockTables.isEmpty()) {
               GetElementsArray t = new GetElementsArray("mySql", "sql_block_tables");
               try {
                   ArrayList result_temp = t.GetArray(null, null, 0, 0);
                   BlockTables = Utility.Table_To_ArrayList(result_temp, "Name");
               } catch (SQLException ex) {
                   Logger.getLogger(NPK2ServerConstants.class.getName()).log(Level.SEVERE, null, ex);
               }
           }
       }
       return BlockTables;
   }
}
