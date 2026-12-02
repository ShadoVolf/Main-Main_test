/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Vector;
import org.apache.commons.lang.StringUtils;

/**
 *
 * @author User
 */
public class SplitString {
 
 /**
   * Разделяет одну строку на массив строк по разделителю
   * @param temp - Строка данных с разделителем ","
   * @return Список отдельных строк   
   */
public static Vector split(String temp){
     
        return new Vector(StrToArray(temp,","));
    }

 /**
   * Разделяет одну строку на массив строк по разделителю
   * @param temp - Строка данных с разделителем symbol
   * @param symbol - Разделитель строк
   * @return Список отдельных строк 
   */
  public static Vector split(String temp,String symbol){

        return new Vector(StrToArray(temp,symbol));
        
    } 
  /**
   * Разделяет одну строку на массив строк по разделителю
   * @param temp - Строка данных с разделителем symbol
   * @param symbol - Разделитель строк
   * @return Список отдельных строк 
   */
    public static ArrayList StrToArray(String temp,String symbol){
        ArrayList result;
        String[] tempArray=temp.split(symbol);
        result=new ArrayList<>(Arrays.asList(tempArray));
        return result;
    } 
    /**
     * 
     * @param data
     * @param Separator
     * @return Возвращает строку 
     */
    public static String ArrayToString(List data, String Separator){
        return StringUtils.join(data, Separator);
    }
  
  
  
}
