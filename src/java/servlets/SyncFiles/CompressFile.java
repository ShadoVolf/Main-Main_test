/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.SyncFiles;
import Admin.Send.Send;
import java.io.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.*;
import servlets.service.LogError;
import servlets.service.SaveIntoBase;

public class CompressFile {
    static final int BUFFER = 2048;
    private final String path;
    private final String pathZip;
    private final String machine;
    private final String folderServer;
    CompressFile(String path_a,String pathZip_a,String machine_a,String fol) {
        path=path_a;
        pathZip=pathZip_a;   
               File folder = new File(pathZip);
            if (!folder.exists()){
                folder.mkdirs();
            }
 machine=machine_a;
 folderServer=fol;
}
  
 
    private  boolean  addMask(String mask){
        boolean f1=false;      
        try {
           BufferedInputStream origin;
           FileOutputStream dest = new  FileOutputStream(pathZip+"\\"+mask+".zip");
           ZipOutputStream out = new ZipOutputStream(new 
           BufferedOutputStream(dest));
         byte data[] = new byte[BUFFER];
         File f = new File(path);
         String files[] = f.list(new FileMask(mask));

            for (String file : files) {
                FileInputStream fi = new FileInputStream(path+"\\" + file);
                origin = new
                      BufferedInputStream(fi, BUFFER);
                ZipEntry entry = new ZipEntry(file);
                out.putNextEntry(entry);
                int count;
                while((count = origin.read(data, 0,
                        BUFFER)) != -1) {
                    out.write(data, 0, count);
                }   origin.close();
            }
           f1=true; 
         out.close();
      } catch(Exception e) {
         
      }
         return f1;
    }
 

    public  boolean  addFileToZip(String filename){
        Files ff= new Files();
         String mask=ff.getMask(filename);
         boolean f=addMask(mask);
         if (f){
             try {
                 f=WriteToArchiveTable(mask);
                // отправка файла на другие сервера 
                 String FileName= pathZip+"\\"+mask+".zip";
                 File file = new File(FileName);
                 long Size=file.length();
                 byte[] fileInArray = new byte[(int)Size];
                 FileInputStream File_Stream = new FileInputStream(FileName);
                 File_Stream.read(fileInArray);
                 File_Stream.close();
                 HashMap Data = new HashMap();  
                 Data.put("FileName", mask+".zip");
                 Data.put("Directory", folderServer);   
                 Data.put("File", fileInArray);
                 Send.DataToAllServers(Data, "WriteArhiveFile");
                //*********************************************************** 
             } catch (SQLException | FileNotFoundException ex) {
                 LogError log  = new LogError();
             log.ErrorLog("Ошибка добавления файла "+filename+" в таблицу archive_files ");
             log.ErrorMail("Ошибка добавления файла "+filename+" в таблицу archive_files ");
             } catch (IOException ex) {
                Logger.getLogger(CompressFile.class.getName()).log(Level.SEVERE, null, ex);
            }
         }
 
        return f;
    }   
    
 private boolean WriteToArchiveTable(String mask) throws SQLException{
     boolean f= false;
     String FileName= pathZip+"\\"+mask+".zip";
     File file = new File(FileName);
     if (file.exists()){
         Files ff= new Files();
         HashMap MD5 =ff.GetMD5String(FileName);
         Date crd  = new Date();
         HashMap data = new HashMap();
         data.put("Name",mask+".zip");
         data.put("Size", MD5.get("Size").toString());
         data.put("MD5", MD5.get("MD5").toString());
         SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yy");
         data.put("dater", sdf.format(crd));
         SimpleDateFormat sdfY = new SimpleDateFormat("yyyy");
         data.put("Year", sdfY.format(crd));
         SimpleDateFormat sdfdd= new SimpleDateFormat("dd");
         data.put("Date", sdfdd.format(crd));
         SimpleDateFormat sdfM = new SimpleDateFormat("MM");
         data.put("Month", sdfM.format(crd));
         data.put("Path", "//Archive//"+folderServer);
         data.put("Machine", machine);
        SaveIntoBase t = new SaveIntoBase("mySql","archive_files");
        f=t.insert(data);
     }
     
     return f;
 }
   

 
}
