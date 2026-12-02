/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 * @author dima
 */
public class getServerData {
  
    /**
     *
     * @return Возвращает текущую дату и время в формате yyMMddhhmmss
     */
    public static String getDateStamp(){
         Date date = new Date();
    SimpleDateFormat formatForDateNow = new SimpleDateFormat("yyMMddhhmmss");
    String result=formatForDateNow.format(date);
    return result;
    }

    /**
     *
     * @return Возвращает текущую дату в формате "dd-MM-yyyy"
     */
    public static String getDateString(){
         Date date = new Date();
    SimpleDateFormat formatForDateNow = new SimpleDateFormat("dd-MM-yyyy");
    String result=formatForDateNow.format(date);
    return result;
    }  

    /**
     *
     * @return Возвращает текущую дату и время в формате dd.MM.yy hh:mm:ss
     */
    public static String getDateTimeString(){
         Date date = new Date();
    SimpleDateFormat formatForDateNow = new SimpleDateFormat("dd.MM.yy hh:mm:ss");
    String result=formatForDateNow.format(date);
    return result;
    } 
}
