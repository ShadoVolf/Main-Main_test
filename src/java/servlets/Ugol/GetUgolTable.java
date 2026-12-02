/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Ugol;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.GetElementByID;
import servlets.service.GetElementsArray;
import servlets.GetSpcRq;
import servlets.psijournal.GetMskByID;

/**
 *
 * @author User
 */
public class GetUgolTable {
    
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
       GetElementsArray tr= new GetElementsArray("mySql","psi_ugol");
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
            if (!datatemp.get("MSK").toString().equals("0")){
                 temp1.addElement(GetSpcRq.getSpcByID(datatemp.get("Spc").toString()));
            }
            if (datatemp.get("Daterr")!=null){
            temp1.addElement(datatemp.get("Daterr").toString());
            }
            else {
                
                temp1.addElement("0");
            }
            if (datatemp.get("Ugol1")!=null){
            
                if(datatemp.get("DopuskUgol1")!=null){
                  temp1.addElement(datatemp.get("Ugol1").toString()+"["+datatemp.get("DopuskUgol1").toString()+"]");  
                }
                else {
                  temp1.addElement(datatemp.get("Ugol1").toString());  
                }
            }
            else {
              temp1.addElement("0");  
            }
            if (datatemp.get("Ugol2")!=null){
                if (datatemp.get("DopuskUgol2")!=null){
                  temp1.addElement(datatemp.get("Ugol2").toString()+"["+datatemp.get("DopuskUgol2").toString()+"]");  
                }
                else {
                    temp1.addElement(datatemp.get("Ugol2").toString());
                }
            
            }
            else {
              temp1.addElement("0");   
            }
            if (datatemp.get("Zaiavka")!=null){
            temp1.addElement(datatemp.get("Zaiavka").toString());
            }
            else {
              temp1.addElement("0");  
            }
            if (datatemp.get("Konvert")!=null){
            temp1.addElement(datatemp.get("Konvert").toString());
            }
            else {
             temp1.addElement("0");    
            }
            if (datatemp.get("CrystalData")!=null){
            temp1.addElement(datatemp.get("CrystalData").toString().substring(0,11));
            }
            else {
                temp1.addElement("0"); 
            }
            if (datatemp.get("Electrod")!=null){
            temp1.addElement(datatemp.get("Electrod").toString());
            }
            else {
                temp1.addElement("0"); 
            }
            if (datatemp.get("ElectrodW")!=null){
            temp1.addElement(datatemp.get("ElectrodW").toString());
            }
            else {
                temp1.addElement("0"); 
            }
            if (datatemp.get("Klei")!=null){
            if (datatemp.get("Klei").toString().equals("2")){
                temp1.addElement("Ток");
            }
            else if(datatemp.get("Klei").toString().equals("3")){
                
                temp1.addElement("Ablebond");
            }
            else {
                
               temp1.addElement("-"); 
            }
            }
            else {
                temp1.addElement("0"); 
            }
            if (datatemp.get("Osnovanie")!=null){
            GetElementByID t1 = new GetElementByID("MSSql","Комплектация");
            String tep = t1.get(datatemp.get("Osnovanie").toString(),"Комплектация", "Код");
            temp1.addElement(tep);
            }
            else {
                temp1.addElement("0"); 
            }
            if (datatemp.get("Korpus")!=null){
             GetElementByID t2 = new GetElementByID("MSSql","НомКорпусы");
            String tep1 = t2.get(datatemp.get("Korpus").toString(),"Корпус", "Код");
            temp1.addElement(tep1);
            }
            else {
                temp1.addElement("0"); 
            }
            if (datatemp.get("Per")!=null){
            temp1.addElement(datatemp.get("Per").toString().substring(0,2));
            }
            else {
                temp1.addElement("0"); 
            }
            if (datatemp.get("Fmax")!=null & datatemp.get("Tmax")!=null){
            temp1.addElement(datatemp.get("Fmax").toString().substring(0,4)+"["+datatemp.get("Tmax").toString()+"]");
            }
            else if (datatemp.get("Fmax")!=null & datatemp.get("Tmax")==null){
                temp1.addElement(datatemp.get("Fmax").toString().substring(0,4));
            }
            else if (datatemp.get("Fmax")==null & datatemp.get("Tmax")!=null){
               temp1.addElement("["+datatemp.get("Tmax").toString()+"]"); 
            }
            else {
                temp1.addElement("---"); 
            }
            if (datatemp.get("Fmin")!=null & datatemp.get("Tmin")!=null){
                
               temp1.addElement(datatemp.get("Fmin").toString().substring(0,5)+"["+datatemp.get("Tmin").toString()+"]");
            }
            else if (datatemp.get("Fmin")!=null & datatemp.get("Tmin")==null){
                temp1.addElement(datatemp.get("Fmin").toString().substring(0,5));
            }
            else if (datatemp.get("Fmin")==null & datatemp.get("Tmin")!=null){
                temp1.addElement("["+datatemp.get("Tmin").toString()+"]");
            }
            else {
                temp1.addElement("---"); 
            }
            if (datatemp.get("Fptp")!=null & datatemp.get("TurnOver")!=null){
            temp1.addElement(datatemp.get("Fptp").toString().substring(0,4)+"["+datatemp.get("TurnOver").toString()+"]");
            }
             else if (datatemp.get("Fptp")==null & datatemp.get("TurnOver")!=null){
                temp1.addElement("["+datatemp.get("TurnOver").toString()+"]");
            }
             else if (datatemp.get("Fptp")!=null & datatemp.get("TurnOver")==null){
                temp1.addElement(datatemp.get("Fptp").toString());
            } 
            else {
                temp1.addElement("---"); 
            }
           
            
            
            dataOut.addElement(temp1);
            
                   } 
            }
            else {
                Vector ttt= new Vector();
                for (int i=0;i<18;i++){
                    ttt.addElement("0");
                    
                }
                dataOut.addElement(ttt);
            }
           
        } catch (SQLException ex) {
            Logger.getLogger(GetUgolTable.class.getName()).log(Level.SEVERE, null, ex);
        }

        return dataOut;
    }
    
}
