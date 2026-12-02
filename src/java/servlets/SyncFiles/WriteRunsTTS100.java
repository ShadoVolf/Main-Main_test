/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.SyncFiles;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.GetElementsArray;
import servlets.service.Loging;
import servlets.service.SaveIntoBase;
import Utils.ServerDate;

/**
 *
 * @author dima
 */
public class WriteRunsTTS100 extends WriteRunsFiles{

    public WriteRunsTTS100(HashMap file, String ID, String[] Tables) {
        super(file, ID, Tables);
    }

    @Override
    public boolean Copy() {
        boolean f= true;
       GetElementsArray tt = new GetElementsArray("Access","ProductionTest");
            HashMap usl = new HashMap();
            usl.put("Sort", "0");
           
            HashMap Fields=tt.GetColumnNames(conn, usl);
            Fields.put("Runs_ID", "INTEGER(11)");
            SaveIntoBase sav = new SaveIntoBase("mySql","Runs_"+"ProductionTest");
            try {
     
                f=sav.create(Fields,"HEAP");
                
                Vector sqldata=tt.GetElementsHashMap(usl,null,0,0, conn);
                sav.delete("Runs_ID", Runs_ID);
                for (Iterator it1 = sqldata.iterator(); it1.hasNext();) {
                    HashMap sqldata1 = (HashMap)it1.next();
                    sqldata1.put("Runs_ID", Runs_ID);   
                }
                f=sav.insertByBlock(sqldata,500);
             if (sqldata.size()>0){   
               
                int P_ID0=0;
                int P_ID1=0;
            for (Iterator it = sqldata.iterator(); it.hasNext();) {
                HashMap sqldata1 = (HashMap)it.next();
                if (sqldata1.get("ChamberNum").toString().equals("0")){
                    if (Integer.valueOf(sqldata1.get("ProductionTestID").toString())>P_ID0){
                        P_ID0=Integer.valueOf(sqldata1.get("ProductionTestID").toString());
                    }
                  
                }
               if (sqldata1.get("ChamberNum").toString().equals("1")){
                    if (Integer.valueOf(sqldata1.get("ProductionTestID").toString())>P_ID1){
                        P_ID1=Integer.valueOf(sqldata1.get("ProductionTestID").toString());
                    }
                  
                } 
                
            }
            GetElementsArray tt1 = new GetElementsArray("Access","MeasResults");
            String[] Chambers={"0","1"};
            for (String chamber:Chambers){
            HashMap usl1 = new HashMap();
            usl1.put("Sort", "0");
            if (chamber.equals("0")){
            usl1.put("ProductionTestID", String.valueOf(P_ID0));
            }
            else if(chamber.equals("1")){
            usl1.put("ProductionTestID", String.valueOf(P_ID1));    
            }
            HashMap Fields1=tt1.GetColumnNames(conn, usl1);
            Fields1.put("Runs_ID", "INTEGER(11)");
            SaveIntoBase sav1 = new SaveIntoBase("mySql","Runs_"+"MeasResults");
            Vector sqldataM=tt1.GetElementsHashMap(usl1,null,0,0, conn);
             if (chamber.equals("0")){
                 f=sav1.create(Fields1,"HEAP"); 
                 sav1.delete("Runs_ID", Runs_ID);
             }
             for (Iterator it1 = sqldataM.iterator(); it1.hasNext();) {
                    HashMap sqldataM1 = (HashMap)it1.next();
                    sqldataM1.put("Runs_ID", Runs_ID);   
                }
                f=sav1.insertByBlock(sqldataM,500);
             }  
           
             } 
              conn.close();
                HashMap log = new HashMap();
                log.put("LogType","Sync_LOG");
                log.put("ID", ProgramID);
                log.put("Type", machine.get("Type").toString());
                log.put("Message", "Обновлен Run файл "+Name);
                log.put("IP", machine.get("IP").toString());
                log.put("Date", ServerDate.get());
                Loging log1 = new Loging();
                log1.Log(log);
            } catch (Exception ex) {   
                String Mes="Ошибка копирование таблицы "+"ProductionTest"+" Program ID "+ProgramID;
                ErrorSend(Mes);
            try {
                conn.close();
            } catch (SQLException ex1) {
               String Mes1="Ошибка закрытия соединения Program ID "+ProgramID;
                ErrorSend(Mes); 
            }
            }
            
        UpdateTable();
        return f;
    }
    
}
