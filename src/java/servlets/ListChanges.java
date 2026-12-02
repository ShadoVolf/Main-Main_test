/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;

import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Vector;

/**
 *
 * @author User
 */
public class ListChanges {
  public  Vector list(int N){    
     Vector users = new Vector();
       

         try
           {
                Connection base = Connect.getConnection("mySql");
                Statement st=base.createStatement();
                String sql="Select * from `programs_changes` where ProgramID='"+N+"'";
                ResultSet rs=st.executeQuery(sql);
                if (rs.first()){
                Vector gg= new Vector();
                gg.addElement(rs.getString("Text"));
                gg.addElement(rs.getString("Date"));
                 users.addElement(gg);
                while (rs.next()){
                    Vector gg1= new Vector();
                    gg1.addElement(rs.getString("Text"));
                    gg1.addElement(rs.getString("Date"));
                    users.addElement(gg1);
                    
                }
                }
                st.close();
                base.close();
               
           }
           catch (Exception e)
           {   
               
               
           }
       
       return users;
   }  
}
