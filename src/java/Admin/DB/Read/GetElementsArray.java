/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Read;

import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *Класс для работы с массивами в базе данных
 * @author Дима
 */
public class GetElementsArray extends Connect{
    private final String DBType;
    private final String Table;
    private final HashMap Server;
    /**
     * 
     * @param DBType Тип базы данных (mySql, MSSql)
     * @param Table Название таблицы
     */
    public GetElementsArray(String DBType,String Table){
        this.DBType=DBType;
        this.Table=Table;
        Server=null;
    }
    /**
     * Тип базы определяется по умолчанию как mySql
     * @param Table Название таблицы
     */
     public GetElementsArray(String Table){
        this.Table=Table;
        Server=null;
        DBType="mySql";
    }
     /**
      * 
      * @param DBType Тип базы данных (mySql, MSSql)
      * @param Table Название таблицы
      * @param server Сервер HashMap
      */
     public GetElementsArray(String DBType,String Table, HashMap server){
        this.DBType=DBType;
        this.Table=Table;
        Server=server;
    }
    /**
     * 
     * @param sql Строка 
     * @param usl Условия Sign условие сортровки =/>/<
     * @return Выдает строку в формате StringBuilder для условия в формате HAshMap
     */
     private StringBuilder addUslString(StringBuilder sql, HashMap usl){
       String sign="=";
         if (usl!=null&&usl.size()>0){
           if (usl.size()>0){
               if (usl.containsKey("Sign")){
                   sign=usl.get("Sign").toString();
                   usl.remove("Sign");
               }
               sql.append(" where ").append(Utils.Utility.getDBSeparator(DBType)[0]);
               Set UslSet=usl.keySet();
               Object[] UslKey=UslSet.toArray();
               for (Object uslkey:UslKey){
                   sql.append(uslkey).append(Utils.Utility.getDBSeparator(DBType)[1]).append(sign).append("'").append(usl.get(uslkey).toString()).append("' and ").append(Utils.Utility.getDBSeparator(DBType)[0]);
               }
               sql.delete(sql.length()-6, sql.length());
               
           }
       }  
           
         return sql;
     }
     
