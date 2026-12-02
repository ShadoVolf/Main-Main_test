/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.nomenklatura;


import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;
import marker.GetMskCode;
import servlets.service.DataConverter;
import servlets.service.GetElementsArray;


/**
 *
 * @author Dima
 */
public class Nomenklatura_Res {
    public static Vector getType(){
        Vector types;
            GetElementsArray t = new GetElementsArray("MSSql","НомРКНомера");
            Vector Fields = new Vector();
            Fields.addElement("Код");
            Fields.addElement("НомерРК");
            HashMap usl = new HashMap();
            usl.put("Sort", "НомерРК");
            types=t.GetElementsVector(usl, Fields, "ASC");
        return types;
    } 
    public static Vector getTypeSingle(){
        Vector types= DataConverter.getVectorSingle(getType(), 1);
        return types;
    } 
    
    public static Vector getSpc(String type){
         Vector spc;
         String Type_ID=GetMskCode.getTypeKod(type);
         GetElementsArray t = new GetElementsArray("MSSql","Номенклатура");
         Vector Fields = new Vector();
         Fields.addElement("номенклатура");
         Fields.addElement("наименование");
         HashMap usl = new HashMap();
         usl.put("Sort", "наименование");
         usl.put("РКНомер", Type_ID);
         spc=t.GetElementsVector(usl, Fields, "ASC");
        return spc;
    }   
   public static Vector getSpcSingle(String type){
       Vector spcSingle = DataConverter.getVectorSingle(getSpc(type), 1);
       return spcSingle;
   } 
   public static int getMskCount(String Msk){
       int result=0;
         String Type_ID=GetMskCode.getMskKod(Msk);
        GetElementsArray t = new GetElementsArray("MSSql","Операции");
         Vector Fields = new Vector();
         Fields.addElement("мск");
         Fields.addElement("годных");
         Fields.addElement("Счетчик");
         Fields.addElement("проведена");
         HashMap usl = new HashMap();
         usl.put("Sort", "Счетчик");
         usl.put("мск", Type_ID);
         Vector opr=t.GetElementsVector(usl, Fields, "ASC");
         int count=0;
        for (Iterator it=opr.iterator();it.hasNext();) {
            Object temp_c=it.next();
            Vector temp_c1=(Vector)temp_c;
            
            int f=Integer.valueOf(temp_c1.get(2).toString());
            int ff=Integer.valueOf(temp_c1.get(3).toString());
            if (f>count & ff>0){
                count =f;
                result=Integer.valueOf(temp_c1.get(1).toString());
            }
        }
       return result;
   }
}
