/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Sync;

import Admin.DB.BDService;
import Admin.Servers.Servers;
import Utils.SplitString;
import Utils.Table;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.Options.NPK2ServerConstants;
import servlets.service.Loging;

/**
 *
 * @author dima
 */
public class DB_Sync implements Runnable{
    private ArrayList log;
    private final boolean RunSync;
    private HashMap ServersData;
    private ArrayList TablesData;
    private ArrayList SlaveServersOptions;
  public DB_Sync(boolean runSync){
      RunSync=runSync;
      
  }  
/**
 * Проверка времени чтения и записи на сервер
 * @param Name - Название сервера
 * @param server  - Сервер в формате HashMap c данными сервера обязательные поля (IP, Port, Role, Login, Password)
 * @return - Данные проверки сервера
 */
    private HashMap test_server(String Name, HashMap server){
       HashMap result= new HashMap();
       result.put("Server", server);
        log_text("Запущена проверка сервера "+Name);
       log_text(server.get("IP").toString()+"   PORT "+server.get("Port").toString());
    //Проверка наличия тестовой таблицы)   
        try {  
            if (new BDService("mySql").CreateTableIfNotExist("test", server)){
             log_text("Создана таблица test ");  
            }
        } catch (SQLException ex) {
            log_text(ex.toString());
            Logger.getLogger(DB_Sync.class.getName()).log(Level.SEVERE, null, ex);
        }
     //Проверка времени   
       HashMap speed=new Servers().Test_mySQL_Server(server);
       result.put("ReadTime",speed.get("Read").toString());
       result.put("WriteTime", speed.get("Write").toString());
       log_text("Время чтения "+speed.get("Read").toString()+" мс   Время записи "+speed.get("Write").toString()+" мс");
       return result;
    }
    /**
     * 
     * @return Возвращает лог синхронизации 
     */
    public ArrayList getLog(){
        return log;
    }   
    /**
     * 
     * @return Возвращает результаты тестирования серверов
     */
    public HashMap getServers(){
        return ServersData;
    }
    /**
     * 
     * @return  Возвращает результат тестирования таблиц
     */
    public ArrayList getTablesSync(){
        return TablesData;
    }
    public ArrayList getServersOptions(){
        return SlaveServersOptions;
    }
    /**
     * 
     * @param mes Записывает сообщение в Лог
     */
    public void log_text(String mes){
        //System.out.println(mes);
        log.add(mes);
    }
 
    
    /**
     * Добавляет к логу данные из text
     * @param text данные лог
     */
    private void addLog(ArrayList text){
        log.addAll(text);
    }
    /**
     * ПРоверка статуса таблиц синхронизации
     * @param MainServer - Основной сервер
     * @param ControlServer - контрольный сервер
     * @param SlaveServers - Список вторичных серверов
     * @param TableData - Список данных синхронизации таблиц ВНИМАНИЕ (выходной параметр)
     * @return - Лог файл процесса в формате ArrayList
     * @throws SQLException 
     */
    public ArrayList getTablesData(HashMap MainServer, HashMap ControlServer, ArrayList SlaveServers, ArrayList TableData) throws SQLException{
        ArrayList logT= new ArrayList();
        BDService db=new BDService("mySql");
        ArrayList Main_TablesNames=db.getTablesNames(MainServer);
        Iterator it_main= Main_TablesNames.iterator();
 //******************************************************************************************
 //Выполняем проверку синхронизации всех таблиц
 //*****************************************************************************************
        log_text("Статус синхронизации таблиц");
                while (it_main.hasNext()){    
                     HashMap CurrentTable = new HashMap();
                        CurrentTable=db.TestTable(it_main.next().toString(), SlaveServers, MainServer, ControlServer); 
                            if (CurrentTable.size()>0){
                                    TableData.add(CurrentTable);   
                                    log_text("*** "+CurrentTable.get("Table_Name").toString()+"*** Синхронизация "+CurrentTable.get("SyncType").toString()+"  Статус сихронизации "+
                                            CurrentTable.get("Server1_Sync_Status").toString()+" Обновлена "+
                                            CurrentTable.get("Update_Time").toString()+ "  Размер "+CurrentTable.get("Row_Count").toString()+" строк");
                                    Table tt = new Table();
                                    tt.print_table(CurrentTable);
                                    
                                }
                }    
        
        return logT;
    }
    
//**********************************************************RUN**********************************************************************************    
    @Override
    public void run() {
        servlets.Options.NPK2ServerConstants.reloadConfigFromControl();
        log= new ArrayList();
        ServersData=new HashMap();
        TablesData = new ArrayList();
        try {
            log_text("Запущена проверка запуска синхронизации БД");
            BDService db = new BDService("mySql");
            ArrayList Servers_; 
            Servers_=Servers.listServers("mySql");
            Iterator it = Servers_.iterator();
            HashMap ControlServer=new HashMap();
            HashMap MainServer= new HashMap();
            ArrayList SlaveServer= new ArrayList();
            ArrayList SlaveServerTest= new ArrayList();
//******************************************************************
 // Определение серверов
 //******************************************************************
            while (it.hasNext()){
                HashMap temp = (HashMap)it.next();
                log_text("Сервер "+ temp.get("IP").toString()+" Online "+temp.get("Online").toString()+" Role "+temp.get("Role").toString());
                if (temp.get("Online").toString().equals("1")){
                  if (temp.get("Role").toString().equals("Control")){
                      ControlServer=temp;
                      ServersData.put("Control",test_server("Контрольный сервер",ControlServer));
                  } 
                  if (temp.get("Role").toString().equals("Master")){
                     MainServer=temp; 
                     ServersData.put("Main",test_server("Основной сервер",MainServer)); 
                  }
                  if (temp.get("Role").toString().equals("Slave")){
                    SlaveServer.add(temp);
                    SlaveServerTest.add(test_server("Резервный сервер",temp));
                  }
                } 
            }
         ServersData.put("Slave", SlaveServerTest);
//********************************************************************************************
// Проверка наличия необходимых таблиц на контрольном сервере и при необходимости их создание
//******************************************************************************************** 
log_text("Проверка наличия таблиц на сервере");
  for (String str:NPK2ServerConstants.ControlServerTablesList){
      
      if(db.CreateTableIfNotExist(str, ControlServer)){
          log_text("Таблица "+str +" создана на сервере "+ ControlServer.get("IP").toString());
       }
      }    
//*******************************************************************************************
//Получаем список сохраненый для синхронизации таблиц
//*******************************************************************************************
 addLog(getTablesData(MainServer,ControlServer, SlaveServer,TablesData));

  //******************************************************************************************
 //Проверяем статус серверов
 //*****************************************************************************************
 log_text("Статус серверов синхронизации");
 Iterator it_sl1=SlaveServer.iterator();
 SlaveServersOptions= new ArrayList();
 while (it_sl1.hasNext()){
     HashMap server=(HashMap)it_sl1.next();
     HashMap sync_options=db.getServerTimer(server, ControlServer);
     SlaveServersOptions.add(sync_options);
    log_text("Сервер  "+server.get("Name").toString()+" Синхронизация "+sync_options.get("Sync").toString()+" Таймер синхронизации "+sync_options.get("Sync_Timer").toString()+" Время начала синхронизации "+sync_options.get("Start_Time").toString()); 
    if (RunSync && "1".equals(String.valueOf(server.get("Online")))) {
        String syncFlag = String.valueOf(sync_options.get("Sync"));
        if ("Run".equalsIgnoreCase(syncFlag) || "1".equals(syncFlag) || "true".equalsIgnoreCase(syncFlag)) {
            DB_SYNC_SERVER_Timer server_start_timer = new DB_SYNC_SERVER_Timer();
            server_start_timer.RunTimer(MainServer, ControlServer, server, TablesData, sync_options);
        }
    }
     //break;
 }
 Loging.DB_LOG(MainServer, ControlServer,"Проверка статуса синхронизации", SplitString.ArrayToString(getLog(), "\n"));
 
        } catch (SQLException ex) {
            log_text(ex.toString());
            Logger.getLogger(DB_Sync.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ParseException | InterruptedException ex) {
            Logger.getLogger(DB_Sync.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    
    
    
}
