/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;


import Admin.DB.Connect.Connect;
import Utils.Utility;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.Vector;
import servlets.Options.NPK2ServerConstants;

/**
 *
 * @author User
 */
public class SaveIntoBase extends Connect{
    private final String DBType;
    private final String Table;
    private final HashMap Server;
    private final String DataBaseName;
    
    public SaveIntoBase(String DBType, String Table){
        this.DBType=DBType;
        this.Table=Table;
        DataBaseName=NPK2ServerConstants.MYSQL_Main_Server.get("DB");
        Server=NPK2ServerConstants.MYSQL_Main_Server;
    }
   /* public SaveIntoBase(String DBType, String Table, HashMap Server){
        this.DBType=DBType;
        this.Table=Table;
        this.Server=Server;
        if (DBType.equals("mySql")){
            if (Server.get("Role").toString().equals("Control")){
               DataBaseName=NPK2ServerConstants.MYSQL_Control_Server.get("DB");
             }
            else {
                 DataBaseName=NPK2ServerConstants.MYSQL_Main_Server.get("DB");
             }
        }
        else{
          DataBaseName=NPK2ServerConstants.MSSQL_Server.get("DB");             
        }
    }
*/
    public boolean insert(Vector Fields,Vector Values) throws SQLException{
        boolean s;
        HashMap Data= new HashMap();
        for (int i=0; i<Fields.size();i++){
            Data.put(Fields.get(i).toString(), Values.get(i).toString());
        }
        s=insert(Data);
        return s;
    }
    
