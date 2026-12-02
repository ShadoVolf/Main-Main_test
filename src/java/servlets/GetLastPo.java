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
public class GetLastPo {
    public  Vector get(){
        Vector types =new Vector();
              
   
        try {

            Connection base = Connect.getConnection("mySql");
            
            PreparedStatement statement = base.prepareStatement("Select * from `po_main`");
            ResultSet rs = statement.executeQuery();
            rs.first();
            rs.last();
            Vector gg = new Vector();
            gg.addElement(rs.getInt(1));
            GetPoNames tt = new GetPoNames();
            Vector tt1=tt.getNames(null,rs.getString(3));
            gg.addElement(tt1.get(1).toString());
            gg.addElement(tt1.get(0).toString());
            gg.addElement(rs.getString(4));
            gg.addElement(rs.getString(5));
             gg.addElement(rs.getString(7));
             UserClass y= new UserClass();
            gg.addElement(y.getLogin(rs.getInt(8)));
            gg.addElement(rs.getString(9));
            gg.addElement(rs.getString(10));
            types.addElement(gg);
            for (int i=0;i<7;i++){
            if(rs.previous()){    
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
            types.addElement(gg1); 
            }
            else{
                break;
            }
                     }
           
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get  last po");
        }
        
        
        return types;
    }
}
