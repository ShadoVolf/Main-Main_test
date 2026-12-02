/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Statistic;

import java.util.HashMap;
import java.util.Vector;
import servlets.service.GetElementsArray;

/**
 *
 * @author dima
 */
public class getPsiParameters {
     public static Vector get(){
        Vector types;
            GetElementsArray t = new GetElementsArray("mySql","psi_codificator");
            Vector Fields = new Vector();
            Fields.addElement("ID");
            Fields.addElement("Name");
            HashMap usl = new HashMap();
            usl.put("Sort", "Name");
            types=t.GetElementsVector(usl, Fields, "ASC");
        return types;
    } 
}
