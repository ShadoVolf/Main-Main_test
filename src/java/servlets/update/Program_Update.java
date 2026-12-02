/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.update;

import Admin.DB.Read.GetElementByID;
import Admin.DB.Read.GetElementsArray;
import Admin.Servers.ServerDate;
import Utils.SplitString;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 *
 * @author dima
 */
public class Program_Update {
    private final String IP;
    private final String ID;
    String ProgramType;
    public Program_Update(String ip, String id){
       IP=ip;
       ID=id;
       GetElementByID read = new GetElementByID("mySql","program_options_id");
       HashMap usl = new HashMap();
       usl.put("ID", ID);   
        try {
            ProgramType = read.getValue(usl, "Type"); // Получаем тип программы
        } catch (SQLException ex) {
            Logger.getLogger(Program_Update.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    private  HashMap Get_Program_Parameters(String ID){
        HashMap result = new HashMap();
        GetElementsArray t = new GetElementsArray("mySql","softversion");
        Vector Fields = new Vector();
        Fields.addElement("Version");
        Fields.addElement("Date");
        Fields.addElement("Size");
        Fields.addElement("MD5");
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        usl.put("Program_ID", ID);
        Vector temp = null;
        try {
            temp = t.GetElementsHashMap(usl, Fields, 0, 0);
        } catch (SQLException ex) {
            Logger.getLogger(Program_Update.class.getName()).log(Level.SEVERE, null, ex);
        }
        result=(HashMap)temp.get(0);
        return result;
    }
    /**
     * Проверяет необходимость обновления файла
     * @param data
     * @return 
     */
    public  boolean IsNeedUpdate(HashMap data){
        boolean result=true;
        if (data!=null){
            if(data.size()>0){
                    HashMap local = Get_Program_Parameters(data.get("ID").toString());
                     if (data.get("MD5")!=null){
                        if (data.get("Version").toString().equals(local.get("Version").toString()) & data.get("MD5").toString().equals(local.get("MD5").toString()) ){
                            result=false;
                        }
                     }
            }
            }
        return result;
    }
    public HashMap UpdateFile(HashMap data){
        HashMap result = new HashMap();
        HashMap local = Get_Program_Parameters(data.get("ID").toString());
        result.putAll(local);
        GetElementByID t = new GetElementByID("mySql","softversion");
        HashMap usl = new HashMap();
        usl.put("Field", "Bin");
        usl.put("Usl_Field", "Program_ID");
        usl.put("Usl_Value", data.get("ID").toString());
        try {
            byte[] file_data=t.getFile(usl);
            result.put("File", file_data);
            result.put("File_Length", file_data.length);
        } catch (SQLException ex) {
            result.put("File", null);
            result.put("File_Length", 0);
           Logger.getLogger(Program_Update.class.getName()).log(Level.SEVERE, null, ex); 
        }
        
        return result;
    }
  /**
   * Возвращает список list в формате hashmap name/Version/Size/MD5/Folder
   * @return 
   */  
  public List getUpdateList(){
      ArrayList result =  new ArrayList();
      
        try {
            GetElementsArray read_soft = new GetElementsArray("mySql","softversion");
            HashMap usl_soft = new HashMap();
            usl_soft.put("Program_ID", ProgramType);
            ArrayList temp_list = read_soft.GetArray(usl_soft, null, 0, 0);//Получаем данные на программу
            HashMap Data = (HashMap)temp_list.get(0);
            HashMap mainData = new HashMap();
            mainData.put("Name", Data.get("Name").toString());
            mainData.put("Version", Data.get("Version").toString());
            mainData.put("Size", Data.get("Size").toString());
            mainData.put("MD5", Data.get("MD5").toString());
            mainData.put("Folder", null);
            result.add(mainData);
            ArrayList libs_list = SplitString.StrToArray(Data.get("Libs").toString(), ","); // Получаем список библиотек программы
            
            Iterator it = libs_list.iterator();
            while (it.hasNext()){
                usl_soft = new HashMap();
                usl_soft.put("ID", it.next().toString());
                 ArrayList temp_list_libs = read_soft.GetArray(usl_soft, null, 0, 0);//Получаем данные на библиотеку
                 HashMap Data_libs = (HashMap)temp_list_libs.get(0);
                 HashMap libsData = new HashMap();
                 libsData.put("Name", Data_libs.get("Name").toString());
                 libsData.put("Version", Data_libs.get("Version").toString());
                 libsData.put("Size", Data_libs.get("Size").toString());
                 libsData.put("MD5", Data_libs.get("MD5").toString());
                 libsData.put("Folder", Data.get("Lib_Folder").toString());
                 result.add(libsData); //Добаляем в выходной список
            }
            
          addToLog("Запрос списка файлов на синхронизацию");  
        } catch (SQLException ex) {
            Logger.getLogger(Program_Update.class.getName()).log(Level.SEVERE, null, ex);
        }
      
      
      return result;
  } 
  /**
   * Получает обновленный файл для заданного условия
   * @param usl
   * @return 
   */
  public HashMap Get_File(HashMap usl){
        HashMap result = new HashMap();
        GetElementByID t = new GetElementByID("mySql","softversion");
        HashMap Fields= new HashMap();
        Fields.put("Bin", "Blob");
        Fields.put("Name", "String");
        ArrayList temp=(ArrayList) t.getDataList(usl, Fields);
        if (temp.size()>0){
            result=(HashMap)temp.get(0);
        }
      
        return result;
    }
  /**
   * Получает файлы обновления
   * @param data -  данные файлов
   * @return список Hashmap в формате name - String/bin -blob
   */
  public List getUpdatedFiles(List data){
      List result = new ArrayList();
      Iterator it = data.iterator();
      while (it.hasNext()){
          HashMap temp =(HashMap)it.next();
          HashMap usl = new HashMap();
          usl.put("Name",temp.get("Name").toString());
          HashMap temp_res = Get_File(usl);// Получаем обновленный файл
          temp_res.putAll(temp);
          result.add(temp_res);     
      }
      
      return result;
  }
  //Записывет сообщение в лог Update_Log
  public void addToLog(String Mes){
      HashMap data = new HashMap();
      data.put("IP",IP);
      data.put("ID",ID);
      data.put("Type",ProgramType);
      data.put("Mes",Mes);
      data.put("Date",ServerDate.getDB_STR());
      
  }
}
