/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.SyncFiles;

import Admin.DB.Write.SaveIntoBase;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author dima
 */
public class KH2200_Data_Write extends WriteDataFiles{

    public KH2200_Data_Write(HashMap file, String Program_ID) {
        super(file, Program_ID);
        FilesData= new HashMap();
        FilesData.put("Name", "FileName");
        FilesData.put("Size", "FileSize");
        FilesData.put("ID", "File_ID");
        FilesData.put("MD5", "MD5");
        FilesData.put("M_Type", "Machine_Type");
        FilesData.put("Machine", "Machine");
    }

    @Override
    public boolean Copy() {
         boolean result = false;
            result = CopyCSV_KH2200("final_plating");
         if (!result){ //Если запись не выполнена стираем все записанные данные
            SaveIntoBase ff= new SaveIntoBase("mySql","final_plating");
                try {
                    ff.delete("File_ID",file.get("ID").toString());
                } catch (SQLException ex1) {
                   Logger.getLogger(CSVWrite.class.getName()).log(Level.SEVERE, null, ex1);  
                }
            String Mes="Ошибка записи файла в БД путь "+ path+" файл "+Name+" установка "+Program_ID+" тип установки "+machine.get("Name").toString()+" File_ID "+file.get("ID").toString();   
            Error(Mes);
         }  
        
   
      return  result;
    }
    
}
