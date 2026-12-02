 /*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Sync.MSSQL;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;


/**
 *
 * @author dima
 */
public class SyncLotTimer {

    
    public void RunTimer(String Table) throws InterruptedException{
         ScheduledExecutorService ses = Executors.newScheduledThreadPool(1); 
         ScheduledFuture<?> scheduledFuture;
         int time;
         SyncLots lot;
         if (Table.equals("LotRK")){
            LotsRKSyncRun work = new LotsRKSyncRun(Table,ses); 
       
              lot= new SyncLots(Table,"mySql","MSSql",false);
              lot.SetStatus("Run");
                time=lot.GetTimer();
                
                 scheduledFuture = ses.scheduleWithFixedDelay(work, 0, time, TimeUnit.MINUTES);       
               
         }
         else {
            SyncLotsRun work = new SyncLotsRun(Table,ses);
           
           lot= new SyncLots(Table);
           lot.SetStatus("Run");
           time=lot.GetTimer();
           scheduledFuture = ses.scheduleWithFixedDelay(work, 0, time, TimeUnit.MINUTES);
         }
        
         
    }
 
}
