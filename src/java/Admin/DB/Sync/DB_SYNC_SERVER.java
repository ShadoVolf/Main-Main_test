/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Sync;

import Admin.DB.BDService;
import Admin.DB.Sync.MSSQL.LotsRKSyncRun;
import Utils.SplitString;
import Utils.Table;
import Utils.TableList;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.lang.StringUtils;
import servlets.service.Loging;
import Utils.TableList;

/**
 * Класс синхронизации сервера
 * @author dima
 */
public class DB_SYNC_SERVER implements Runnable{

   private final HashMap MainServer;
   private final HashMap ControlServer;
   private final HashMap SlaveServer;
   private final ArrayList TableSyncData;
   private ArrayList NoTableData;
   private ArrayList log;
   private BDService db; 
   private ScheduledExecutorService Sheduler;
   public DB_SYNC_SERVER(HashMap main, HashMap control, HashMap slave, ArrayList tableData,ScheduledExecutorService sheduler){
       MainServer=main;
       ControlServer=control;
       SlaveServer=slave;
       TableSyncData=tableData;
       db= new BDService("mySql");
       Sheduler=sheduler;
   } 
   
   public ArrayList getLog(){
       return log;
   }
   public void setStatus(String Status){
       db.setServerSyncStatus(ControlServer, SlaveServer, Status);     
   }
   public String getStatus(){
       return db.getServerSyncStatus(ControlServer, SlaveServer);
   }
//****************************************************************RUN*******************************************************
    @Override
    public void run() {
    if (getStatus().equals("Run")){    
       try {
           Iterator it=TableSyncData.iterator();
           NoTableData =  new ArrayList();
//***********************************************************************************************
//Устанавливаем статус синхронизации
//*******************************************************************************************
log= new ArrayList();
long start=System.currentTimeMillis();
log.add("Запущена сихронизация IP "+ SlaveServer.get("IP").toString());
db.setServerWorkStatus(ControlServer, SlaveServer, true);
           try {
ArrayList TableNames = null;

try {
    TableNames= db.getTablesNames(SlaveServer); // Получаем список таблиц на сервере
} catch (SQLException ex) {
    Logger.getLogger(DB_SYNC_SERVER.class.getName()).log(Level.SEVERE, null, ex);
}
log.add("Список таблиц сервера");
log.addAll(TableNames);


//*********************************************************************************************
//Запускаем цикл по всем имеющимся таблицам
//**************************************************************************************
while (it.hasNext()){
    HashMap CurrentTable= (HashMap)it.next();
    String TableName=CurrentTable.get("Table_Name").toString();
    log.add("Проверка статуса синхронизации таблицы ["+TableName+"]");
    
    boolean isTableExist=false;
    if (TableNames.contains(TableName)){
        isTableExist=true;
    }
    else if(TableNames.contains(TableName.toLowerCase())){
        TableName=CurrentTable.get("Table_Name").toString().toLowerCase();
        isTableExist=true;
    }
    else {   
        if (db.CreateTableIfNotExist(TableName,SlaveServer,"sql_db_tables")){
          log.add("Создана Таблица ["+TableName+"] ");  
          TableName=CurrentTable.get("Table_Name").toString().toLowerCase();
          isTableExist=true;
        }
        else {
           log.add("ОШИБКА Таблица ["+TableName+"] отсутствует на сервере!!!!"); 
        }
        
    }
    if(isTableExist){
        String ServerNumber="1";
        try {
            CurrentTable=db.TestTable(CurrentTable.get("Table_Name").toString(),SlaveServer, MainServer, ControlServer);// Проверяем состояние синхронизации таблицы
            ServerNumber=db.getSlaveServerN(TableName, SlaveServer, ControlServer);
        } catch (SQLException ex) {
            Logger.getLogger(DB_SYNC_SERVER.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        log.add("Статус синхронизации таблицы ["+TableName+"] "+CurrentTable.get("Server"+ServerNumber+"_Sync_Status").toString()+" %");
        log.add("Число строк таблицы ["+TableName+"] "+CurrentTable.get("Row_Count").toString());
        double SyncStatus=Double.valueOf(CurrentTable.get("Server"+ServerNumber+"_Sync_Status").toString());
        Table ttt = new Table();
        ttt.print_table_Status(CurrentTable, ServerNumber);
        if (Math.abs(SyncStatus - 100.0) > 0.01 || "1".equals(String.valueOf(CurrentTable.get("Force")))) {          
            int count=0;
            //************************************************************************************************
            //Проверяем свободна ли текущая таблица и если нет ждем с интревалом в 20 сек. но не более 5 минут пока освободится
            //**************************************************************************************************************      
            while (CurrentTable.get("Work").toString().equals("1") & count< 10){
                try {
                    Thread.sleep(20000);
                    CurrentTable.put("Work",db.getSyncTableStatus(ControlServer, TableName));
                    log.add("Ожидание таблицы 20 сек"+TableName);
                } catch (InterruptedException ex) {
                    Logger.getLogger(DB_SYNC_SERVER.class.getName()).log(Level.SEVERE, null, ex);
                }
                count++;
            }
            ArrayList temp_log;
            ArrayList schemaLog = db.ensureTargetColumnsMatchSource(MainServer, SlaveServer, CurrentTable.get("Table_Name").toString(), TableName, "mySql");
            if (schemaLog != null && !schemaLog.isEmpty()) {
                log.addAll(schemaLog);
            }
            //******************************************************************************************************************
            //Запускаем синхронизацию в зависимости от установленного типа
            //******************************************************************************************************************
            switch (CurrentTable.get("SyncType").toString()){
                case ("FULL"):
                    temp_log=db.makeFullSync(MainServer, ControlServer, SlaveServer, CurrentTable, TableName);
                    log.addAll(temp_log);
                    
                    break;
                case ("AddRows"):
                    temp_log=db.makeAddRows(MainServer, ControlServer, SlaveServer, CurrentTable, TableName);
                    log.addAll(temp_log);
                    
                    break;
                case ("AddRowsIndex"):
                    temp_log=db.makeAddRowsIndex(MainServer, ControlServer, SlaveServer, CurrentTable, TableName);
                    log.addAll(temp_log);
                    ;
                    break;
                case ("BLOB"):
                    temp_log=db.makeBlob(MainServer, ControlServer, SlaveServer, CurrentTable, TableName);
                    log.addAll(temp_log);
                    
                    
                    break;
                case ("Record"):
                    temp_log=db.makeRecord(MainServer, ControlServer, SlaveServer, CurrentTable, TableName);
                    log.addAll(temp_log);
                    break;
                 case ("RecordIndex"):
                    temp_log=db.makeRecordIndex(MainServer, ControlServer, SlaveServer, CurrentTable, TableName,1000);
                    log.addAll(temp_log);
                    break;   
        
            }
            
        }
        else{
            log.add("Таблица ["+TableName+"] Синхронизированна");
        }
    }
    else {
        log.add("Таблица "+TableName+" Отсуствует на сервере "+SlaveServer.get("IP").toString());
        NoTableData.add(TableName);
    }
}
           } finally {
               db.setServerWorkStatus(ControlServer, SlaveServer, false);
           }
long stop=System.currentTimeMillis()-start;
String server_status=db.getServerSyncStatusValue(ControlServer, SlaveServer);
db.setServerSyncData(ControlServer, SlaveServer, server_status, String.valueOf(stop));
Loging.DB_LOG(MainServer, ControlServer,"Синхронизация mySQL IP "+SlaveServer.get("IP").toString(), SplitString.ArrayToString(getLog(), "\n"));
//*****************************************Печать списка отстуствующих таблиц)******************************
System.out.println("Отсутсвующие на сервере  таблицы "+SlaveServer.get("IP").toString());
TableList tl = new TableList(2, "#", "Название").sortBy(0).withUnicode(false);
int count=0;
    for (Object row:NoTableData){
        String temp = row.toString();
        tl.addRow(String.valueOf(count),temp);
        count++;
        
    }
tl.print();
//**************************************************************************************************************
       } catch (SQLException ex) {
           Logger.getLogger(DB_SYNC_SERVER.class.getName()).log(Level.SEVERE, null, ex);
       }
    }
    else {
        try {
                Loging.MS_DB_LOG(MainServer, ControlServer, "Остановка синхронизации Сервер IP "+SlaveServer.get("IP").toString() , StringUtils.join(getLog(), "\n"));
                Sheduler.awaitTermination(30, TimeUnit.SECONDS);
                Sheduler.shutdown();
            } catch (InterruptedException ex) {
                Logger.getLogger(LotsRKSyncRun.class.getName()).log(Level.SEVERE, null, ex);
            }
    }
    }
   
    
}
