/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Utils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.GZIPOutputStream;
import servlets.Options.NPK2ServerConstants;
import servlets.SyncFiles.FileMask;

/**
 *
 * @author dima
 */
public class FilesUtils {
    /**
     * Заменяет расширение файла на указанное в строке filtr
     * @param FileName hashMap (Name/Path)
     * @param filtr новое расширение
     * @return true при успешной замене
     */
    public static boolean renameFile(HashMap FileName, String filtr){
        boolean f2=false;
        int count =0;
       File f = new File(FileName.get("Path").toString()+"//"+FileName.get("Name").toString());
       if (f.exists()){
           while (!f2& count<10){
                 String filenamedbf=FileMask.getPointIndex(FileName.get("Name").toString())+filtr;
                  File f1 = new File(FileName.get("Path").toString()+"//"+filenamedbf);
                  f2=f.renameTo(f1);
                      if (!f2){
                            try {
                                Thread.sleep(5000);
                                 } catch (InterruptedException ex) {
                   
                                                                    }   
                             }
                    count++;  
                }
       }
       
       return f2;
       
    }
   /**
    * Записывет файл на диск еслт файл существует добавляет в название фала "_"
    * @param FileName имя файла
    * @param Path Путь 
    * @param File Файл
    * @return True/ если запись прошла успешно
    * @throws FileNotFoundException
    * @throws IOException 
    */ 
    public static boolean WriteToDisk(String FileName,String Path,byte[] File) throws FileNotFoundException, IOException{
     boolean f= true;
     File file= new File(Path+"\\"+FileName);
     if (file.exists()){
         FileName="_"+FileName;
     }
 
     FileOutputStream t = new FileOutputStream(Path+"\\"+FileName);
     t.write(File);
     t.flush();
     t.close();
     
     return f;
 }   
 /**
  * Запись на диск архивного файла при синхронизации фалов с установок
  * @param data формат (String FileName, String Directory, byte[] File
  * @return True если запись выполнена
  */   
public static boolean WriteToAchive(HashMap data){
    boolean result=false;
    String FileName=data.get("FileName").toString();
    byte [] File=(byte[])data.get("File");
    String ServerPath=NPK2ServerConstants.get_SERVER_DIRECTORY().get("SYNC_FILES_ACHIVE_DIRECTORY").toString();
    String Directory = data.get("Directory").toString();
    String Path = ServerPath+"\\"+Directory;
        try {
            result=WriteToDisk(FileName,Path,File);
        } catch (IOException ex) {
            Logger.getLogger(FilesUtils.class.getName()).log(Level.SEVERE, null, ex);
        }
    return result;
}
    
    /**
     * Записывет Object в бинарный файл
     * @param Data - Данные
     * @return 
     */
   public static boolean WriteToBinFile(Object Data){
       FileOutputStream f= null;
       boolean result= false;
        try {
            
            File files = new File("E:\\Server_Bin_FIles\\temp.bin");
            f = new FileOutputStream(files);
            ObjectOutputStream s = new ObjectOutputStream(f);
            s.writeObject(Data);
            s.close();
            result=true;
        } catch (FileNotFoundException ex) {
            Logger.getLogger(FilesUtils.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(FilesUtils.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                f.close();
            } catch (IOException ex) {
                Logger.getLogger(FilesUtils.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return result;
   } 
   
 /**
  * Сжимает обьект (Архивирует)
  * @param Data Данные
  * @return byte[]
  */ 
   public static byte[] ToZip(Object Data){
       GZIPOutputStream gzip= null;
       byte[] result = null;
        try {
           try (ByteArrayOutputStream byteOut = new ByteArrayOutputStream(); ObjectOutputStream out = new ObjectOutputStream(byteOut)) {
               out.writeObject(Data);
               ByteArrayOutputStream obj=new ByteArrayOutputStream();
               gzip = new GZIPOutputStream(obj);
               gzip.write(byteOut.toByteArray());
               gzip.close();
               result=obj.toByteArray();
           }           
        } catch (IOException ex) {
            Logger.getLogger(FilesUtils.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                gzip.close();
            } catch (IOException ex) {
                Logger.getLogger(FilesUtils.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return result;
   }
   
    
}
