/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;


import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.Vector;


/**
 *
 * @author Dima
 */
public class DataConverter {
    public static Vector ChangeHashMapToVectorDB (Vector temp){
        
        Vector vec= new Vector();
        for (Iterator it = temp.iterator(); it.hasNext();) {
            Object temp1 = it.next();
            HashMap temphash = (HashMap) temp1;
            Set gg=temphash.keySet();
            Object[] te=gg.toArray();
            Vector tempvec= new Vector();
            for (int j=0; j<temphash.size();j++){
                tempvec.addElement(temphash.get(te[j].toString()));
            }
            vec.addElement(tempvec);
        }
        
        return vec; 
    }
    public static Vector getVectorSingle(Vector temp,int ID){
        Vector types= new Vector();
        for (Iterator it = temp.iterator(); it.hasNext();) {
            Object temp2 = it.next();
            Vector temp1=(Vector)temp2;
            types.addElement(temp1.get(ID));
               }
        return types;
    } 
       public static String CreateSerNum(String Ser,int N){
          String result="";
          if (N<10){
                   result=Ser+"000"+String.valueOf(N);  
                 }
                 if (N>=10 & N<100){
                     result=Ser+"00"+String.valueOf(N); 
                 }
                 if (N>=100 & N<1000){
                     result=Ser+"0"+String.valueOf(N); 
                 }
                 if (N>=1000){
                 result=Ser+String.valueOf(N);
                 }
          
          return result;
      }
    
    
}
