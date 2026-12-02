/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker;

import Admin.DB.Read.GetElementByID;
import Admin.DB.Read.GetElementsArray;
import Admin.DB.Write.SaveIntoBase;
import Admin.Servers.ServerDate;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author dima
 */
public class MarkerControl {
/**
 * Возвращает данные таблицы marker_control с учетом статуса принято/непринято
 * @param Status
 * @return 
 */    
    public static ArrayList getData(boolean Status){
        ArrayList result = null;
        GetElementsArray t = new GetElementsArray("mySql","marker_control");
        HashMap usl;
        usl = new HashMap();
        usl.put("Status",String.valueOf(Status));
        usl.put("Sort", "ID");

        try {
           result= t.GetArray(usl, null, 0, 0);
        } catch (SQLException ex) {
            Logger.getLogger(MarkerControl.class.getName()).log(Level.SEVERE, null, ex);
        }
        
      return result;  
    }
   /**
    * Обновляет статус в таблице marker_ciontrol.
    * @param data
    * @return 
    */ 
   public static boolean setDataStatus(ArrayList data){
       boolean result=false;
       SaveIntoBase st = new SaveIntoBase("mySql","marker_control");
       for (Object row:data){
           HashMap rowTemp=(HashMap)row;
           HashMap usl =  new HashMap();
           usl.put("ID", rowTemp.get("ID").toString());
           HashMap Upd =  new HashMap();
           Upd.put("Status", rowTemp.get("Status").toString());
           try {
               result=st.update(usl, Upd);
           } catch (SQLException ex) {
               Logger.getLogger(MarkerControl.class.getName()).log(Level.SEVERE, null, ex);
           }
       }
       
       return result;
   } 
   /**
    * записывает новые данные в таблицу marker_spc
    * @param data
    * @return 
    */
   public static boolean addMarkerSpc(ArrayList data){
      boolean result=false;
      SaveIntoBase st = new SaveIntoBase("mySql","marker_spc");
      for (Object row:data){
          HashMap temp = (HashMap)row;
          if (temp.get("Status").toString().equals("1")){
              GetElementByID t = new GetElementByID("mySql","marker_spc");
              HashMap usl = new HashMap();
              usl.put("Name", temp.get("Nomenklatura").toString());
              try {
                 String NomID=t.get(usl, "Nomenklatura");
                 HashMap outH= new HashMap();
                 outH.put("Name", temp.get("Nomenklatura").toString());
                 outH.put("Status", "PASS");
                 outH.put("Add_Date", ServerDate.getDB_STR());
                 outH.put("Nomenklatura", RQ.Nomenklatura.RK.Data.getNomIDByName(temp.get("Nomenklatura").toString()));
                      if (NomID==null){ 
                              result=st.insert(outH);
                          }
                      else {
                          result= st.update(usl, outH);
                      }
              } catch (SQLException ex) {
                  Logger.getLogger(MarkerControl.class.getName()).log(Level.SEVERE, null, ex);
              }
          }
      }
     
      
      return result; 
   }
}
