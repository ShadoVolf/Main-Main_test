/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Read;

import Admin.DB.Connect.Connect;
import Admin.DB.DB_Interface;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 *
 * @author dima
 */
public class GetQuery extends DB_Interface{
 
   public GetQuery(String dbType, HashMap server){
       super(dbType, server); 
   } 
 /**
  * Возвращает результаты запроса SQL в виде HashMap(Имя поля: Данные)
  * @param SQL - Запрос с параметрами
  * @param Parameters - список парметров
  * @return -HashMap(Имя поля: Данные)
  */  
   public ArrayList getData(String SQL, List<String> Parameters){
       ArrayList result= new ArrayList();
       try (Connection base = Connect.getConnection(DBtype, Server); PreparedStatement st = base.prepareStatement(SQL);) {
           int count=1;
           if (Parameters!=null){
                for (String L:Parameters){
                    st.setString(count, L);
                    count++;
                }
           }    
           try(ResultSet rs= st.executeQuery()){
               HashMap FieldsTypes=getFieldsNames(rs);
               while (rs.next()){
                   result.add(getData(rs,FieldsTypes));
                   
               }
           }
           
           
       } catch (SQLException ex) {
           Logger.getLogger(GetQuery.class.getName()).log(Level.SEVERE, null, ex);
       }
       finally{
           
       }
       
       return result;
   }
  
   
   
    
}
