/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package RQ.SPEKTR;

import Admin.DB.Read.GetElementsArray;
import Admin.DB.Write.SaveIntoBase;
import Admin.Servers.ServerDate;
import Utils.SplitString;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author dima
 */
public class Bloks {
    private final String id;
    /**
     * Конструктор 
     * @param Filtr_ID -  ид фильтра  
     */
    public Bloks(String Filtr_ID){
        id = Filtr_ID;
    }
    
    /**
     * Получает количествоо списанных блоков для данной мск
     * МСК задаеттся кодом
     * @param Msk
     * @return 
     */
    public static int getWritesBloks_Count(String Msk){
     int result=0;
     GetElementsArray t = new GetElementsArray("MSSql","БлокиРасход");
     HashMap usl = new HashMap();
     usl.put("КодМск", Msk);
     String[] F_list = {"Код", "КодМск", "Количество"};
     ArrayList Fields = new ArrayList(Arrays.asList(F_list));
        try {
            ArrayList temp_res = t.GetArray(usl, Fields, 0, 0); //Получаем список списанных блоков для мск
            if (temp_res.size()>0){
                for (Iterator it = temp_res.iterator(); it.hasNext();) {
                    HashMap key = (HashMap)it.next();
                     int temp_result=0;
                    if (key.containsKey("Количество")){
                        if (key.get("Количество")!= null){
                            temp_result = Integer.parseInt(key.get("Количество").toString());
                        }
                        else {
                            temp_result=0;
                        }
                        
                    }
                    result = result + temp_result;
                }
            }
            
        } catch (SQLException ex) {
            Logger.getLogger(Bloks.class.getName()).log(Level.SEVERE, null, ex);
        }
           
       return result;
    }
    /**
     * Списывает все блоки в списке HashMap MSKList
     * @param MSKList MSK , Count, Numbers
     * @return 
     */
    public HashMap Write_All(HashMap MSKList){
        HashMap result = new HashMap();
        Iterator it1 = MSKList.entrySet().iterator();
        while(it1.hasNext()){ //цикл по всем мск в списке
            Map.Entry msk_en= (Map.Entry)it1.next();
            HashMap msk=(HashMap)msk_en.getValue();
            ArrayList Numbers = SplitString.StrToArray(msk.get("Numbers").toString(), ","); //Преобразовываем строчку номеров в массив
            int count =Math.round(Float.parseFloat(msk.get("Count").toString()));
            HashMap temp_result = Write(msk.get("MSK").toString(),count, Numbers); // списываем блоки
            if (temp_result.size() > 0){
                result.put(temp_result.get("MSK").toString(),temp_result);
            }
           }
        
        return result;
    }
    /**
     * Отмена списываения фильтра id. 
     * @param MSKList - список мск
     */
    public void Delete_All(HashMap MSKList){
        Iterator it1 = MSKList.entrySet().iterator();
        while(it1.hasNext()){ //цикл по всем мск в списке
            Map.Entry msk_en= (Map.Entry)it1.next();
            HashMap msk=(HashMap)msk_en.getValue();
            Delete(msk.get("MSK").toString());
           }
    }
    /**
     * Списывает блоки с заданной мск
     * @param Msk
     * @param count 
     * @param Numbers 
     * @return  Numbers (Массив ArrayList с записанныеми номерами) Count (Счетчик списанных номеров
     */
    public  HashMap  Write(String Msk, int count, List Numbers){
        int count_test=count;
        HashMap result = new HashMap();
        String Msk_Code = String.valueOf(MSK.RQ.MSK.getMskCode(Msk));//Получаем код МСК
        
        ArrayList test_Numbers =  new ArrayList();
        test_Numbers.addAll(Numbers);
        GetElementsArray Rq_read = new GetElementsArray("mySql","spektr_blocks_out"); //Проверяем наличие номеров в списанных
        HashMap usl_read = new HashMap();
        usl_read.put("MSK_Code", Msk_Code);
        try {
            ArrayList temp_numbers = Rq_read.GetArray(usl_read, null, 0, 0); //Получаем массив списанных данных
            if (temp_numbers.size() > 0){ // Если данные отличны от нуля
                for (Iterator it = temp_numbers.iterator(); it.hasNext();) { // проверяем все полученные строки
                    HashMap key = (HashMap)it.next();
                    for (Iterator it1 = Numbers.iterator(); it1.hasNext();) { //Проверяем все номера в каждой строке
                        Object tt = it1.next();
                        String key2 = tt.toString();
                        if (key.get("Numbers").toString().contains(key2)){
                            test_Numbers.remove(key2);
                            count_test = count_test - 1;
                        }
                    }
                }
                
            }
        } catch (SQLException ex) {
            Logger.getLogger(Bloks.class.getName()).log(Level.SEVERE, null, ex);
        }
        result.put("Numbers", SplitString.ArrayToString(test_Numbers,", "));
        result.put("Count", count_test);
        result.put("MSK", Msk);
       if  (count_test > 0){
        SaveIntoBase rq = new SaveIntoBase("MSSql","БлокиРасход"); //Подготавливаем данные для таблицы RQ
        
        HashMap ap_Data = new HashMap();
        ap_Data.put("КодМск", Msk_Code);
        ap_Data.put("Количество", String.valueOf(count_test));
        ap_Data.put("Дата", ServerDate.getDB_STR());
        
        
        
        try {
            rq.insert(ap_Data); // Записываем данные в таблицу RQ БлокиРасход
            
            //Получаем последнюю запись для получения кода записи из RQ
            GetElementsArray t = new GetElementsArray("MSSql","БлокиРасход");
            HashMap usl = new HashMap();
            usl.put("КодМск", Msk_Code);
            usl.put("Sort", "Код");
            usl.put("SortWay", "Desc");
            ArrayList temp_res = t.GetArray(usl, null, 0, 1);
            HashMap tr = (HashMap)temp_res.get(0);
            
            
            
            SaveIntoBase coord = new SaveIntoBase("mySql","spektr_blocks_out");
        
            HashMap ap_mysql_Data = new HashMap(); // Формируем данные для таблицы mysql
            ap_mysql_Data.put("ID", tr.get("Код").toString());
            ap_mysql_Data.put("MSK_Code", Msk_Code);
            ap_mysql_Data.put("Quantity", String.valueOf(count_test));
            ap_mysql_Data.put("Date", ServerDate.getDB_STR());
            ap_mysql_Data.put("ID_Filtr", id);
            ap_mysql_Data.put("Numbers", SplitString.ArrayToString(test_Numbers, ","));
            
            coord.insert(ap_mysql_Data); // Записываем данные в таблицу
            MSK.RQ.MSK.edit_MSK_RQ_Count(Msk);//Записывыаем новый счетчике в таблицу МСК базы RQ
            
            
        } catch (SQLException ex) {
            Logger.getLogger(Bloks.class.getName()).log(Level.SEVERE, null, ex);
        }
    }  
       return result;
    }
 /**
  * Удаляем списание блоков для данной мск
  * @param Msk 
  */
 public void Delete(String Msk){
   String Msk_Code = String.valueOf(MSK.RQ.MSK.getMskCode(Msk));//Получаем код МСК
   GetElementsArray Rq_read = new GetElementsArray("mySql","spektr_blocks_out"); //Проверяем наличие в таблице MYSQL
        HashMap usl_read = new HashMap();
        usl_read.put("MSK_Code", Msk_Code);
        usl_read.put("ID_Filtr", id);
        String RQ_Code="";
        SaveIntoBase my = new SaveIntoBase("mySql","spektr_blocks_out");
        SaveIntoBase rq = new SaveIntoBase("MSSql","БлокиРасход");
        try {
            ArrayList temp = Rq_read.GetArray(usl_read, null, 0, 0);// Получаем строки из таблицы spektr_blocks_out
            if (temp.size() > 0){
                for (Iterator it = temp.iterator(); it.hasNext();) { //Для каждой строки получаем значение ID и удаляем данные из RQ и Mysql с этим ID
                    HashMap key = (HashMap)it.next();
                    RQ_Code = key.get("ID").toString();
                    usl_read.put("ID", RQ_Code);
                    my.delete(usl_read);
                    HashMap usl_rq = new HashMap();
                    usl_rq.put("Код", RQ_Code);
                    rq.deleteRQ(usl_rq);
                }
            }
            
        } catch (SQLException ex) {
            Logger.getLogger(Bloks.class.getName()).log(Level.SEVERE, null, ex);
        }
   
     
 }   
    
}
