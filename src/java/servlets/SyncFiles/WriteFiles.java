/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.SyncFiles;


import java.sql.SQLException;
import java.util.HashMap;
import servlets.SyncFiles.iintefaces.SyncFilesWrite;
import servlets.programs.programs;
import servlets.service.LogError;
import Utils.ServerDate;

/**
 *
 * @author dima
 */
public  abstract class WriteFiles implements SyncFilesWrite{
     protected final HashMap filename;
    protected  HashMap machine;
    protected  final String path;
    protected  final String Name;
    protected  final String ProgramID;
   protected  WriteFiles(HashMap file,String ID){
        this.filename=file;
        ProgramID=ID;
         path=filename.get("Path").toString();
        Name=filename.get("Name").toString();
        
         try {
             programs pr = new programs();
             machine=pr.getMachine(ProgramID);
         } catch (SQLException ex) {
            
         }
    }
   
     protected abstract boolean UpdateTable(); 
     protected  String GetCurrentDate(){
         return ServerDate.get();
     }
     protected  void ErrorSend(String Mes){
         LogError log = new LogError();
           log.ErrorLog(Mes);
           log.ErrorMail(Mes);
           servlets.portal.MonitorService.logEvent("WriteFiles", "ERROR", "write",
                   servlets.portal.PortalUtil.truncate(Mes, 900), "", 0);
     }
    
}
