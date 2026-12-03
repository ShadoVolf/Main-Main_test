/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Sync.MSSQL;

import Admin.DB.BDService;
import Utils.Utility;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import Admin.DB.Read.GetElementsArray;
import Admin.DB.Write.SaveIntoBase;
import Admin.Servers.ServerDate;
import Admin.Servers.Servers;
import java.text.DecimalFormat;
import java.util.Arrays;
import org.apache.commons.lang.StringUtils;
import servlets.Options.NPK2ServerConstants;
import servlets.service.Loging;

/**
 *
 * @author dima
 */
public class SyncLots {
    private final HashMap TableFields;
    private HashMap TableNames;
    private final String TableSql;
    private String Source;
    private String Target;
    private HashMap Count;
    private ArrayList log;
    private HashMap MainServer;
    private HashMap ControlServer;
    public SyncLots(String Table){
        log= new ArrayList();
         TableSql=Table;
        setTables();
        getMYSQLServers();
        try {
            testControlServertables();
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
       
        TableFields=getTableFields();
        Source="MSSql";
        Target="mySql";
        Count=new HashMap();
        Count.put("MySQL", 0);
        Count.put("MSSQL", 0);
       
        
}
   public SyncLots(String Table,String source, String target, boolean AutoFields){
       log= new ArrayList();
       TableSql=Table;
        Source=source;
        Target=target;
         setTables();
        getMYSQLServers();
        try {
            testControlServertables();
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
        
         if (AutoFields){
           TableFields=getTableFields();  
         }
         else {
             switch (Table) {
                 case ("LotRK"):
                    TableFields=LotsFields(); 
                 break;
                 default:
                    TableFields=getTableFields();
                 break;
             }
                   
         }
       Count=new HashMap();
        Count.put("MySQL", 0);
        Count.put("MSSQL", 0); 
        
 } 
   
   private HashMap LotsFields(){
       HashMap result= new HashMap();
       result.put("LotCode", "КодПартииЗаказаRQ");
       result.put("ID", "Код");
       result.put("Use", "Включить");
       result.put("Count", "Количество");
       result.put("Извещение", "КодПартииИзвещенияRQ"); 
       return result;
   }
   private void setTables(){
        TableNames= new HashMap();
        TableNames.put("Извещение", "ИзвещениеЗаказЗапрос");
        TableNames.put("msk_rk", "мск");
        TableNames.put("DEPARTMENT", "DEPARTMENT");
        TableNames.put("nomeklatura_rk", "Номенклатура");
        TableNames.put("resonatorType_RQ", "НомРКНомера");
        TableNames.put("LotRK", "ИзвещенияЗаказыНомераИзделий"); 
        TableNames.put("заказы1с_новые", "Заказы1СНовые"); 
   }
 
   private void log_text(String mes){
       log.add(mes);
       System.out.println(mes);
   }
   public HashMap getMainServer(){
       return MainServer;
   }
   public HashMap getControlServer(){
       return ControlServer;
   }
   /**
    * 
   
    * @param TableName - Название таблицы
    * @return Вовращает данные опций синхронизации таблица synctablesrq
    * @throws SQLException 
    */
   public HashMap getTablesSyncOptions(String TableName) throws SQLException{
       String table="SyncTablesRQ";
       log_text("Проверка синхронизации таблицы "+TableName);
       long start=System.currentTimeMillis();
       HashMap result= new HashMap();
       BDService db= new BDService("mySql");
       ArrayList AllTables=db.getTablesNames(ControlServer);
       if (AllTables.contains(table.toLowerCase())){
          table=table.toLowerCase(); 
       }
       GetElementsArray t= new GetElementsArray("mySql",table, ControlServer);  
       HashMap usl= new HashMap();
       usl.put("Name", TableName);
       ArrayList temp=t.GetArray(usl, null, 0, 1);
       if (temp.size()>0){
           result=(HashMap)temp.get(0);
       }
     log_text("Проверка наличия таблицы на сервере "+TableName);  
   //Проверяем наличие таблицы на сервере и если нужно создаем    
       ArrayList MainServerTables=db.getTablesNames(MainServer);
       String Main_Table=TableName;
       if (MainServerTables.contains(Main_Table)){
           Main_Table=TableName;
       }
       else if(MainServerTables.contains(Main_Table.toLowerCase())){
           Main_Table=TableName.toLowerCase();
       }
       else {
           log_text("Создаем таблицу на сервере "+TableName+"  Сервер IP "+MainServer.get("IP").toString());  
           db.CreateTableIfNotExist(TableName.toLowerCase(), MainServer);
           Main_Table=TableName.toLowerCase();
       }
     //Проверяем статус синхронизации
     log_text("Проверяем статус синхронизации");
       GetElementsArray t_main= new GetElementsArray("mySql",Main_Table, MainServer);
       double main_count=t_main.GetCount(null);
       GetElementsArray t_ms= new GetElementsArray("MSSql",TableNames.get(TableName).toString());
       double ms_count=t_ms.GetCount(null);
       String Sync_Status_Str=null;
       if (ms_count!=0){ //Если На основном сервере данные в таблице отсуствуют установить статус синхронизации 100
                       double SyncStatus=(main_count/ms_count)*100;
                        DecimalFormat decimalFormat = new DecimalFormat("#.#####");
                        Sync_Status_Str = decimalFormat.format(SyncStatus);
                        Sync_Status_Str=Sync_Status_Str.replace(",", ".");
             } 
             else {
                 if (main_count>0){
                     Sync_Status_Str="200";
                 }
                 else {
                        Sync_Status_Str="100"; 
                 }
             } 
      log_text("Статус "+Sync_Status_Str+" Строк mySQL "+String.valueOf(main_count)+" Строк MSSQL "+String.valueOf(ms_count));
      long stop=System.currentTimeMillis()-start;
      
       result.put("Sync_Status", Sync_Status_Str);
   //Сохраняем результаты в БД    
       SaveIntoBase st = new SaveIntoBase("mySql",table, ControlServer);
       st.update(usl, result);
       log_text("Время проверки "+String.valueOf(stop));
       return result;
   }
  /**
   * Выводить основной и контролный сервера mysql
   */
   public void getMYSQLServers(){
       long start=System.currentTimeMillis();
       Servers sr= new Servers();
       HashMap servers=sr.getMYSQLServers();
       HashMap MainServerD=(HashMap)servers.get("Main");
       MainServer=(HashMap)MainServerD.get("Server");
       log_text("Определен основной сервер mySql IP "+MainServer.get("IP").toString()+" Чтение "+MainServerD.get("ReadTime").toString()+" Запись  "+MainServerD.get("WriteTime").toString());
       log_text("Лог проверки сервера");
       log.addAll((ArrayList)MainServerD.get("LOG"));
       HashMap ControlServerD=(HashMap)servers.get("Control");
       ControlServer = (HashMap)ControlServerD.get("Server");
       log_text("Определен контрольный сервер mySql IP "+ControlServer.get("IP").toString()+" Чтение "+ControlServerD.get("ReadTime").toString()+" Запись  "+ControlServerD.get("WriteTime").toString());
       log_text("Лог проверки сервера");
       log.addAll((ArrayList)ControlServerD.get("LOG"));
       long stop=System.currentTimeMillis()-start;
       log_text("Длительность "+String.valueOf(stop));
   }
   /**
    * Проверяет наличие на Контрольном сервере всех необходимых таблиц и если нужно создает
    * @throws SQLException 
    */
   public void testControlServertables() throws SQLException{
   //********************************************************************************************
// Проверка наличия необходимых таблиц на контрольном сервере и при необходимости их создание
//******************************************************************************************** 
 BDService db= new BDService("mySql");
   log_text("Проверка наличия таблиц на сервере");
    for (String str:NPK2ServerConstants.ControlServerTablesList){
      if(db.CreateTableIfNotExist(str, ControlServer)){
          log_text("Таблица "+str +" создана на сервере "+ ControlServer.get("IP").toString());
       }
      }  
   }
   
 
   public ArrayList AddRowIndex(String TableName, HashMap CurrentTable, String syncType) throws SQLException{
       BDService db= new BDService("mySql");
   log_text("Начата синхронизация таблицы MSSQL "+CurrentTable.get("Name").toString()+"   "+ServerDate.getDB_STR());      
        long start=System.currentTimeMillis();
       //********************************************************************************************
// Проверка наличия необходимых таблиц на контрольном сервере и при необходимости их создание
//******************************************************************************************** 
  // testControlServertables();
 //Определяем опции синхронизации
  log_text("определяем статус синхронизации");
  double SyncStatus=Double.valueOf(CurrentTable.get("Sync_Status").toString());
  SaveIntoBase st_slave= new SaveIntoBase("mySql",TableName,MainServer);
  GetElementsArray main= new GetElementsArray("MSSql",TableNames.get(CurrentTable.get("Name").toString()).toString()); 
  GetElementsArray slave= new GetElementsArray("mySql",TableName,MainServer); 
  ArrayList Table_Main_Data= new ArrayList();
  if ((SyncStatus<100 & !syncType.equals("Full")) || (syncType.equals("Add"))){  
              log_text("Выбрано добавление строк");
                String PrimaryIndex=slave.getPrimaryKey(null);  
                HashMap sort= new HashMap();  // формируем сортировку по основному индексу таблицы
                if (PrimaryIndex!=null){
                    sort.put("Sort", PrimaryIndex);
                    sort.put("SortWay", "DESC");
                }
                ArrayList Fields = new ArrayList();
                Fields.add(PrimaryIndex);
                ArrayList tempMain=slave.GetArray(sort,Fields, 0, 1);
                String MainIndex;
                if (tempMain.isEmpty())
                {
                  MainIndex = "0";  
                }else {
                   HashMap MTem=(HashMap)tempMain.get(0);
                   MainIndex=MTem.get(PrimaryIndex).toString(); 
                }
                
                HashMap usl2 = new HashMap();
                usl2.put("Sign", ">");
                String PrimaryKey_Main=(String) Utils.Utility.getKeyByValue(TableFields,PrimaryIndex);
                usl2.put(PrimaryKey_Main, MainIndex);
                int rowCount=main.GetCount(usl2);
                int bdCount=0;
                    while(rowCount>0){
                         log_text("Начато чтение данных... "+ServerDate.getTime());
                         usl2.put("Sort",PrimaryKey_Main);
                         usl2.put("Sign", ">");
                         Table_Main_Data=main.GetArray(usl2, null, bdCount, 2000);
                         log_text("Завершено чтение данных... "+ServerDate.getTime());
                         log_text("Начало записи данных в  "+ CurrentTable.get("Name").toString()+ " сервера "+MainServer.get("IP").toString()+"  "+ServerDate.getTime()+" Диапазон "+String.valueOf(bdCount)+"..."+ String.valueOf(bdCount+2000)); 
                         st_slave.insertByBlockPR(ChangeFieldsAR(Table_Main_Data), 50);
                         Table_Main_Data=null;
bdCount=bdCount+2000;
                         rowCount=rowCount-2000;
                         log_text("Запись данных  завершена в  "+ CurrentTable.get("Name").toString()+ " сервера "+MainServer.get("IP").toString()+"  "+ServerDate.getTime());
                       
                    }
  }
  else if((SyncStatus>100.2 & !syncType.equals("Add")) || syncType.equals("Full")){
      log_text("Выбрано полная синхронизация");
      st_slave.Trancate();
      int bdCount=0;
      int count=main.GetCount(null);
                   while(count>0){
                     log_text("Начато чтение данных... "+ServerDate.getTime());
                    Table_Main_Data=main.GetArray(null, null, bdCount, 2000);
                    log_text("Завершено чтение данных... "+ServerDate.getTime());
                    log_text("Начало записи данных в  "+ CurrentTable.get("Name").toString()+ " сервера "+MainServer.get("IP").toString()+"  "+ServerDate.getTime()+" Диапазон "+String.valueOf(bdCount)+"..."+ String.valueOf(bdCount+2000)); 
                    st_slave.insertByBlockPR(ChangeFieldsAR(Table_Main_Data), 100);
                    bdCount=bdCount+2000;
                    count=count-2000;
                    log_text("Запись данных  завершена в  "+ CurrentTable.get("Name").toString()+ " сервера "+MainServer.get("IP").toString()+"  "+ServerDate.getTime());  
                   }
  }   
  
  long stop=System.currentTimeMillis()-start;
  CurrentTable.put("Sync_Status", "100");
  CurrentTable.put("Duration", String.valueOf(stop));
  CurrentTable.put("Work", "false");
  CurrentTable.put("LastSync", ServerDate.getDB_STR());
  HashMap usl = new HashMap();
  usl.put("Name",CurrentTable.get("Name").toString());
  SaveIntoBase st_control= new SaveIntoBase("mySql","synctablesrq",ControlServer);
  st_control.UpdatePR(usl,CurrentTable,"control");
       return log;
   }
   /**
    * Удаляем пустые записи и дубликаты из данных таблицы RQ
    * @param Data
    * @return 
    */
  private HashMap ClearDataFraimRQ(ArrayList Data, String type){
     HashMap result = new HashMap();
 
     ArrayList Data_rows = new ArrayList();
      ArrayList Delete_rows = new ArrayList();
       for (Object list_1:Data){
           boolean del = false;
          HashMap list_HM_1 = (HashMap)list_1;
          if (list_HM_1.get("КодПартииЗаказаRQ")!=null){
            if (!list_HM_1.get("КодПартииЗаказаRQ").toString().equals("0") & !list_HM_1.get("КодПартииЗаказаRQ").toString().equals("")){
              if (list_HM_1.get("НомераИзделий")!=null){ //Проверяем наличие строчки номеров
                  if(list_HM_1.get("НомераИзделий").toString().isEmpty()){
                     Delete_rows.add(list_1); 
                     del = true;
                  }     
              }
              else { 
                 Delete_rows.add(list_1); 
                 del = true;
              }
             }
             else {
                  Delete_rows.add(list_1); 
                  del = true; 
                 }
          }
          else {
             Delete_rows.add(list_1); 
             del = true;  
          }
          if (!del){ 
              int countD=0;
            for (Object list_2:Data){
            HashMap list_HM_2 = (HashMap)list_2;
            if (!list_HM_1.get("Код").toString().equals(list_HM_2.get("Код").toString())){
                if (list_HM_2.get("КодПартииЗаказаRQ")!=null){
                    if (list_HM_1.get("КодПартииЗаказаRQ").toString().equals(list_HM_2.get("КодПартииЗаказаRQ").toString())){
                        if (list_HM_1.get("НомераИзделий")!= null & list_HM_2.get("НомераИзделий")!= null){
                            String[] item1 = list_HM_1.get("НомераИзделий").toString().split(",");
                            String[] item2 = list_HM_2.get("НомераИзделий").toString().split(",");
                            boolean isEqual = Arrays.equals(item1, item2);
                            if (isEqual){
                               if(list_HM_2.get("КодПартииИзвещенияRQ")!=null ){
                                   if (list_HM_2.get("КодПартииИзвещенияRQ").toString().equals("0")){
                                      if (!testDelArray(Data_rows,list_2,"RQ")){
                                              Delete_rows.add(list_2); 
                                             
                                       }    
                                      
                                   }
                                   else if (list_HM_1.get("КодПартииИзвещенияRQ") != null){
                                       if (list_HM_1.get("КодПартииИзвещенияRQ").toString().equals("0")){
                                         Delete_rows.add(list_1);  
                                         del = true; 
                                       }  
                                   }
                                   else {
                                       Delete_rows.add(list_1);
                                       del = true;  
                                   }
                               }
                               else{
                                  if (!testDelArray(Data_rows,list_2,"RQ")){
                                              Delete_rows.add(list_2); 
                                             
                                       }  
                                   
                               }
                            }
                            
                        }
                    }
                }    
            }
            countD++;
            }
           //System.out.println(list_HM_1.get("Код").toString()+"  "+ countD);
       }
        if (!del){
         Data_rows.add(list_1);   
        } 
       }
        HashMap MYSQL_Data_Hash=Utils.Utility.ArrayList_To_HashMap(Data_rows, "Код");
      for (Object row:Delete_rows){
          HashMap row_h = (HashMap)row;
          if (MYSQL_Data_Hash.containsKey(row_h.get("Код").toString())){
              MYSQL_Data_Hash.remove(row_h.get("Код").toString());
          }
      }
      ArrayList Data_Rows_m = new ArrayList<>(MYSQL_Data_Hash.values());
          result.put("Data", Data_Rows_m);
          result.put("Delete", Delete_rows);   

      return result;
  } 
  /**
   * Проверяет наличие удаляемой строки 
   * @param delData
   * @param newData
   * @param type
   * @return 
   */
 private boolean testDelArray(ArrayList Data, Object newData, String type){
     boolean result =  false;
     String codeID;
     if (type.equals("MySQL")){
         codeID = "ID";
     }
     else{
        codeID = "Код"; 
     }
     HashMap Data_Hash=Utils.Utility.ArrayList_To_HashMap(Data, codeID);
     HashMap newdata_hash = (HashMap)newData;
     if (Data_Hash.containsKey(newdata_hash.get(codeID).toString())){
         result = true;
     }
     
     return result;
 }  
 /**
  * Удаляем пустые записи и дубликаты из данных таблицы
  * @param Data
  * @return 
  */  
  private HashMap ClearDataFraim(ArrayList Data){
      HashMap result = new HashMap();
   ArrayList Delete_rows = new ArrayList();
   ArrayList Data_rows = new ArrayList();
      for (Object list_1:Data){
          boolean del = false;
          HashMap list_HM_1 = (HashMap)list_1;
          if (!list_HM_1.get("LotCode").toString().equals("0") & !list_HM_1.get("LotCode").toString().equals("")){
              if (list_HM_1.get("Numbers")!=null){ //Проверяем наличие строчки номеров
                  if(list_HM_1.get("Numbers").toString().isEmpty()){
                     Delete_rows.add(list_1); 
                     del = true;
                  }     
              }
              else { 
                 Delete_rows.add(list_1); 
                 del = true;
              }
          }
          else {
              Delete_rows.add(list_1);
              del = true;
          }
          //Проверяем на дубликаты
         if (!del){ 
             int countD=0;
            for (Object list_2:Data){
                
            HashMap list_HM_2 = (HashMap)list_2;
            
            if (!list_HM_1.get("ID").toString().equals(list_HM_2.get("ID").toString())){
                if (list_HM_2.get("LotCode")!=null){
                    if (list_HM_1.get("LotCode").toString().equals(list_HM_2.get("LotCode").toString())){
                        if (list_HM_1.get("Numbers")!= null & list_HM_2.get("Numbers")!= null){
                            String[] item1 = list_HM_1.get("Numbers").toString().split(",");
                            String[] item2 = list_HM_2.get("Numbers").toString().split(",");
                            boolean isEqual = Arrays.equals(item1, item2);
                            if (isEqual){
                               if(list_HM_2.get("Извещение")!=null ){
                                   if (list_HM_2.get("Извещение").toString().equals("0")){
                                       if (!testDelArray(Data_rows,list_2,"MySQL")){
                                              Delete_rows.add(list_2); 
                                             
                                       }  
                                               // del = true;
                                   }
                                   else if (list_HM_1.get("Извещение") != null){
                                       if (list_HM_1.get("Извещение").toString().equals("0")){
                                         Delete_rows.add(list_1);
                                         
                                         del = true;
                                       }  
                                   }
                                   else {
                                       Delete_rows.add(list_1);
                                       
                                       del = true;
                                   }
                               }
                               else{
                                   if (!testDelArray(Data_rows,list_2,"MySQL")){
                                              Delete_rows.add(list_2); 
                                             
                                       } 
                                  
                                  //del = true;
                               }
                            }
                            
                        }
                    }
                }    
            }
            countD++;
            }
          //System.out.println(list_HM_1.get("ID").toString()+"  "+ countD);
       }
        if (!del){
         Data_rows.add(list_1);   
        } 
      }     
      
      HashMap MYSQL_Data_Hash=Utils.Utility.ArrayList_To_HashMap(Data_rows, "ID");
      for (Object row:Delete_rows){
          HashMap row_h = (HashMap)row;
          if (MYSQL_Data_Hash.containsKey(row_h.get("ID").toString())){
              MYSQL_Data_Hash.remove(row_h.get("ID").toString());
          }
      }
      ArrayList Data_Rows_m = new ArrayList<>(MYSQL_Data_Hash.values());
          result.put("Data", Data_Rows_m);
          result.put("Delete", Delete_rows);     
   
   return result;
  } 
  /**
   * 
   * @param Sql_data - Данные mysql
   * @param RQ_Data - Данный MSSQL
   * @return Выводит результат по сравнению таблиц на двух серверах
   */ 
   public HashMap JoinData(ArrayList Sql_data,ArrayList RQ_Data){
      HashMap result= new HashMap(); 
      long start=System.currentTimeMillis();
      
      ArrayList New_SQL_Data= new ArrayList();
      ArrayList New_RQ_Data = new ArrayList();
      
      ArrayList UPDATE_SQL_Data= new ArrayList();
      ArrayList UPDATE_RQ_Data= new ArrayList();
      
      ArrayList Delete_RQ_Data = new ArrayList();
      ArrayList Delete_SQL_Data = new ArrayList();
      
      ArrayList Fields= new ArrayList();
      Fields.add("Name");
      Fields.add("Customer");
      Fields.add("Spc");
      Count.put("MySQL",Sql_data.size());
      Count.put("MSSQL",RQ_Data.size());
      log_text("Обьединение таблиц..." + ServerDate.getDB_STR());
      
      
      
      log_text("Поиск новых и обновленных строк для сервера mySQL" + ServerDate.getDB_STR());
      log_text("Проверка дубликатов для сервера mySQL" + ServerDate.getDB_STR());
      HashMap clearDat = ClearDataFraim(Sql_data);      ArrayList delRows  = (ArrayList)clearDat.get("Delete");
      log_text("Дублированно "+String.valueOf(delRows.size())+"  строк " + ServerDate.getDB_STR());
      log_text("Проверка дубликатов для сервера RQ" + ServerDate.getDB_STR());
      HashMap clearDatRQ = ClearDataFraimRQ(RQ_Data,"RQ");
      ArrayList delRowsRQ  = (ArrayList)clearDatRQ.get("Delete");
      log_text("Дублированно "+String.valueOf(delRowsRQ.size())+"  строк " + ServerDate.getDB_STR());
      Sql_data = (ArrayList)clearDat.get("Data");
      RQ_Data = (ArrayList)clearDatRQ.get("Data");
      
      result.put("Delete_SQL", delRows);
      result.put("Delete_RQ", delRowsRQ);
      
      HashMap RQ_Data_Hash=Utils.Utility.ArrayList_To_HashMap(RQ_Data, "Код");
      HashMap MYSQL_Data_Hash=Utils.Utility.ArrayList_To_HashMap(Sql_data, "ID");
      
       for (Object msql:Sql_data){
           boolean ex=false;
           boolean ex_up=false;
           HashMap temp=(HashMap)msql;
           if (RQ_Data_Hash.containsKey(temp.get("ID").toString())){
               HashMap tempRQ=(HashMap)RQ_Data_Hash.get(temp.get("ID").toString());
               //Проверяем на наличие кода партии заказа 
               if (!temp.get("LotCode").toString().equals("0") & !temp.get("LotCode").toString().equals("")){
                 //Проверяем что код партии извещения в RQ не равен null  
                if (tempRQ.get("КодПартииИзвещенияRQ")!=null){ 
                    if (!tempRQ.get("КодПартииИзвещенияRQ").toString().equals("0")){ // Проверяем что значение не равно 0
                      if (temp.get("Извещение")!=null){
                             if (!temp.get("Извещение").toString().equals(tempRQ.get("КодПартииИзвещенияRQ").toString())){
                                 temp.put("Извещение", tempRQ.get("КодПартииИзвещенияRQ").toString());
                                         if (tempRQ.get("Включить")!=null){
                                              temp.put("Use", tempRQ.get("Включить").toString());
                                             }
                                         ex_up=true;
                                 
                                 } 
                       }  else{
                                temp.put("Извещение", tempRQ.get("КодПартииИзвещенияRQ").toString());
                                         if (tempRQ.get("Включить")!=null){
                                              temp.put("Use", tempRQ.get("Включить").toString());
                                             }
                                         ex_up = true;
                                
                      }
                      //Проверяем одиноковость содеожимого колонок код заказа и номера
                      if (!temp.get("LotCode").toString().equals(tempRQ.get("КодПартииЗаказаRQ").toString())){
                          temp.put("LotCode", tempRQ.get("КодПартииЗаказаRQ").toString());
                          ex_up = true;
                          //UPDATE_SQL_Data.add(temp);
                      }
                      if (!temp.get("Numbers").toString().isEmpty()){
                          if (!temp.get("Numbers").toString().equals(tempRQ.get("НомераИзделий").toString())){
                              temp.put("Numbers", tempRQ.get("НомераИзделий").toString());
                              ex_up = true;
                          }
                      }
                    }
                   }
                //******************************************************************************************
        
                   ex=true;
               }
               else {
                   Delete_SQL_Data.add(temp);
                   
               }
              }
              if (ex_up){
                UPDATE_SQL_Data.add(temp); 
              }
           
              if (!ex){
                  if (!temp.get("LotCode").toString().equals("0") & !temp.get("LotCode").toString().equals("")){
                     HashMap temp2= new HashMap();
                     temp2.put("Код", temp.get("ID").toString());
                     temp2.put("КодПартииЗаказаRQ",temp.get("LotCode").toString());
                     temp2.put("НомераИзделий", temp.get("Numbers").toString());
                     temp2.put("Количество", temp.get("Count").toString());
                     New_RQ_Data.add(temp2);
                  }
              }
      
       }
  log_text("Новых строк " +New_RQ_Data.size()+"Обновлено строк "+UPDATE_SQL_Data.size()+"   "+ ServerDate.getDB_STR());  
  log_text("Удалено строк " +Delete_SQL_Data.size()); 
  log_text("Поиск новых и обновленных строк для сервера MSSQL" + ServerDate.getDB_STR());       
       for (Object rq:RQ_Data){
           HashMap tempRQ=(HashMap)rq;
           boolean ex1=false;
           if (MYSQL_Data_Hash.containsKey(tempRQ.get("Код").toString())){
               ex1=true; 
           }
    
           if (!ex1){
                  log_text("Добавлена запись "+tempRQ.get("Код").toString());
                  boolean ex_rq_new = true;
                  HashMap temp2= new HashMap();
                  temp2.put("ID",tempRQ.get("Код").toString());
                    if (tempRQ.get("КодПартииЗаказаRQ")!=null){
                        temp2.put("LotCode",tempRQ.get("КодПартииЗаказаRQ").toString());
                    }
                    else {
                        ex_rq_new = false;
                    }
                    if (tempRQ.get("НомераИзделий")!=null & !tempRQ.get("НомераИзделий").toString().isEmpty()){
                        temp2.put("Numbers",tempRQ.get("НомераИзделий").toString());
                    }
                    else {
                        ex_rq_new = false;
                    }
                    if (tempRQ.get("Количество")!=null){
                        temp2.put("Count",tempRQ.get("Количество").toString());
                    }
                    else {
                       temp2.put("Count","0"); 
                    }
                  GetElementsArray t = new GetElementsArray("mySql","Извещение");
                  HashMap usl = new HashMap();
              if (ex_rq_new ) {   
                  usl.put("Code", tempRQ.get("КодПартииЗаказаRQ").toString());
                 
               try {
                   ArrayList tempD=t.GetArray(usl, Fields, 0, 1);
                   
                   if (tempD.size()>0){
                       HashMap dd=(HashMap)tempD.get(0);
                       temp2.put("Lot",dd.get("Name"));
                       temp2.put("Customer",dd.get("Customer"));
                       temp2.put("Nomeklature",dd.get("Spc"));
                       
                   }
                   else {
                       temp2.put("Lot","");
                       temp2.put("Customer","");
                       temp2.put("Nomeklature","");
                   }
                   temp2.put("_Date",ServerDate.get());
                   temp2.put("Use","0");
                   temp2.put("Notice","");
                   temp2.put("Извещение","0");
                   temp2.put("Protokol_ID","0");
                   New_SQL_Data.add(temp2);
               } catch (SQLException ex) {
                   Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
               }
              } 
              else {
                 log_text("Номера отсутсвуют "+tempRQ.get("Код").toString()); 
                 //Добавить в список на удаление
              }
           }
       }
       log_text("Новых строк " +New_SQL_Data.size()+"   "+ ServerDate.getDB_STR());       
       result.put("RQ", New_RQ_Data);
       result.put("SQL", New_SQL_Data);
       result.put("UPDATE_SQL", UPDATE_SQL_Data);
       if (!result.containsKey("Delete_SQL")) result.put("Delete_SQL", new ArrayList());
       if (Delete_SQL_Data.size()>0){
           ArrayList temp = (ArrayList) result.get("Delete_SQL");
           temp.addAll(Delete_SQL_Data);
           result.put("Delete_SQL", temp);
       }
       
       
       long stop=System.currentTimeMillis()-start;
        log_text("Обьединение таблиц "+TableNames.get(TableSql).toString()+" "+stop+" мс");
        result.put("LOG", log);
        
       return result;
   }
   
   
    public ArrayList getDataRQ(){
        ArrayList result= new ArrayList();
        long start=System.currentTimeMillis();
        GetElementsArray t= new GetElementsArray("MSSql",TableNames.get(TableSql).toString());
        try {
            result=t.GetArray(null, null, 0, 0);
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
        long stop=System.currentTimeMillis()-start;
        System.out.println("MSSQL "+TableNames.get(TableSql).toString()+" "+stop+" мс");
        return result;
    }
    public ArrayList getDataSQL(){
        ArrayList result= new ArrayList();
        long start=System.currentTimeMillis();
        GetElementsArray t= new GetElementsArray("mySql",TableSql);
        try {
            result=t.GetArray(null, null, 0, 0);
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
        long stop=System.currentTimeMillis()-start;
        System.out.println("mySQL "+TableNames.get(TableSql).toString()+" "+stop+" мс");
        return result;
    }
     public int GetTimer(){
        GetElementsArray t = new GetElementsArray("mySql","synctablesrq",ControlServer);
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        usl.put("Name", TableSql);
        int result=0;
        try {
            Vector data= t.GetElementsHashMapDesc(usl, null, 0, 0);
            HashMap datat= (HashMap)data.get(0);
            result=Integer.parseInt(datat.get("Timer").toString());
            
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
  
    public void SetStatus(String status){
        SaveIntoBase t= new SaveIntoBase("mySql","synctablesrq",ControlServer);
        HashMap data= new HashMap();
        data.put("Status", status);
        HashMap usl = new HashMap();
        usl.put("Name", TableSql);
        try {
            t.update(usl, data);
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public String GetStatus(){
        GetElementsArray t = new GetElementsArray("mySql","synctablesrq",ControlServer);
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        usl.put("Name", TableSql);
        String result="Stop";
        try {
            Vector data= t.GetElementsHashMapDesc(usl, null, 0, 0);
            HashMap datat= (HashMap)data.get(0);
            result=datat.get("Status").toString();
            
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
     public boolean GetWork(){
        GetElementsArray t = new GetElementsArray("mySql","synctablesrq",ControlServer);
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        usl.put("Name", TableSql);
        boolean result=false;
        try {
            Vector data= t.GetElementsHashMapDesc(usl, null, 0, 0);
            HashMap datat= (HashMap)data.get(0);
            result=datat.get("Work").toString().equals("true");
            
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
    public void setWork(boolean work){
        SaveIntoBase t= new SaveIntoBase("mySql","synctablesrq",ControlServer);
        HashMap data= new HashMap();
        if (work){
            data.put("Work", "true");
        }
        else {
           data.put("Work", "false"); 
        }
        HashMap usl = new HashMap();
        usl.put("Name", TableSql);
        try {
            t.update(usl, data);
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public void ClearSQLTable(){
        SaveIntoBase t = new SaveIntoBase("mySql",TableSql);
        try {
            t.Trancate();
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
       public void ClearRQTable(){
        SaveIntoBase t = new SaveIntoBase("MSSql",TableNames.get(TableSql).toString());
        try {
            t.DeleteAll();
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public HashMap getTableFields(){
        HashMap result= new HashMap();
        try {
           String msTable = TableNames.get(TableSql).toString();
           // Безопасно добавляем новые колонки из MSSQL в MySQL при расхождении схем
           BDService bd = new BDService("mySql");
           ArrayList schemaLog = bd.ensureTargetColumnsMatchSource(NPK2ServerConstants.MSSQL_Server, MainServer, msTable, TableSql, "MSSql");
           if (schemaLog != null && !schemaLog.isEmpty()) {
               log.addAll(schemaLog);
               Loging.MS_DB_LOG(MainServer, ControlServer, "Схема " + TableSql, StringUtils.join(schemaLog, "\n"));
           }

           GetElementsArray t = new GetElementsArray("MSSql", msTable);
           GetElementsArray t1 = new GetElementsArray("mySql", TableSql);
           ArrayList tempMS=t.GetColumnNames();
           ArrayList tempSql=t1.GetColumnNames();

           HashMap<String, String> sqlByLower = new HashMap<String, String>();
           for (Object sObj : tempSql) {
               if (sObj != null) {
                   String sName = sObj.toString();
                   sqlByLower.put(sName.toLowerCase(), sName);
               }
           }

           for (Object mObj : tempMS) {
               if (mObj == null) continue;
               String mName = mObj.toString();
               String matchedSql = sqlByLower.get(mName.toLowerCase());
               if (matchedSql != null) {
                   result.put(mName, matchedSql);
               }
           }

           // Если таблицы сопоставлены позиционно и остались несопоставленные колонки при равном размере
           if (result.size() < tempMS.size() && tempMS.size() == tempSql.size()) {
               for (int i = 0; i < tempMS.size(); i++) {
                   String mName = tempMS.get(i).toString();
                   if (!result.containsKey(mName)) {
                       result.put(mName, tempSql.get(i).toString());
                   }
               }
           }

           if (tempMS.size() != tempSql.size()) {
               log_text("INFO: После проверки схемы сопоставлено колонок " + result.size() + " (MSSQL=" + tempMS.size() + ", MySQL=" + tempSql.size() + ")");
           }
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
 
    private Vector ChangeFields(ArrayList Data){
       Vector data=new Vector(ChangeFieldsAR(Data));
       return data; 
    }
    private ArrayList ChangeFieldsAR(ArrayList Data){
       ArrayList data=new ArrayList();
        Iterator it= Data.iterator();
        while(it.hasNext()){
            HashMap temp=(HashMap)it.next();
            HashMap out= new HashMap();
            Set gg=temp.keySet();
            Object[] te=gg.toArray();
            for (Object key:te){
              if (temp.get(key)!=null){
                 String Kkey;
                     if (temp.get(key).toString().contains("'")){
                            Kkey=temp.get(key).toString().replaceAll("'", "*");  
                        }
                    else {
                       Kkey= temp.get(key).toString();
                     }    
                Object mapped = TableFields.get(key);
                    if (mapped != null) out.put(mapped.toString(), Kkey);
              }
              else {
               Object mapped = TableFields.get(key);
               if (mapped != null) out.put(mapped.toString(), temp.get(key));   
              }
            } 
            data.add(out);
        } 
       return data; 
    }
    /**
     * Удаление строк из таблицы синхронизации для mysql
     * @param Data
     * @return 
     */
    public boolean DeleteSql(ArrayList Data){
        boolean result= false;
        SaveIntoBase t = new SaveIntoBase("mySql",TableSql);
        for (Object rec:Data){
            HashMap temp=(HashMap)rec;
            HashMap usl = new HashMap();
            usl.put("ID", temp.get("ID").toString());
            try {
                t.delete(usl);
            } catch (SQLException ex) {
                Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        
        return result; 
    }
    /**
     * Удаляет записи из таблицы RQ
     * @param Data
     * @return 
     */
    public boolean DeleteRQ(ArrayList Data){
        boolean result= false;
        SaveIntoBase t = new SaveIntoBase("MSSql",TableNames.get(TableSql).toString());
        for (Object rec:Data){
            HashMap temp=(HashMap)rec;
            HashMap usl = new HashMap();
            usl.put("Код", temp.get("Код").toString());
            try {
                t.deleteRQ(usl);
            } catch (SQLException ex) {
                Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        
        return result; 
    } 
    
    public boolean UpdateSql(ArrayList Data){
        boolean result= false;
        SaveIntoBase t = new SaveIntoBase("mySql",TableSql);
        for (Object rec:Data){
               HashMap temp=(HashMap)rec;
               HashMap usl = new HashMap();
               usl.put("ID", temp.get("ID").toString());
            try {
                t.update(usl, temp);
            } catch (SQLException ex) {
                Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
            }
           } 
     return result;   
    }
    public boolean writeSql(ArrayList Data){
        boolean result= false;
        SaveIntoBase t = new SaveIntoBase("mySql",TableSql);
        try {
           for (Object rec:Data){
               t.insert((HashMap)rec);
           } 
           //result= t.insertByBlockPR(Data, 50);
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
    public boolean writeMSSQL(Vector Data){
       boolean result= false; 
       SaveIntoBase t = new SaveIntoBase("MSSql",TableNames.get(TableSql).toString());
       try {
           result= t.insert(Data);
        } catch (SQLException ex) {
            Logger.getLogger(SyncLots.class.getName()).log(Level.SEVERE, null, ex);
        }
       
      return result;  
    }
   public boolean writeAll(ArrayList Data){
      boolean result= false; 
      if (Target.equals("mySql") & Source.equals("MSSql")){
          result=writeSql(ChangeFieldsAR(Data));
      }
      else if(Target.equals("MSSql") & Source.equals("mySql")) {
          Vector data=ChangeFields(Data);
          result=writeMSSQL(data); 
          
      }
      
      
      return result; 
   } 
}
