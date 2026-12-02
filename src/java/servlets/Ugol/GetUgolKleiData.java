/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Ugol;
import java.util.HashMap;
import java.util.Vector;
import servlets.service.GetElementsArray;
/**
 *
 * @author User
 */
public class GetUgolKleiData {
    public Vector get(){
        Vector out = new Vector();
         GetElementsArray f = new GetElementsArray("mySql","psi_ugol");
        Vector temp=f.GetDistinctElements(null, "Klei");
        
        
        for (int i=0; i<temp.size(); i++){
            
                HashMap te = new HashMap();
                if (temp.get(i)!=null){
                te.put("Код", temp.get(i).toString());
                String m = null;
                if (temp.get(i).toString().equals("1")){
                    m="Не Определено";
                }
                else if (temp.get(i).toString().equals("2")){
                    m="Ток";
                }
                else if (temp.get(i).toString().equals("3")){
                    m="Ablubond";
                }
                else {
                  m="Не Определено";  
                }
                te.put("Строка", m);
                }
                else {
                    te.put("Код", null);
                    te.put("Строка", null);
                }
                
                out.addElement(te);
            
        }
        return out;
    } 
}
