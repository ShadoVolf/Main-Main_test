/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Delivery.RK;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.GetElementsArray;

/**
 *
 * @author dima
 */
public class getData {
    
   public static ArrayList getLotCodes(){
       ArrayList result;
       GetElementsArray t = new GetElementsArray("MSSql","Заказы");
       HashMap usl = new HashMap();
       usl.put("Sort", "код Заказа");
       Vector Fields= new Vector();
       Fields.addElement("код Заказа");
       result=t.GetList(usl, Fields, "ASC", "код Заказа");
       return result;
   } 
   public static ArrayList getLots(){
      ArrayList result;
      GetElementsArray t = new GetElementsArray("MSSql","Заказы");
      HashMap usl = new HashMap();
       usl.put("Sort", "Заказ1С");
      Vector temp=t.GetDistinctElements(usl, "Заказ1С");
      result=new ArrayList(temp);
      return result; 
   }
   public static Vector getNomForLot(String Lot){
       Vector result = new Vector();
       GetElementsArray t = new GetElementsArray("MSSql","Заказы");
       HashMap usl = new HashMap();
       usl.put("Sort", "0");
       usl.put("Заказ1С", Lot);
       Vector Fields= new Vector();
       Fields.addElement("код Заказа");
       Fields.addElement("Заказ1С");
       Fields.addElement("номенклатура");
       try {
           result=t.GetElementsHashMap(usl, Fields, 0, 0);
           Iterator itr= result.iterator();
           while(itr.hasNext()){
               HashMap tt= (HashMap)itr.next();
               String NomCod= tt.get("номенклатура").toString();
               String Nom=RQ.Nomenklatura.RK.Data.getNomByID(NomCod);
               tt.put("наименование", Nom);
           }
       } catch (SQLException ex) {
           Logger.getLogger(getData.class.getName()).log(Level.SEVERE, null, ex);
       }
       
       return result;
   }
   public static HashMap getFullLot(String LotCode){
       HashMap result= new HashMap();
       GetElementsArray t = new GetElementsArray("MSSql","ИзвещениеЗаказЗапрос1");
       HashMap usl = new HashMap();
       usl.put("Sort", "0");
       usl.put("код Заказа", LotCode);
       Vector Fields= new Vector();
       Fields.addElement("код Заказа");
       Fields.addElement("Заказ1С");
       Fields.addElement("шт всего");
       Fields.addElement("наименование");
       Fields.addElement("Договор");
       Fields.addElement("номенклатура");
       Fields.addElement("Остаток");
       Fields.addElement("Заказчик");
       try {
           Vector r=t.GetElementsHashMap(usl, Fields, 0, 0);
          if (r.size()>0){
               result=(HashMap)r.get(0);
               //String Nom=Nomenklatura.RK.Data.getNomByID(result.get("номенклатура").toString());
     
           }
          
       } catch (SQLException ex) {
           Logger.getLogger(getData.class.getName()).log(Level.SEVERE, null, ex);
       }
       
       return result;
   }
}
