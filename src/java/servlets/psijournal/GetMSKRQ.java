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
public class GetMSKRQ {
    
    public Vector Get(String spc){
    GetElementsArray t = new GetElementsArray("MSSql","МСК");
    Vector msk= new Vector();
    Vector Fields= new Vector(2);
    Fields.addElement("мск");
    Fields.addElement("мскРеал");
        try {
            msk=t.GetElements(spc,"КодНоменклатуры", Fields, "мскРеал");
        } catch (SQLException ex) {
            Logger.getLogger(GetMSKRQ.class.getName()).log(Level.SEVERE, null, ex);
        }
    return msk;
    }
    
    
    
    
}
