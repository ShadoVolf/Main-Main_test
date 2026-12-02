/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package MSK.PSI;

import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.SaveIntoBase;
import servlets.service.getServerData;

/**
 *
 * @author dima
 */
public class Data {
    public boolean SaveMskJoin(HashMap data){
        boolean result= false;
        DelMskJoin(data);
        SaveIntoBase t = new SaveIntoBase("mySql","MSK_Join");
        try {
                result=t.insert(data);

        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
    public boolean DelMskJoin(HashMap data){
        boolean result= false;
        SaveIntoBase t = new SaveIntoBase("mySql","MSK_Join");
        HashMap temp= new HashMap();
        temp.put("Msk_ID", data.get("Msk_ID").toString());
        temp.put("MSK_NOM_ID", data.get("MSK_NOM_ID").toString());
        try {
            result=t.delete(temp);
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
    public boolean SaveLot(HashMap data){
        boolean result= false;
        String Code=SaveLotMS(data);
        data.put("ID", Code);
        SaveIntoBase t = new SaveIntoBase("mySql","LotRK");
        String ttime=getServerData.getDateString();
        data.put("_Date", ttime);
        try {
                result=t.insert(data);

        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }

        

        return result;
    } 
    public boolean UpdateLotMS(HashMap data){
        boolean result=false;
        try (Connection base = Connect.getConnection("MSSql")) {
            String sql;
            Statement st = base.createStatement();
            st = base.createStatement();
            sql="Update [ИзвещенияЗаказыНомераИзделий] set [НомераИзделий]='"+data.get("Numbers")+"',[Количество]='"+data.get("Count").toString()+"' where [Код]='"+data.get("ID").toString()+"'"; 
            st.executeUpdate(sql);
            st.close();
            result=true;
        } catch (SQLException ex) {
            
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
    public boolean DeleteLot(String ID){
        boolean result=DeleteLotMS(ID);
         if (result){
             SaveIntoBase t = new SaveIntoBase("mySql","LotRK");
            try {
                result=t.delete("ID", ID);
            } catch (SQLException ex) {
                Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
            }
         }
        
        return result;
    }
    public boolean DeleteLotMS(String ID){
        boolean result=false;
        try {
            
            Connection base = Connect.getConnection("MSSql");
            String sql;
            Statement st = base.createStatement();
            st = base.createStatement();
            sql="DELETE FROM [ИзвещенияЗаказыНомераИзделий] where [Код]='"+ID+"'";
            
            st.executeUpdate(sql);
            st.close();
            base.close();
            result=true;
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
    public boolean UpdateLot(HashMap data){
        boolean result= UpdateLotMS(data);
        if (result){
         SaveIntoBase t = new SaveIntoBase("mySql","LotRK");
         String ttime=getServerData.getDateString();
         data.put("_Date", ttime);
        HashMap usl = new HashMap();
        usl.put("ID", data.get("ID").toString());
        data.remove("ID");
        data.remove("LotCode");
        data.remove("Customer");
        data.remove("Nomeklature");
        data.remove("Lot");
        
            try {
                result=t.update(usl, data);
            } catch (SQLException ex) {
                Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return result;
    }
    public String SaveLotMS(HashMap data){
         String result="1";
        try {
           
            
            Connection base = Connect.getConnection("MSSql");
            String sql;
            Statement st = base.createStatement();
            st = base.createStatement();
            sql="INSERT INTO  [ИзвещенияЗаказыНомераИзделий] (КодПартииЗаказаRQ, НомераИзделий, Количество)  Values('"+data.get("Lot").toString()+"', '"+
                    data.get("Numbers").toString()+"', '"+data.get("Count").toString()+"')";
            
            st.executeUpdate(sql);
            st.close();
            st = base.createStatement();
            String sql1="Select top(1) [Код] from [ИзвещенияЗаказыНомераИзделий] ORDER BY [Код] DESC";
            ResultSet rs = st.executeQuery(sql1);
            rs.next();
            result=rs.getString(1);
            base.close();
            
            
        } catch (SQLException ex) {
            
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
}
