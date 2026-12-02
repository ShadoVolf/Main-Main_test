/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.psijournal;

import java.sql.SQLException;
import servlets.service.GetElementByID;

/**
 *
 * @author User
 */
public class GetLoginByID {
  public static String get(String ID){
         String login=null;

        try {
           GetElementByID temp = new GetElementByID("mySql","пользователи");
           login=temp.get(ID, "Name", "ID");
        }
        catch (SQLException ex) {
        System.err.print("Error  get login ");
        }

        return login;
    }        
}
