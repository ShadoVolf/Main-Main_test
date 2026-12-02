/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

import Admin.DB.Connect.Connect;
import Admin.DB.Write.SaveIntoBase;
import Admin.Servers.ServerDate;
import Admin.Servers.Servers;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.Options.NPK2ServerConstants;


/**
 *
 * @author dima
 */
public class Loging {
    public  boolean Log(HashMap temp){
       boolean t= false;
       String sql="insert into "+temp.get("LogType").toString()+" (`Type`,`Program_ID`,`Message`,`Date`,`IP`) values ('";
       sql=sql+temp.get("Type").toString()+"','";
       sql=sql+temp.get("ID").toString()+"','";
       sql=sql+temp.get("Message").toString()+"','";
       sql=sql+temp.get("Date").toString()+"','";
       sql=sql+temp.get("IP").toString()+"')";
        try {
            Connection base = Connect.getConnection("mySql");
            Statement st=base.createStatement();
            st.executeUpdate(sql);
            st.close();
            t=true;
        } catch (SQLException ex) {
           String Mes1="Ошибка записи Лога  в БД Logging/Log";
           LogError log = new LogError();
           log.ErrorMail(Mes1);
           t=false;
        }
      return t; 
   }
   
   public  boolean LogMail(HashMap temp){
        boolean t= false;
            String addres = null;
            if (temp.get("LogType").toString().equals("ErrorLog")){
               addres="root@npk2.morion"; 
            }
            else if (temp.get("LogType").toString().equals("Sync_LOG")){
                addres="Measure@npk2.morion"; 
            }
            else {
                addres="dima@npk2.morion";
            }
       String subj= temp.get("Type").toString()+" #"+temp.get("ID").toString()+" IP "+temp.get("IP").toString()+"DATE "+temp.get("Date").toString();
       Mail mm = new Mail();
       t=mm.sendText(NPK2ServerConstants.MAIL_SERVER_IP, addres, temp.get("FROM").toString(),subj, temp.get("Message").toString());
   
       return t;
    }
   /**
    * Записывает лог синхронизации таблиц MSSQL
    * @param MainServer - основной сервер
    * @param ControlServer - контрольный сервер
    * @param mes - Сообщение
    * @param Detail -  детальный лог
    */
   public static void MS_DB_LOG(HashMap MainServer, HashMap ControlServer, String mes, String Detail){
       LOG_ALL(MainServer,ControlServer,mes,Detail,"db_mssql_sync_log");
   
   }
  /**
   * Записывает лог синхронизации таблиц mysql
   * @param MainServer -  Основной сервер
   * @param ControlServer - контрольный сервер
   * @param mes -  сообщение
   * @param Detail  - детальный лог
   */ 
   public static void DB_LOG(HashMap MainServer, HashMap ControlServer, String mes, String Detail){
       LOG_ALL(MainServer,ControlServer,mes,Detail,"db_sync_log");
        
   }
   
   private static void LOG_ALL(HashMap MainServer, HashMap ControlServer, String mes, String Detail, String Table){
        try {
            SaveIntoBase st = new SaveIntoBase("mySql",Table, ControlServer);
            HashMap Data = new HashMap();
            Data.put("Main_IP", MainServer.get("IP").toString());
            Data.put("Control_IP", ControlServer.get("IP").toString());
            Data.put("time", ServerDate.getDB_STR());
            Data.put("log", mes);
            Data.put("Detail", Detail);
            Servers sr= new Servers();
            Data.put("Aplication_ID", sr.getServerID());
            
            st.insert(Data);
        } catch (SQLException ex) {
            Logger.getLogger(Loging.class.getName()).log(Level.SEVERE, null, ex);
        }
   }
}
