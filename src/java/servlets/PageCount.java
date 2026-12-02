/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;

import servlets.service.GetElementsArray;
import java.util.HashMap;

/**
 *
 * @author User
 */
public class PageCount {
   private String Type;
   private String Table;
  public PageCount(String Type,String Table){
       this.Type=Type;
       this.Table=Table;
       
   }
   public int getPageCount(HashMap usl,Integer PageN){
       int k=0;
        
           GetElementsArray ff= new GetElementsArray(Type,Table);
  
            k=(ff.GetElementsCount(usl) /PageN)+1;

       return k;
   } 
}
