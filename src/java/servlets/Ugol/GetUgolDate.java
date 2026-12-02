/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Ugol;

import java.util.HashMap;
import java.util.Vector;
import servlets.service.GetElementsArray;

/**
 *
 * @author User
 */
public class GetUgolDate {
     public Vector getYear(){
         Vector name = new Vector();
        GetElementsArray f = new GetElementsArray("mySql","psi_ugol");
        name=f.GetDistinctElements(null, "yearrr");   
        return name;  
     }
     public Vector getMounth(String year){
         Vector name = new Vector();  
         GetElementsArray f = new GetElementsArray("mySql","psi_ugol");
         HashMap usl = new HashMap();
         usl.put("Sort", "ID");
         usl.put("yearrr", year);
        name=f.GetDistinctElements(usl, "mounth");   
       return name;   
     }
     
      public Vector getDate(String year, String mounth){
         Vector name = new Vector();   
         GetElementsArray f = new GetElementsArray("mySql","psi_ugol");
         HashMap usl = new HashMap();
         usl.put("Sort", "ID");
         if (year==null){
             year="0";
         }
         if (mounth==null){
             mounth="0";
         }
         usl.put("yearrr", year);
         usl.put("mounth", mounth);
        name=f.GetDistinctElements(usl, "Daterr");  
         return name;  
      }
    
}
