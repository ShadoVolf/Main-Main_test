/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;


import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author User
 */
public class GetMarker {
    //private static final String[]   columnNames = {"ID","МСК","Серия","Спецификация","Текст","Начальный номер","Конечный номер","Количество","Дата","Оператор"};
    private static ResultSet loadData() {
        ResultSet temp = null;      
     
   
        try {

            Connection base =Connect.getConnection("mySql"); 
            String sql;
                sql="Select * from marker order by N";
        PreparedStatement statement = base.prepareStatement(sql);       
        temp = statement.executeQuery();
         
        }
        catch (SQLException ex) {
      ex.printStackTrace();
        }
        return temp;
      
   }
  public static Vector setData() {
      ResultSet rset=loadData();
      Vector tableData = new Vector();
      try {
            Vector rowData; 
            
            int i=0;
            rset.first();
            rowData = new Vector(10);
            rowData.addElement(rset.getString(1)); 
            rowData.addElement(rset.getString(2));
            rowData.addElement(rset.getString(3));
            rowData.addElement(rset.getString("Name"));
            rowData.addElement(rset.getString(4));
            rowData.addElement(rset.getString(5));
            rowData.addElement(rset.getString(6));
            rowData.addElement(rset.getString(7));
            rowData.addElement(rset.getString("Date"));
             rowData.addElement(rset.getString("оператор"));
              tableData.addElement(rowData);
              
            while (rset.next()) {
                i++;
              rowData = new Vector(10);
            rowData.addElement(rset.getString(1)); 
            rowData.addElement(rset.getString(2));
            rowData.addElement(rset.getString(3));
            rowData.addElement(rset.getString("Name"));
            rowData.addElement(rset.getString(4));
            rowData.addElement(rset.getString(5));
            rowData.addElement(rset.getString(6));
            rowData.addElement(rset.getString(7));
            rowData.addElement(rset.getString("Date"));
             rowData.addElement(rset.getString("оператор"));
              tableData.addElement(rowData);
            }
            
        } catch (SQLException ex) {
            Logger.getLogger(GetMarker.class.getName()).log(Level.SEVERE, null, ex);
        }
        return tableData;
  }  
}
