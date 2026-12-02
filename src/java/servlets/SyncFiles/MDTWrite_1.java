/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.SyncFiles;

import Admin.DB.Write.SaveIntoBase;
import Utils.FilesUtils;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 *
 * @author dima
 */
public class MDTWrite_1 extends WriteDataFiles{

    public MDTWrite_1(HashMap file, String Program_ID) {
        super(file, Program_ID);
        FilesData= new HashMap();
        FilesData.put("Name", "FileName");
        FilesData.put("Size", "Size");
        FilesData.put("ID", "File_ID");
        FilesData.put("MD5", "MD5");
        FilesData.put("M_Type", "M_Type");
        FilesData.put("Machine", "Machine");
        
    }

    @Override
    public boolean Copy() {
boolean result=false;
        try {
            FilesUtils.renameFile(file, ".DBF");
            result=CopyDBF("TTS100");
            FilesUtils.renameFile(file, ".MDT");
            return result;
        } catch (SQLException ex) {
             SaveIntoBase ff= new SaveIntoBase("mySql","TTS100");
                try {
                    ff.delete("File_ID",file.get("ID").toString());
                } catch (SQLException ex1) {
                   Logger.getLogger(DBFWrite.class.getName()).log(Level.SEVERE, null, ex1);  
                }
            String Mes="Ошибка записи файла в БД путь "+ path+" файл "+Name+" установка "+Program_ID+" тип установки "+machine.get("Name").toString()+" File_ID "+file.get("ID").toString();   
            Error(Mes);
            Logger.getLogger(MDTWrite_1.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return result;
    }
   
}
