/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;


import Admin.DB.Connect.Connect;
import servlets.service.GetElementByID;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;

/**
 *
 * @author User
 */
public class GetSpcRq extends Connect{
    public Vector getSpc(String type){
         Vector spc =new Vector();
        
   
        try {
            
            Connection base = Connect.getConnection("MSSql");
            Statement nm =base.createStatement();
            String gettype="Select * from НомРКНомера where НомерРК='"+type+"'";
            ResultSet typers=nm.executeQuery(gettype);
            typers.next();
            
            
            PreparedStatement statement = base.prepareStatement("Select * from dbo.Номенклатура where РКНомер='"+typers.getInt("Код") +"' order by наименование");
            ResultSet rs = statement.executeQuery();
                 while(rs.next()){
                    spc.addElement(rs.getString(2));
                    
                     }
            nm.close();
            
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get spc RQ");
        }
        
        
        return spc;
    }   
    
  public Vector getSpcS(String type){
         Vector spc =new Vector();
             
   
        try {
           
             Connection base = Connect.getConnection("MSSql");
            Statement nm =base.createStatement();
            String gettype;
            if (type.equals("0")){
               gettype="Select * from dbo.Номенклатура order by наименование"; 
            }
            else{
            
                gettype="Select * from dbo.Номенклатура where РКНомер='"+type +"' order by наименование";
            }
            ResultSet typers=nm.executeQuery(gettype);
            typers.next();
            
            
            PreparedStatement statement = base.prepareStatement(gettype);
            ResultSet rs = statement.executeQuery();
                 while(rs.next()){
                     Vector temp = new Vector(2);
                    temp.addElement(rs.getString(2));
                    temp.addElement(rs.getString(1));
                    spc.addElement(temp);
                     }
            nm.close();
            
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get spc RQ");
        }
        
        
        return spc;
    }   
  
   public static String getSpcByID(String ID){
         String msk=null;

        try {
           GetElementByID temp = new GetElementByID("MSSql","Номенклатура");
           msk=temp.get(ID, "наименование", "номенклатура");
        }
        catch (SQLException ex) {
        System.err.print("Error  get msk RQ");
        }

        return msk;
    }      
    
}
