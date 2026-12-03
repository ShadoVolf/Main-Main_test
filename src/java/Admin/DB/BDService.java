/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB;

import Admin.DB.Connect.Connect;
import Admin.DB.Read.GetElementByID;
import Admin.DB.Read.GetElementsArray;
import Admin.DB.Write.SaveIntoBase;
import Admin.Servers.ServerDate;
import Utils.ConsoleColors;
import Utils.Utility;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.lang.StringUtils;
import servlets.Options.NPK2ServerConstants;

/**
 * Класс для обслуживания синхронизации БД
 * @author dima
 */
public class BDService extends Connect{
    private final String BaseType;
    private ArrayList log;
    /**
     * 
     * @param Type - Тип Базы данных
     */
    
    public BDService(String Type){
        BaseType=Type;
        log= new ArrayList();
    }
    /**
     * Ведет лог операции
     * @param mes 
     */
    private void setLog(String mes){
       log.add(mes);
       System.out.println(mes);
    } 
    /**
     * Записывает результаты синхронизации в таблицу slave_servers_list
     * @param ControlServer -Контрольный сервер
     * @param SlaveServer - Вторичный сервер
     * @param Status - Статус синхронизации сервера
     * @param Time  - Время проведения синхронизации
     */
    
    public void setServerSyncData(HashMap ControlServer, HashMap SlaveServer, String Status, String Time){
        SaveIntoBase st= new SaveIntoBase("mySql","slave_servers_list",ControlServer);
        HashMap usl = new HashMap();
        usl.put("Name", SlaveServer.get("IP").toString());
        HashMap data = new HashMap();
        data.put("Sync_Status", Status);
        data.put("Last_Sync_Time", ServerDate.getDB_STR());
        data.put("Sync_Time", Time);
        try {
            st.update(usl, data);
        } catch (SQLException ex) {
            Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    /**
     * 
     * @param ControlServer - контрольный сервер
     * @param SlaveServer - Вторичный сервер
     * @return Возвращает статус синхронизации всего сервера считается как отношение суммы статусов синхронизации таблиц
     * к их числу
     * @throws SQLException 
     */
    public String getServerSyncStatusValue(HashMap ControlServer, HashMap SlaveServer) throws SQLException{
        String result = null;
        ArrayList TablesData=getSaveTableNames(ControlServer);
        if (TablesData.size()>0){
            HashMap temp=(HashMap)TablesData.get(0);
             String Server_N=getSlaveServerN(temp,SlaveServer);
             Server_N="Server"+Server_N+"_Sync_Status";
              double SyncSum=0;
                  for (Object Rec:TablesData){
                     HashMap t=(HashMap)Rec;
                     if (t.get(Server_N)!=null){
                        SyncSum=SyncSum+Double.valueOf(t.get(Server_N).toString());  
                     }

                  }
        
              double SyncStatus=(SyncSum/TablesData.size());
              DecimalFormat decimalFormat = new DecimalFormat("#.#####");
              result = decimalFormat.format(SyncStatus);
        }  
        return result;
    }
    /**
     * Устанавливает статус в работе для синхронизации таблицы
     * @param ControlServer - Контрольный сервер
     * @param CurrentTable  - Текущая таблица
     */
    private void setSyncStatus(HashMap ControlServer, HashMap CurrentTable){
         setLog("Устанавливаем статус синхронизация "+CurrentTable.get("Table_Name").toString()+"  Время  "+ServerDate.getTime());
                SaveIntoBase st_Control = new SaveIntoBase("mySql","bd_sync_tables",ControlServer);
                HashMap usl= new HashMap();
                usl.put("Table_Name", CurrentTable.get("Table_Name").toString());
                HashMap data_control = new HashMap();
                data_control.put("Work", "1");
        try {
            st_Control.update(usl, data_control);
        } catch (SQLException ex) {
            Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
        }
       data_control=null;
}
    /**
     * Снимает статус сихронизации и вносит данные по ней в БД
     * @param ControlServer - Контрольный сервер
     * @param CurrentTable - текущая таблица
     * @param Time - Время синхронизации
     * @param server_N  - номер сервера
     */
    private void clearSyncStatus(HashMap ControlServer, HashMap CurrentTable, long Time, String server_N){
                setLog("Снимаем статус синхронизация "+ServerDate.getTime()); 
                HashMap data_control = new HashMap();
                SaveIntoBase st_Control = new SaveIntoBase("mySql","bd_sync_tables",ControlServer);
                HashMap usl= new HashMap();
                usl.put("Table_Name", CurrentTable.get("Table_Name").toString());
                 data_control.put("Work", "0");
                   CurrentTable.put("Server"+server_N+"_Sync_Status", "100");
                   CurrentTable.put("Server"+server_N+"_Last_Sync_Time",ServerDate.getDB_STR());
                   CurrentTable.put("Server"+server_N+"_Sync_Time",String.valueOf(Time));
                   data_control.put("Server"+server_N+"_Sync_Status", "100"); 
                   data_control.put("Server"+server_N+"_Last_Sync_Time",ServerDate.getDB_STR());
                   data_control.put("Server"+server_N+"_Sync_Time",String.valueOf(Time));
        try {
            st_Control.update(usl, data_control);
        } catch (SQLException ex) {
            Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
        }
       data_control=null;
}
    /**
     * Проводит сихронизацию таблиц на двух серверах с наличием BLOB полей в таблице
     * @param MainServer - Основной сервер
     * @param ControlServer Контрольный сервер
     * @param SlaveServer - Вторичный сервер
     * @param CurrentTable - Текущая таблица
     * @param TableName - Имя таблицы (Может отличатся)
     * @return  - Лог операции
     */
    public ArrayList makeBlob(HashMap MainServer, HashMap ControlServer, HashMap SlaveServer, HashMap CurrentTable,String TableName){
       log= new ArrayList();
       String server_N=getSlaveServerN(CurrentTable, SlaveServer);
       setLog("Начата полная синхронизация таблицы "+CurrentTable.get("Table_Name").toString()+"  "+ServerDate.get());
            long start = System.currentTimeMillis();
            double SyncStatus=Double.valueOf(CurrentTable.get("Server"+server_N+"_Sync_Status").toString());
            boolean sync;
            sync = SyncStatus<100 || SyncStatus>100.1;
            if (CurrentTable.get("Sync").toString().equals("1") & sync){ // Проверяем разрешена ли синхронизация таблицы
                try {
 //***********************************************************************************************************************
 //Устанавливаем статус таблицы в синхронизацию WORK=1
 //**********************************************************************************************************************
                setSyncStatus(ControlServer,CurrentTable);
  //***********************************************************************************************************************
 //Очишаем таблицу второго сервера 
 //**********************************************************************************************************************             
               SaveIntoBase st_slave= new SaveIntoBase("mySql",TableName,SlaveServer);
               setLog("Очищаем таблицу "+CurrentTable.get("Table_Name").toString()+" сервера "+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime());     
               st_slave.Trancate();
               setLog("Таблица "+ CurrentTable.get("Table_Name").toString()+ " сервера очищена"+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime());    
              GetElementsArray main= new GetElementsArray("mySql",CurrentTable.get("Table_Name").toString(),MainServer); 
               int bdCount=0;
               ArrayList Table_Main_Data;
               int count=main.GetCount(null);
                   while(count>0){
                     setLog("Начато чтение данных... "+ServerDate.getTime());
                    Table_Main_Data=main.GetArray(null, null, bdCount, 10);
                    setLog("Завершено чтение данных... "+ServerDate.getTime());
                    setLog("Начало записи данных в  "+ CurrentTable.get("Table_Name").toString()+ " сервера "+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime()+" Диапазон "+String.valueOf(bdCount)+"..."+ String.valueOf(bdCount+10)); 
                   HashMap colNamesHash=main.getColumnTypes(null);
                   Set setColNames=colNamesHash.keySet();
                   Object[] ColNames=setColNames.toArray();
                   String BlobField = null;
                   for(Object ColName:ColNames){
                       if (colNamesHash.get(ColName.toString()).toString().contains("BLOB")){
                           BlobField=ColName.toString();
                           break;
                       }
                   }
                    Iterator it=Table_Main_Data.iterator();
                    while (it.hasNext()){
                        HashMap data=(HashMap)it.next();
                        st_slave.insert(data, null, BlobField);
                    }
                    bdCount=bdCount+10;
                    count=count-10;
                    setLog("Запись данных  завершена в  "+ CurrentTable.get("Table_Name").toString()+ " сервера "+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime());  
                   }
                 long stop = System.currentTimeMillis()-start;
                 clearSyncStatus(ControlServer,CurrentTable,stop,server_N);
                 setLog("Синхронизация таблицы  "+CurrentTable.get("Table_Name").toString()+" с сервера "+MainServer.get("IP").toString()+" на сервер " +
                     SlaveServer.get("IP").toString()+ " завершена " +ServerDate.getTime());   
                }
                  catch (SQLException ex) {
                setLog(ex.toString());
                Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
            }
                
                }
             else {
                if (sync){
                 setLog("Cинхронизация таблицы "+CurrentTable.get("Table_Name").toString()+" не требуется");    
                }
                else {
                   setLog("Cинхронизация таблицы "+CurrentTable.get("Table_Name").toString()+" завершена"); 
                }
            }
       return log;
    }
  /**
   * Функция проводит сихронизацию таблиц на серверах путем добавления отстустввующих строк
   * @param MainServer - Основной сервер
   * @param ControlServer - контрольный сервер
   * @param SlaveServer  - вторичный сервер
   * @param CurrentTable - текущая таблица
   * @param TableName - имя текущией таблице (Может отличатся)
   * @return Возвращает лог процесса
   */  
    public ArrayList makeAddRows(HashMap MainServer, HashMap ControlServer, HashMap SlaveServer, HashMap CurrentTable,String TableName){
        log= new ArrayList();
        String server_N=getSlaveServerN(CurrentTable, SlaveServer);
            setLog("Начата полная синхронизация таблицы "+CurrentTable.get("Table_Name").toString()+"  "+ServerDate.get());
            long start = System.currentTimeMillis();
            double SyncStatus=Double.valueOf(CurrentTable.get("Server"+server_N+"_Sync_Status").toString());
            boolean sync;
            sync = SyncStatus<100 || SyncStatus>100.1;
            if (CurrentTable.get("Sync").toString().equals("1") & sync){ // Проверяем разрешена ли синхронизация таблицы
                try {
 //***********************************************************************************************************************
 //Устанавливаем статус таблицы в синхронизацию WORK=1
  //**********************************************************************************************************************
                setSyncStatus(ControlServer,CurrentTable);
 //*************************************************************************************************************************
 //Получаем данные таблицы
//************************************************************************************************************************    
                GetElementsArray main= new GetElementsArray("mySql",CurrentTable.get("Table_Name").toString(),MainServer);
                int countMain=main.GetCount(null);
                String PrimaryIndex=main.getPrimaryKey(null);
                HashMap sort= new HashMap();  // формируем сортировку по основному индексу таблицы
                if (PrimaryIndex!=null){
                    sort.put("Sort", PrimaryIndex);
                }
                GetElementsArray slave= new GetElementsArray("mySql",TableName,SlaveServer);
                SaveIntoBase st_slave= new SaveIntoBase("mySql",TableName,SlaveServer);
                int countSlave=slave.GetCount(null);
                int rowCount=countMain-countSlave;
                int bdCount=0;
                ArrayList Table_Main_Data= new ArrayList();
                    while(rowCount>=0){
                    setLog("Начато чтение данных... "+ServerDate.getTime());
                    Table_Main_Data=main.GetArray(sort, null, countSlave+bdCount, 2000);
                    setLog("Завершено чтение данных... "+ServerDate.getTime());
                    setLog("Начало записи данных в  "+ CurrentTable.get("Table_Name").toString()+ " сервера "+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime()+" Диапазон "+String.valueOf(bdCount)+"..."+ String.valueOf(bdCount+2000)); 
                    st_slave.insertByBlockPR(Table_Main_Data, 50);
                    Table_Main_Data=null;
bdCount=bdCount+2000;
                    rowCount=rowCount-2000;
                    setLog("Запись данных  завершена в  "+ CurrentTable.get("Table_Name").toString()+ " сервера "+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime());  
                    }
  //*********************************************************************************************************************
 //Снимаем статус синхронизации и изменяем данные на таблицу
 //*********************************************************************************************************************
                  long stop = System.currentTimeMillis()-start;
                  clearSyncStatus(ControlServer,CurrentTable,stop,server_N);
                  setLog("Синхронизация таблицы  "+CurrentTable.get("Table_Name").toString()+" с сервера "+MainServer.get("IP").toString()+" на сервер " +
                  SlaveServer.get("IP").toString()+ " завершена " +ServerDate.getTime()); 

            } catch (SQLException ex) {
                setLog(ex.toString());
                Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
            }
            }
            else {
                 if (sync){
                 setLog("Cинхронизация таблицы "+CurrentTable.get("Table_Name").toString()+" не требуется");    
                }
                else {
                   setLog("Cинхронизация таблицы "+CurrentTable.get("Table_Name").toString()+" завершена"); 
                }
            }
        
        return log;
    }
  /**
   * Синхронизирует таблицы двух серверов добавляя новые строки. Как кретерий используется последний индекс в таблице
   * @param MainServer Основной сервер
   * @param ControlServer Контрольный сервер
   * @param SlaveServer Вторичный сервер
   * @param CurrentTable Текущая таблица
   * @param TableName Имя таблицы если отличается на серверах
   * @return Возвращает лог операции
   */  
     public ArrayList makeAddRowsIndex(HashMap MainServer, HashMap ControlServer, HashMap SlaveServer, HashMap CurrentTable,String TableName){
        log= new ArrayList();
        String server_N=getSlaveServerN(CurrentTable, SlaveServer);
            setLog("Начата синхронизация таблицы c добавлением по индексу"+CurrentTable.get("Table_Name").toString()+"  "+ServerDate.get());
            long start = System.currentTimeMillis();
            double SyncStatus=Double.valueOf(CurrentTable.get("Server"+server_N+"_Sync_Status").toString());
            boolean sync;
            sync = SyncStatus<100 || SyncStatus>100.1;
            if (CurrentTable.get("Sync").toString().equals("1") & sync){ // Проверяем разрешена ли синхронизация таблицы
                try {
 //***********************************************************************************************************************
 //Устанавливаем статус таблицы в синхронизацию WORK=1
  //**********************************************************************************************************************
                setSyncStatus(ControlServer,CurrentTable);
 //*************************************************************************************************************************
 //Получаем данные таблицы
//************************************************************************************************************************    
                GetElementsArray main= new GetElementsArray("mySql",CurrentTable.get("Table_Name").toString(),MainServer); 
                GetElementsArray slave= new GetElementsArray("mySql",TableName,SlaveServer);
                String PrimaryIndex=main.getPrimaryKey(null);
                HashMap sort= new HashMap();  // формируем сортировку по основному индексу таблицы
                if (PrimaryIndex!=null){
                    sort.put("Sort", PrimaryIndex);
                    sort.put("SortWay", "DESC");
                }
                ArrayList Fields = new ArrayList();
                Fields.add(PrimaryIndex);
                ArrayList tempMain=slave.GetArray(sort,Fields, 0, 1);
                int rowCount;
                if (tempMain.isEmpty()){
                   rowCount = main.GetCount(null);
                }
                else {
                    HashMap MTem=(HashMap)tempMain.get(0);
                     String MainIndex=MTem.get(PrimaryIndex).toString();
                     sort.put("Sign", ">");
                     sort.put(PrimaryIndex, MainIndex);
                     rowCount=main.GetCount(sort);
                }
                     
                SaveIntoBase st_slave= new SaveIntoBase("mySql",TableName,SlaveServer);
                
                int bdCount=0;
                ArrayList Table_Main_Data;
                System.out.println();    
                System.out.print("");
                System.out.print("Добавление " + String.valueOf(rowCount)+"  строк");
                System.out.print("");
                System.out.println();
                    while(rowCount>0){

                    sort.remove("SortWay");
                    sort.put("Sign", ">");
                    Table_Main_Data=main.GetArray(sort, null, bdCount, 2000);
                    //Удаляем совпадения по главному ключу
                     HashMap new_temp = Utility.ArrayList_To_HashMap(Table_Main_Data, PrimaryIndex);
                        ArrayList NewDataTemp = new ArrayList();
                        for (Object key: new_temp.keySet()){
                            NewDataTemp.add(new_temp.get(key));
                        }
                    st_slave.insertByBlockPR(NewDataTemp, 100);
                    Table_Main_Data=null;
bdCount=bdCount+2000;
                    rowCount=rowCount-2000;
                    if (rowCount<0){
                        rowCount=0;
                    }
                    
                    System.out.print(ConsoleColors.RED);
                    System.out.print("Осталось -- " +String.valueOf(rowCount));
                    System.out.print("");
                    System.out.println();
  
                    }
                    //Прверяем статус синхронизации
                 HashMap C_Table = TestTable(TableName,SlaveServer, MainServer, ControlServer);
                 SyncStatus = Double.valueOf(C_Table.get("Server"+server_N+"_Sync_Status").toString());
                  if (SyncStatus>100.5){
                        clearTable(MainServer, SlaveServer, C_Table,TableName, 500, PrimaryIndex);  
                    }   
  //*********************************************************************************************************************
 //Снимаем статус синхронизации и изменяем данные на таблицу
 //*********************************************************************************************************************
                long stop = System.currentTimeMillis()-start;
                clearSyncStatus(ControlServer,CurrentTable,stop,server_N);
                 setLog("Синхронизация таблицы  "+CurrentTable.get("Table_Name").toString()+" с сервера "+MainServer.get("IP").toString()+" на сервер " +
                  SlaveServer.get("IP").toString()+ " завершена " +ServerDate.getTime()); 

            } catch (SQLException ex) {
                setLog(ex.toString());
                Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
            }
            }
            else {
                 if (sync){
                 setLog("Cинхронизация таблицы "+CurrentTable.get("Table_Name").toString()+" не требуется");    
                }
                else {
                   setLog("Cинхронизация таблицы "+CurrentTable.get("Table_Name").toString()+" завершена"); 
                }
            }
        
        return log;
    }
     /**
      * Синхронизация больших таблиц с полной проверкой содержимого
      * @param MainServer -  основной сервер
      * @param ControlServer - контрольный сервер
      * @param SlaveServer - Доп сервер
      * @param CurrentTable - Текущая таблица
      * @param TableName - имя таблицы
     * @param BlockSize Размер блока чтения/записи
      * @return 
      */
   public ArrayList makeRecordIndex(HashMap MainServer, HashMap ControlServer, HashMap SlaveServer, HashMap CurrentTable,String TableName, int BlockSize){
       log= new ArrayList();
        String server_N=getSlaveServerN(CurrentTable, SlaveServer);
            setLog("Начата синхронизация таблицы с проверкой содержимого "+CurrentTable.get("Table_Name").toString()+"  "+ServerDate.get());
            long start = System.currentTimeMillis();
            double SyncStatus=Double.valueOf(CurrentTable.get("Server"+server_N+"_Sync_Status").toString());
            boolean sync;
            sync = SyncStatus<100 || SyncStatus>100 || CurrentTable.get("Force").equals("1");
            if (CurrentTable.get("Sync").toString().equals("1") & sync){ // Проверяем разрешена ли синхронизация таблицы
                try {
 //***********************************************************************************************************************
 //Устанавливаем статус таблицы в синхронизацию WORK=1
  //**********************************************************************************************************************
                setSyncStatus(ControlServer,CurrentTable);
 //*************************************************************************************************************************
 //Получаем данные таблицы
//************************************************************************************************************************    
                GetElementsArray main= new GetElementsArray("mySql",CurrentTable.get("Table_Name").toString(),MainServer); 
                GetElementsArray slave= new GetElementsArray("mySql",TableName,SlaveServer);
                SaveIntoBase st_slave= new SaveIntoBase("mySql",TableName,SlaveServer);
                String PrimaryIndex=main.getPrimaryKey(null);
                HashMap sort= new HashMap();  // формируем сортировку по основному индексу таблицы
                if (PrimaryIndex!=null){
                    sort.put("Sort", PrimaryIndex);
                    sort.put("SortWay", "DESC");
                }
                int rowCount;
                rowCount = main.GetCount(null);
                System.out.println();    
                System.out.print("");
                System.out.print("Всего  " + String.valueOf(rowCount)+"  строк");
                System.out.print("");
                System.out.println();
                int count = 0;
                ArrayList NewData = new ArrayList(); // Отстуствующие на доп сервере строки
                ArrayList UpdateData = new ArrayList(); // Измененнные строки
                while (rowCount>0){
                    ArrayList MainData =  main.GetArray(sort, null, count, BlockSize); // Получаем блок данных с основной таблицы
                        if (!MainData.isEmpty()){ // Если размер блока больше 0
                            for (Object row:MainData){ //Цикл по всем строчкам полученного блока
                                HashMap temp_row = (HashMap)row;
                                HashMap usl = new HashMap();
                                       usl.put(PrimaryIndex, temp_row.get(PrimaryIndex).toString());
                                ArrayList SlaveRow = slave.GetArray(usl, null, 0, 1);
                                if (SlaveRow.isEmpty()){ //Если строчки нет на доп сервере добавляем ее в список на запись
                                    NewData.add(temp_row);
                                }
                                else {
                                    String mainStrdata=StringUtils.join(temp_row.values(), "/"); //Обьединяем все данные в строке в одну строку
                                    HashMap gtSlave= (HashMap)SlaveRow.get(0);
                                    String slaveStrdata=StringUtils.join(gtSlave.values(), "/");//Обьединяем все данные в строке в одну строку
                                     if (!mainStrdata.equals(slaveStrdata)){   // Если строки не равны добавляем строку в список обнления
                                        UpdateData.add(temp_row);           
                                     }
                                }
                            }
                        }
                    //задаем смещение для следующего блока    
                    rowCount = rowCount - BlockSize;
                    if (rowCount < 0){
                        rowCount = 0;
                    }
                    count = count + BlockSize;
                    //*********************************************************************************************
                    if (NewData.size()>=BlockSize){ // Если размер массива записываемых строк больше или равен размеру блока записываем данные на доп сервер 
                         System.out.print(ConsoleColors.GREEN_BACKGROUND);
                         System.out.print("Запись -- " +NewData.size()+" новых строк");
                        HashMap new_temp = Utility.ArrayList_To_HashMap(NewData, PrimaryIndex);
                        ArrayList NewDataTemp = new ArrayList();
                        for (Object key: new_temp.keySet()){
                            NewDataTemp.add(new_temp.get(key));
                        }
                        st_slave.insertByBlockPR(NewDataTemp, 100);
                        NewData  =  new ArrayList();
System.out.print("  *** Завершена ");
                         System.out.print("");
                         System.out.println(); 
                    }
                    //*********************************************************************************************************
                    if (UpdateData.size()>=BlockSize){ // Есди размер массива обновляемых данных больше размера блока записываем данные в БД
                        System.out.print(ConsoleColors.YELLOW_BACKGROUND);
                        System.out.print("Обновление -- " +UpdateData.size()+" новых строк");
                        for (Object UpdateRecord:UpdateData){
                            HashMap update=(HashMap)UpdateRecord;
                            HashMap usl = new HashMap();
                            usl.put(PrimaryIndex, update.get(PrimaryIndex).toString());
                            st_slave.UpdatePR(usl, update,null);
                        }
                        UpdateData =  new ArrayList();
System.out.print("  *** Завершена ");
                        System.out.print("");
                        System.out.println(); 
                    }
                    System.out.print(ConsoleColors.RED);
                    System.out.print("Осталось -- " +String.valueOf(rowCount));
                    System.out.print("");
                    System.out.println(); 
                }
                //Запись строк 
                         System.out.print(ConsoleColors.GREEN_BACKGROUND);
                         System.out.print("Запись -- " +NewData.size()+" новых строк");
                         HashMap new_temp = Utility.ArrayList_To_HashMap(NewData, PrimaryIndex);
                        ArrayList NewDataTemp = new ArrayList();
                        for (Object key: new_temp.keySet()){
                            NewDataTemp.add(new_temp.get(key));
                        }
                        st_slave.insertByBlockPR(NewDataTemp, 100);
                        NewData  =  new ArrayList();
System.out.print("  *** Завершена ");
                         System.out.print("");
                         System.out.println(); 
                 //Обновление строк
                  System.out.print(ConsoleColors.YELLOW_BACKGROUND);
                        System.out.print("Обновление -- " +UpdateData.size()+" новых строк");
                        for (Object UpdateRecord:UpdateData){
                            HashMap update=(HashMap)UpdateRecord;
                            HashMap usl = new HashMap();
                            usl.put(PrimaryIndex, update.get(PrimaryIndex).toString());
                            st_slave.UpdatePR(usl, update,null);
                        }
                        UpdateData =  new ArrayList();
System.out.print("  *** Завершена ");
                        System.out.print("");
                        System.out.println(); 
  //*********************************************************************************************************************
  //Прверяем статус синхронизации
  HashMap C_Table = TestTable(TableName,SlaveServer, MainServer, ControlServer);
  SyncStatus = Double.valueOf(C_Table.get("Server"+server_N+"_Sync_Status").toString());
  /*if (SyncStatus>100.05){
      clearTable(MainServer, SlaveServer, C_Table,TableName, BlockSize, PrimaryIndex);  
  }
  */
  //*********************************************************************************************************************
  //*********************************************************************************************************************
 //Снимаем статус синхронизации и изменяем данные на таблицу
 //*********************************************************************************************************************
                long stop = System.currentTimeMillis()-start;
                clearSyncStatus(ControlServer,CurrentTable,stop,server_N);
                 setLog("Синхронизация таблицы  "+CurrentTable.get("Table_Name").toString()+" с сервера "+MainServer.get("IP").toString()+" на сервер " +
                  SlaveServer.get("IP").toString()+ " завершена " +ServerDate.getTime()); 

            } catch (SQLException ex) {
                setLog(ex.toString());
                Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
            }
            }
            else {
                 if (sync){
                 setLog("Cинхронизация таблицы "+CurrentTable.get("Table_Name").toString()+" не требуется");    
                }
                else {
                   setLog("Cинхронизация таблицы "+CurrentTable.get("Table_Name").toString()+" завершена"); 
                }
            }
        
        return log;
   } 
   /**
    * Удаление лишних строк на дополнительном сервере
    * @param MainServer
    * @param SlaveServer
    * @param CurrentTable
    * @param TableName
    * @param BlockSize
    * @param PrimaryIndex 
    */
   private void clearTable(HashMap MainServer, HashMap SlaveServer, HashMap CurrentTable,String TableName, int BlockSize, String PrimaryIndex) throws SQLException{
     GetElementsArray main= new GetElementsArray("mySql",CurrentTable.get("Table_Name").toString(),MainServer); 
     GetElementsArray slave= new GetElementsArray("mySql",TableName,SlaveServer);
     SaveIntoBase st_slave= new SaveIntoBase("mySql",TableName,SlaveServer);
     
      HashMap sort= new HashMap();  // формируем сортировку по основному индексу таблицы
                if (PrimaryIndex!=null){
                    sort.put("Sort", PrimaryIndex);
                    sort.put("SortWay", "DESC");
                }
      int slaveCount = slave.GetCount(null);
      System.out.println();    
      System.out.print("");
      System.out.println("Удаление лишних записей..."); 
      System.out.print("Всего  " + String.valueOf(slaveCount)+"  строк");
      System.out.print("");
      ArrayList Fields  = new ArrayList();
      Fields.add(PrimaryIndex);
      int count = 0;
       ArrayList DeleteList = new ArrayList();
      while (slaveCount>0){
            ArrayList SlaveData =  main.GetArray(sort, Fields, count, BlockSize*5); // Получаем блок данных с основной таблицы
                if (!SlaveData.isEmpty()){
                    for (Object Row:SlaveData){ // цикл по всем позициям блока
                        HashMap temp_row = (HashMap)Row;
                        HashMap usl = new HashMap();
                        usl.put(PrimaryIndex, temp_row.get(PrimaryIndex).toString());
                        ArrayList MainData = main.GetArray(usl, Fields, 0, 1); //Получаем данные из основной таблицы
                        if (MainData.isEmpty()){  // если данные отсутсвуют добавляем строчку в лист удаления
                            DeleteList.add(temp_row);
                        }
                        
                    }
                    
                }
               if (DeleteList.size()>=BlockSize){ // Если размер массива записываемых строк больше или равен размеру блока записываем данные на доп сервер 
                         System.out.print("");
                         System.out.print("Удаление -- " +DeleteList.size()+"  строк");
                         for (Object DeleteRecord:DeleteList){
                            HashMap delete=(HashMap)DeleteRecord;
                            HashMap usl = new HashMap();
                            usl.put(PrimaryIndex, delete.get(PrimaryIndex).toString());
                            st_slave.delete(usl);
                        }
                        DeleteList  =  new ArrayList();
System.out.print("  *** Завершено ");
                         System.out.print("");
                         System.out.println(); 
               }
          //задаем спещение на новый блок     
               count = count + BlockSize*5;
               slaveCount = slaveCount - BlockSize*5;
               if (slaveCount<0){
                   slaveCount = 0;
               }
      }
  //Удаляем оставшиесф строки    
       System.out.print("");
       System.out.print("Удаление -- " +DeleteList.size()+"  строк");
        for (Object DeleteRecord:DeleteList){
             HashMap delete=(HashMap)DeleteRecord;
             HashMap usl = new HashMap();
             usl.put(PrimaryIndex, delete.get(PrimaryIndex).toString());
             st_slave.delete(usl);
        }
        DeleteList  =  new ArrayList();
System.out.print("  *** Завершено ");
        System.out.print("");
        System.out.println(); 
       
   }
  /**
   * Синхронизирует две таблицы проверяя одинаковость данных в каждой строке. Сразу грузит данные с двух таблиц
   * @param MainServer
   * @param ControlServer
   * @param SlaveServer
   * @param CurrentTable
   * @param TableName
   * @return 
   */
     public ArrayList makeRecord(HashMap MainServer, HashMap ControlServer, HashMap SlaveServer, HashMap CurrentTable,String TableName){
         log= new ArrayList();
         try {
            ArrayList InsertData = new ArrayList();
            ArrayList Updatedata = new ArrayList();
            String server_N=getSlaveServerN(CurrentTable, SlaveServer);
            setLog("Начата синхронизация таблицы c проверкой значений "+CurrentTable.get("Table_Name").toString()+"  "+ServerDate.getDB_STR());
            long start = System.currentTimeMillis();
            setLog("Устанавливаем статус занято на таблицу "+TableName +"  "+ServerDate.getDB_STR());
            setSyncStatus(ControlServer,CurrentTable);
            GetElementsArray main= new GetElementsArray("mySql",CurrentTable.get("Table_Name").toString(),MainServer);
            setLog("Определяем основной индекс таблицы "+TableName +"  "+ServerDate.getDB_STR());
            String PrimaryIndex=main.getPrimaryKey(null);
            setLog("Читаем таблицу на источнике "+ServerDate.getDB_STR());
            ArrayList tempMain=main.GetArray(null,null, 0, 0);
            HashMap temp=Utils.Utility.ArrayList_To_HashMap(tempMain, PrimaryIndex);
            GetElementsArray slave= new GetElementsArray("mySql",TableName,SlaveServer);
            setLog("Читаем таблицу на приемнике "+ServerDate.getDB_STR());
            ArrayList tempSlave=slave.GetArray(null, null, 0, 0);
            HashMap tempS=Utils.Utility.ArrayList_To_HashMap(tempSlave, PrimaryIndex);
            Set gg=temp.keySet();
            Object[] te=gg.toArray();
            setLog("Определяем отсутсвующие и обновленные элементы "+ServerDate.getDB_STR());
            for (Object Record:te){
                if (tempS.containsKey(Record.toString())){
                    HashMap gt= (HashMap)temp.get(Record);
                     String mainStrdata=StringUtils.join(gt.values(), "/");
                     HashMap gtSlave= (HashMap)tempS.get(Record.toString());
                     String slaveStrdata=StringUtils.join(gtSlave.values(), "/");
                     if (!mainStrdata.equals(slaveStrdata)){
                         Updatedata.add(gt);
                     }
                }
                else {
                    InsertData.add(temp.get(Record));
                }
            }
            SaveIntoBase st= new SaveIntoBase("mySql",TableName,SlaveServer);
            setLog("Добавляем строки "+ServerDate.getDB_STR());
            st.insertByBlockPR(InsertData, 50);
            setLog("Обновляем строки "+ServerDate.getDB_STR());
            for (Object UpdateRecord:Updatedata){
                HashMap update=(HashMap)UpdateRecord;
                HashMap usl = new HashMap();
                usl.put(PrimaryIndex, update.get(PrimaryIndex).toString());
                st.UpdatePR(usl, update,null);
            }
            
            //Прверяем статус синхронизации
        HashMap C_Table = TestTable(TableName,SlaveServer, MainServer, ControlServer);
        double SyncStatus = Double.valueOf(C_Table.get("Server"+server_N+"_Sync_Status").toString());
            if (SyncStatus>100.2){
                 clearTable(MainServer, SlaveServer, C_Table,TableName, 500, PrimaryIndex);  
             }
            
            
          long stop = System.currentTimeMillis()-start;
          setLog("Снимаем статус занято с таблицы "+ServerDate.getDB_STR());
                clearSyncStatus(ControlServer,CurrentTable,stop,server_N);
                 setLog("Синхронизация таблицы  "+CurrentTable.get("Table_Name").toString()+" с сервера "+MainServer.get("IP").toString()+" на сервер " +
                  SlaveServer.get("IP").toString()+ "завершена " +ServerDate.getDB_STR());   
        } catch (SQLException ex) {
            setLog(ex.toString());
            Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
        }
        return log;
     }
       /**
     * 
     * @param ControlServer Контрольный сервер
     * @param TableName Название таблицы
     * @return Возвращает статус сихронизации таблицы
     */
    public String getSyncTableStatus(HashMap ControlServer, String TableName){
        String result = null;
        GetElementByID t= new GetElementByID("mySql","bd_sync_tables",ControlServer);
        HashMap usl= new HashMap();
        usl.put("Table_Name", TableName);
        try {
            result=t.get(usl, "Work");
        } catch (SQLException ex) {
            Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
    /**
     * Устанавливает статус синхронизации сервера Slave
     * @param ControlServer - Контрольный сервер
     * @param SlaveServer - Вторичный сервер
     * @param Status - Устанавливаемый статус (Run) синхронизация (Stop) остановка
     */
    public void setServerSyncStatus(HashMap ControlServer, HashMap SlaveServer, String Status){
        SaveIntoBase st= new SaveIntoBase("mySql","slave_servers_list",ControlServer);
        HashMap usl = new HashMap();
        usl.put("Name", SlaveServer.get("IP").toString());
        HashMap data = new HashMap();
        data.put("Sync", Status);
        try {
            st.update(usl, data);
        } catch (SQLException ex) {
            Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    /**
     * 
     * @param ControlServer - Контрольный сервер
     * @param SlaveServer - Вторичный сервер
     * @return Возвращает статус синхронизации сервера Sync Run - Запущена. / Stop остановлена
     */
    public String getServerSyncStatus(HashMap ControlServer, HashMap SlaveServer){
       String result = null;
          GetElementByID t= new GetElementByID("mySql","slave_servers_list",ControlServer);
          HashMap usl= new HashMap();
          usl.put("IP", SlaveServer.get("IP").toString());
        try {
            result=t.get(usl, "Sync");
        } catch (SQLException ex) {
            Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
        } 
        return result;
    }
    /**
     * Устанавливает статус активности сервера true сервер находится в работе false пауза
     * @param ControlServer Контрольный сервер
     * @param SlaveServer  Вторичный сервер
     * @param Work Устанавливаемый статус true сервер находится в работе false пауза
     */
       public void setServerWorkStatus(HashMap ControlServer, HashMap SlaveServer, boolean Work){
        SaveIntoBase st= new SaveIntoBase("mySql","slave_servers_list",ControlServer);
        HashMap usl = new HashMap();
        usl.put("Name", SlaveServer.get("IP").toString());
        HashMap data = new HashMap();
        String work;
        if (Work){
            work="1";
        }
        else {
              work="0";
              }
        data.put("Work", work);
        try {
            st.update(usl, data);
        } catch (SQLException ex) {
            Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
       /**
        * Возвращает состояние синхронизации сервера True запущена/ False выключена
        * @param ControlServer - Контрольный сервер
        * @param SlaveServer - Дополнительный сервер
        * @return  True если синхронизация в работе / False - синхронизация не проводится
        */
      public boolean getServerWorkStatus(HashMap ControlServer, HashMap SlaveServer){
          boolean result = false;
          GetElementByID t= new GetElementByID("mySql","slave_servers_list",ControlServer);
          HashMap usl= new HashMap();
          usl.put("IP", SlaveServer.get("IP").toString());
        try {
            result=t.get(usl, "Work").equals("1");
        } catch (SQLException ex) {
            Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
        }
          
          return result;
      } 
    /**
     * 
     * @param CurrentTable - данные на таблицу в формате bd_sync_tables
     * @param SlaveServer - Slave сервер
     * @return Возвращает номер сервера в таблице синхронизации
     */
    public String getSlaveServerN(HashMap CurrentTable, HashMap SlaveServer){
        String result=null;
        if (CurrentTable.get("Server1_Name")!=null){
            if (CurrentTable.get("Server1_Name").toString().equals(SlaveServer.get("IP").toString())){
                result="1";
            }
        }
        if(CurrentTable.get("Server2_Name")!=null){
            
            if(CurrentTable.get("Server2_Name").toString().equals(SlaveServer.get("IP").toString())){
                if (result==null){
                     result="2";
                }
            }
        }
        if(CurrentTable.get("Server3_Name")!=null){
          if(CurrentTable.get("Server3_Name").toString().equals(SlaveServer.get("IP").toString())){
              if (result==null){
                    result="3";
              }
        }
        }
        return result;
    }
     /**
     * 
     * @param Table
     * @param SlaveServer - Slave сервер
     * @param ControlServer
     * @return Возвращает номер сервера в таблице синхронизации
     * @throws java.sql.SQLException
     */
    public String getSlaveServerN(String Table, HashMap SlaveServer, HashMap ControlServer) throws SQLException{
        String result=null;
        GetElementByID t= new GetElementByID("mySql","bd_sync_tables",ControlServer);
        HashMap data=t.getRowHash(Table,"Table_Name", null);
         result=getSlaveServerN(data,SlaveServer);
        return result;
    }
   /**
    * Функция проводит полную синхронизацию таблиц на серверах запись идкт с MainServer на SlaveServer и изменяет данные в таблице синхронизации 
    * на COntrolServer (Синхронизацией с полной заменой данных таблицы Slave сервера)
    * @param MainServer - Основной сервер
    * @param ControlServer - Контрольный сервер
    * @param SlaveServer - Подчиненный сервер
    * @param CurrentTable - Данные сихронизации таблицы (Изменяются функцией)
     * @param TableName - Имя наблицы на вторичном сервере
    * @return Возвращает ЛОГ процесса синхронизации
    */ 
    public ArrayList makeFullSync(HashMap MainServer, HashMap ControlServer, HashMap SlaveServer, HashMap CurrentTable, String TableName) {
         log=new ArrayList();
         
        try {
            String server_N=getSlaveServerN(CurrentTable, SlaveServer);
            setLog("Начата полная синхронизация таблицы "+CurrentTable.get("Table_Name").toString()+"  "+ServerDate.get());
            long start = System.currentTimeMillis();
            double SyncStatus=Double.valueOf(CurrentTable.get("Server"+server_N+"_Sync_Status").toString());
            boolean sync;
            sync = SyncStatus<100 || SyncStatus>100.1 || CurrentTable.get("Force").equals("1");
            if (CurrentTable.get("Sync").toString().equals("1") & sync){ // Проверяем разрешена ли синхронизация таблицы
                
  //***********************************************************************************************************************
 //Устанавливаем статус таблицы в синхронизацию WORK=1
 //**********************************************************************************************************************
            setSyncStatus(ControlServer,CurrentTable);
         
 //*************************************************************************************************************************
 //Получаем данные таблицы
 //************************************************************************************************************************
 
               GetElementsArray main= new GetElementsArray("mySql",CurrentTable.get("Table_Name").toString(),MainServer);
               int count=main.GetCount(null);
               ArrayList Table_Main_Data;
   //***********************************************************************************************************************
 //Очишаем таблицу второго сервера 
 //**********************************************************************************************************************             
               SaveIntoBase st_slave= new SaveIntoBase("mySql",TableName,SlaveServer);
               setLog("Очищаем таблицу "+CurrentTable.get("Table_Name").toString()+" сервера "+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime());     
               st_slave.Trancate();
               setLog("Таблица "+ CurrentTable.get("Table_Name").toString()+ " сервера очищена"+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime()); 
 //**************************************************************************************************************************************************
 //Начинаем чтение и запись данных в зависимости от размереа таблицы
 //***********************************************************************************************************************************************
               if (count<20000){
                   setLog("Начато чтение данных... "+ServerDate.getTime());
                     Table_Main_Data=main.GetTable();
                    setLog("Завершено чтение данных... "+ServerDate.getTime());
                    setLog("Начало записи данных в  "+ CurrentTable.get("Table_Name").toString()+ " сервера "+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime()); 
                    st_slave.insertByBlockPR(Table_Main_Data, 50);
                    setLog("Запись данных  завершена в  "+ CurrentTable.get("Table_Name").toString()+ " сервера "+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime());
               }
               else {
                   int bdCount=0;
                   while(count>0){
                     setLog("Начато чтение данных... "+ServerDate.getTime());
                    Table_Main_Data=main.GetArray(null, null, bdCount, 2000);
                    setLog("Завершено чтение данных... "+ServerDate.getTime());
                    setLog("Начало записи данных в  "+ CurrentTable.get("Table_Name").toString()+ " сервера "+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime()+" Диапазон "+String.valueOf(bdCount)+"..."+ String.valueOf(bdCount+2000)); 
                    st_slave.insertByBlockPR(Table_Main_Data, 50);
                    bdCount=bdCount+2000;
                    count=count-2000;
                    setLog("Запись данных  завершена в  "+ CurrentTable.get("Table_Name").toString()+ " сервера "+SlaveServer.get("IP").toString()+"  "+ServerDate.getTime());  
                   }
               }

 //*********************************************************************************************************************
 //Снимаем статус синхронизации и изменяем данные на таблицу
 //*********************************************************************************************************************

 long stop = System.currentTimeMillis()-start;
  clearSyncStatus(ControlServer,CurrentTable,stop,server_N);
  setLog("Синхронизация таблицы  "+CurrentTable.get("Table_Name").toString()+" с сервера "+MainServer.get("IP").toString()+" на сервер " +
           SlaveServer.get("IP").toString()+ "завершена " +ServerDate.getTime()); 
            } 
            else {
                if (sync){
                 setLog("Cинхронизация таблицы "+CurrentTable.get("Table_Name").toString()+" не требуется");    
                }
                else {
                   setLog("Cинхронизация таблицы "+CurrentTable.get("Table_Name").toString()+" завершена"); 
                }
            }
        } catch (SQLException ex) {
            setLog(ex.toString());
            Logger.getLogger(BDService.class.getName()).log(Level.SEVERE, null, ex);
        }
         return log;
    }
    /**
     * 
     * @param Server  Сервер на который идет запрос (Master, Slave)
     * @return Список таблиц базы данных 
     * @throws SQLException 
     */
    public  ArrayList getTablesNames(HashMap Server) throws SQLException{
        ArrayList result= new ArrayList();
        Connection base=getConnection(BaseType, Server);
        String sql="SHOW TABLES";
        Statement st= base.createStatement();
        ResultSet rs= st.executeQuery(sql);
        while (rs.next()){
            result.add(rs.getString(1));
        }
        rs.close();
        st.close();
        base.close();
        return result;
    }
    /**
     * 
     * @param ControlServer
     * @return Список сохраненных для синхронизации таблиц
     * @throws SQLException 
     */
    public ArrayList getSaveTableNames(HashMap ControlServer) throws SQLException{
        ArrayList result;
        GetElementsArray t = new GetElementsArray("mySql","BD_Sync_Tables", ControlServer);
        HashMap usl = new HashMap();
        usl.put("Sort", "ID");
        usl.put("Sync", "1");
        result= t.GetArray(usl, null, 0, 0);
        return result;
    }
    
    /**
     * Проверяет наличие сервера для синхронизации в таблице slave_servers_list на указанном сервере
     * если данные отсутсвуют возврщает значения по умолчанию и добавляет их в таблицу на сервер
     * @param server - Данные проверяемого сервера
     * @param ControlServer данные контрольного сервера
     * @return Возвращет параметры синхронизации сервера в соответвии с таблице slave_servers_list
     * @throws SQLException 
     */
    public HashMap getServerTimer(HashMap server, HashMap ControlServer) throws SQLException{
        HashMap result= new HashMap();
        GetElementByID t =new GetElementByID("mySql","slave_servers_list",ControlServer);
        result=t.getRowHash(server.get("ID").toString(),"ServerList_ID", null);
        if (result.isEmpty()){
            result.put("Sync", "Stop");
            result.put("Name", server.get("Name").toString());
            result.put("IP", server.get("IP").toString());
            result.put("ServerList_ID", server.get("ID").toString());
            result.put("Sync_Timer", "24");
            result.put("Start_Time", "02:00");
            result.put("Work", "0");
            SaveIntoBase saveIntoBase = new SaveIntoBase("mySql","slave_servers_list",ControlServer);
            saveIntoBase.insert(result);
        }   
        return result;
    }
    /**
     * Создает отсутсвующию таблицу в БД на заданном сервере данные для создания должны быть в таблице TestTableSql на основном сервере
     * @param TableName Название таблицы
     * @param server Сервер в формате HashMap c данными сервера обязательные поля (IP, Port, Role, Login, Password)
     * @return True если таблица создана
     * @throws SQLException 
     */
    public boolean CreateTableIfNotExist(String TableName, HashMap server) throws SQLException{
        return CreateTableIfNotExist(TableName, server,"TestTablesSql");
    }
   /**
     * Создает отсутсвующию таблицу в БД на заданном сервере данные для создания должны быть в таблице SQL_Query на основном сервере
     * @param TableName Название таблицы
     * @param server Сервер в формате HashMap c данными сервера обязательные поля (IP, Port, Role, Login, Password)
     * @param SQL_Query - название таблицы с данными для создания таблиц
     * @return True если таблица создана
     * @throws SQLException 
     */
    public boolean CreateTableIfNotExist(String TableName, HashMap server, String SQL_Query) throws SQLException{
        boolean result=false;
        ArrayList Tables=getTablesNames(server);
        if (!Tables.contains(TableName)){
            SaveIntoBase st = new SaveIntoBase("mySql",SQL_Query,server);
            result=st.CreateTable(TableName, SQL_Query);
        }
        
        return result;
    } 
    
    
    /**
     * 
     * @param TableName Название таблицы
     * @param server Сервер БД
     * @return Время последнего изменения таблицы mySQL
     * @throws SQLException 
     */
    public String getTableLastUpdate(String TableName, HashMap server) throws SQLException{
        String result = null;
        HashMap server_shema= new HashMap(server);
        server_shema.put("Role", "mySql_SHEMA");
        GetElementByID t =new GetElementByID("mySql","TABLES",server_shema);
        HashMap usl= new HashMap();
        usl.put("TABLE_SCHEMA", "coordinator");
        usl.put("TABLE_NAME", TableName);
        result=t.get(usl, "UPDATE_TIME");
        if (result==null){
            result="";
        }
        return result;
    }
    /**
     * Проверяет название таблиц сравнивая их с теми на которые запрещена сихронизация
     * @param table Название таблицы
     * @return TRUE если таблица запрещена к синхронизации
     */
    private boolean testBlockTables(String table){
        boolean result=false;
        for (Object str:NPK2ServerConstants.getBlokTables()){
            if (table.contains(str.toString())){
                result=true;
                break;
            }
        }
        return result;
    } 
   /**
    * 
    * @param table  Имя таблицы
    * @param serverlist -Список серверов для синхронизации 
    * @param MainServer - Основной сервер БД
    * @param ControlServer - Сервер с таблицой паоаметров синхронизации
    * @return Возвращает HashMap с параметрами синхронизации таблицы table в соотвесвии с форматом таблицы bd_sync_tables
    * @throws SQLException 
    */ 
   public LinkedHashMap TestTable(String table, ArrayList serverlist, HashMap MainServer, HashMap ControlServer) throws SQLException{
       LinkedHashMap result= new LinkedHashMap();
       String Table=table;
       if (!testBlockTables(table)){
       //result.put("Table_Name", Table);
       GetElementsArray t = new GetElementsArray("mySql",Table,MainServer);
       int countRows=t.GetElementsCount(null); //Получаем счетчик строк таблицы
       result.putAll(getTableSyncOptions(table,countRows,ControlServer));  // Получаем опции синхронизации таблицы
       result.put("Row_Count", countRows);
       result.put("Update_Time", getTableLastUpdate(Table,MainServer)); // получаем время последнего изменения таблицы на основном сервере
//********************************************************************************
//Получаем данные на таблицу для всех Slave серверов (макс 3)
 //***************************************************************************
       Iterator it= serverlist.iterator(); 
       int Count=1;
       while(it.hasNext()){
           HashMap SlaveServer=(HashMap)it.next();
           ArrayList SlaveServerTables=getTablesNames(SlaveServer);
           String roundedNumber; // Получаем статус синхронизации таблицы;
           if (SlaveServerTables.contains(Table) || SlaveServerTables.contains(Table.toLowerCase())){
               if (result.get("SyncType").equals("AddRowsIndex")){
                 roundedNumber=getTableSyncStatusByIndex(Table,countRows,SlaveServer, MainServer);  
               }
               else {
                 roundedNumber=getTableSyncStatus(Table,countRows,SlaveServer);
               }
            result.put("Server"+String.valueOf(Count)+"_Sync_Status", roundedNumber.replace(",", "."));
            String Update_Time=getTableLastUpdate(Table,SlaveServer);
            if (Update_Time==null){
                Update_Time="0";
            }
            result.put("Server"+String.valueOf(Count)+"_Last_Sync_Time",Update_Time);
           }
           else {
                 result.put("Server"+String.valueOf(Count)+"_Sync_Status", "0");
           }
           result.put("Server"+String.valueOf(Count)+"_Name", SlaveServer.get("IP").toString());
           
        Count++;   
       } 
       HashMap usl = new HashMap();
       usl.put("Table_Name", table);
       SaveIntoBase st = new SaveIntoBase("mySql","bd_sync_tables",ControlServer);
       st.update(usl, result);
       }
     return result;  
   } 
   /**
    * 
    * @param table  Имя таблицы
     * @param SlaveServer - Вторичный сервер
    * @param MainServer - Основной сервер БД
    * @param ControlServer - Сервер с таблицой паоаметров синхронизации
    * @return Возвращает HashMap с параметрами синхронизации таблицы table в соотвесвии с форматом таблицы bd_sync_tables
    * @throws SQLException 
    */ 
   public HashMap TestTable(String table, HashMap SlaveServer, HashMap MainServer, HashMap ControlServer) throws SQLException{
       HashMap result= new HashMap();
       String Table=table;
       if (!testBlockTables(table)){
       
       GetElementsArray t = new GetElementsArray("mySql",Table,MainServer);
       int countRows=t.GetElementsCount(null); //Получаем счетчик строк таблицы
       result.putAll(getTableSyncOptions(table,countRows,ControlServer));  // Получаем опции синхронизации таблицы
       result.put("Row_Count", countRows);
       result.put("Update_Time", getTableLastUpdate(Table,MainServer)); // получаем время последнего изменения таблицы на основном сервере
//********************************************************************************
//Получаем данные на таблицу для  Slave 
 //***************************************************************************
            String roundedNumber; // Получаем статус синхронизации таблицы
              if (result.get("SyncType").equals("AddRowsIndex")){
                 roundedNumber=getTableSyncStatusByIndex(Table,countRows,SlaveServer, MainServer);  
               }
               else {
                 roundedNumber=getTableSyncStatus(Table,countRows,SlaveServer);
               }
            String serverNumber=getSlaveServerN(Table,SlaveServer,ControlServer); 
            result.put("Server"+serverNumber+"_Sync_Status", roundedNumber.replace(",", "."));
            String Update_Time=getTableLastUpdate(Table,SlaveServer);
            if (Update_Time==null){
                Update_Time="0";
            }
            result.put("Server"+serverNumber+"_Last_Sync_Time",Update_Time);
  
           result.put("Server"+serverNumber+"_Name", SlaveServer.get("IP").toString());
           
       HashMap usl = new HashMap();
       usl.put("Table_Name", table);
       SaveIntoBase st = new SaveIntoBase("mySql","bd_sync_tables",ControlServer);
       st.update(usl, result);
       }
     return result;  
   }  

   
   
  /**
   * Получаем опции синхронизации для таблицы с контрольного сервера (Если таблицы нет добавляем ее на сервер с опциями по умолчанию)
   * @param table - Имя таблицы
   * @param RowsCount - Счетчик строк таблицы
   * @param ControlServer - Контролььный сервер
   * @return - Опции синхронизации
   * @throws SQLException 
   */ 
   private HashMap getTableSyncOptions(String table, int RowsCount,  HashMap ControlServer) throws SQLException{
       HashMap result= new HashMap();
       result.put("Table_Name", table);
       GetElementByID t1 = new GetElementByID("mySql","bd_sync_tables",ControlServer);
       HashMap Table_Options=t1.getRowHash(table,"Table_Name", null); // получаем сохраненные данные о таблице если есть.
       SaveIntoBase st = new SaveIntoBase("mySql","bd_sync_tables",ControlServer);
       if (Table_Options.size()>0){
           result.put("Sync", Table_Options.get("Sync").toString());
           result.put("Work", Table_Options.get("Work").toString());
           result.put("Force", Table_Options.get("Force").toString());
           result.put("SyncType", Table_Options.get("SyncType"));
           result.put("Server1_Sync_Time", Table_Options.get("Server1_Sync_Time"));
           result.put("Server2_Sync_Time", Table_Options.get("Server2_Sync_Time"));
           result.put("Server3_Sync_Time", Table_Options.get("Server3_Sync_Time"));
       }
       else {
         result.put("Sync", "1");
         result.put("Work", "0");
            if (RowsCount<10000){
              result.put("SyncType", "FULL");  
            }
            else if(RowsCount<50000){
               result.put("SyncType", "AddRows");  
            }
            else {
              result.put("SyncType", "AddRowsIndex");   
            }
          st.insert(result);
       }
       
       return result;
   }
   /**
    * 
    * @param table - имя таблицы
    * @param RowsCount - счетчик таблицы
    * @param SlaveServer - вторичный скервер
    * @return Возвращает статус сихронизации таблицы для вторичного сервера
    * @throws SQLException 
    */
   private String getTableSyncStatus(String table, int RowsCount, HashMap SlaveServer) throws SQLException{
       String result=null;
       String Table=table;
        ArrayList SlaveServerTables=getTablesNames(SlaveServer);
           if (SlaveServerTables.contains(Table) || SlaveServerTables.contains(Table.toLowerCase())){
               if (SlaveServerTables.contains(Table.toLowerCase())){
                   Table=table.toLowerCase();
               }
             GetElementsArray t_slave = new GetElementsArray("mySql",Table,SlaveServer);
             double countRows_s=t_slave.GetElementsCount(null); //Получаем счетчик строк таблицы
             if (RowsCount!=0){ //Если На основном сервере данные в таблице отсуствуют установить статус синхронизации 100
                       double SyncStatus=(countRows_s/RowsCount)*100;
                        DecimalFormat decimalFormat = new DecimalFormat("#.#####");
                        result = decimalFormat.format(SyncStatus);
             } 
             else {
                 if (countRows_s>0){
                     result="200";
                 }
                 else {
                        result="100"; 
                 }
             } 
            }
           return result;
   }
   private String getTableSyncStatusByIndex(String table, int RowsCount, HashMap SlaveServer, HashMap MainServer) throws SQLException{
       String result=null;
       String Table=table;
        ArrayList SlaveServerTables=getTablesNames(SlaveServer);
           if (SlaveServerTables.contains(Table) || SlaveServerTables.contains(Table.toLowerCase())){
               if (SlaveServerTables.contains(Table.toLowerCase())){
                   Table=table.toLowerCase();
               }
             GetElementsArray t_slave = new GetElementsArray("mySql",Table,SlaveServer);
             GetElementsArray t_main = new GetElementsArray("mySql",table,MainServer);
             String PrimaryIndex=t_slave.getPrimaryKey(null);
                HashMap sort= new HashMap();  // формируем сортировку по основному индексу таблицы
                if (PrimaryIndex!=null){
                    sort.put("Sort", PrimaryIndex);
                    sort.put("SortWay", "DESC");
                }
                ArrayList Fields = new ArrayList();
                Fields.add(PrimaryIndex);
                ArrayList tempMain=t_slave.GetArray(sort,Fields, 0, 1);
                String MainIndex;
                double countRows_s;
                double CountSlave = t_slave.GetElementsCount(null);
                
                if (tempMain.size()>0 & CountSlave>0){
                    HashMap MTem=(HashMap)tempMain.get(0);
                    MainIndex=MTem.get(PrimaryIndex).toString();
                    sort.put("Sign", ">");
                    sort.put(PrimaryIndex, MainIndex);
                   countRows_s=t_main.GetElementsCount(sort); //Получаем счетчик строк таблицы
                }
                else if(CountSlave==0){
                    countRows_s=RowsCount;
                }
                else {
                   MainIndex="0"; 
                   countRows_s=0;
                }
                
             if (RowsCount!=0){ //Если На основном сервере данные в таблице отсуствуют установить статус синхронизации 100
                       double SyncStatus=(1-(countRows_s/RowsCount))*100;
                        DecimalFormat decimalFormat = new DecimalFormat("#.#####");
                        result = decimalFormat.format(SyncStatus);
             } 
             else {
                 if (countRows_s>0){
                     result="200";
                 }
                 else {
                        result="100"; 
                 }
             } 
            }
           return result;
   }

    /**
     * Безопасная эволюция схемы при появлении новых колонок в таблице-источнике.
     * Выполняет строгую проверку идентификаторов и добавляет только отсутствующие колонки (NULL).
     */
    public ArrayList ensureTargetColumnsMatchSource(HashMap sourceServer, HashMap targetServer, String sourceTable, String targetTable, String sourceType) {
        ArrayList schemaLog = new ArrayList();
        if (!isSafeIdentifier(sourceTable) || !isSafeIdentifier(targetTable)) {
            schemaLog.add("WARN: Недопустимое имя таблицы для авто-миграции схемы: " + sourceTable + " -> " + targetTable);
            return schemaLog;
        }
        Connection srcConn = null;
        Connection dstConn = null;
        Statement srcSt = null;
        Statement dstSt = null;
        ResultSet srcRs = null;
        ResultSet dstRs = null;
        try {
            srcConn = Connect.getConnection(sourceType, sourceServer);
            dstConn = Connect.getConnection("mySql", targetServer);
            if (srcConn == null || dstConn == null) {
                return schemaLog;
            }
            java.util.LinkedHashMap<String, String> srcCols = new java.util.LinkedHashMap<String, String>();
            srcSt = srcConn.createStatement();
            if ("MSSql".equalsIgnoreCase(sourceType)) {
                srcRs = srcSt.executeQuery("SELECT TOP 1 * FROM [" + sourceTable + "]");
            } else {
                srcRs = srcSt.executeQuery("SELECT * FROM `" + sourceTable + "` LIMIT 1");
            }
            java.sql.ResultSetMetaData srcMeta = srcRs.getMetaData();
            for (int i = 1; i <= srcMeta.getColumnCount(); i++) {
                String cName = srcMeta.getColumnName(i);
                String cType = mapSqlTypeToSafeMysql(srcMeta.getColumnType(i), srcMeta.getPrecision(i), srcMeta.getScale(i));
                srcCols.put(cName, cType);
            }

            java.util.HashSet<String> dstColsLower = new java.util.HashSet<String>();
            dstSt = dstConn.createStatement();
            dstRs = dstSt.executeQuery("SELECT * FROM `" + targetTable + "` LIMIT 1");
            java.sql.ResultSetMetaData dstMeta = dstRs.getMetaData();
            for (int i = 1; i <= dstMeta.getColumnCount(); i++) {
                dstColsLower.add(dstMeta.getColumnName(i).toLowerCase());
            }
            dstRs.close();
            dstRs = null;

            for (java.util.Map.Entry<String, String> entry : srcCols.entrySet()) {
                String colName = entry.getKey();
                if (!dstColsLower.contains(colName.toLowerCase())) {
                    if (!isSafeIdentifier(colName)) {
                        schemaLog.add("WARN: Пропущена колонка с небезопасным именем: " + colName);
                        continue;
                    }
                    String ddl = "ALTER TABLE `" + targetTable + "` ADD COLUMN `" + colName + "` " + entry.getValue() + " NULL";
                    dstSt.executeUpdate(ddl);
                    String msg = "SCHEMA: Безопасно добавлена новая колонка `" + targetTable + "`.`" + colName + "` (" + entry.getValue() + " NULL)";
                    schemaLog.add(msg);
                    setLog(msg);
                }
            }
        } catch (Exception ex) {
            String err = "WARN: Ошибка проверки схемы " + sourceTable + " -> " + targetTable + ": " + ex.getMessage();
            schemaLog.add(err);
            setLog(err);
        } finally {
            try { if (srcRs != null) srcRs.close(); } catch (SQLException ignored) {}
            try { if (srcSt != null) srcSt.close(); } catch (SQLException ignored) {}
            try { if (srcConn != null) srcConn.close(); } catch (SQLException ignored) {}
            try { if (dstRs != null) dstRs.close(); } catch (SQLException ignored) {}
            try { if (dstSt != null) dstSt.close(); } catch (SQLException ignored) {}
            try { if (dstConn != null) dstConn.close(); } catch (SQLException ignored) {}
        }
        return schemaLog;
    }

    private boolean isSafeIdentifier(String ident) {
        return ident != null && ident.matches("^[A-Za-zА-Яа-яЁё0-9_ ]{1,64}$") && !ident.contains("`") && !ident.contains(";") && !ident.contains("--");
    }

    private String mapSqlTypeToSafeMysql(int jdbcType, int precision, int scale) {
        switch (jdbcType) {
            case java.sql.Types.INTEGER:
            case java.sql.Types.SMALLINT:
                return "INT";
            case java.sql.Types.TINYINT:
            case java.sql.Types.BIT:
            case java.sql.Types.BOOLEAN:
                return "TINYINT(1)";
            case java.sql.Types.BIGINT:
                return "BIGINT";
            case java.sql.Types.FLOAT:
            case java.sql.Types.REAL:
            case java.sql.Types.DOUBLE:
                return "DOUBLE";
            case java.sql.Types.NUMERIC:
            case java.sql.Types.DECIMAL:
                return (precision > 0 && precision <= 38 && scale >= 0 && scale <= 10)
                    ? ("DECIMAL(" + precision + "," + scale + ")")
                    : "DECIMAL(18,4)";
            case java.sql.Types.DATE:
                return "DATE";
            case java.sql.Types.TIMESTAMP:
                return "DATETIME";
            case java.sql.Types.LONGVARCHAR:
            case java.sql.Types.LONGNVARCHAR:
            case java.sql.Types.CLOB:
                return "TEXT";
            default:
                return "VARCHAR(255)";
        }
    }

}
