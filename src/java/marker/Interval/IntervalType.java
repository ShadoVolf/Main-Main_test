/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker.Interval;

import servlets.marker.Servlet.Ajax.Interval.GetIntevalText;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import marker.GetMskCode;
import marker.FontString;
import servlets.service.GetElementByID;
import servlets.service.GetElementsArray;

/**
 *
 * @author dima
 */
public class IntervalType {
    private final String Code;
    public IntervalType(String code){
        Code=code;
    }
    public int getPsiCount(String Code){
        GetElementsArray t= new GetElementsArray("mySql","psidata");
        HashMap usl = new HashMap();
        usl.put("Measure_ID", Code);
        usl.put("Status", "Годен");
        return t.GetElementsCount(usl);
    }
    public List getPsiCodes(String MSK){
        String Msk_Code;
        ArrayList result= new ArrayList();
        if (MSK.contains("-")){
            Msk_Code=GetMskCode.getMskKod(MSK);
        }
        else {
            Msk_Code=MSK;
        }
        GetElementsArray t = new GetElementsArray("mySql","MSK_Join");
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        usl.put("Msk_ID", Msk_Code);
        Vector Fields= new Vector();
        Fields.addElement("Psi_protokol_ID");
        try {
            Vector temp=t.GetElementsHashMap(usl, Fields, 0, 0);
            for (Object k:temp){
                HashMap tt=(HashMap)k;
                result.add(tt.get("Psi_protokol_ID").toString());
            }
        } catch (SQLException ex) {
            Logger.getLogger(IntervalType.class.getName()).log(Level.SEVERE, null, ex);
        }
        
       return result; 
    }
    public String getIntervalType (){
        String result = null;
        String Spc_ID=getSpcIDByCOde();
       GetElementByID temp = new GetElementByID("mySql","marker_interval_code");
        try {
            result=temp.get(Spc_ID, "Code", "SPC_ID");
           /* if (!r.equals("0")){
                result="0";
            }
            else {
                result="1";
            }
*/
        } catch (SQLException ex) {
            Logger.getLogger(IntervalType.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return result;
    }
     public static List getText(HashMap data){
        Vector textVector = new Vector();
       
            String Measure_ID=data.get("Measure_ID").toString();
            String Machine_ID=data.get("Machine").toString();
            IntervalType it = new IntervalType(Measure_ID);
            HashMap options=it.getOptions(Measure_ID);
            String Inteval_Type=it.getIntervalType();
            String text;         
           String code = "";
           if (!Inteval_Type.equals("0")){
              code=Inteval_Type;
           }
   if (!code.equals("")){
            if (Machine_ID.equals("1")|| Machine_ID.equals("2")){
                text="Scale "+options.get("scaleX").toString()+","+options.get("ScaleY").toString();
                textVector.addElement(text);
                text="Speed "+options.get("T_speed").toString();
                textVector.add(text);
                text="Freq "+options.get("T_freq").toString();
                textVector.add(text);
                text="Power "+options.get("T_power").toString();
                textVector.add(text);
                  Vector GetFontString = FontString.GetFontString(1, options.get("IntervalFont").toString());
                 for (Object GetFontString1 : GetFontString) {
                  textVector.addElement(GetFontString1);
                    }
                text="text "+code;
                textVector.add(text);
             
            }
            if (Machine_ID.equals("2")){
                text="Scale "+options.get("scaleX").toString()+","+options.get("ScaleY").toString();
                textVector.addElement(text);
                text="Speed "+options.get("T_speed").toString();
                textVector.add(text);
                text="Freq "+options.get("T_freq").toString();
                textVector.add(text);
                text="Power "+options.get("T_power_2").toString();
                textVector.add(text);
                  Vector GetFontString = FontString.GetFontString(1, options.get("IntervalFont").toString());
                 for (Object GetFontString1 : GetFontString) {
                  textVector.addElement(GetFontString1);
                    }
                text="text "+code;
                textVector.add(text);
             
            }
            else if (Machine_ID.equals("3")){
                 text="velocity "+options.get("T_Speed_1").toString();
                textVector.add(text);
                text="freq "+options.get("T_Freq_1").toString();
                textVector.add(text);
                text="lamp  "+options.get("T_Power_1").toString();
                textVector.add(text);
                  Vector GetFontString = FontString.GetFontString(2, options.get(8).toString());
                 for (Object GetFontString1 : GetFontString) {
                  textVector.addElement(GetFontString1);
                  }
                text="ttstring \""+code+"\""; 
                 textVector.add(text);
                
            }
   }
        return textVector;

    }
    public String getSpcByID(){
        String result = null;
     GetElementByID temp = new GetElementByID("mySql","psidata");
        try {
            result=temp.get(Code, "Spc", "Measure_ID");
        } catch (SQLException ex) {
            Logger.getLogger(IntervalType.class.getName()).log(Level.SEVERE, null, ex);
        }
       return result; 
    }
    public String getSpcIDByCOde(){
        String result = null;
        GetElementByID tt = new GetElementByID("mySql","specification");
        try {
            result=tt.get(getSpcByID(), "ID", "Name");
        } catch (SQLException ex) {
            Logger.getLogger(IntervalType.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
    public String getMskByID(){
         String result = null;
     GetElementByID temp = new GetElementByID("mySql","psidata");
        try {
            result=temp.get(Code, "Msk", "Measure_ID");
        } catch (SQLException ex) {
            Logger.getLogger(IntervalType.class.getName()).log(Level.SEVERE, null, ex);
        }
       return result; 
        
    }
    public HashMap getOptions(String Machine_Type){
        HashMap result= new HashMap();
        GetElementByID ar = new GetElementByID("mySql","marker_regime");
        try {

            result=ar.getRowHash(getKorpusID(), "KorpusID", null);
        } catch (SQLException ex) {
            Logger.getLogger(GetIntevalText.class.getName()).log(Level.SEVERE, null, ex);
        }
        String font=getFontID(Machine_Type);
        result.put("IntervalFont", font);
        
       return result;
   }
    public String getFontID(String Machine_Type){
        
        String temp = null;
        GetElementByID ar = new GetElementByID("mySql","marker_interval_code");
        String Spc_ID=getSpcIDByCOde();
        try {
            temp=ar.get(Spc_ID,"Font"+Machine_Type , "SPC_ID");
        } catch (SQLException ex) {
            Logger.getLogger(GetIntevalText.class.getName()).log(Level.SEVERE, null, ex);
        }
        return temp;
    }
    public String getKorpusID(){
        String temp = null;
        GetElementByID ar = new GetElementByID("mySql","marker_interval_code");
        try {
            temp=ar.get(getSpcIDByCOde(),"Korpus_ID" , "SPC_ID");
        } catch (SQLException ex) {
            Logger.getLogger(GetIntevalText.class.getName()).log(Level.SEVERE, null, ex);
        }
       return temp; 
    }
    public String getCode(){
        String temp = null;
        GetElementByID ar = new GetElementByID("mySql","marker_interval_code");
        try {
            temp=ar.get(getSpcIDByCOde(),"Code" , "SPC_ID");
        } catch (SQLException ex) {
            Logger.getLogger(GetIntevalText.class.getName()).log(Level.SEVERE, null, ex);
        }
       return temp; 
    }
    public Vector getExtremumTable(){
        Vector data ;
        GetElementsArray t = new GetElementsArray("mySql","psidata");
        Vector Fields= new Vector();
        Fields.addElement("Position");
        Fields.addElement("N");
        Fields.addElement("Tmax");
        Fields.addElement("Tmin");
        HashMap usl = new HashMap();
        usl.put("Sort", "Position");
        usl.put("Status", "Годен");
        usl.put("Status2", "Good");
        usl.put("Measure_ID", Code);
        data=t.GetElementsVector(usl, Fields, "ASC"); 
        return data;
    }
  
}
