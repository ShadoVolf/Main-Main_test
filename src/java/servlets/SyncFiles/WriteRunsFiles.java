/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.SyncFiles;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import servlets.service.Connect.ConnectAccess;
import servlets.service.SaveIntoBase;



/**
 *
 * @author dima
 */
public abstract class WriteRunsFiles extends WriteFiles{
 protected Connection conn;
 protected String Runs_ID;
 protected String[] tables;
    protected  WriteRunsFiles(HashMap file, String ID,String[] Tables) {
        super(file, ID);
        Runs_ID=file.get("File_ID").toString();
        tables=Tables;
         try {
            conn=ConnectAccess.ConnectAccessFile(path, Name);    
        } catch (SQLException ex) {
            String Mes="Не удается открыть файл данных путь "+ path+" файл "+Name+" установка "+ID+" тип установки "+machine.get("Name").toString()+" File_ID "+filename.get("ID").toString();
           ErrorSend(Mes);
           
        }
    }

 @Override
 protected boolean UpdateTable(){
     boolean f= false;
   HashMap usl = new HashMap();
   usl.put("ID", Runs_ID); 
   HashMap temp = new HashMap();
   temp.put("MD5", filename.get("MD5").toString());
   temp.put("Size", filename.get("Size").toString());
   temp.put("Date", GetCurrentDate());
   SaveIntoBase ss= new SaveIntoBase("mySql","Run_files");
     try {
         f=ss.update(usl, temp);
     } catch (SQLException ex) {
       String Mes="Ошибка обновления таблицы Run_files файл"+Name+" установка "+ProgramID;
       ErrorSend(Mes);
     }
     return f;
}  

    
    
}
