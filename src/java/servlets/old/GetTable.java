/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.old;
import Admin.DB.Connect.Connect;
import java.sql.Connection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.Vector;



/**
 *
 * @author User
 */
public class GetTable {
    int userID;
    Connection base;
    Vector spcNames;
    GetTable(int user){
      userID=user;  
     
   
        try {

            base = Connect.getConnection("mySql");
        }
        catch (SQLException ex){
            
        }
    }
     private  int getAccessLevel (int login){
       int templogin = 0;
       
        try {
        PreparedStatement statement = base.prepareStatement("Select * from `Пользователи` where ID='"+login+"'");
        ResultSet rs = statement.executeQuery();
        rs.first(); 
        templogin=rs.getInt("AccessLevel");        
        statement.close(); 
        }
        catch (SQLException ex) {
        } 
       return templogin; 
        
   } 
        private  String getUserLogin (int login){
       String templogin = null;
       
        try {
        PreparedStatement statement = base.prepareStatement("Select * from `Пользователи` where ID='"+login+"'");
        ResultSet rs = statement.executeQuery();
        rs.first(); 
        templogin=rs.getString("Name");        
        statement.close(); 
        }
        catch (SQLException ex) {
        } 
       return templogin; 
        
   } 
    private  ResultSet loadData() {
        ResultSet temp = null;      
        
            String sql;
            if (getAccessLevel(userID)==0){
                sql="Select * from new_setup_old where StatusVisible='1'";
            }
            else {
               sql="Select * from new_setup_old where Operator='"+getUserLogin(userID)+"' and StatusVisible='1'"; 
            }
        try {    
        PreparedStatement statement = base.prepareStatement(sql);
        PreparedStatement statement1 = base.prepareStatement("Select * from spc_main where MeasureType='Старение'");
        ResultSet rs = statement1.executeQuery();
        ResultSet res = statement.executeQuery();
        res.first(); 
        
        spcNames = new Vector();
        temp=res;
        rs.first();
        if (rs!=null){
        if(res.first()){
             if(rs.first()){
                        if(rs.getInt(1)==res.getInt("SpcID")){
                            spcNames.addElement(rs.getString(2));
                          }
             } 
             while(rs.next()){
                        if(rs.getInt(1)==res.getInt("SpcID")){
                            spcNames.addElement(rs.getString(2));
                             break;
                          }
                       
             }
            
        }
         while (res.next()){
           rs.first();
           if(rs.getInt(1)==res.getInt("SpcID")){
                            spcNames.addElement(rs.getString(2));
                          }
        while(rs.next()){
                        if(rs.getInt(1)==res.getInt("SpcID")){
                            spcNames.addElement(rs.getString(2));
                            break;
                          }
             }
 
      }
       
        }
        
        }
        catch (SQLException ex) {
      
        }
        return temp;
      
   }
  public  Vector setData() {
      ResultSet rset=loadData();
      Vector tableData = new Vector();
      try {
            Vector rowData; 
            
            int i=0;
            rset.first();
            rowData = new Vector(10);
      rowData.addElement(rset.getString(1)); 
      rowData.addElement(rset.getString("Machine"));
      rowData.addElement(rset.getString(2));
      rowData.addElement(spcNames.get(i));
      rowData.addElement(rset.getString("Status"));
      rowData.addElement(rset.getString("DateBegin"));
      rowData.addElement(rset.getString("DateEnd"));
      rowData.addElement(rset.getString("All"));
      rowData.addElement(rset.getString("Good"));
      rowData.addElement(rset.getString("Bad"));
               tableData.addElement(rowData);
              
            while (rset.next()) {
                i++;
              rowData = new Vector(10);
       rowData.addElement(rset.getString(1)); 
      rowData.addElement(rset.getString("Machine"));
      rowData.addElement(rset.getString(2));
      rowData.addElement(spcNames.get(i));
      rowData.addElement(rset.getString("Status"));
      rowData.addElement(rset.getString("DateBegin"));
      rowData.addElement(rset.getString("DateEnd"));
      rowData.addElement(rset.getString("All"));
      rowData.addElement(rset.getString("Good"));
      rowData.addElement(rset.getString("Bad"));
              tableData.addElement(rowData);
            }
            
         base.close();   
        } catch (SQLException ex) {
        
        }
     
        return tableData;
  }  
}
