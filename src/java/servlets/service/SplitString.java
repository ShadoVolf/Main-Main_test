/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

import java.util.Vector;

/**
 *
 * @author User
 */
public class SplitString {
   
public static Vector split(String temp){
        Vector d=split(temp,",");
     
        return d;
    }
  public static Vector split(String temp,String symbol){
        Vector d= new Vector();
        int last=0;
        
        for (int i=0; i<temp.length(); i++){
            if (temp.substring(i,i+1).equals(symbol)){
                d.addElement(temp.substring(last, i));
                last=i+1;
            }
           
        }
        d.addElement(temp.substring(last)); 
        return d;
    } 
  
}
