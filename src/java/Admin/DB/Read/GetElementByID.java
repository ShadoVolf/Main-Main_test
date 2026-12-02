/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Read;

import java.sql.Blob;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.Vector;
import Admin.DB.Connect.Connect;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Класс получения единичных записей из БД
 * @author User
 */
public class GetElementByID extends Connect{
    private final String DBtype;
    private final String table;
    private final HashMap Server;
    /**
     * 
     * @param DBType Тип базы данных (mySql, MSSQL)
     * @param table  Название таблицы
     */
    public GetElementByID(String DBType, String table){
        this.DBtype=DBType;
        this.table=table;
        Server=null;
    }
    /**
     * 
     * @param DBType Тип базы данных (mySql, MSSQL)
     * @param table Название таблицы
     * @param server  Сервер для подключения
     */
     public GetElementByID(String DBType, String table, HashMap server){
        this.DBtype=DBType;
        this.table=table;
        Server=server;
    }
    /**
     * 
     * @param ID- значение выборки
     * @param Name - название поле выборки
     * @param IDName - название поля условия выборки
     * @return значение поля Name в формате строки
     * @throws SQLException 
     */
    public String get(String ID, String Name, String IDName) throws SQLException{
        String value=null;
        Connection base=getConnection(DBtype,Server);
        Statement st = base.createStatement();
        String sql = null;
        if (DBtype.equals("MSSql")){
        sql="Select ["+Name+"] from "+table+" where ["+IDName+"]='"+ID+"'";
        }
        else if (DBtype.equals("mySql")){
          sql="Select `"+Name+"` from "+table+" where "+IDName+"='"+ID+"'";  
        }
        ResultSet rs=st.executeQuery(sql);
        if (rs.next()){
            value=rs.getString(Name);
        }
        
        st.close();
        base.close();
        return value;
    }
    /**
     * Возвращает значение параметра Field из БД
     * @param usl - условия
     * @param Field - поле
     * @return строка
     * @throws SQLException 
     */
    public String getValue(HashMap usl, String Field) throws SQLException{
        String result;
        result = getValue(usl, Field, Server);
        return result;
    }
    /**
     * Возвращает значение параметра Field из БД
     * @param usl - условия
     * @param Field - поле
     * @param server - сервер БД
     * @return строка
     * @throws SQLException 
     */
   public String getValue(HashMap usl, String Field, HashMap server) throws SQLException{
        String result ="";
        GetElementsArray read = new GetElementsArray(DBtype, table, server);
        ArrayList Fields = new ArrayList();
        Fields.add(Field);
        ArrayList temp = read.GetArray(usl,Fields, 0, 0);
        if (temp.size() > 0){
            HashMap t_hash =  (HashMap)temp.get(0);
            result= t_hash.get(Field).toString();
        }
        
        return result;
    }
     public String get(HashMap usl, String Field) throws SQLException{
        String value=null;
        Connection base=getConnection(DBtype,Server);
        Statement st = base.createStatement();
        String sql = null;
        Set gg=usl.keySet();
        Object[] te=gg.toArray();
        if (DBtype.equals("MSSql")){
        sql="Select \""+Field+"\" from ["+table+"] where ";
        }
        else if (DBtype.equals("mySql")){
          sql="Select `"+Field+"` from `"+table+"` where ";  
        }
        int j=0;
        for (int i=0;i<usl.size();i++){
            if (DBtype.equals("MSSql")){
         if (j==0){    
                    sql=sql+"\""+te[i].toString()+"\"='"+usl.get(te[i].toString())+"' ";
                      }
                 else {
                   sql=sql+" AND \""+te[i].toString()+"\"='"+usl.get(te[i].toString())+"' ";
                 }
             j++;
        }
        else if (DBtype.equals("mySql")){
           if (j==0){    
                    sql=sql+te[i].toString()+"='"+usl.get(te[i].toString())+"' ";
                      }
                 else {
                   sql=sql+" AND "+te[i].toString()+"='"+usl.get(te[i].toString())+"' ";
                 }
             j++;
        }
        }
        ResultSet rs=st.executeQuery(sql);
        if (rs.next()){
            value=rs.getString(Field);
        }
        
        st.close();
        base.close();
        return value;
    }
    
