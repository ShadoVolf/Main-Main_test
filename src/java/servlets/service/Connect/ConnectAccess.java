/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service.Connect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;




/**
 *
 * @author dima
 */
public class ConnectAccess {
 public static Connection ConnectAccessFile(String path,String filename) throws SQLException{
      Connection base = null;
      String dbConnect="jdbc:ucanaccess://"+path+"//"+filename+";memory=true";
      try {
                Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
                
            } catch (ClassNotFoundException ex) {
                
            }
      
      base = DriverManager.getConnection(dbConnect);  
      
      return base;
  }    
}
