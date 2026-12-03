/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.SyncFiles;

import Admin.DB.Connect.Connect;
import Utils.dbf.DbfException;
import Utils.dbf.DbfReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;

import servlets.Options.NPK2ServerConstants;
import servlets.programs.programs;
import servlets.service.LogError;
import servlets.service.Loging;
import servlets.service.Mail;
import servlets.service.SaveIntoBase;
import Utils.ServerDate;

/**
 *
 * @author User
 */
public class MdtWrite  {
    private final HashMap filename;
    private HashMap machine;
    private String dbf;
    private final String ProgramID;
    private String path;
    private String Name;
    private String serverName;
    MdtWrite(HashMap file,String ID,String ServerName){
       this.filename=file;
        ProgramID=ID;
        machine= new HashMap();
        path=filename.get("Path").toString();
        Name=filename.get("Name").toString();
        serverName=ServerName;
        try {
            programs  pr = new programs();
            machine=pr.getMachine(ProgramID);
        } catch (SQLException ex) {
            
        }


        
    }
    

    private boolean renameFile(String FileName,String filtr){
        boolean f2=false;
       File f = new File(path+"/"+FileName);
       if (f.exists()){
           while (!f2){
       String filenamedbf=FileMask.getPointIndex(FileName)+filtr;
       File f1 = new File(path+"/"+filenamedbf);
       f2=f.renameTo(f1);
       if (!f2){
               try {
                   Thread.sleep(5000);
               } catch (InterruptedException ex) {
                   
               }
       }
       else {
          dbf=filenamedbf; 
       }
           }
       }
       
       return f2;
       
    }
   public boolean writeTransat(){
       InputStream inputStream=null;
       DbfReader reader = null;
       boolean f=false;
       int count = 0;
        try {
           
           
            renameFile(serverName,".dbf");
            inputStream = new FileInputStream(path+"\\"+FileMask.getPointIndex(serverName)+".dbf");
            
            reader = new DbfReader(inputStream);
            try {
                
                Connection basewrite = Connect.getConnection("mySql");
                Statement tempwriteT = basewrite.createStatement();
                Object []rowObjects;
                count=0;
                while( (rowObjects = reader.nextRecord()) != null)
                {
                    count++;    
                    double Fol;
                    if (rowObjects[19]!=null){
                    Fol=Double.valueOf(rowObjects[19].toString());
                    }
                    else {
                        Fol=0;
                    }
                    double F0l1;
                     if (rowObjects[20]!=null){
                    F0l1=Double.valueOf(rowObjects[20].toString());
                    }
                    else {
                        F0l1=0;
                    }
                     double F0R;
                     if (rowObjects[7]!=null){
                    F0R=Double.valueOf(rowObjects[7].toString());
                    }
                    else {
                        F0R=0;
                    }
                  double Q;
                     if (rowObjects[8]!=null){
                    Q=Double.valueOf(rowObjects[8].toString());
                    }
                    else {
                        Q=0;
                    }
                  double R;
                     if (rowObjects[9]!=null){
                    R=Double.valueOf(rowObjects[9].toString());
                    }
                    else {
                        R=0;
                    }
                    double C0;
                     if (rowObjects[10]!=null){
                    C0=Double.valueOf(rowObjects[10].toString());
                    }
                    else {
                        C0=0;
                    } 
                   double C0R;
                     if (rowObjects[11]!=null){
                    C0R=Double.valueOf(rowObjects[11].toString());
                    }
                    else {
                        C0R=0;
                    }
                     double C1;
                     if (rowObjects[12]!=null){
                    C1=Double.valueOf(rowObjects[12].toString());
                    }
                    else {
                        C1=0;
                    }
                    
                    String sql= "INSERT INTO `transat` (`SETUPNUM`,`TYPE`,`RINGID`,`RINGPOS`,`TIME`,`TEMP`,`SETPOINT`,`F0_MHZ`,`Q_K`,`R_OHMS`,`C0_PF`,`C0R_PF`,`C1_FF`,`W_UW`,`L1_MH`,"+
                            "`I_MA`,`PHI`,`NUMFITED`,`NUMMEAS`,`F0L_MHZ`,`FL_MHZ`,`CLSTATUS`,`ACL_PF`,`TCL_PF`,`SERNAME`,`SERNUM`,`CHAMBER`,`C0M_PF`,`C1M_PF`,`CPM_PF`,`CP2M_PF`,"+
                            "`CSM_PF`,`TABLEIDX`,`LASTMEAS`,`MEASTIME`,`FileName`,`Size`,`Machine`,`File_ID`,`MD5`,`M_Type`) VALUES ('"+
                            rowObjects[0].toString()+"','"+rowObjects[1].toString()+"','"+rowObjects[2].toString()+"','"+rowObjects[3].toString()+"','"+rowObjects[4].toString()+"','"+rowObjects[5].toString()+"','"+rowObjects[6].toString()+"','"+F0R+"','"+
                            Q+"','"+R+"','"+C0+"','"+C0R+"','"+C1+"','"+rowObjects[13].toString()+"','"+rowObjects[14].toString()+"','"+rowObjects[15].toString()+"','"+
                            rowObjects[16].toString()+"','"+rowObjects[17].toString()+"','"+rowObjects[18].toString()+"','"+Fol+"','"+F0l1+"','"+rowObjects[21].toString()+"','"+rowObjects[22].toString()+"','"+rowObjects[23].toString()+"','"+
                            rowObjects[24].toString()+"','"+rowObjects[25].toString()+"','"+rowObjects[26].toString()+"','"+rowObjects[27].toString()+"','"+rowObjects[28].toString()+"','"+rowObjects[29].toString()+"','"+rowObjects[30].toString()+"','"+rowObjects[31].toString()+"','"+
                            rowObjects[32].toString()+"','"+rowObjects[33].toString()+"','"+rowObjects[34].toString()+"','"+
                            filename.get("Name").toString()+"','"+filename.get("Size").toString()+"','"+
                            machine.get("Name").toString()+"','"+filename.get("ID").toString()+"','"+filename.get("MD5").toString()+"','"+machine.get("Type").toString()+ "')";
                    tempwriteT.executeUpdate(sql);
                    
                }
                
                
                tempwriteT.close();
                basewrite.close();
                String mes="Файл "+filename.get("Name").toString()+" добавлен в БД "+ServerDate.get()+" Установка "+machine.get("Name").toString()+" # "+machine.get("Serial").toString();
                HashMap log = new HashMap();
                log.put("LogType","Sync_LOG");
                log.put("ID", ProgramID);
                log.put("Type", machine.get("Type").toString());
                log.put("Message", mes);
                log.put("IP", machine.get("IP").toString());
                log.put("Date", ServerDate.get());
                Loging log1 = new Loging();
                log1.Log(log);
               // log.put("FROM", NPK2ServerConstants.EMAIL);
                // log1.LogMail(log);
                 Files ff= new Files();
                 ff.dbWrite(filename, machine, ProgramID);
               servlets.portal.MonitorService.logEvent("MdtWrite", "INFO", "db-write",
                       "Файл Transat записан в БД: установка " + ProgramID + ", строк " + count,
                       path + "\\" + Name, count);
               f=true; 
                
                
            }
            catch(SQLException ex)
            {
            SaveIntoBase ff= new SaveIntoBase("mySql","transat");
                try {
                    ff.delete("File_ID",filename.get("ID").toString());
                } catch (SQLException ex1) {
                    
                }
            String Mes="Ошибка записи файла в БД путь "+ path+" файл "+Name+" установка "+ProgramID+" тип установки "+machine.get("Name").toString()+" File_ID "+filename.get("ID").toString()+"  Номер строки  " +count;   
            Error(Mes);
            f=false;
            Mail m = new Mail();
           m.sendMultiMessage(NPK2ServerConstants.EMAIL, "root@npk2.morion", Mes, Mes, path+"\\"+Name, NPK2ServerConstants.MAIL_SERVER_IP);
            
            } 
                     
             }
        catch(FileNotFoundException ex)
        {
          
            String Mes="Не найден файл "+filename.get("Path").toString()+"\\"+filename.get("Name").toString()+" Установка № "+machine;
            Error(Mes);
            f=false;
                  
        } catch (DbfException ex) {
           SaveIntoBase ff= new SaveIntoBase("mySql","transat");
                try {
                    ff.delete("File_ID",filename.get("ID").toString());
                } catch (SQLException ex1) {
                    
                }
             String Mes="Ошибка чтения файла путь "+ path+" файл "+Name+" установка "+ProgramID+" тип установки "+machine.get("Name").toString()+" File_ID "+filename.get("ID").toString()+"  Номер строки  " +count;   
            Error(Mes);
            f=false;
            Mail m = new Mail();
           m.sendMultiMessage(NPK2ServerConstants.EMAIL, "root@npk2.morion", Mes, Mes, path+"\\"+Name, NPK2ServerConstants.MAIL_SERVER_IP);
        } finally {
            try {
                if (reader != null) { reader.close(); }
                if (inputStream != null) { inputStream.close(); }
                if (f){
                f=renameFile(dbf,".mdt");
                }
                else {
                  renameFile(dbf,".mdt");  
                }
                
            } catch (IOException ex) {
                String Mes="Ошибка закрытия потока чтения  файла "+filename.get("Path").toString()+"\\"+filename.get("Name").toString()+" Установка № "+machine+"File ID "+filename.get("ID").toString();
                Error(Mes);
            f=false;
            }
        }
        return f;
   }
   
 private void Error(String Mes){
     LogError log = new LogError();
     log.ErrorLog(Mes);
     log.ErrorMail(Mes);
     servlets.portal.MonitorService.logEvent("MdtWrite", "ERROR", "write",
             servlets.portal.PortalUtil.truncate(Mes, 900), path + "\\" + Name, 0);
 }
 
}
