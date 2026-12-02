/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.psijournal;

import java.sql.SQLException;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.GetElementsArray;

/**
 *
 * @author User
 */
public class GetPsiMachine {
    public Vector get(){
        Vector temp=new Vector();
        GetElementsArray t = new GetElementsArray("mySql","machines");
        Vector Fields= new Vector(2);
        Fields.addElement("ID");
        Fields.addElement("Name");
        try {
            temp=t.GetElements("0", "ID", Fields, "ID");
        } catch (SQLException ex) {
            Logger.getLogger(GetPsiMachine.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return temp;
    }
}
