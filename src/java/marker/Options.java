/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker;

import java.util.HashMap;
import java.util.Vector;
import servlets.Options.NPK2ServerConstants;

/**
 *
 * @author dima
 */
public class Options {
    private final String Machine_Type;
    public Options(String Machine_ID){
        Machine_Type=Machine_ID;
    }
    public HashMap get(){
        HashMap result = new HashMap();
      if (Machine_Type.equals("1")){
         
                result.put("Exe", NPK2ServerConstants.MarkerM10exe);
                result.put("temp", NPK2ServerConstants.MarkerM10temp);
      }
       else if (Machine_Type.equals("2")){
          
                result.put("Exe", NPK2ServerConstants.MarkerM10exe);
                result.put("temp", NPK2ServerConstants.MarkerM10temp);
            
        }
      else if (Machine_Type.equals("3")){
          
                result.put("Exe", NPK2ServerConstants.MarkerLNCSexe);
                result.put("temp", NPK2ServerConstants.MarkerLNCStemp);
            
        }
      else {
          result.put("Exe", "");
          result.put("temp", "");
      }
        return result;
    }
    public Vector getVector(){
        Vector result= new Vector();
        result.addElement(get());
        return result;
    }
    
}
