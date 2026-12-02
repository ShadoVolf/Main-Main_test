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
public class GetTU {
   public  Vector getTU(){
        Vector types =new Vector();
        try {
   
            Connection base = Connect.getConnection("mySql");
            PreparedStatement statement = base.prepareStatement("Select * from `doc_tu` Order by NN");
            ResultSet rs = statement.executeQuery();
            rs.first(); 
            Vector gg = new Vector();
            gg.addElement(rs.getString(2));
            if (rs.getString(3)==null){
                gg.addElement(""); 
            
            }
            else{
             gg.addElement(rs.getString(3));  
            }
            if (rs.getString(4)==null){
                gg.addElement(""); 
            
            }
            else{
              gg.addElement(rs.getString(4));   
            }
            types.addElement(gg);
                 while(rs.next()){
                    Vector gg1 = new Vector(); 
                    gg1.addElement(rs.getString(2));
                     if (rs.getString(3)==null){
            gg1.addElement(""); 
            }
            else{
             
             gg1.addElement(rs.getString(3));
            }
            if (rs.getString(4)==null){
            gg1.addElement(""); 
            }
            else{
              
              gg1.addElement(rs.getString(4));
            }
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
