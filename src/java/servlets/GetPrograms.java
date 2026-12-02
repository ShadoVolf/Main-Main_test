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
public class GetPrograms {
    public  Vector getType(){
        Vector types =new Vector();
       
   
        try {
           
            Connection base = Connect.getConnection("mySql");
            PreparedStatement statement = base.prepareStatement("Select * from `programs_type`");
            ResultSet rs = statement.executeQuery();
            rs.first(); 
            Vector gg = new Vector(2);
            gg.addElement(rs.getInt(1));
            gg.addElement(rs.getString(4));
            types.addElement(gg);
                 while(rs.next()){
                    Vector gg1 = new Vector(2); 
                    gg1.addElement(rs.getInt(1)); 
                    gg1.addElement(rs.getString(4));
                    types.addElement(gg1);  
                     }
           
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get programs_type");
        }
        
        
        return types;
    }
    
}
