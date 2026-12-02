/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package servlets.marker;

import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


/**
 *
 * @author Dima
 */
public class GetNomByID {
    
    public static String getNomByID(String ID){
        String Nom="";
          try {

            Connection base =Connect.getConnection("mySql"); 
            String sql;
            ResultSet rs; 

             sql="Select * from Nomenklatura where ID='"+ID+"' order by ID";
             PreparedStatement statement = base.prepareStatement(sql);       
             rs = statement.executeQuery();
             if (rs.first()){
                Nom=rs.getString(2);
            }
            statement.close();
            base.close();
         
        }
        catch (SQLException ex) {
     
        }
        return Nom;
    }
     public static String getIDByNom(String Nom){
        String ID="";
          try {

            Connection base =Connect.getConnection("mySql"); 
            String sql;
            ResultSet rs; 

             sql="Select * from Nomenklatura where Name='"+Nom+"' order by ID";
             PreparedStatement statement = base.prepareStatement(sql);       
             rs = statement.executeQuery();
             if (rs.first()){
                ID=rs.getString(1);
            }
            statement.close();
            base.close();
         
        }
        catch (SQLException ex) {
     
        }
        return ID;
    }
     public static String getKorpusByID(String ID){
        String Korpus="";
          try {

            Connection base =Connect.getConnection("mySql"); 
            String sql;
            ResultSet rs; 

             sql="Select * from Nomenklatura where ID='"+ID+"' order by ID";
             PreparedStatement statement = base.prepareStatement(sql);       
             rs = statement.executeQuery();
             if (rs.first()){
                Korpus=rs.getString("Korpus");
            }
            statement.close();
            base.close();
         
        }
        catch (SQLException ex) {
     
        }
        return Korpus;
    }
}
