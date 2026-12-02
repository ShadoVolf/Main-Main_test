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
import servlets.service.SaveIntoBase;
import servlets.service.SplitString;


/**
 *
 * @author User
 */
public class SaveTempInterval {
    public boolean Save(Vector Data){
        boolean s=false;
        SaveIntoBase r = new SaveIntoBase("mySql","temperatureprofile");
        Vector Fields = new Vector(3);
        Fields.addElement("Name");
        Fields.addElement("Temperatures");
        Fields.addElement("code");
        Vector values =new Vector(3);
        values.addElement(Data.get(0));
        
        try {
            Vector tt = SplitString.split(Data.get(1).toString(),",");
            String temp2="";
            for (int j=0;j<tt.size();j++){
               temp2=temp2+tt.get(j).toString()+" "; 
            }
            values.addElement(temp2);
        values.addElement(Data.get(2));
            s=r.insert(Fields, values);
            if(s){
                
                GetElementByID h = new GetElementByID("mySql","temperatureprofile");
                String ID=h.get(Data.get(0).toString(), "ID", "Name");
                SaveIntoBase r1 = new SaveIntoBase("mySql","profiledata");
                Vector Fields1 = new Vector();
                Fields1.addElement("ProfileIndex");
                Fields1.addElement("N");
                Fields1.addElement("Temperature");
                Fields1.addElement("Name");
                Fields1.addElement("Time");
                
                for (int i=0;i<tt.size();i++){
                    if(s){
                    Vector v=new Vector();
                    v.addElement(ID);
                    v.addElement(String.valueOf(i));
                    v.addElement(tt.get(i).toString());
                    v.addElement(Data.get(0));
                    v.addElement(Data.get(3));
                    s=r1.insert(Fields1, v);
                    }
                    else{
                       break; 
                    }
                }
                
            }
        } catch (SQLException ex) {
            Logger.getLogger(SaveTempInterval.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
        return s;
    }
    
public boolean Update(Vector Data){
        boolean s=false;
        SaveIntoBase r = new SaveIntoBase("mySql","temperatureprofile");
        Vector Fields = new Vector(3);
        Fields.addElement("Temperatures");
        Fields.addElement("code");
        Vector values =new Vector(3);
        try {
            Vector tt = SplitString.split(Data.get(1).toString(),",");
            String temp2="";
            for (int j=0;j<tt.size();j++){
               temp2=temp2+tt.get(j).toString()+" "; 
            }
            values.addElement(temp2);
            values.addElement(Data.get(2));
            s=r.update("ID", Data.get(0).toString(), Fields, values);
            if(s){
                SaveIntoBase r1 = new SaveIntoBase("mySql","profiledata");
                s=r1.delete("ProfileIndex", Data.get(0).toString());
                Vector Fields1 = new Vector();
                GetElementByID n = new GetElementByID("mySql","temperatureprofile");
                String Name=n.get(Data.get(0).toString(), "Name", "ID");
                Fields1.addElement("ProfileIndex");
                Fields1.addElement("N");
                Fields1.addElement("Temperature");
                Fields1.addElement("Name");
                Fields1.addElement("Time");
                
                for (int i=0;i<tt.size();i++){
                    if(s){
                    Vector v=new Vector();
                    v.addElement(Data.get(0).toString());
                    v.addElement(String.valueOf(i));
                    v.addElement(tt.get(i).toString());
                    v.addElement(Name);
                    v.addElement(Data.get(3));
                    s=r1.insert(Fields1, v);
                    }
                    else{
                       break; 
                    }
                }
                
            }
        } catch (SQLException ex) {
            Logger.getLogger(SaveTempInterval.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
        return s;
    }    
}