 public boolean InsertList(HashMap Data) throws SQLException{
     boolean result=false;
     Connection base=Connect.getConnection(DBType,Server);
     String sql;
     StringBuilder str= new StringBuilder();
     str.append("INSERT INTO ").append(Utility.getDBSeparator(DBType)[0]).append(Table).append(Utility.getDBSeparator(DBType)[1]);
     
     
     return result;
 }
 public boolean insert(HashMap Data) throws SQLException{
        boolean s=false;
        int k;
        Connection base=Connect.getConnection("mySql");
        Statement st = base.createStatement();
        String sql = null;
        Set gg=Data.keySet();
        Object[] te=gg.toArray();
        
           sql="Insert into `"+Table +"` (`";
                 for (int i=0;i<Data.size();i++){
                      sql=sql+te[i]+"`,`";
                  }
                 sql=sql.substring(0,sql.length()-2)+") VALUES ('";
                for (int i=0;i<Data.size();i++){
                    String temp;
                    if (Data.get(te[i])!=null){
                        temp=Data.get(te[i]).toString();
                    }
                    else {
                        temp="0";
                    }
                      sql=sql+temp+"','";
                  }  
                sql=sql.substring(0,sql.length()-2)+")";
                
        k=st.executeUpdate(sql);
        if (k>0){
            s=true;
        }
        st.close();
        base.close();
        return s;
    }
 private String getInsertString(HashMap Data, String Type){
     String result = null;

     String open,close;
     if (Type.equals("mySql")){
         open="`";
         close="`";
     }
     else if (Type.equals("MSSql")){
         open="[";
         close="]";
     }
     else {
         open="";
         close="";   
     }
        Set gg=Data.keySet();
        Object[] te=gg.toArray();
        
           result="Insert into "+open+Table +close+" ("+open;
                 for (int i=0;i<Data.size();i++){
                      result=result+te[i]+close+","+open;
                  }
                 result=result.substring(0,result.length()-2)+") VALUES ('";
                for (int i=0;i<Data.size();i++){
                    String temp;
                    if (Data.get(te[i])!=null){
                        temp=Data.get(te[i]).toString();
                    }
                    else {
                        temp="0";
                    }
                      result=result+temp+"','";
                  }  
                result=result.substring(0,result.length()-2)+")";
     
     return result;
 }
 public boolean insertMSSQL(HashMap Data) throws SQLException{
   boolean s=false;  
    Connection base=Connect.getConnection("MSSql");
        Statement st = base.createStatement();   
        int k;
        k=st.executeUpdate(getInsertString(Data,"MSSql"));
        if (k>0){
            s=true;
        }
        st.close();
        base.close();  
   return s;   
 }
  public boolean insert(Vector DataV) throws SQLException{
        boolean s=false;
        for (Iterator it = DataV.iterator(); it.hasNext();) {
            Object DataV1 = it.next();
            HashMap Data = (HashMap) DataV1;
            if (DBType.equals("mySql")){
                s=insert(Data);
            }
            else {
                s=insertMSSQL(Data);
            }
        }
        return s;
    }  
  public boolean insertByBlock(Vector Data, int BlockSize) throws SQLException{
      boolean f= false;
      Connection base=Connect.getConnection("mySql");
        Statement st = base.createStatement();
        int k=0;
     if (Data.size()>0){   
      HashMap t = (HashMap)Data.get(0);
       Set gg=t.keySet();
        Object[] te=gg.toArray();
        StringBuilder builder = new StringBuilder();
        builder.append("Insert into `").append(Table).append("` (`");
     
          for (int i=0;i<t.size();i++){
                   
                      builder.append(te[i]).append("`,`");
                  }
          builder.delete(builder.length()-2, builder.length());
          builder.append(") VALUES ");
          
          int count;
          int writeCount=0;
          //System.out.println(Data.size());
          while (Data.size()>writeCount){
          if (Data.size()>BlockSize){
              if (Data.size()-writeCount>BlockSize){
              count=BlockSize;
              }
              else {
                  count=Data.size()-writeCount;
              }
          }
          else {
              count=Data.size();
          }
          StringBuilder builder1 = new StringBuilder();
          builder1.append(builder.toString()).append("('");
        for (int i=0;i<count;i++) {
            HashMap Data1 = (HashMap)Data.get(i+writeCount);
               for (int j=0;j<Data1.size();j++){
                   String temp;
                    if (Data1.get(te[j])!=null){
                        temp=Data1.get(te[j]).toString();
                    }
                    else {
                        temp="0";
                    }
                    builder1.append(temp).append("','");
                 
               }
           builder1.delete(builder1.length()-2, builder1.length());
           builder1.append("),('");
        
        }
        writeCount=writeCount+count;
        builder1.delete(builder1.length()-3, builder1.length());
        builder1.append(";");
       //System.out.println(writeCount);
        k=st.executeUpdate(builder1.toString());
        if (k>0){
            f=true;
        }
          }
       
        st.close();
        base.close();
     }
     else {
         f=true;
         base.close();
         
     }
      return f;
  }
  public boolean insert(HashMap Data, InputStream file,String Field) throws SQLException{
      boolean s=false;
        int k;
         Connection base=Connect.getConnection("mySql");
        PreparedStatement st; 
        String sql = null;
        Set gg=Data.keySet();
        Object[] te=gg.toArray();
        
           sql="Insert into "+Table +"(";
                 for (int i=0;i<Data.size();i++){
                      sql=sql+te[i]+",";
                  }
                 sql=sql+Field+") VALUES (";
                for (int i=0;i<Data.size();i++){
                      sql=sql+"?,";
                  }  
                sql=sql+"?)";
           st=base.prepareStatement(sql);
           for (int i=0;i<Data.size();i++){
               int k1=i+1;
               st.setString(k1, Data.get(te[i]).toString());
           }
      
        st.setBinaryStream(Data.size()+1, file);
        k=st.executeUpdate();
        if (k>0){
            s=true;
        }
        st.close();
        base.close();
        return s; 
  }
    public boolean insert(HashMap Data, File file,String Field) throws SQLException, FileNotFoundException{
       boolean s=false;
        try {
             FileInputStream fis = new FileInputStream(file); 
            s=insert(Data,fis,Field);
            fis.close();
        } catch (IOException ex) {
            
        }
       
        return s;
    } 
   public void insert(Vector source_Fields, Vector out_Fields,String source,String out,HashMap usl) throws SQLException{

       Connection base=Connect.getConnection("mySql");
       Statement st = base.createStatement();
       StringBuilder builder = new StringBuilder();
       builder.append("Insert into `").append(out).append("`(`");
        for (Iterator it = out_Fields.iterator(); it.hasNext();) {
            String out_Field = (String)it.next();
            builder.append(out_Field).append("`,`");
        }
        builder.delete(builder.length()-2, builder.length());
        builder.append(") ").append("Select `");
         for (Iterator it = source_Fields.iterator(); it.hasNext();) {
            String source_Field = (String)it.next();
            builder.append(source_Field).append("`,`");
        }      
       builder.delete(builder.length()-2, builder.length());
       builder.append(" ").append("from `").append(source).append("` where `");
       Set gg=usl.keySet();
        Object[] te=gg.toArray();
        for (int i=0;i<usl.size();i++){
            builder.append(te[i].toString()).append("`='").append(usl.get(te[i].toString())).append("' and `");
        }
        builder.delete(builder.length()-6, builder.length());
        String sql=builder.toString();
        
        st.executeUpdate(sql);
        st.close();
        base.close();

   } 
  public  void update(HashMap Fields,String source,String out,HashMap usl) throws SQLException{
     Connection base=Connect.getConnection("mySql");
       Statement st = base.createStatement(); 
        StringBuilder builder = new StringBuilder();
        String s="`"+source+"`";
        String ou="`"+out+"`";
       builder.append("Update `").append(source).append("`,`").append(out).append("` set ");
       Set fields_keyset=Fields.keySet();
        Object[] te=fields_keyset.toArray();
        for (int i=0;i<Fields.size();i++){
         builder.append(ou).append(".`").append(te[i].toString()).append("`=").append(s).append(".`").append(Fields.get(te[i].toString())).append("`,");
        }
        builder.delete(builder.length()-1, builder.length());
        builder.append("where ");
        Set gg=usl.keySet();
        Object[] te1=gg.toArray();
        for (int i=0;i<usl.size();i++){
           builder.append(te1[i].toString()).append("='").append(usl.get(te1[i].toString())).append("' and ");  
        }
       builder.delete(builder.length()-5, builder.length());
        String sql=builder.toString();
        st.executeUpdate(sql); 
        st.close();
        base.close();
  }  
 public boolean delete(String id, String idValue) throws SQLException{
    boolean s=false;
    
        Connection base=Connect.getConnection("mySql");
    Statement st = base.createStatement();
    String sql = "Delete from `"+Table+"` where "+id+"='"+idValue+"'" ;
    int k=st.executeUpdate(sql);
    if (k>0){
        s=true;
    }
    st.close();
    base.close();
    return s;
 }  
 public boolean delete(HashMap usl) throws SQLException{
     boolean s=false; 
    Connection base=Connect.getConnection("mySql");
    Statement st = base.createStatement();
    StringBuilder builder = new StringBuilder();
    builder.append("Delete from `"+Table+"` where ");
    Set gg=usl.keySet();
        Object[] te1=gg.toArray();
        for (int i=0;i<usl.size();i++){
           builder.append(te1[i].toString()).append("='").append(usl.get(te1[i].toString())).append("' and ");  
        }
       builder.delete(builder.length()-5, builder.length());
       String sql=builder.toString();
        st.executeUpdate(sql);
        st.close();
        base.close();
     return s;
 }
  public boolean update(String id, String idValue,Vector Fields ,Vector Values) throws SQLException{
    boolean s;
    HashMap usl = new HashMap();
    usl.put(id, idValue);
    HashMap data = new HashMap();
    for(int i=0; i<Fields.size();i++){
        data.put(Fields.get(i).toString(), Values.get(i).toString());
    }
    s=update(usl,data);
    return s;
 } 
  
