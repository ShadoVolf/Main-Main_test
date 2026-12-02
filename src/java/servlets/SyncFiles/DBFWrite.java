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
 * Класс обеспечивающий запись файлов данных для установки KH7700 (Kolinker)
 * @author dima
 */
public class DBFWrite extends WriteDataFiles {

    public DBFWrite(HashMap file, String Program_ID) {
        super(file, Program_ID);
        FilesData= new HashMap();
        FilesData.put("Name", "FileName");
        FilesData.put("Size", "FileSize");
        FilesData.put("ID", "File_ID");
        FilesData.put("MD5", "File_MD5");
        FilesData.put("M_Type", "M_Type");
        FilesData.put("Machine", "Machine");
    }

    @Override
    public boolean Copy() {
         boolean result = false;
        try {
            result = CopyDBF("KH7700");
        } catch (SQLException ex) {
            SaveIntoBase ff= new SaveIntoBase("mySql","KH7700");
                try {
                    ff.delete("File_ID",file.get("ID").toString());
                } catch (SQLException ex1) {
                   Logger.getLogger(DBFWrite.class.getName()).log(Level.SEVERE, null, ex1);  
                }
            String Mes="Ошибка записи файла в БД путь "+ path+" файл "+Name+" установка "+Program_ID+" тип установки "+machine.get("Name").toString()+" File_ID "+file.get("ID").toString();   
            Error(Mes);
            Logger.getLogger(DBFWrite.class.getName()).log(Level.SEVERE, null, ex);
        }
   
      return  result;
    }
    
}
