/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;


import Admin.DB.Connect.Connect;
import java.util.Vector;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author User
 */
public class GetPoNames {
    
    public Vector getNames(String id0,String id){
        Vector name = new Vector();
       
   
        try {

            Connection base = Connect.getConnection("mySql");
            ResultSet rs;
            
            ResultSet rs1;
            if (id0==null & id!=null){
            PreparedStatement statement = base.prepareStatement("Select * from `po_sub_razdel` where ID='"+id+"'");
            rs = statement.executeQuery();
            rs.first(); 
            PreparedStatement statement1 = base.prepareStatement("Select * from `po_razdel` where ID='"+rs.getString(2) +"'");
            rs1 = statement1.executeQuery();
            rs1.first();
            name.addElement(rs.getString(3));
            name.addElement(rs1.getString(2));
            name.addElement(rs.getString(4));
            name.addElement(rs1.getString(3));
            name.addElement(rs1.getString(1));
            statement1.close();
            statement.close();
            }
            else if (null!=id0){
                 PreparedStatement statement1 = base.prepareStatement("Select * from `po_razdel` where ID='"+id0+"'");
            rs1 = statement1.executeQuery();
            rs1.first();  
             PreparedStatement statement = base.prepareStatement("Select * from `po_sub_razdel` where Razdel='"+id0+"'");
            rs = statement.executeQuery();
            rs.first(); 
            name.addElement(rs.getString(3));
            name.addElement(rs1.getString(2));
            name.addElement(rs.getString(4));
            name.addElement(rs1.getString(3));
            name.addElement(rs1.getString(1));
            statement1.close();
            statement.close();
                
            }
            
            
                
           
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get po name");
        }
        
        
       return name; 
    }
    
}
