/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.measure;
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
                sql="Select * from new_Setup where StatusVisible='1'";
            }
            else {
               sql="Select * from new_Setup where Operator='"+getUserLogin(userID)+"' and StatusVisible='1'"; 
            }
        try {    
        PreparedStatement statement = base.prepareStatement(sql);
        PreparedStatement statement1 = base.prepareStatement("Select * from spc_main where MeasureType='ПСИ'");
        ResultSet rs = statement1.executeQuery();
        ResultSet res = statement.executeQuery();
        res.first(); 
        
        spcNames = new Vector();
        temp=res;
        rs.first();
        if (rs!=null){
        if(res.first()){
             if(rs.first()){
                        if(rs.getInt(1)==res.getInt(2)){
                            spcNames.addElement(rs.getString(2));
                          }
             } 
             while(rs.next()){
                        if(rs.getInt(1)==res.getInt(2)){
                            spcNames.addElement(rs.getString(2));
                             break;
                          }
                       
             }
            
        }
         while (res.next()){
           rs.first();
           if(rs.getInt(1)==res.getInt(2)){
                            spcNames.addElement(rs.getString(2));
                          }
        while(rs.next()){
                        if(rs.getInt(1)==res.getInt(2)){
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
            rowData = new Vector(13);
            rowData.addElement(rset.getString(1)); 
      rowData.addElement(rset.getString(3));
      rowData.addElement(rset.getString(13));
      rowData.addElement(spcNames.get(i));
      rowData.addElement(rset.getString(12));
      rowData.addElement(rset.getString(6));
      rowData.addElement(rset.getString(7));
      rowData.addElement(rset.getString(4));
      rowData.addElement(rset.getString(11));
      rowData.addElement(rset.getString("firstWheel")+rset.getString("BeginPos")+"..."+rset.getString("lastWheel")+rset.getString("EndPos"));
      rowData.addElement(rset.getString(20));
      rowData.addElement(rset.getString(9));
      rowData.addElement(rset.getString(10));
              tableData.addElement(rowData);
              
            while (rset.next()) {
                i++;
              rowData = new Vector(13);
            rowData.addElement(rset.getString(1)); 
    rowData.addElement(rset.getString(3));
    rowData.addElement(rset.getString(13));
    rowData.addElement(spcNames.get(i));
    rowData.addElement(rset.getString(12));
    rowData.addElement(rset.getString(6));
    rowData.addElement(rset.getString(7));
    rowData.addElement(rset.getString(4));
    rowData.addElement(rset.getString(11));
    rowData.addElement(rset.getString(17)+rset.getString(14)+"..."+rset.getString(18)+rset.getString(15));
    rowData.addElement(rset.getString(20));
    rowData.addElement(rset.getString(9));
    rowData.addElement(rset.getString(10));
              tableData.addElement(rowData);
            }
            
         base.close();   
        } catch (SQLException ex) {
           
        }
     
        return tableData;
  }  
}
