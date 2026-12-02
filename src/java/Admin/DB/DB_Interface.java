/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB;

import Admin.DB.Connect.Connect;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Абстрактный класс для чтения  и записи в БД
 * @author dima
 */
public abstract class DB_Interface extends Connect {
   protected  final String DBtype;
    protected final HashMap Server;
  
 protected DB_Interface(String DBType, HashMap server){
      this.DBtype=DBType;
      this.Server=server; 
  }
 /**
  * Метод выводит список полей таблицы БД и их тип данных в формате HashMap (Имя поля:Тип поля)
  * @param rs resultSet
  * @return - Возвращает HashMap (Имя поля:Тип поля)
  * @throws SQLException 
  */
 protected HashMap getFieldsNames(ResultSet rs) throws SQLException{
     HashMap result= new HashMap();
      ResultSetMetaData meta = (ResultSetMetaData) rs.getMetaData();
      int k=meta.getColumnCount();
            for (int y=0;y<k;y++){
                result.put(meta.getColumnLabel(y+1),meta.getColumnTypeName(y+1));
            }
     return result;
 } 
 /**
  * Метод возвращает данные из resultSet в формате HashMap(Имя поля: Данные)
  * Двоичные данные возвращаются в формате byte[]
  * @param r -ResultSet
  * @param FieldsType - List c парамтерами запроса
  * @return - HashMap(Имя поля: Данные)
  * @throws SQLException 
  */
 protected HashMap getData(ResultSet r, HashMap FieldsType) throws SQLException{
     HashMap result= new HashMap();
     List<String> Fields= new ArrayList<>(FieldsType.keySet());
        for (String Field:Fields){
            if (FieldsType.get(Field).toString().contains("BLOB")){
                byte[] temp=r.getBytes(Field);
                result.put(Field, temp);
             }
             else {
                result.put(Field, r.getString(Field));
              }    
                     }
     return result;
 }
 
    
}