    public byte[] getFile(HashMap usl) throws SQLException{
         byte[] buffer = null;
         
          Connection base=getConnection(DBtype,Server);
        Statement st = base.createStatement();
        String sql = null;
        if (DBtype.equals("MSSql")){
        sql="Select \""+usl.get("Field").toString()+"\" from "+table+" where \""+usl.get("Usl_Field").toString()+"\"='"+usl.get("Usl_Value").toString()+"'";
        }
        else if (DBtype.equals("mySql")){
          sql="Select "+usl.get("Field").toString()+" from "+table+" where "+usl.get("Usl_Field").toString()+"='"+usl.get("Usl_Value").toString()+"'";  
        }
        ResultSet rs=st.executeQuery(sql);
        if (rs.first()){
               Blob tt;
               tt=rs.getBlob(usl.get("Field").toString());
               buffer=tt.getBytes(1, (int) tt.length()); 
            }
            
            base.close();
         return buffer;
    }
/**
     * 
     * @param ID значение поля выборки
     * @param IDName - поле выборки
     * @param Names  - поле значения
     * @return вектор содержаший значения колонки Name соответствующей условия выборки 
     * @throws SQLException 
     */
   public Vector getRow(String ID,String IDName, Vector Names) throws SQLException{
       Vector values= new Vector();
       Connection base=getConnection(DBtype,Server);
       Statement st = base.createStatement();
       String sql="Select * from "+table+" where "+IDName+"='"+ID+"'";
       ResultSet rs=st.executeQuery(sql);
       if (rs.next()){
           for (Iterator it = Names.iterator(); it.hasNext();) {
               Object Name = it.next();
               if (rs.getString(Name.toString()) != null) {
                   values.addElement(rs.getString(Name.toString()));
               } else {
                   values.addElement(""); 
               }
           }
            
        }
        
        st.close();
        base.close();
       
       return values;
   } 
  /**
    * Проверяет содержит ли таблица БД значение FileName
    * @param FileName - значение
    * @param ID - Название поля
    * @return Правда
    */
  public  boolean isNew(String FileName,String ID){
        boolean ff=false;
         try {
            String temp=get(FileName, ID,ID);
            if (temp!=null){
               ff = !temp.isEmpty(); 
            }
            else {
                ff=false;
            }
            
        } catch (SQLException ex) {
            
        }
        
        return ff;
    }  
/**
 * 
 * @param ID
 * @param IDName
 * @param Fields
 * @throws SQLException 
 * @return возвращает данные с полей выборки в формате HAsnMap
 */
public HashMap getRowHash(String ID,String IDName, List Fields) throws SQLException{
    GetElementsArray tt = new GetElementsArray(DBtype,table, Server);
    HashMap result = new HashMap();
    HashMap usl = new HashMap();
    usl.put(IDName, ID);

            ArrayList temp = tt.GetArray(usl, Fields, 0, 1);
            if (temp.size()>0){
                result = (HashMap)temp.get(0);
            }

    return result;
}  


/**
   * 
   * @param ID - значение выборки
   * @param IDName - поле выборки
   * @param Fields Вектор с полями выборки не обязателен можно ставить null
   * @return возвращает данные с полей выборки в формате HAsnMap
   * @throws SQLException 
   */ 
public HashMap getRowHash(String ID,String IDName, Vector Fields) throws SQLException{
       HashMap<String,String> values= new HashMap<>();
       Connection base=Connect.getConnection(DBtype,Server);
       Statement st = base.createStatement();
      String right,left;
      if (DBtype.equals("mySql")){
          right="`";
          left="`";
      }
      else {
          right="]";
          left="[";
      }
       String sql="Select * from "+left+table+right+" where "+left+IDName+right+"='"+ID+"'";
       ResultSet rs=st.executeQuery(sql);
        if (Fields==null){
            ResultSetMetaData meta = (ResultSetMetaData) rs.getMetaData();
        int k=meta.getColumnCount();
        Fields =new Vector();
        for (int y=0;y<k;y++){
             Fields.addElement(meta.getColumnLabel(y+1));
             }
        }
       
       if (rs.next()){
           for (Iterator it = Fields.iterator(); it.hasNext();) {
               Object Name = it.next();
               if (rs.getString(Name.toString()) != null) {
                   values.put(Name.toString(), rs.getString(Name.toString()));
               } else {
                   values.put(Name.toString(), "0"); 
               }
           }
            
        }
        
        st.close();
        base.close();
       
       return values;
   }  
public Vector getData(HashMap usl,HashMap Fields){
    Vector result = new Vector();
    result=  new Vector(getDataList(usl,Fields));
    return result;
}
/**
 * Получает данные из my sql с полем BLOB
 * @param usl
 * @param Fields
 * @return 
 */
public List getDataList(HashMap usl,HashMap Fields){
    List result = new ArrayList();
        try {
        try (Connection base = Connect.getConnection(DBtype, Server); Statement st = base.createStatement()) {
            StringBuilder builder = new StringBuilder();
            builder.append("Select `");
            Set FieldSet=Fields.keySet();
            Object[] FieldKey=FieldSet.toArray();
            for (Object Field:FieldKey){
                builder.append(Field).append("`,`");
            }
            builder.delete(builder.length()-2, builder.length());
            builder.append(" from `").append(table).append("`");
            if (usl!=null){
                if (usl.size()>0){
                    builder.append(" where `");
                    Set UslSet=usl.keySet();
                    Object[] UslKey=UslSet.toArray();
                    for (Object uslkey:UslKey){
                        builder.append(uslkey).append("`='").append(usl.get(uslkey).toString()).append("' and `");
                    }
                    builder.delete(builder.length()-6, builder.length());
                    
                    
                }
            }
            String sql =builder.toString();
            ResultSet r =st.executeQuery(sql);
            HashMap Data = new HashMap();
            while (r.next()){
                for (Object Field:FieldKey){
                    if (Fields.get(Field).toString().equals("Blob")){
                        byte[] temp=r.getBytes(Field.toString());
                        Data.put(Field, temp);
                    }
                    else {
                        Data.put(Field, r.getString(Field.toString()));
                    }
                    
                }
                result.add(Data);
            }
            r.close();
        }
           
        } catch (SQLException ex) {
            
        }
    
    return result;
}
}
