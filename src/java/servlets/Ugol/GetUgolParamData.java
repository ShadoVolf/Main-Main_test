/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Ugol;

import java.util.Vector;
import servlets.service.GetElementsArray;

/**
 *
 * @author User
 */
public class GetUgolParamData {
    
    public Vector get(String parametr){
        Vector out = new Vector();
         GetElementsArray f = new GetElementsArray("mySql","psi_ugol");
        out=f.GetDistinctElements(null, parametr);
        return out;
    }
    
}
