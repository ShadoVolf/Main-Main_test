/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.psijournal;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.GetElementsArray;
import servlets.GetSpcRq;

/**
 *
 * @author User
 */
public class GetPsiJournal {
  
   
    public Vector getTable(HashMap Filtr){
       Vector data = null;
       Vector dataOut = new Vector();
       HashMap usl=new HashMap();
           Set gg=Filtr.keySet();
    Object[] te=gg.toArray();
       for (int i=0;i<Filtr.size();i++){
        if (!te[i].toString().equals("Page")){
            usl.put(te[i].toString(), Filtr.get(te[i].toString()));
        }   
       }
       Integer Page=Integer.parseInt(Filtr.get("Page").toString());
       GetElementsArray tr= new GetElementsArray("mySql","psi_journal");
        try {
            data=tr.GetElementsHashMapDesc(usl, null, (Page-1)*200, 200);
            
             if (data.size()>0){ 
            
            for (int j=0;j<data.size();j++){
                HashMap datatemp=(HashMap) data.get(j);
               Vector temp1 = new Vector();
               System.err.print(j);
            temp1.addElement(datatemp.get("ID").toString());
            try {
                int g= Integer.valueOf(datatemp.get("MSK").toString());
                temp1.addElement(GetMskByID.getMsk(datatemp.get("MSK").toString()));
            }
            catch (NumberFormatException e){
                temp1.addElement(datatemp.get("MSK").toString());
            }
            
            temp1.addElement(GetSpcRq.getSpcByID(datatemp.get("Spc").toString()));
            temp1.addElement(GetLoginByID.get(datatemp.get("Operator").toString()));
            temp1.addElement(datatemp.get("Dater").toString());
            temp1.addElement(datatemp.get("alln").toString());
            temp1.addElement(datatemp.get("Good").toString());
            temp1.addElement(datatemp.get("Bad").toString());
            String brak1="";
            for (int i=0;i<10;i++){
                
                if (Integer.parseInt(datatemp.get("Count"+(i+1)).toString())>0){
                    Vector t=GetBrakCode.Get(datatemp.get("N"+(i+1)).toString());
                    brak1=brak1+"  "+t.get(1).toString()+"("+t.get(2).toString()+")="+datatemp.get("Count"+(i+1)).toString(); 
                }
            }
            if (datatemp.get("Anomal")!=null){
                brak1=brak1+"  Аномальных = "+datatemp.get("Anomal").toString();
            }
            if (datatemp.get("Nezamer")!=null){
                brak1=brak1+"  Незамер = "+datatemp.get("Nezamer").toString();
            }
            temp1.addElement(brak1);
            temp1.addElement(datatemp.get("Per").toString());
            temp1.addElement(GetMachineByID.get(datatemp.get("Machine").toString()));
            dataOut.addElement(temp1);
            
                   } 
            }
            else {
                Vector ttt= new Vector();
                for (int i=0;i<11;i++){
                    ttt.addElement("0");
                    
                }
                dataOut.addElement(ttt);
            }
           
        } catch (SQLException ex) {
            Logger.getLogger(GetPsiJournal.class.getName()).log(Level.SEVERE, null, ex);
        }
   
       return dataOut;
   }
}
