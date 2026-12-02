/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Read;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.GetElementByID;

/**
 *
 * @author Dima
 */
public class ID_By_Name {
    public static String get (HashMap con){
        String ID = null;
        
        try {
            GetElementByID t = new GetElementByID(con.get("DB").toString(),con.get("Table").toString());
            ID=t.get(con.get("Name").toString(),con.get("ID").toString(),con.get("Name_Field").toString());
        } catch (SQLException ex) {
            Logger.getLogger(ID_By_Name.class.getName()).log(Level.SEVERE, null, ex);
        }
        return ID;
    }
}
