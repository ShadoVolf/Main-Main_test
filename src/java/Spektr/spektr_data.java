/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Spektr;

import Admin.DB.Read.GetElementsArray;
import Admin.DB.Read.GetQuery;
import Admin.DB.Write.SaveIntoBase;
import Admin.Servers.ServerDate;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author dima
 */
public class spektr_data {
    
    
   /**
    * Записывает МСК в архив спектра таблица spektr_msk_archive
    * @param Msk
     * @param User
    * @return 
    */
    public static boolean close_MSK(HashMap Msk, String User){
        boolean result = false;
        Iterator it1 = Msk.entrySet().iterator();
        while(it1.hasNext())
        { //цикл по всем мск в списке
               Map.Entry msk_en= (Map.Entry)it1.next();
               HashMap msk=(HashMap)msk_en.getValue();
               //Сохряняем списанные мск в архив mysql
              HashMap Data_mysql = new HashMap();
              Data_mysql.put("MSK", msk.get("MSK").toString());
              Data_mysql.put("Close", ServerDate.getDB_STR());
              SaveIntoBase my = new SaveIntoBase("mySql","spektr_msk_archive"); //Выбираем таблицу БД
              
              GetElementsArray read_my = new GetElementsArray("mySql","spektr_msk_archive");
              HashMap usl = new HashMap();
              usl.put("MSK", msk.get("MSK").toString());
              
              
              
              try {
                  ArrayList read_array = read_my.GetArray(usl, null, 0, 0);
                  if (read_array.isEmpty()){
                     result = my.insert(Data_mysql);
                   String log ="Списываем мск " + msk.get("MSK").toString()+ " в архив "; 
                   boolean result1 = add_to_log(log, User);
                   update_msk_spektr_date(msk.get("MSK").toString());  
                  }
                  
            } catch (SQLException ex) {
                   Logger.getLogger(spektr_data.class.getName()).log(Level.SEVERE, null, ex);
                  }
        }
     

      return result;  
    }
   /**
    * Получения данных закрытых мск в заданный период
    * @param Begin - формат YYYY-MM-dd
    * @param End формат YYYY-MM-dd
    * @return 
    */ 
    public static ArrayList getCloseMsk(String Begin, String End){
        String sql = "Select * from `spektr_msk_archive` where Close > ? and Close< ?";
        GetQuery q =  new GetQuery("mySql",null); 
        ArrayList Parameters = new ArrayList();
        Parameters.add(Begin);
        Parameters.add(End);
        ArrayList result =  q.getData(sql, Parameters);
        return result;
    }
    
    
    /**
     * Выводит строку в лог спектра
     * @param note
     * @param User
     * @return
     * @throws SQLException 
     */
    public static boolean add_to_log(String note, String User) throws SQLException{
        boolean result = false;
        HashMap temp = new HashMap();
        temp.put("note", note);
        temp.put("Date_", ServerDate.getDB_STR());
        temp.put("User", User);
        SaveIntoBase my = new SaveIntoBase("mySql","spektr_log"); //Выбираем таблицу БД
        result = my.insert(temp);
        return result;
    }
    
    
     /**
    * Записывает МСК в архив спектра таблица spektr_msk_archive
    * @param Msk
     * @param User
    * @return 
    */
    public static boolean cancel_close_MSK(HashMap Msk, String User){
        boolean result = false;
        Iterator it1 = Msk.entrySet().iterator();
        while(it1.hasNext())
        { //цикл по всем мск в списке
               Map.Entry msk_en= (Map.Entry)it1.next();
               HashMap msk=(HashMap)msk_en.getValue();
               //Сохряняем списанные мск в архив mysql
              HashMap usl_mysql = new HashMap();
              usl_mysql.put("MSK", msk.get("MSK").toString());
              SaveIntoBase my = new SaveIntoBase("mySql","spektr_msk_archive"); //Выбираем таблицу БД
              try {
                   result = my.delete(usl_mysql);
                   String log ="Отмена списание мск " + msk.get("MSK").toString(); 
                   boolean result1 = add_to_log(log, User);
            } catch (SQLException ex) {
                   Logger.getLogger(spektr_data.class.getName()).log(Level.SEVERE, null, ex);
                  }
        }
     

      return result;  
    }
    
    /**
     * Добавляет дату закрытия в таблицу spektr_msk
     * @param MSK
     * @return 
     */
    public static boolean update_msk_spektr_date(String MSK){
        HashMap usl = new HashMap();
        boolean result = false;
        usl.put("MSK", MSK);
        SaveIntoBase sql_write = new SaveIntoBase("mySql","spektr_msk");
        HashMap data = new HashMap();
        data.put("Date_close", ServerDate.getDB_STR());
        try {
            result = sql_write.update(usl, data);
                    } catch (SQLException ex) {
            Logger.getLogger(spektr_data.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
    /**
     * Получает список всех блоков с частотами
     * @return 
     */
    public static HashMap getBloks(){
        GetElementsArray my = new GetElementsArray("mySql","spektr_blocks");
        ArrayList result =  new ArrayList();
        HashMap out = new HashMap();
        try {
            result = my.GetArray(null, null, 0, 0);
            Iterator it = result.iterator();
            while (it.hasNext()){
                HashMap temp =  (HashMap)it.next();
                ArrayList pos = new ArrayList();
                        if (out.containsKey(temp.get("Freq").toString())){
                            pos = (ArrayList)out.get(temp.get("Freq").toString());
                        }
                        String pos_value = "("+temp.get("Type").toString()+","+temp.get("Position").toString()+")";
                        pos.add(pos_value);
                        out.put(temp.get("Freq").toString(), pos);       
            }
        } catch (SQLException ex) {
            Logger.getLogger(spektr_data.class.getName()).log(Level.SEVERE, null, ex);
        }
        return out;
    }
    
}
