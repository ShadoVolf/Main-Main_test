/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Utils;

import java.text.SimpleDateFormat;
//************Java 1.8*************************************
//import java.time.LocalDate;
//import java.time.format.DateTimeFormatter;
//******************************************************
import java.util.Date;

/**
 *
 * @author dima
 */
public class ServerDate {
    public static String get(String format){
        Date crd = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat();
        return sdf.format(crd);
    }
    public static String get(){
        return get("dd.MM.yy hh:mm:ss");
    }
    /**
     * Возвращает дату в заданном формате Java 1.8
     * @param Format
     * @return 
     */
    public static String getDate(String Format){
      //******Java 1.8***********************************************  
     /*   String result;
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Format);
        result = currentDate.format(formatter);
        return result;
*/
       //**************************************************************** 
          //*****************Java 1.7**************************************************
        SimpleDateFormat formatter = new SimpleDateFormat(Format);
        return formatter.format(new Date());
     
     //************************************************************************* 
        
    }
}
