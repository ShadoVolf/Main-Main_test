/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.psijournal;

import java.sql.SQLException;
import java.util.Vector;
import servlets.service.GetElementByID;
import servlets.service.GetElementsArray;

/**
 *
 * @author User
 */
public class GetMeasuredMSK {
    public Vector get(int n){
        Vector temp= new Vector();
        GetElementsArray t = new GetElementsArray("mySql","psi_journal");
        Vector Fields = new Vector(3);
        Fields.addElement("ID");
        Fields.addElement("MSK");
        Fields.addElement("Spc");
        Vector result = new Vector(n);
        try {
            temp=t.GetElements("0", "ID", Fields, "ID");
            GetElementByID nn = new GetElementByID("MSSql","МСК");
            GetElementByID nn1 = new GetElementByID("MSSql","Номенклатура");
            int k=0;
            while (k<=n & (temp.size()-(k+1))>=0){
                Vector temp1= new Vector(3);
                Vector temp2=(Vector) temp.get(temp.size()-(k+1));
                
                temp1.addElement(temp2.get(0));
                try {
                   Integer.valueOf(temp2.get(1).toString());
                   Integer.valueOf(temp2.get(2).toString());
                }
                catch (NumberFormatException e){
                  temp1.addElement(null);
                  temp1.addElement(null);
                }
                temp1.addElement(nn.get(temp2.get(1).toString(),"мскРеал", "мск"));
                temp1.addElement(nn1.get(temp2.get(2).toString(),"наименование", "номенклатура"));
                result.addElement(temp1);
                k++;
            }
            
        } catch (SQLException ex) {
            
        }
        
        return result;
    }
}
