/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;


import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *Класс для работы с массивами в базе данных
 * @author Дима
 */
public class GetElementsArray extends Connect{
    private String DBType;
    private String Table;
    public GetElementsArray(String DBType,String Table){
        this.DBType=DBType;
        this.Table=Table;
    }
     public GetElementsArray(String Table){
        this.Table=Table;
    }
   
    /**
     *
     * @param usl - условие выбора
     * @param base - соединение с базой данных
     * @return - количество элементов соответсвущих критерию отбора
     */
    public Integer GetElementsCount(HashMap usl,Connection base){
    Integer n=0;
    
    String sql="Select Count(*) from "+Table+" where ";
    int j=0;
    if (usl!=null){
    Set gg=usl.keySet();
    Object[] te=gg.toArray();
    
      for (int i=0;i<usl.size();i++){
               if (!usl.get(te[i].toString()).equals("0")){
               if (j==0){    
                    sql=sql+te[i].toString()+"='"+usl.get(te[i].toString())+"' ";
                }
                else {
                    sql=sql+" AND "+te[i].toString()+"='"+usl.get(te[i].toString())+"' ";
                    }
                j++;
                }     
       }
    }
    if (j==0){
        sql="Select Count(*) from "+Table;
    }
        try {
            Statement st = base.createStatement();
            ResultSet rsg=st.executeQuery(sql);
            rsg.next();
            n=rsg.getInt(1);
        } catch (SQLException ex) {
            Logger.getLogger(GetElementsArray.class.getName()).log(Level.SEVERE, null, ex);
        }
    return n;
}  
    public Integer GetElementsCount(HashMap usl){
    Connection base = null;
        try {
            base = getConnection(DBType);
        } catch (SQLException ex) {
            Logger.getLogger(GetElementsArray.class.getName()).log(Level.SEVERE, null, ex);
        }
    return GetElementsCount(usl,base); 
}

