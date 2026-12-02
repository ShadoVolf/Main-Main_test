/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Sync.MSSQL;

import Admin.DB.Write.SaveIntoBase;
import Utils.Utility;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;
import Admin.Servers.ServerDate;
import java.sql.SQLException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.lang.StringUtils;
import servlets.service.Loging;

/**
 *
 * @author dima
 */
public class LotsRKSyncRun implements Runnable {
    
 private final String Table;
 private ArrayList log;
 private ScheduledExecutorService Sheduler;
   public LotsRKSyncRun(String TableName,ScheduledExecutorService sheduler){ 
        Table=TableName;
        log= new ArrayList();
        Sheduler=sheduler;
   }
   public void log_text(String mes){
       log.add(mes);
       System.out.println(mes);
   }
    @Override
    public void run() {
        SyncLots lot=new SyncLots(Table,"mySql","MSSql",false);
        if(lot.GetStatus().equals("Run")){
       log_text("Начата синхронизация таблицы "+Table+"  "+ServerDate.getDB_STR());
       long start=System.currentTimeMillis(); 
        if (!lot.GetWork()){
            try {
                lot.setWork(true);
                log_text("Проверка состояния синхронизации таблицы ");
                HashMap currentTable=lot.getTablesSyncOptions(Table);
                log_text("Статус синхронизации "+currentTable.get("Sync_Status"));
                        log_text("Получение данных таблиц и их обьединение");
                        HashMap Data=lot.JoinData(lot.getDataSQL(), lot.getDataRQ());
                        log.addAll((ArrayList)Data.get("LOG"));
                        ArrayList d=(ArrayList)Data.get("SQL");
                        ArrayList sql_delete = (ArrayList)Data.get("Delete_SQL");
                        log_text("Удаление строк из таблицы mySQL строк "+sql_delete.size());
                        lot.DeleteSql(sql_delete);
                        ArrayList rq_delete =(ArrayList)Data.get("Delete_RQ");
                        log_text("Удаление строк из таблицы RQ строк "+sql_delete.size());
                        lot.DeleteRQ(rq_delete);
                        log_text("Добавление строк в таблицу mySQL строк "+d.size());
                        lot.writeSql(d);
                        log_text("Обновление таблицы mySQL строк "+((ArrayList)Data.get("UPDATE_SQL")).size());
                        lot.UpdateSql((ArrayList)Data.get("UPDATE_SQL"));
                        Vector rq=Utility.ArrayListToVector((ArrayList)Data.get("RQ"));
                        log_text("Добавление строк в таблицу MSSQL строк "+rq.size());
                        lot.writeMSSQL(rq);
                        log_text("Освобождение таблицы");
                        long stop=System.currentTimeMillis()-start;
                        log_text("Завершена синхронизация "+Table+"  Время выполнения  "+String.valueOf(stop)+"   "+ServerDate.getDB_STR());
                        currentTable.put("Duration", String.valueOf(stop));
                        currentTable.put("Sync_Status", "100");
                        currentTable.put("LastSync",ServerDate.getDB_STR());
                        currentTable.put("Work","false");
                        SaveIntoBase st= new SaveIntoBase("mySql","synctablesrq",lot.getControlServer());
                        HashMap usl = new HashMap();
                        usl.put("Name", Table);
                        st.UpdatePR(usl, currentTable,"control");
                        Loging.MS_DB_LOG(lot.getMainServer(), lot.getControlServer(), "Синхронизация таблицы "+Table, StringUtils.join(log, "\n"));
            } catch (SQLException ex) {
                Logger.getLogger(LotsRKSyncRun.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
        else {
            try {
                Loging.MS_DB_LOG(lot.getMainServer(), lot.getControlServer(), "Остановка синхронизации "+Table, StringUtils.join(log, "\n"));
                Sheduler.awaitTermination(30, TimeUnit.SECONDS);
                Sheduler.shutdown();
            } catch (InterruptedException ex) {
                Logger.getLogger(LotsRKSyncRun.class.getName()).log(Level.SEVERE, null, ex);
            }
            
        }
    }
    
}
