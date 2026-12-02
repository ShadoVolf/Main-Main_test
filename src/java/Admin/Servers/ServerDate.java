/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.Servers;
//********Java 1.8***********************************************
//import java.time.LocalDateTime;  
//import java.time.format.DateTimeFormatter;
//*********************************************************

//*****************Java 1.7***************************************
import java.text.SimpleDateFormat;
import java.util.Date;
//*************************************************************

/**
 *
 * @author dima
 */
public class ServerDate {
    public static String get(String format){
         String result;
     //*******Java 1.8*********************************************************    
      /*  LocalDateTime currentDate = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        result = currentDate.format(formatter);
         return result;
     */
     //************************************************************************ 
     //*****************Java 1.7**************************************************
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        return formatter.format(new Date());
     
     //*************************************************************************  
    }
      /**
     *
     * @return Возвращает текущую дату и время в формате dd.MM.yy hh:mm:ss
     */
    public static String get(){
        return get("dd.MM.yy hh:mm:ss");
    }
    /**
     *
     * @return Возвращает текущую дату в формате "dd-MM-yyyy"
     */
    public static String getDateString(){
    return get("dd-MM-yyyy");
    } 
     /**
     *
     * @return Возвращает текущую дату и время в формате yyMMddhhmmss
     */
    public static String getDateStamp(){
    return get("yyMMddhhmmss");
    }
      /**
     *
     * @return Возвращает текущую дату и время в формате yyyy-MM-dd hh:mm:ss.S
     */
    public static String getDB_STR(){
        return get("yyyy-MM-dd HH:mm:ss");
    } 
    
      /**
     *
     * @return Возвращает текущую время в формате hh:mm:ss.S
     */
    public static String getTime(){
        return get("hh:mm:ss.S");
    } 
}
