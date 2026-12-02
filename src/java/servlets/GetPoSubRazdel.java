/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;


import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
/**
 *
 * @author User
 */
public class GetPoSubRazdel {
   public  Vector getRazdel(String k){
        Vector types =new Vector();    
   
        try {
            
            Connection base = Connect.getConnection("mySql");
           String tt=null;
            if (!k.equals("0")){
            tt="Select * from `po_sub_razdel` where Razdel='"+k+"'";
            }
            else{
            tt="Select * from `po_sub_razdel`";   
            }
            PreparedStatement statement = base.prepareStatement(tt);
            ResultSet rs = statement.executeQuery();
            rs.first(); 
            Vector gg = new Vector(3);
            gg.addElement(rs.getInt(1));
            gg.addElement(rs.getInt(2));
            gg.addElement(rs.getString(3));
            types.addElement(gg);
                 while(rs.next()){
                    Vector gg1 = new Vector(3); 
                    gg1.addElement(rs.getInt(1));
                    gg1.addElement(rs.getInt(2)); 
                    gg1.addElement(rs.getString(3));
                    types.addElement(gg1);  
                     }
           
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get sub razdel po");
        ex.printStackTrace();
        }
        
        
        return types;
    } 
}
