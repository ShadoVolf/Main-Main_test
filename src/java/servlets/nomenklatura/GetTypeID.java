/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.nomenklatura;

import Admin.DB.Connect.Connect;
import java.sql.Connection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;



/**
 *
 * @author User
 */
public class GetTypeID {
   public static  int getTypeID(String temp){
        int id=0;
     
   
        try {

            Connection base = Connect.getConnection("MSSql");
            Statement  st = base.createStatement();
                    
            String sql="Select * from НомРКНомера where НомерРК='"+temp+"'";

            ResultSet rs = st.executeQuery(sql);
            if (rs.next()){ 
            id=rs.getInt("код");
            }         
                   
            
            st.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
          
        System.err.print("Error  get type id");
        }
        
        
        return id;
    } 
}