  public boolean update(HashMap usl, HashMap data) throws SQLException{
      boolean f=false;
      Connection base=Connect.getConnection("mySql");
       
      f=update(usl,data,base);  
      base.close();
      return f;
  }
   public boolean update(HashMap usl, HashMap data, Connection base) throws SQLException{
      boolean f=false;
       Statement st = base.createStatement();
        String sql = "Update "+Table+" Set " ;
       Set gg=data.keySet();
        Object[] te=gg.toArray();
        for (Object te1 : te) {
            sql=sql+te1.toString()+"='"+data.get(te1).toString()+"', "; 
        }
        sql=sql.substring(0,sql.length()-2);
        if (usl!=null){
            sql=sql+" where ";
            Set uslset=usl.keySet();
            Object[] uslkey=uslset.toArray();
            for (Object uslkey1 : uslkey) {
                sql=sql+uslkey1.toString()+"='"+usl.get(uslkey1).toString()+"' and ";
            }
            sql=sql.substring(0,sql.length()-4);
              
        }
        int k=st.executeUpdate(sql);
               if (k>0){
                   f=true;
               }
     st.close();
      return f;
  }
   public void DeleteAll() throws SQLException{
     Connection base=Connect.getConnection(DBType);
          Statement st = base.createStatement(); 
          String sql= "Delete from ";
           if (DBType.equals("MSSql") || DBType.equals("Access") ){
         sql=sql+"[";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
         sql=sql+Table;
         if (DBType.equals("MSSql") || DBType.equals("Access")){
         sql=sql+"]";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
        st.executeUpdate(sql);  
   }
   public void Trancate() throws SQLException{
         Connection base=Connect.getConnection(DBType);
          Statement st = base.createStatement(); 
          String sql= "TRUNCATE TABLE ";
           if (DBType.equals("MSSql") || DBType.equals("Access") ){
         sql=sql+"[";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
         sql=sql+Table;
         if (DBType.equals("MSSql") || DBType.equals("Access")){
         sql=sql+"]";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
        st.executeUpdate(sql);
        
   }
  public void CreateTable(String Name) throws SQLException{
      GetElementsArray t = new GetElementsArray("mySql","TestTablesSql");
      HashMap usl= new HashMap();
      usl.put("Sort", "0");
      usl.put("Name", Name);
      Vector data=t.GetElementsHashMap(usl, null, 0, 0);
      Connection base=Connect.getConnection(DBType);
      Statement st = base.createStatement();
      String sql;
      HashMap datat= (HashMap)data.get(0);
      sql=datat.get("Create").toString();
      st.execute(sql);
      st.close();
      st = base.createStatement();
      String[] temp=datat.get("Data").toString().split("/");
      ArrayList datalist=new ArrayList(Arrays.asList(temp));
      for (Object Field:datalist){
          sql=Field.toString();
          st.execute(sql);
      }
      st.close();
      base.close();
      
  } 
  public void DropTable() throws SQLException{
     Connection base=Connect.getConnection(DBType);
     Statement st = base.createStatement(); 
     String sql = null;
        sql="DROP TABLE IF EXISTS "+Table;
     st.execute(sql);
     st.close();
     base.close();
  }
  public boolean create(HashMap data, String Engine) throws SQLException{
      boolean f= false;
      Connection base=Connect.getConnection(DBType);
      Statement st = base.createStatement();
      String sql="CREATE TABLE IF NOT EXISTS ";
       if (DBType.equals("MSSql") || DBType.equals("Access") ){
         sql=sql+"[";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
       sql=sql+Table;
       if (DBType.equals("MSSql") || DBType.equals("Access") ){
         sql=sql+"]";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
       sql=sql+"(";
      Set gg=data.keySet();
      Object[] te=gg.toArray();
      for (Object te1 : te) {
          sql=sql+te1.toString()+" "+data.get(te1).toString()+",";
      }
      sql=sql.substring(0,sql.length()-1)+") ENGINE="+Engine+
" AVG_ROW_LENGTH=25 ROW_FORMAT=FIXED CHARACTER SET 'cp1251' COLLATE 'cp1251_general_ci';";
       int k=st.executeUpdate(sql);
               if (k==0){
                   f=true;
               }
          st.close();
          base.close();
      return f;
  }
}
