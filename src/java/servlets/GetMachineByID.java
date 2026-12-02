/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;

import servlets.service.GetElementByID;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 *
 * @author User
 */
public class GetMachineByID {
    public static String get(String ID){
        String machine=null;
        GetElementByID t = new GetElementByID("mySql","machines");
        try {
            machine=t.get(ID, "Name", "ID");
        } catch (SQLException ex) {
            Logger.getLogger(GetMachineByID.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return machine;
    }
}
