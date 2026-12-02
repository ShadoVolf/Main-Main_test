/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Connect;

import Admin.Servers.Server_Options;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Properties;

/**
 *
 * @author User
 */
public class Connect {
   
   public static Connection getConnection(String Type) throws SQLException{
       return getConnection(Type,null);
   }
  public static Connection getConnection(String Type, HashMap Server) throws SQLException{
       Server_Options serv;
       Connection base = null;
       if (Server!=null){
           serv= new Server_Options(Type, Server); 
       }
       else {
          serv= new Server_Options(Type); 
       }
        try {
            Class.forName(serv.getDriver()).newInstance();            
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException e) {
            
        }        
            Properties properties = new Properties();
            properties.setProperty("user", serv.getUser());
            properties.setProperty("password", serv.getPassword());
            properties.setProperty("useUnicode", "true");
            properties.setProperty("characterEncoding", "cp1251");
            base = DriverManager.getConnection(serv.getURL(), properties); 
  
       return base;
   }   
    
}
