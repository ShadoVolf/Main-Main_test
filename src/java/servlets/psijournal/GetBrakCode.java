/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.psijournal;

import java.sql.SQLException;
import java.util.Vector;
import servlets.service.GetElementByID;

/**
 *
 * @author User
 */
public class GetBrakCode {
    
    public static Vector Get(String ID) throws SQLException{
        Vector temp= new Vector();
        GetElementByID t = new GetElementByID("mySql","psi_codificator");
        Vector names = new Vector(4);
        names.addElement("Parametr");
        names.addElement("Name");
        names.addElement("Code");
        names.addElement("Note");
        temp=t.getRow(ID, "ID", names);
                
        
        
        return temp;
    }
    
}
