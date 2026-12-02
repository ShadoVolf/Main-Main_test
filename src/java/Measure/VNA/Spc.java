/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Measure.VNA;

import Admin.DB.Read.GetElementsArray;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.LogError;

/**
 *
 * @author dima
 */
public class Spc {
 
    /**
     * Получает список спецификаций для измерения VNA  в зависимости от типа прибора если тимп null то выводит для всх приборов
     * @param VNA_Type - тип измерителя
     * @return 
     */
   public ArrayList getList(String VNA_Type){
    GetElementsArray t = new GetElementsArray("mySql","TR1300_Spc");
    ArrayList result =  new ArrayList();
    HashMap usl = null;
    if (VNA_Type !=  null){
        usl = new HashMap();
        usl.put("VNA", VNA_Type);
    }
       try {
           result = t.GetArray(usl, null, 0, 0);
       } catch (SQLException ex) {
           Logger.getLogger(Spc.class.getName()).log(Level.SEVERE, null, ex);
           ErrorSend("Ошибка получения данных TR1300_Spc (getList)"); 
       }
    return result;
   } 
   /**
    * Отправлляет сообщение об ошибках
    * @param Mes 
    */
    protected  void ErrorSend(String Mes){
          LogError log = new LogError();
           log.ErrorLog(Mes);
           log.ErrorMail(Mes);
     }
}
