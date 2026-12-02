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
import servlets.service.GetElementsArray;
import servlets.service.Loging;
import servlets.service.SaveIntoBase;
import Utils.ServerDate;

/**
 *
 * @author dima
 */
public class WriteRunsW2200 extends WriteRunsFiles{

    public WriteRunsW2200(HashMap file, String ID,String[] Tables) {
        super(file, ID,Tables);
    }
    

    @Override
    public boolean Copy() {
        boolean f= false;
try {
        for (String table : tables) {
            GetElementsArray tt = new GetElementsArray("Access",table);
            HashMap usl = new HashMap();
            usl.put("Sort", "0");
           
            HashMap Fields=tt.GetColumnNames(conn, usl);
            Fields.put("Runs_ID", "INTEGER(11)");
            SaveIntoBase sav = new SaveIntoBase("mySql","Runs_"+table);
            
                if (table.equals("Setup File Headers")){
                 f=sav.create(Fields,"MyISAM");   
                }
                else {
                f=sav.create(Fields,"HEAP");
                }
                Vector sqldata=tt.GetElementsHashMap(usl,null,0,0, conn);
                sav.delete("Runs_ID", Runs_ID);
                for (Iterator it1 = sqldata.iterator(); it1.hasNext();) {
                    HashMap sqldata1 = (HashMap)it1.next();
                    sqldata1.put("Runs_ID", Runs_ID);   
                }
                f=sav.insertByBlock(sqldata,500);
                    
                
            } 
               conn.close();
                UpdateTable();
                HashMap log = new HashMap();
                log.put("LogType","Sync_LOG");
                log.put("ID", ProgramID);
                log.put("Type", machine.get("Type").toString());
                log.put("Message", "Обновлен Run файл "+Name);
                log.put("IP", machine.get("IP").toString());
                log.put("Date", ServerDate.get());
                Loging log1 = new Loging();
                log1.Log(log);  
        }
      catch (Exception ex) {
                try {
                    conn.close();
                } catch (SQLException ex1) {
                   String Mes="Ошибка закрытия соединения с временным файлом";
                ErrorSend(Mes); 
                }
                String Mes="Ошибка копирование Run файла "+Name+" Program ID "+ProgramID;
                ErrorSend(Mes);
            }
                                  
        return f;
    }
    
}
