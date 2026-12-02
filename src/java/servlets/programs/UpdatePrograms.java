/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.programs;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Set;
import java.util.Vector;
import servlets.service.GetElementByID;
import servlets.service.GetElementsArray;
import servlets.service.LogError;

/**
 *
 * @author dima
 */
public class UpdatePrograms {
    private boolean isUpdate(String ID,String MD5, String Ver){
        boolean result = false;
        GetElementsArray ar = new GetElementsArray("mySql","softversion");
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        usl.put("ID", ID);
        Vector Fields = new Vector();
        Fields.addElement("ID");
        Fields.addElement("MD5");
        Fields.addElement("Version");
        try {
            Vector temp=ar.GetElementsHashMap(usl, Fields, 0, 0);
            if (temp!=null){
                HashMap res=(HashMap)temp.get(0);
                if (!res.get("MD5").toString().equals(MD5) || !res.get("Version").toString().equals(Ver)){
                    result=true;
                }
                
            }
        } catch (SQLException ex) {
            String Mes="Ошибка проверки обновления для программы ID "+ID;
            Error(Mes);
        }
        
        return result;
    }
    private String[] getLibsNames(String[] libs) throws SQLException{
        String[] result = new String[libs.length];
        GetElementByID t= new GetElementByID("mySql","softversion");
        for (int i=0;i<libs.length;i++){
            result[i]=t.get(libs[i], "Name", "ID");
        }
        return result;
    }
    public HashMap getLibs(String ID){
        HashMap result = new HashMap();
        GetElementsArray ar = new GetElementsArray("mySql","softversion");
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        usl.put("Program_ID", ID);
        Vector Fields = new Vector();
        Fields.addElement("ID");
        Fields.addElement("Lib_Folder");
        Fields.addElement("Libs");
        Fields.addElement("Name");
        try {
            Vector temp=ar.GetElementsHashMap(usl, Fields, 0, 0);
            if (temp!=null){
                HashMap rr=(HashMap)temp.get(0);
                result.put("MainFile", rr.get("Name").toString());
                result.put("MainFileID", rr.get("ID").toString());
                if (rr.get("Lib_Folder")!=null){
                    result.put("Folder", rr.get("Lib_Folder").toString());
                    
                }
                else {
                 result.put("Folder", "Lib");   
                }
                if (rr.get("Libs")!=null){
                    String tr=rr.get("Libs").toString();
                    if (tr.length()>0){
                        String[] libs=tr.split(",");
                        if (libs.length>0){
                            result.put("Libs", libs);
                            result.put("LibsNames",getLibsNames(libs));
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            String Mes="Ошибка получения списка программ для обновления для программы ID "+ID;
            Error(Mes);
        }
        return result;
    }
    
    public Vector Update(HashMap data){
        Vector result = new Vector();
        Set dataSet = data.keySet();
        Object[] keys=dataSet.toArray();
        for (Object key:keys){
            String ID=key.toString();
            String MD5=data.get(key).toString();
            String Ver=data.get(key).toString();
            if(isUpdate(ID,MD5,Ver)){
                HashMap temp = new HashMap();
                temp.put("ID", key);
                GetElementByID ff = new GetElementByID("mySql","softversion");
                HashMap usl= new HashMap();
                usl.put("Field", "Bin");
                usl.put("Usl_Field", "ID");
                usl.put("Usl_Value", key.toString());
                
                try {
                    String FileName=ff.get(key.toString(), "Name", "ID");
                    temp.put("Name", FileName);
                    byte[] file=ff.getFile(usl);
                    temp.put("File", file);
                    
                } catch (SQLException ex) {
                      String Mes="Ошибка получения файлов обновления для программы ID "+ID;
                        Error(Mes);
                }
              result.addElement(temp);
            }
        }
        return result;
    }
 private void Error(String Mes){
     LogError er  = new LogError();
     er.ErrorLog(Mes);
     er.ErrorMail(Mes);
 }
}
