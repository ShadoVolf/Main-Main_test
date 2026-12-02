/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.temperature;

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
public class GetTempInt {
    public Vector get(){
        Vector t= new Vector();
        Vector Fields = new Vector(3);
        GetElementsArray temp = new GetElementsArray("mySql","temperatureprofile");
        Fields.addElement("ID");
        Fields.addElement("Name");
        Fields.addElement("Temperatures");
        Fields.addElement("Code");
        GetElementByID tf = new GetElementByID("mySql","profiledata");
        try {
            Vector profile = temp.GetElements("0", "ID", Fields, "Name");
            for (int i=0;i<profile.size();i++){
                Vector s = (Vector) profile.get(i);
                Vector s1 = new Vector(5);
                s1.addElement(s.get(0));
                s1.addElement(s.get(1));
                s1.addElement(s.get(2));
                s1.addElement(s.get(3));
                s1.addElement(tf.get(s.get(0).toString(),"Time", "ProfileIndex"));
                t.addElement(s1);
                
            }
        } catch (SQLException ex) {
            Logger.getLogger(GetTempInt.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return t;
    }
}
