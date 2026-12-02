/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Options;

import java.util.HashMap;

/**
 *
 * @author dima
 */
public class ClassConstants {
    private static HashMap  sync = new HashMap();
    
    public static void setSyncFiles(boolean temp,String ID){
        
        sync.put(ID, temp);
        
    }
    public static boolean getSyncFiles(String ID){
        if (sync.get(ID)!=null){
            boolean f= (Boolean) sync.get(ID);
            return f;
        }
        else {
          setSyncFiles(true,ID);
         return getSyncFiles(ID); 
        }
    }
}
