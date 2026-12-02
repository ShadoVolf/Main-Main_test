/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.psijournal;

import java.sql.SQLException;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.GetElementByID;
import servlets.service.GetElementsArray;

/**
 *
 * @author User
 */
public class getBrakType {
    public Vector Get(String spc){
     GetElementByID t= new GetElementByID("mySql","specification");
     GetElementsArray tt = new GetElementsArray("mySql","psi_codificator");
     Vector Fields1 = new Vector(2);
     Fields1.addElement("ID");
     Fields1.addElement("Parametr");
     Fields1.addElement("Name");
     Vector Fields = new Vector();
     Vector Names = new Vector();
      Vector ID = new Vector();
     Vector data = new Vector();
     Vector dataout = new Vector();
        try {
            Vector temp=tt.GetElements("0", "ID", Fields1, "Name");
            for (int i=0; i<temp.size();i++){
                Vector temp2=  (Vector) temp.get(i);
              Fields.addElement(temp2.get(1));  
              Names.addElement(temp2.get(2));
              ID.addElement(temp2.get(0));
            }
            data=t.getRow(spc, "Nom", Fields);
           if (!data.isEmpty()){ 
            for (int i=0; i<data.size();i++){
                if (data.get(i)!=null){
                if ((data.get(i).toString().equals("1"))){
                    Vector temp3= new Vector(2);
                    temp3.addElement(ID.get(i));
                    temp3.addElement(Names.get(i));
                    dataout.addElement(temp3);
                }
                }
            }
           }
           else {
              for (int i=0; i<temp.size();i++){
                   Vector temp3= new Vector(2);
                    temp3.addElement(ID.get(i));
                    temp3.addElement(Names.get(i));
                    dataout.addElement(temp3);
           }
           }
            
        } catch (SQLException ex) {
            
            Logger.getLogger(getBrakType.class.getName()).log(Level.SEVERE, null, ex);
        }
        
 
     
     
     return dataout;
    }
    
    
    
}
