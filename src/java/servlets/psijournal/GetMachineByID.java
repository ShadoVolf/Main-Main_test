/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.psijournal;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.GetElementByID;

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