   /**
    * 
    * @param usl Условия (допустимо null)
    * @return Возвращает счетчик таблицы с условиями 
    * @throws SQLException 
    */
     public int GetCount(HashMap usl) throws SQLException{
         int result=0;
          try (Connection base = Connect.getConnection(DBType, Server);Statement st = base.createStatement()) {
              StringBuilder builder = new StringBuilder();
              builder.append("Select Count(*) from ").append(Utils.Utility.getDBSeparator(DBType)[0]).append(Table).append(Utils.Utility.getDBSeparator(DBType)[1]);
              builder=addUslString(builder,usl);
             String sql =builder.toString();
             try (ResultSet r = st.executeQuery(sql)) {
                 r.next();
                 result=r.getInt(1);
             }
          }
                 
         
         return result;
     }
    /**
     * 
     * @param usl - Условия допустимо null
     * @return Возвращзает значение счетчика таблицы по условиям
     */ 
    public Integer GetElementsCount(HashMap usl){
   int result=0;
        try { 
            result= GetCount(usl);
        } catch (SQLException ex) {
            Logger.getLogger(GetElementsArray.class.getName()).log(Level.SEVERE, null, ex);
        }
     return result;   
  }
    /**
     * 
     * @param Shema Требуемая БД
     * @return Возвращает поле первичного индекса таблицы
     */
  public String getPrimaryKey(String Shema){
      String result = null;
      String shema=Shema;
      if (shema==null){
          shema="coordinator";
      }
        try (Connection base = Connect.getConnection(DBType, Server); Statement st = base.createStatement()) {
            StringBuilder builder = new StringBuilder();
            if (DBType.equals("mySql")){
                 builder.append("SELECT C.COLUMN_NAME FROM information_schema.table_constraints");
                 builder.append(" AS pk INNER JOIN information_schema.KEY_COLUMN_USAGE AS C ON C.TABLE_NAME");
                 builder.append("= pk.TABLE_NAME AND C.CONSTRAINT_NAME = pk.CONSTRAINT_NAME AND C.TABLE_SCHEMA = pk.TABLE_SCHEMA WHERE  pk.TABLE_NAME  = '");
                 builder.append(Table);
                 builder.append("' AND pk.TABLE_SCHEMA = '").append(shema).append("' AND pk.CONSTRAINT_TYPE = 'PRIMARY KEY'");
            }
            else {
                builder.append("SELECT Col.Column_Name from ");
                builder.append("INFORMATION_SCHEMA.TABLE_CONSTRAINTS Tab,");
                builder.append("INFORMATION_SCHEMA.CONSTRAINT_COLUMN_USAGE Col ");
                builder.append("WHERE ");
                builder.append("Col.Constraint_Name = Tab.Constraint_Name ");
                builder.append("AND Col.Table_Name = Tab.Table_Name ");
                builder.append("AND Tab.Constraint_Type = 'PRIMARY KEY' ");
                builder.append("AND Col.Table_Name = '").append(Table).append("'");
            }
            String sql_str=builder.toString();
            ResultSet rs=st.executeQuery(sql_str);
            rs.next();
            result=rs.getString(1);
        } catch (SQLException ex) {
            Logger.getLogger(GetElementsArray.class.getName()).log(Level.SEVERE, null, ex);
        }
                 
      
      return result;
  }  
  /**
   * 
     * @param shema Название БД
   * @return Возвращает Имена колонок и их тип в формате HAhsMAp 
   */
  public HashMap getColumnTypes(String shema){
      HashMap result= new HashMap();
       try (Connection base = Connect.getConnection(DBType, Server); Statement st = base.createStatement()) {
                 StringBuilder builder = new StringBuilder();
                 builder.append("Select ");
                 String index=getPrimaryKey(shema);
                 builder.append("*");
                 builder.append(" from ").append(Utils.Utility.getDBSeparator(DBType)[0]).append(Table).append(Utils.Utility.getDBSeparator(DBType)[1]);
                 builder.append(" LIMIT ").append("0");
                 String sql=builder.toString();
                 ResultSet rs=st.executeQuery(sql);
                 ResultSetMetaData meta = (ResultSetMetaData) rs.getMetaData();
                 int k=meta.getColumnCount();
                      for (int y=0;y<k;y++){
                          result.put(meta.getColumnLabel(y+1),meta.getColumnTypeName(y+1));
                        }
                 
       } catch (SQLException ex) {
            Logger.getLogger(GetElementsArray.class.getName()).log(Level.SEVERE, null, ex);
        }
      return result;
  }
/**
 * 
 * @param usl - Условие выбора Sort поле сортировки/SortWay направление сортировки ASC/DESC
 * @param Fields - Поля выбора (Допустимо null)
 * @param Begin - Начальная запись 
 * @param Limit - Количиество выбираемых записей
 * @return Вовращает ArrayList с массивом данных таблице в формате HashMap
 * Для корректтной работы с лимитом строк в MSSQL необходимо указывать поля
 * @throws SQLException 
 */
     public ArrayList GetArray(HashMap usl, List Fields, Integer Begin, Integer Limit) throws SQLException{
         ArrayList result;
             try (Connection base = Connect.getConnection(DBType, Server)) {
               result = GetArray(usl, Fields, Begin, Limit, base);
             }
        
         return result;
     }
     /**
 * 
 * @param usl - Условие выбора Sort поле сортировки/SortWay направление сортировки ASC/DESC
 * @param Fields - Поля выбора (Допустимо null)
 * @param Begin - Начальная запись 
 * @param Limit - Количиество выбираемых записей
 * @param base - Соединение с БД
 * @return Вовращает ArrayList с массивом данных таблице в формате HashMap
 * Для корректтной работы с лимитом строк в MSSQL необходимо указывать поля
 * @throws SQLException 
 */
     public ArrayList GetArray(HashMap usl, List Fields, Integer Begin, Integer Limit, Connection base) throws SQLException{
         ArrayList result= new ArrayList();
             try (Statement st = base.createStatement()) {
                 StringBuilder builder = new StringBuilder();
                 String Sort=null;
                 String SortWay=null;
//********************************************************************************************************
//Формируем Select
//***********************************************************************************************************
                 builder.append("Select ");
                 
//**************************************************************************************************************
//Добавляем наименование выбираемых полей или * если поля не указаны
//***************************************************************************************************************
                 if (Fields!=null){
                     for (Object Field:Fields){
                         builder.append(Utils.Utility.getDBSeparator(DBType)[0]);
                         builder.append(Field).append(Utils.Utility.getDBSeparator(DBType)[1]).append(",");
                    }
                     builder.delete(builder.length()-1, builder.length());
                 } 
                 else {
                     builder.append(" * ");
                 }
 //***************************************************************************************************************
 //Указваем таблицу выбора
 //***************************************************************************************************************
                 builder.append(" from ").append(Utils.Utility.getDBSeparator(DBType)[0]).append(Table).append(Utils.Utility.getDBSeparator(DBType)[1]);
 //***************************************************************************************************************
 //Добавляем условие
 //***********************************************************************************************************************************
                 if (usl!=null){
                     if(usl.containsKey("Sort")){
                         Sort=usl.get("Sort").toString();
                         usl.remove("Sort");
                         if (usl.containsKey("SortWay")){
                             SortWay=usl.get("SortWay").toString();
                             usl.remove("SortWay");
                         }
                     }
                     else if (DBType.equals("MSSql") & Limit > 0){
                         if (Fields!=null){
                             Sort = Fields.get(0).toString();
                         }
                         
                     }  
                   builder=addUslString(builder,usl);  
                 }
 //**************************************************************************************************************************
 //Если есть добавляем сортировку поле SORT в условии
 //**************************************************************************************************************************
                 if(Sort!=null){
                     builder.append(" Order BY ").append(Utils.Utility.getDBSeparator(DBType)[0]).append(Sort).append(Utils.Utility.getDBSeparator(DBType)[1]);
                     if (SortWay!=null){
                         builder.append(" ").append(SortWay);
                     }
                 }
//**************************************************************************************************************************
//Добавляем количество выбираемых записей
//*************************************************************************************************************************
                 if (Limit>0){
                     if (Sort==null & DBType.equals("MSSql")){
                      builder.append(" ORDER BY (SELECT NULL) ");   
                     }
                     if (DBType.equals("mySql")){
                        if (Begin>0){
                             builder.append(" Limit ").append(String.valueOf(Begin)).append(",").append(String.valueOf(Limit));
                        }
                        else {
                            builder.append(" Limit ").append(String.valueOf(Limit));  
                        }
                     }
                     else {
                         builder.append(" OFFSET ").append(String.valueOf(Begin)).append(" ROWS");
                         builder.append(" FETCH NEXT ").append(String.valueOf(Limit)).append(" ROWS ONLY");
                     }
                   }
 //**********************************************************************************************************************
 //Выполняем запрос
 //***********************************************************************************************************************
                 String sql =builder.toString();
                 ResultSet r =st.executeQuery(sql);                
                 
 //**********************************************************************************************************************
 //Если поля не заданы получаем названия полей и их типы
 //**********************************************************************************************************************
 HashMap FieldsType= new HashMap();
                 if (Fields==null){
                       ResultSetMetaData meta = (ResultSetMetaData) r.getMetaData();
                       int k=meta.getColumnCount();
                       
                          Fields =new ArrayList();
                            for (int y=0;y<k;y++){
                                Fields.add(meta.getColumnLabel(y+1));
                                FieldsType.put(meta.getColumnLabel(y+1),meta.getColumnTypeName(y+1));
                             }
                    }
                 else {
                            for (int y=0;y<Fields.size();y++){
                                FieldsType.put(Fields.get(y).toString(), "CHAR");
                             }
                 }
 //***********************************************************************************************************************    
 //Записываем строку в список если поле обычное если BLOB записываем поток
 //******************************************************************************************************************
                 while (r.next()){
                     HashMap Data = new HashMap(); 
                     for (Object Field:Fields){
                         if (FieldsType.get(Field).toString().contains("BLOB")){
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
                 st.close();
             }
        
         return result;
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
            Connection base=Connect.getConnection(DBType, Server);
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
        Connection base=getConnection(DBType, Server);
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
            base = getConnection(DBType,Server);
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
  
    /**
     * 
     * @param usl   условия выбора (Sort обязательно)
     * @param SortWay направления сортировки
     * @param Field Выбираемое поле
     * @return Возвращает список поля Field c указанными условиями
     */
    public ArrayList GetList(HashMap usl, String SortWay,String Field){
        ArrayList result= new ArrayList();
        Vector temp= new Vector();
        Vector Fields = new Vector();
        Fields.addElement(Field);
        try {
            Connection base=Connect.getConnection(DBType, Server);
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
            Connection base=Connect.getConnection(DBType, Server);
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
        Connection base=Connect.getConnection(DBType, Server);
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
        Connection base=Connect.getConnection(DBType, Server);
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
    Connection base=getConnection(DBType, Server); 
    Vector result=GetElementsHashMap(ID,IDName,Fields,Sort,base,"DESC"); 
    if (!base.isClosed()){
        base.close();
    }
    return result;
    } 
public Vector GetElementsHashMapAsc(String ID, String IDName ,Vector Fields, String Sort) throws SQLException{
    Connection base=getConnection(DBType, Server);   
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
    
    Connection base=getConnection(DBType, Server);
    Vector result=GetElementsHashMap(usl,Fields,Begin,Limit,base);
    if (!base.isClosed()){
        base.close();
    }
    return result;
}
public Vector GetElementsHashMapDesc(HashMap usl ,Vector Fields, Integer Begin,Integer Limit) throws SQLException{
    
    Connection base=getConnection(DBType, Server);
    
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
