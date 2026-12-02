/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Sync.MSSQL;

import Admin.Servers.ServerDate;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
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
public class SyncLotsRun implements Runnable {

   private final String Table;
   private ScheduledExecutorService Sheduler;
   private ArrayList log;
   public SyncLotsRun(String TableName,ScheduledExecutorService sheduler){
  Sheduler=sheduler;
   Table=TableName;
   log= new ArrayList();
   }
    
    @Override
    public void run() {
        
       SyncLots lot=new SyncLots(Table);
      if(lot.GetStatus().equals("Run")){  
       log.add("Begin "+Table+"  "+ServerDate.get());
        if (!lot.GetWork()){
           try {
               lot.setWork(true);
               HashMap CurrentTable=lot.getTablesSyncOptions(Table);
                  log=lot.AddRowIndex(Table, CurrentTable, CurrentTable.get("Sync_Type").toString()); 
               
               log.add("End "+Table+"   "+ServerDate.get());
               Loging.MS_DB_LOG(lot.getMainServer(), lot.getControlServer(),"Синхронизация таблицы "+Table, StringUtils.join(log, "\n"));
           } catch (SQLException ex) {
               Logger.getLogger(SyncLotsRun.class.getName()).log(Level.SEVERE, null, ex);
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
