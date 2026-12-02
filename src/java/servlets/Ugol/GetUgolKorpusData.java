/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Ugol;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.GetElementByID;
import servlets.service.GetElementsArray;

/**
 *
 * @author User
 */
public class GetUgolKorpusData {
    public Vector get(){
        Vector out = new Vector();
         GetElementsArray f = new GetElementsArray("mySql","psi_ugol");
        Vector temp=f.GetDistinctElements(null, "Korpus");
        GetElementByID t = new GetElementByID("MSSql","НомКорпусы");
        
        for (int i=0; i<temp.size(); i++){
            try {
                HashMap te = new HashMap();
                if (temp.get(i)!=null){
                te.put("Код", temp.get(i).toString());
                te.put("Строка", t.get(temp.get(i).toString(), "Корпус", "Код"));
                }
                else {
                    te.put("Код", null);
                    te.put("Строка", null);
                }
                
                out.addElement(te);
            } catch (SQLException ex) {
                Logger.getLogger(GetUgolKorpusData.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return out;
    } 
}
