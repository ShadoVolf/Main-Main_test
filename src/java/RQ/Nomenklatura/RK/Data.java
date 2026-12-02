/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package RQ.Nomenklatura.RK;

import Admin.DB.Read.GetElementByID;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;



/**
 *
 * @author dima
 */
public class Data {
    public static String getNomByID(String ID){
        String result="";
        GetElementByID tr= new GetElementByID("MSSql","Номенклатура");
        try {
            result= tr.get(ID, "наименование", "номенклатура");
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return result;
    }
       public static String getNomIDByName(String Nom){
        String result="";
        GetElementByID tr= new GetElementByID("MSSql","Номенклатура");
        try {
            result= tr.get(Nom, "номенклатура", "наименование");
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return result;
    }
    public static HashMap getCustomer(String ID){
        HashMap result= new HashMap();
        result.put("Контрагент", getCustomerName(ID));
        result.put("Договор", getCustomerContract(ID));
        return result;
    }
    public static String getCustomerName(String ID){
        String result="";
        GetElementByID tr= new GetElementByID("MSSql","Контрагент");
        try {
            result= tr.get(ID, "Контрагент", "код контрагента");
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
    public static String getCustomerContract(String ID){
        String result="";
        GetElementByID tr= new GetElementByID("MSSql","КонтрагентДоговор");
        try {
            result= tr.get(ID, "Договор", "код контрагента");
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
    /**
     * Функция проверяет разрещено ли маркировка данной номенклатуры
     * @param Nomenklatura - Наименование номенклатуры 
     * @return TRUE/FALSE (FALSE)
     */
    public static boolean isMarkerPass(String Nomenklatura){
       boolean result=false;
        GetElementByID t= new GetElementByID("mySql","marker_spc");
        HashMap usl = new HashMap();
        usl.put("Name", Nomenklatura);
        try {
            String temp=t.get(usl, "Status");
            if (temp!=null){
                result = temp.equals("PASS");
            }
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return result;
    }
}
