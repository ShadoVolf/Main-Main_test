/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.psijournal;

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
public class GetPsiDate {
    public Vector getDate(String year, String mounth){
  Vector name = new Vector();        
   
        try {

            Connection base=Connect.getConnection("mySql");
            String sql = null;
            if (!year.equals("0")&!mounth.equals("0")){
                sql="Select * from `psi_journal` where yearrr='"+year+"' and mounth='"+mounth+"' order by Dater";
            }
            else if(mounth.equals("0")&!year.equals("0")){
                sql="Select * from `psi_journal` where yearrr='"+year+"' order by Dater";
            }
            else if (year.equals("0")){
              sql="Select * from `psi_journal` order by Dater";  
            }
            PreparedStatement statement = base.prepareStatement(sql);
            
            ResultSet rs = statement.executeQuery();
            rs.first(); 
            String temp=rs.getString("Dater");            
            name.addElement(temp);
            while (rs.next()){
                if (!temp.equals(rs.getString("Dater"))){
                    temp=rs.getString("Dater");
                       name.addElement(temp);
                    }
                   } 
                                
              statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get psi journal date");
        }
        
        
       return name; 
    } 
    
   public Vector getMounth(String year){
  Vector name = new Vector();       
   
        try {
           
            Connection base=Connect.getConnection("mySql");
            String sql = null;
            if (!year.equals("0")){
                sql="Select * from `psi_journal` where yearrr='"+year+"' order by mounth";
            }
             else {
              sql="Select * from `psi_journal` order by mounth";  
            }
            PreparedStatement statement = base.prepareStatement(sql);
            
            ResultSet rs = statement.executeQuery();
            rs.first(); 
            String temp=rs.getString("mounth");            
            name.addElement(temp);
            while (rs.next()){
                if (!temp.equals(rs.getString("mounth"))){
                       temp=rs.getString("mounth");
                       name.addElement(temp);
                       
                    }
                   } 
                                
              statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get psi journal mounth");
        }
        
        
       return name; 
    }   
    
   public Vector getYear(){
  Vector name = new Vector();
        
   
        try {
           
            Connection base=Connect.getConnection("mySql");
            String sql = null;
           
              sql="Select * from `psi_journal` order by yearrr";  
            
            PreparedStatement statement = base.prepareStatement(sql);
            
            ResultSet rs = statement.executeQuery();
            rs.first(); 
            String temp=rs.getString("yearrr");            
            name.addElement(temp);
            while (rs.next()){
                if (!temp.equals(rs.getString("yearrr"))){
                    temp=rs.getString("yearrr");
                       name.addElement(temp);
                    }
                   } 
                                
              statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get psi journal year");
        }
        
        
       return name; 
    }    
   
   
   
}
