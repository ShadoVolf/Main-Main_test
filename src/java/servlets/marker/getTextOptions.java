/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.marker;

import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

import servlets.service.GetElementByID;

/**
 *
 * @author User
 */
public class getTextOptions {
  private static HashMap<String,String> Options=null;  
  private static HashMap<String,String> MskOptions=null;  
  private static Vector textOptions=null;
  public static Vector getOptions(String type, String TU){
         Vector opt =new Vector();
       
        try {
           
            Connection base = Connect.getConnection("mySql");
            PreparedStatement statement = base.prepareStatement("Select * from `marker_text` where TypeID='"+type+"' and TU='"+TU+"'");
            
            ResultSet rs = statement.executeQuery();
            if (rs.first()){
            
            opt.addElement(rs.getInt("Type"));//0
            opt.addElement(rs.getInt("freq"));//1
            opt.addElement(rs.getInt("cap"));//2
            opt.addElement(rs.getInt("climat"));//3
            opt.addElement(rs.getInt("spcnumber"));//4
            opt.addElement(rs.getString("DateFormat"));//5
            opt.addElement(rs.getString("korpus"));//6
            opt.addElement(rs.getString("KorpusID"));//7
            opt.addElement(rs.getString("DateFormat"));//8
            opt.addElement(rs.getString("Dop"));//9
            opt.addElement(rs.getString("Garmonica"));//10
            opt.addElement(rs.getString("DateFormat_1"));//11
            
            
            }   
             statement.close();
                       
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get  text options");
        }
        
        textOptions=opt;
        return opt;
    }    
  

 public static Vector getSpcParameters(String spc,String msk){
     Vector temp = new Vector();
    
   
        try {
            Connection base = Connect.getConnection("MSSql");
            String mskSql="Select * from Номенклатура  where наименование='"+spc+"'";
            PreparedStatement mskStatement = base.prepareStatement(mskSql);
            ResultSet mskResult =mskStatement.executeQuery();
            mskResult.next();
            temp.addElement(mskResult.getInt("Гармоника"));
            temp.addElement(mskResult.getInt("Участок"));
            
            String sql="Select * from МСК  where мск='"+msk+"'";
            PreparedStatement st = base.prepareStatement(sql);
            ResultSet r =st.executeQuery();
            r.next();
            temp.addElement(r.getInt("Поларис"));
            if (mskResult.getInt("ПМИ")!=0){
            temp.addElement(mskResult.getInt("ПМИ"));
            }
            else {
            temp.addElement(r.getInt("ПМИ"));
            }
            temp.addElement(mskResult.getString("ТипРК"));
            temp.addElement(mskResult.getInt("ТУ"));
            temp.addElement(mskResult.getInt("РКНомер"));
            temp.addElement(mskResult.getInt("Корпус"));
            mskStatement.close();
            st.close();
            base.close();
        }  
            catch (SQLException ex) {
        System.err.print("Error  get spc parameters");
        ex.printStackTrace();
        }
     return temp;
     
     
 } 
 

 public static int getKorpus(String spc){
     int kor=0;
     
     if (textOptions!=null){
         kor=Integer.parseInt(textOptions.get(7).toString());
        
     }
     else {
         if (Options!=null){
           getOptions(Options.get("РКНомер").toString(),Options.get("ТУ").toString());  
           kor=Integer.parseInt(textOptions.get(7).toString());
         }
         else{
             getNomOptions(spc);
             getOptions(Options.get("РКНомер").toString(),Options.get("ТУ").toString());
             kor=Integer.parseInt(textOptions.get(7).toString());
         }
     }
     if (kor==0){
         kor=Integer.parseInt(Options.get("Корпус").toString());
     }
      return kor;
 }
 
 public static String getDateFormat(){
     String dateformat=null;
     dateformat=textOptions.get(8).toString();
     
     return dateformat;
 }
  public static String getDateFormat_1(){
     String dateformat=null;
     dateformat=textOptions.get(11).toString();
     
     return dateformat;
 }
 
 public static HashMap getNomOptions(String spc){
     HashMap<String,String> data= new HashMap<String,String>();
     GetElementByID t = new GetElementByID("MSSql","Номенклатура");
     Vector fields = new Vector();
     fields.addElement("Гармоника");
     fields.addElement("Участок");
    
     
     fields.addElement("Дополнение");
     fields.addElement("ТУ");
     fields.addElement("РКНомер");
     fields.addElement("Корпус");
     fields.addElement("частота");
     fields.addElement("НомерСпецификации");
     fields.addElement("наименование");
     fields.addElement("Гармоника");
     fields.addElement("Всеклиматические");
     fields.addElement("Емкость");
     fields.addElement("текстМаркировки");
 
        try {
            data=t.getRowHash(spc, "номенклатура", fields);
        } catch (SQLException ex) {
            Logger.getLogger(getTextOptions.class.getName()).log(Level.SEVERE, null, ex);
        }
     Options=data;   
     return data;
 }
 public static String getPriemka(String msk){
     String pr = null;
     GetElementByID t = new GetElementByID("MSSql","МСК");
      try {
          String f= t.get(msk,"код Заказа","мск");
        GetElementByID t1 = new GetElementByID("MSSql","Заказы");  
        pr=t1.get(f,"Приемка","код Заказа");
          
      } catch (SQLException ex) {
          Logger.getLogger(getTextOptions.class.getName()).log(Level.SEVERE, null, ex);
      }
     
     return pr;
 }
  public static HashMap getMskOptions(String msk){
    HashMap<String,String> data= new HashMap<>();
     data=MSK.RQ.MSK.getMsk(msk, true);
     return data;
 }
  
}
