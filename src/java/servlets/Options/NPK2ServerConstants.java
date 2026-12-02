/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Options;

import Admin.DB.Read.GetElementsArray;
import Admin.Servers.Servers;
import Utils.Utility;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.LogError;


/**
 *
 * @author User
 */
public class NPK2ServerConstants {
   public static final  String FTP_PATH="/FTPROOT";  
   //Основной mysql сервер
 
   public static final HashMap  <String, String> MYSQL_Main_Server= new HashMap<>();  
   static {
       //MYSQL_Main_Server.put("IP", "172.16.20.30");
       MYSQL_Main_Server.put("IP", "MES1");
       MYSQL_Main_Server.put("DB", "coordinator");
       //MYSQL_Main_Server.put("Login", "root");
       MYSQL_Main_Server.put("Login", "xampp");
       //MYSQL_Main_Server.put("Password", "arcanum");
       MYSQL_Main_Server.put("Password", "43FPa!29S8HQeAW");
       MYSQL_Main_Server.put("Port", "3306");
       //MYSQL_Main_Server.put("Driver", "mySql");
       MYSQL_Main_Server.put("Driver", "MariaDB");
   }
     
   //Контрольный mySQL сервер  
   public static final HashMap  <String, String> MYSQL_Control_Server= new HashMap<>();  
   static {
       MYSQL_Control_Server.put("IP", "MES1");
       MYSQL_Control_Server.put("DB", "control");
       MYSQL_Control_Server.put("Login", "xampp");
       MYSQL_Control_Server.put("Password", "43FPa!29S8HQeAW");
       MYSQL_Control_Server.put("Port", "3306");
       MYSQL_Control_Server.put("Driver", "MariaDB");
   }
   // Сервер MSSQL

    public static final HashMap  <String, String> MSSQL_Server= new HashMap<>();  
   static {
       MSSQL_Server.put("IP", "SQL4\\SQLAPPS");
       MSSQL_Server.put("DB", "RqSql");
       MSSQL_Server.put("Login", "msql");
       MSSQL_Server.put("Password", "MkndKfEquAqDexj");
       MSSQL_Server.put("Port", "1433");
       
   }
   
   
   public static final  String USER_DEFAULT_ACCESS_LEVEL="8"; 
   public static boolean LOG_ERRORS_DB=true;
   public static boolean LOG_ERRORS_MAIL=true;
   public static String MAIL_SERVER_IP="172.16.20.20";
   public static final String EMAIL="Application.Server@npk2.morion";
   public static final String MarkerM10exe ="C:\\SinMark\\MARKER.exe";
   public static final String MarkerM10temp ="C:\\\\temp\\\\";

  public static final String MarkerLNCSexe ="C:\\marker\\marker.exe";
   

   public static final String MarkerLNCStemp ="\"C://marker//files//";

   public static final String[] W2200Tables=  {"Configuration","Crystal Measurements","General Storage","Run Information","Setup File Headers","Setup Measurements","Temperature Table"};
   public static final String[] TTS100Tables={"ProductionTest","MeasResults"};
   //Разделитель БД
   public static final String[] mySQL_Separator={"`","`"};
   public static final String[] MSSQL_Separator={"[","]"};
   
   public static final String[] ControlServerTablesList={"bd_sync_tables","db_mssql_sync_log","db_sync_log","slave_servers_list","synctablesrq","test"};
   
   private static  ArrayList BlockTables;
   private static HashMap SERVER_DIRECTORY;
  /**
   * Возвращает рабочии директории сервера
   * @return 
   */ 
   public static HashMap get_SERVER_DIRECTORY(){
       if (SERVER_DIRECTORY != null){
            return SERVER_DIRECTORY;
       }
       else {
           Servers ser =  new Servers();
           SERVER_DIRECTORY = ser.getSyncDirectory();
           return SERVER_DIRECTORY;
       }
       
   }
   public static void set_SERVER_DIRECTORY(){
      Servers ser =  new Servers();
      SERVER_DIRECTORY = ser.getSyncDirectory(); 
   }
    protected static void ErrorSend(String Mes){
          LogError log = new LogError();
           log.ErrorLog(Mes);
           log.ErrorMail(Mes);
     }
    /**
     * Получает список паттернов для блокировки синхронизируемых таблиц
     * @return 
     */
    public static ArrayList getBlokTables(){
        if (BlockTables==null){
            BlockTables =  new ArrayList();
            if (BlockTables.isEmpty()){
                GetElementsArray t = new GetElementsArray("mySql","sql_block_tables");
                    try {
                         ArrayList result_temp= t.GetArray(null, null, 0, 0);
                         BlockTables =  Utility.Table_To_ArrayList(result_temp, "Name");
                         } catch (SQLException ex) {
                             Logger.getLogger(NPK2ServerConstants.class.getName()).log(Level.SEVERE, null, ex);
                        }
            }
        }
        
        return BlockTables;
    }
}
