/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Sync;

import Utils.SplitString;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import servlets.service.Loging;

/**
 * Запускает таймер синхронизации серверов mySQL
 * @author dima
 */
public class DB_SYNC_SERVER_Timer {
   
    
    public void RunTimer(HashMap MainServer, HashMap ControlServer, HashMap SlaveServer, ArrayList TableData, HashMap ServerData) throws ParseException, InterruptedException{
        ScheduledExecutorService ses = Executors.newScheduledThreadPool(1); 
        ScheduledFuture<?> scheduledFuture = null;
        DB_SYNC_SERVER server= new DB_SYNC_SERVER(MainServer, ControlServer, SlaveServer, TableData,ses);
        if (server.getStatus().equals("Stop")){
                 String StartTime=ServerData.get("Start_Time").toString();
                 String Sync_Timer=ServerData.get("Sync_Timer").toString();
                 server.setStatus("Run");
                 SimpleDateFormat formater= new SimpleDateFormat("HH:mm");
                 Date startTime=formater.parse(StartTime);
                 Date current= new Date();
                 current.setHours(startTime.getHours());
                 current.setMinutes(startTime.getMinutes());
                 long defTime=24*60*60*1000-(new Date().getTime()-current.getTime());
                 //long timer=Integer.valueOf(Sync_Timer)*24*60*60*1000;
                 long timer=Integer.valueOf(Sync_Timer)*60*60*1000;
                 scheduledFuture = ses.scheduleWithFixedDelay(server, 0, timer, TimeUnit.MILLISECONDS);
                 ArrayList log= new ArrayList();
                 log.add("Сервер IP "+SlaveServer.get("IP").toString());
                 log.add("Время старта "+StartTime);
                 log.add("Периодичность "+Sync_Timer+" ч.");
                 Loging.DB_LOG(MainServer, ControlServer,"Запуск таймера синхронизации сервера IP "+SlaveServer.get("IP").toString(), SplitString.ArrayToString(log, "\n"));
        
        }
        else {
            System.out.println("Сбой запуска синхронизации IP "+SlaveServer.get("IP").toString());
            Loging.DB_LOG(MainServer, ControlServer,"Сбой запуска синхронизации IP "+SlaveServer.get("IP").toString(), "Сервер уже запущен...");
        }
       /*   boolean run=server.getStatus().equals("Run");
         
              while (run) {
                     Thread.sleep(10000);
                     run=server.getStatus().equals("Run");
                   if (!run){
                     System.out.println("Синхронизация сервера mySQL IP "+SlaveServer.get("IP").toString() +" Остановлена");
                     scheduledFuture.cancel(true);
                     ses.shutdown();   
                   }  
                  
             }      
        */
        
        
        
    }
            
    
}
