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
import Login.UserClass;
/**
 *
 * @author User
 */
public class GetPo {
     public  Vector get(String SubRazdel){
        Vector types =new Vector();

        try {
            Connection base =Connect.getConnection("mySql"); 
            String ttf=null;
            if(!SubRazdel.equals("0")){
             ttf="Select * from `po_main` where SubRazdel='"+SubRazdel+"'";   
            }
            else{
              ttf="Select * from `po_main`";    
            }
            PreparedStatement statement = base.prepareStatement(ttf);
            ResultSet rs = statement.executeQuery();
            rs.first(); 
            Vector gg = new Vector();
            gg.addElement(rs.getInt(1));
            GetPoNames tt = new GetPoNames();
            Vector tt1=tt.getNames(null,rs.getString(3));
            gg.addElement(tt1.get(1).toString());
            gg.addElement(tt1.get(0).toString());
            gg.addElement(rs.getString(4));
            gg.addElement(rs.getString(5));
             gg.addElement(rs.getString(7));
             UserClass y = new UserClass();
            gg.addElement(y.getLogin(rs.getInt(8)));
            gg.addElement(rs.getString(9));
            gg.addElement(rs.getString(10));
            gg.addElement(rs.getString(11));
            types.addElement(gg);
                 while(rs.next()){
             Vector gg1 = new Vector(); 
            gg1.addElement(rs.getInt(1));
            Vector tt2=tt.getNames(null,rs.getString(3));
            gg1.addElement(tt2.get(1).toString());
            gg1.addElement(tt2.get(0).toString());
            gg1.addElement(rs.getString(4));
            gg1.addElement(rs.getString(5));
            gg1.addElement(rs.getString(7));
            gg1.addElement(y.getLogin(rs.getInt(8)));
            gg1.addElement(rs.getString(9));
            gg1.addElement(rs.getString(10));
            gg1.addElement(rs.getString(11));
                    types.addElement(gg1);  
                     }
           
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get po");
        }
        
        
        return types;
    }
  public  String getVersion(String ProgramID){
      String Vr=null;       
        try {

            Connection base = Connect.getConnection("mySql");
            String ttf=null;
            
             ttf="Select * from `po_main` where ID='"+ProgramID+"'";   
            
            PreparedStatement statement = base.prepareStatement(ttf);
            ResultSet rs = statement.executeQuery();
            rs.first(); 
            Vr=rs.getString("Version");
             statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get po version");
        ex.printStackTrace();
        }
        
      
      return Vr;
  }
 public  String getName(String ProgramID){
      String Vr=null;
     
   
        try {

            Connection base =Connect.getConnection("mySql");
            String ttf=null;
            
             ttf="Select * from `po_main` where ID='"+ProgramID+"'";   
            
            PreparedStatement statement = base.prepareStatement(ttf);
            ResultSet rs = statement.executeQuery();
            rs.first(); 
            Vr=rs.getString("Name");
             statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get po Name");
        ex.printStackTrace();
        }
        
      
      return Vr;
  }    
}