    /**
     *
     * @param usl - условие отбора
     * @param Fields - список необходимых полей
     * @param Begin - начальная позиция списка
     * @param Limit - количество выбранных элементов
     * @param base - соединение с БД
     * @param SortWay - ASC/DESC
     * @param distinct  true/false выбирать только уникальные элементы
     * @return - Вектор с упакованными в вектор полями без названия полей
     * @throws SQLException
     */
    public Vector GetElementsVector(HashMap usl ,Vector Fields, Integer Begin,Integer Limit, Connection base, String SortWay,boolean distinct) throws SQLException{
     Vector data= new Vector();
     String sql;
        if (distinct){
          sql="Select Distinct ";
           if (DBType.equals("MSSql") || DBType.equals("Access") ){
         sql=sql+"[";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
           sql=sql+Fields.get(0).toString();
          if (DBType.equals("MSSql") || DBType.equals("Access")){
         sql=sql+"]";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
         sql=sql+" from "; 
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
         sql=sql+" where "; 
        }
        else{
          
           sql="Select * from ";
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
          sql=sql+" where "; 
        }
        Set gg=usl.keySet();
    Object[] te=gg.toArray();
    int j=0;
    for (int i=0;i<usl.size();i++){
        if (!usl.get(te[i].toString()).equals("0") & !te[i].toString().equals("Sort")){
        if (j==0){    
        sql=sql+te[i].toString()+"='"+usl.get(te[i].toString())+"' ";
        }
        else {
            sql=sql+" AND "+te[i].toString()+"='"+usl.get(te[i].toString())+"' ";
        }
        j++;
        }
        
    }
    if (j==0){
        if (distinct){
          sql="Select Distinct ";
           if (DBType.equals("MSSql") || DBType.equals("Access") ){
         sql=sql+"[";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
           sql=sql+Fields.get(0).toString();
          if (DBType.equals("MSSql") || DBType.equals("Access")){
         sql=sql+"]";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
         sql=sql+" from "; 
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
         sql=sql+" ";    
        } 
        else {
         sql="Select * from ";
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
          sql=sql+" ";      
        }
    }
if (!usl.get("Sort").toString().equals("0")){
   sql=sql+" Order by ";
     if (DBType.equals("MSSql") || DBType.equals("Access") ){
         sql=sql+"[";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
       }
   sql=sql+usl.get("Sort").toString();
    if (DBType.equals("MSSql") || DBType.equals("Access")){
         sql=sql+"]";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
    sql=sql+"  "+SortWay; 
}
if (Limit>0){
    sql=sql+" Limit "+Begin+","+Limit;
}
        Statement st=base.createStatement();
        ResultSet rs=st.executeQuery(sql);
        
        if (Fields==null){
            ResultSetMetaData meta = (ResultSetMetaData) rs.getMetaData();
        int k=meta.getColumnCount();
        Fields =new Vector();
        for (int y=0;y<k;y++){
        Fields.addElement(meta.getColumnLabel(y+1));
        }
        }
        while(rs.next()){
            
            Vector element = new Vector();
         for (Iterator it = Fields.iterator(); it.hasNext();) {
             Object Field = it.next();
             element.addElement(rs.getString(Field.toString()));
         }
            data.addElement(element);
        }
       st.close(); 
      base.close();
        return data;   
}
   public Vector GetElementsVector(HashMap usl ,Vector Fields,String SortWay){
       Vector data= new Vector();
        try {
            Connection base=Connect.getConnection(DBType);
            data=GetElementsVector(usl,Fields,0,0,base,SortWay,false);
            base.close();
        } catch (SQLException ex) {
            Logger.getLogger(GetElementsArray.class.getName()).log(Level.SEVERE, null, ex);
        }
       
      return data;  
   } 
    
    
     /**
     * 
     * @param ID - Значение поля выборки
     * @param IDName -Название поля выборки
     * @param Fields - Вектор полей
     * @param Sort - поле сортировки
     * @return Возвращает вектор с упакованными в вектор значениями полей 
     * @throws SQLException 
     */
    public Vector GetElements(String ID, String IDName ,Vector Fields, String Sort) throws SQLException{
        Vector data;
        Connection base=getConnection(DBType);
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        if (IDName!=null){
            usl.put(IDName, ID);
        }
        data=GetElementsVector(usl,Fields,0,0,base,Sort,false);
base.close();
        return data;
    }
    
    /**
     * 
     * 
     * @param ID - значение поля выборки
     * @param IDName - поле выборки
     * @param Field - выбираемое поле
     * @param Sort - поле сортировки
     * @return Вектор с элементами поля выборки
     * @throws SQLException 
     */
      public Vector GetElements(String ID, String IDName, String Field, String Sort) throws SQLException{
        Vector data;
        Vector Fields= new Vector();
        Fields.addElement(Field);
        data=GetElements(ID,IDName,Fields,Sort);
        return data;
    }
      
      public Vector GetDistinctElements (HashMap usl,String ID,Connection base){
    Vector data = new Vector();
    Vector Fields= new Vector();
    Vector datatemp;
    Fields.addElement(ID);
        try {
            datatemp=GetElementsVector(usl,Fields,0,0,base,"ASC",true);
        for (Iterator it = datatemp.iterator(); it.hasNext();) {
            Object datatemp1 = it.next();
            Vector temp = (Vector) datatemp1;
            String tempstr=temp.get(0).toString();
            data.addElement(tempstr);
        }
        } catch (SQLException ex) {
            Logger.getLogger(GetElementsArray.class.getName()).log(Level.SEVERE, null, ex);
        }
          
    return data;
}
public Vector GetDistinctElements (HashMap usl,String ID){
    Connection base = null;
        try {
            base = getConnection(DBType);
        } catch (SQLException ex) {
            Logger.getLogger(GetElementsArray.class.getName()).log(Level.SEVERE, null, ex);
        }
        Vector result=GetDistinctElements(usl,ID,base);

    return result;
}
    /**
     *
     * @param usl условие отбора
     * @param Fields - список полей 
     * @param Begin - начальный индекс элемента
     * @param Limit - количество элементов
     * @param base - соединение с БД
     * @param SortWay - ASC/DESC
     * @return - Вектор с упакованными в HASHMAP записями
     * @throws SQLException
     */
    public  Vector GetElementsHashMap(HashMap usl ,Vector Fields, Integer Begin,Integer Limit, Connection base, String SortWay) throws SQLException{
     Vector data= new Vector();
        String sql="Select * from ";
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
        Set gg=usl.keySet();
    Object[] te=gg.toArray();
    int j=0;
    for (int i=0;i<usl.size();i++){
        if (!usl.get(te[i].toString()).equals("0") & !te[i].toString().equals("Sort")){
             
        if (j==0){    
            sql=sql+" where ";
           if (DBType.equals("MSSql") || DBType.equals("Access") ){
         sql=sql+"[";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }   
         sql=sql+te[i].toString();
         if (DBType.equals("MSSql") || DBType.equals("Access")){
         sql=sql+"]";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
         sql=sql+"='"+usl.get(te[i].toString())+"' ";
        }
        else {
            sql=sql+" AND ";
              if (DBType.equals("MSSql") || DBType.equals("Access") ){
         sql=sql+"[";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         } 
          sql=sql+te[i].toString();    
         if (DBType.equals("MSSql") || DBType.equals("Access")){
         sql=sql+"]";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         } 
         sql=sql+"='"+usl.get(te[i].toString())+"' ";
           //sql=sql+" AND "+te[i].toString()+"='"+usl.get(te[i].toString())+"' ";
        }
        j++;
        }
        
    }
if (!usl.get("Sort").toString().equals("0")){
    sql=sql+" Order by ";
     if (DBType.equals("MSSql") || DBType.equals("Access") ){
         sql=sql+"[";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
       }
   sql=sql+usl.get("Sort").toString();
    if (DBType.equals("MSSql") || DBType.equals("Access")){
         sql=sql+"]";   
        }
         else if(DBType.equals("mySql")){
           sql=sql+"`";    
         }
    sql=sql+"  "+SortWay;
}
if (Limit>0){
    sql=sql+" Limit "+Begin+","+Limit;
}
        try (Statement st = base.createStatement()) {
            ResultSet rs=st.executeQuery(sql);
            
            if (Fields==null){
                java.sql.ResultSetMetaData meta = rs.getMetaData();
                int k=meta.getColumnCount();
                Fields =new Vector();
                for (int y=0;y<k;y++){
                    Fields.addElement(meta.getColumnName(y+1));
                } 
            }
            while(rs.next()){
                
                HashMap<String,String> element = new HashMap<String,String>();
                for (Object Field : Fields) {
                    element.put(Field.toString(), rs.getString(Field.toString()));
                }
                data.addElement(element);
            }
        }
        return data;  
}
    public ArrayList GetList(HashMap usl ,Vector Fields,String SortWay,String Field){
        ArrayList result= new ArrayList();
        Vector temp= new Vector();
        try {
            Connection base=Connect.getConnection(DBType);
            temp=GetElementsHashMap(usl,Fields,0,0,base,SortWay);
            
        } catch (SQLException ex) {
            Logger.getLogger(GetElementsArray.class.getName()).log(Level.SEVERE, null, ex);
        }
        if (temp.size()>0){
            result=Utils.Utility.Vector_To_ArrayList(temp, Field);
        }
     return result;   
    }
    public ArrayList GetTable() throws SQLException{
            Connection base=Connect.getConnection(DBType);
            ArrayList result=new ArrayList();
         String sql="Select * from ";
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
           Statement st=base.createStatement();
            ResultSet rs=st.executeQuery(sql);
           java.sql.ResultSetMetaData meta = rs.getMetaData();
        Vector Fields = new Vector();   
        int k=meta.getColumnCount();
        Fields =new Vector();
        for (int y=0;y<k;y++){
        Fields.addElement(meta.getColumnName(y+1));
        }
        while(rs.next()){   
            HashMap<String,String> element = new HashMap<String,String>();
         for (Object Field : Fields) {
             element.put(Field.toString(), rs.getString(Field.toString()));
         }
            result.add(element);        } 
          st.close(); 
          base.close();
          return result; 
    }
    public ArrayList GetColumnNames() throws SQLException{
        Connection base=Connect.getConnection(DBType);
        ArrayList result= new ArrayList();
        String Field = null;
        String sql = null;
        if (DBType.equals("MSSql") || DBType.equals("Access")){
            sql="SELECT  c.name AS sColumnName, c.colid AS nColumnID, c.length AS nColumnLength, c.prec AS nColumnPrecision, c.scale AS nColumnScale,"
            +"c.IsNullable, SIGN(c.status & 128) AS IsIdentity, t.name as sTypeName FROM    syscolumns c INNER JOIN systypes t ON c.xtype = t.xtype and c.usertype = t.usertype "
            +"WHERE   c.id = OBJECT_ID('"+Table+"')ORDER BY c.colid"; 
            Field="sColumnName";
        }
        else if(DBType.equals("mySql")){
            sql="SHOW COLUMNS FROM `"+Table+"`";
             
            Field="Field";  
        }
        Statement st=base.createStatement();
        ResultSet rs=st.executeQuery(sql);
        while(rs.next()){
            result.add(rs.getString(Field));
            
        }
        st.close();
        base.close();
        return result;
    }
    public HashMap GetColumnNames(Connection base,HashMap usl){
        HashMap Fields = new HashMap();
       
        String sql="Select * from ";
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
         
        Set gg=usl.keySet();
        Object[] te=gg.toArray();
    int j=0;
    for (int i=0;i<usl.size();i++){
        
        if (!usl.get(te[i].toString()).equals("0") & !te[i].toString().equals("Sort")){
            
        if (j==0){  
            sql=sql+" where ";
        sql=sql+te[i].toString()+"='"+usl.get(te[i].toString())+"' ";
        }
        else {
            sql=sql+" AND "+te[i].toString()+"='"+usl.get(te[i].toString())+"' ";
        }
        j++;
        }
        
    }
        try {
            Statement st=base.createStatement();
            ResultSet rs=st.executeQuery(sql);
            java.sql.ResultSetMetaData meta = rs.getMetaData();
            
            int k=meta.getColumnCount();
                 for (int y=0;y<k;y++){
                     String type = "";
                     if (meta.getColumnTypeName(y+1).equals("INTEGER")){
                        type="INTEGER("+meta.getPrecision(y+1)+")";
                    
                     }
                      else if (meta.getColumnTypeName(y+1).equals("VARCHAR")){
                          if (meta.getPrecision(y+1)<60000){
                          type="VARCHAR("+meta.getPrecision(y+1)+")";
                          }
                          else {
                              type="LONGTEXT";
                          }
                         }
                      else if (meta.getColumnTypeName(y+1).equals("DOUBLE")){
                          type="DOUBLE("+meta.getPrecision(y+1)+",15"+")";
                         }
                      else if (meta.getColumnTypeName(y+1).equals("SMALLINT")){
                          type="SMALLINT("+meta.getPrecision(y+1)+")";
                         }
                      else if (meta.getColumnTypeName(y+1).equals("TIMESTAMP")){
                          type="CHAR(30)";
                         }
                      else {
                          if (meta.getPrecision(y+1)>0){
                        type="CHAR("+meta.getPrecision(y+1)+")";
                          }
                          else {
                           type="CHAR(30)";   
                          }
                      }
                     Fields.put(meta.getColumnName(y+1), type);
                    
                 }
                 base.close();
        } catch (SQLException ex) {
            
        }
  
      return Fields;  
    }
    public Vector GetElementsHashMap(String ID, String IDName ,Vector Fields, String Sort) throws SQLException{
        Vector data;
        Connection base=Connect.getConnection(DBType);
        data=GetElementsHashMap(ID,IDName,Fields,Sort,base);
        base.close();
        return data;
    }
    public Vector GetElementsHashMap(String ID, String IDName ,Vector Fields, String Sort,Connection base,String SortWay) throws SQLException{
    
    Vector data;
    HashMap usl = new HashMap();
    usl.put("Sort", "0");
    if (IDName!=null){
    usl.put(IDName, ID);
    }
    data=GetElementsHashMap(usl,Fields,0,0,base,SortWay);
        return data;     
 }
 
public Vector GetElementsHashMap(String ID, String IDName ,Vector Fields, String Sort,Connection base) throws SQLException{
       return GetElementsHashMap(ID,IDName,Fields,Sort,base,"Asc"); 
    } 

public Vector GetElementsHashMapDesc(String ID, String IDName ,Vector Fields, String Sort) throws SQLException{
    Connection base=getConnection(DBType); 
    Vector result=GetElementsHashMap(ID,IDName,Fields,Sort,base,"DESC"); 
    if (!base.isClosed()){
        base.close();
    }
    return result;
    } 
public Vector GetElementsHashMapAsc(String ID, String IDName ,Vector Fields, String Sort) throws SQLException{
    Connection base=getConnection(DBType);   
    Vector result= GetElementsHashMap(ID,IDName,Fields,Sort,base,"Asc"); 
    if (!base.isClosed()){
        base.close();
    }
    return result;
    } 
public Vector GetElementsHashMap(HashMap usl ,Vector Fields, Integer Begin,Integer Limit, Connection base) throws SQLException{
    return  GetElementsHashMap(usl,Fields,Begin,Limit,base,"ASC");  
    } 
public Vector GetElementsHashMap(HashMap usl ,Vector Fields, Integer Begin,Integer Limit) throws SQLException{
    
    Connection base=getConnection(DBType);
    Vector result=GetElementsHashMap(usl,Fields,Begin,Limit,base);
    if (!base.isClosed()){
        base.close();
    }
    return result;
}
public Vector GetElementsHashMapDesc(HashMap usl ,Vector Fields, Integer Begin,Integer Limit) throws SQLException{
    
    Connection base=getConnection(DBType);
    
    Vector result=GetElementsHashMap(usl,Fields,Begin,Limit,base,"DESC"); 
    base.close();
    return result;
}

  /**
     * 
     * @param all - Вектор(HashMap) со всеми данными
     * @param usl - HashMap c условиями
     * @param index поля данных
     * @param index1 поля условия
     * @param g - тип выборки новые/старые
     * @return Возвращает вектор(HashMap) с выборкой новых или старых значений
     */
 public  Vector listNew(Vector all,HashMap usl,Vector index,Vector index1,boolean g){
     Vector newFiles= new Vector();
            try {
             Set gg=usl.keySet();
             Object[] te=gg.toArray();
            Vector DBFiles = GetElementsHashMap(usl.get(te[0].toString()).toString(),te[0].toString(),index, "0");
         for (Iterator it = all.iterator(); it.hasNext();) {
             Object all1 = it.next();
             HashMap intemp = (HashMap) all1;
             boolean k=false;
                 for (Object DBFile : DBFiles) {
                     HashMap dbtemp = (HashMap) DBFile;
                     switch (index.size()){
                         case 1:
                             if (dbtemp.get(index.get(0).toString()).equals(intemp.get(index.get(0).toString()))){
                                 k=true;
                                 
                             }
                             break;
                         case 2:
                             if (dbtemp.get(index.get(0).toString()).equals(intemp.get(index1.get(0).toString())) &
                                     dbtemp.get(index.get(1).toString()).equals(intemp.get(index1.get(1).toString()))){
                                 k=true;
                                 
                             }
                             break;
                         case 3:
                             if (dbtemp.get(index.get(0).toString()).equals(intemp.get(index.get(0).toString())) &
                                     dbtemp.get(index.get(1).toString()).equals(intemp.get(index.get(1).toString()))&
                                     dbtemp.get(index.get(2).toString()).equals(intemp.get(index.get(2).toString()))){
                                 k=true;
                                 
                             }
                             
                             break;
                             
                     }
                 }
             if (!k&g){
                 newFiles.addElement(intemp);
             }
             else if (k&!g){
                 newFiles.addElement(intemp);
             }
         }
        } catch (SQLException ex) {
 
        }
     return newFiles;
 }
 
 /**
  ** @param all - Вектор(HashMap) со всеми данными
     * @param usl - HashMap c условиями
     * @param index поля данных и поля значений
     * @param g - тип выборки новые/старые
     * @return Возвращает вектор(HashMap) с выборкой новых или старых значений  
  */
 public Vector listNew(Vector all,HashMap usl,Vector index,boolean g){
    
     return listNew(all,usl,index,index,g);
 }
 


}
