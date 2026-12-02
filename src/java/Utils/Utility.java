/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Utils;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.Vector;
import servlets.Options.NPK2ServerConstants;

/**
 *
 * @author dima
 */
public class Utility {
    public static ArrayList Vector_To_ArrayList(Vector data, String Field){
        ArrayList result= new ArrayList();
        for (int i=0;i<data.size();i++){
            HashMap temp= (HashMap)data.get(i);
            String Temp_Name=temp.get(Field).toString();
            result.add(Temp_Name);
        }
        
        return result;
    } 
    public static HashMap ArrayList_To_HashMap(ArrayList keys,ArrayList values){
        HashMap result= new HashMap();
        if (keys.size()==values.size()){
              for (int i=0;i<keys.size();i++){
                  result.put(keys.get(i), values.get(i));
              }
        }

        return result;
    }
    public static Vector ArrayListToVector(ArrayList temp){
        Vector result= new Vector();
        for (Object key:temp){
            result.addElement(key);
        }
        return result;
    }
    /**
     * 
     * @param DBType - Тип базы данных
     * @return Возвращает разделитель полей в зависиомотси от типа БД
     */
    public static String[] getDBSeparator(String DBType){
        String [] result= new String[2];
        switch (DBType){
            case "mySql":
             result= NPK2ServerConstants.mySQL_Separator;   
             break;
            case "MSSql":
                result=NPK2ServerConstants.MSSQL_Separator;
                break;
                default:                         
                        result[0]="";
                        result[1]="";
                        break;
                         
        }
        return result;
    }
   /**
    * Возвращает значение ключа по значению
    * @param <T>
    * @param <E>
    * @param map
    * @param value
    * @return 
    */ 
    public static <T, E> T getKeyByValue(Map<T, E> map, E value) {
    for (Entry<T, E> entry : map.entrySet()) {
        if (Objects.equals(value, entry.getValue())) {
            return entry.getKey();
        }
    }
    return null;
}
    /**
     * Преобразует List в HashMap с ключом значение указанного поля
     * @param Data - Таблица БД(Лист из HashMap)
     * @param Field -  Название поля БД по которому идет выборка
     * @return 
     */
   public static HashMap ArrayList_To_HashMap(List Data, String Field){
       HashMap result= new HashMap();
       for (Object t:Data){
           HashMap temp= (HashMap)t;
           result.put(temp.get(Field).toString(), t);
           
       }
        
       return result;
   } 
   /**
    * Преобразовывает тип double to String с отстусвием 0.
    * @param t
    * @return 
    */
  public static String changetype (Double t){
       DecimalFormat decimalFormat = new DecimalFormat("#.##########");
       String result = decimalFormat.format(t);
       return result;
   }
  
   /**
    * Преобразует данные из формата DataFraim ArrrayList из HashMap в Список ArrayList заданных полей
    * @param data данные таблица
    * @param Field - поле выборки
    * @return 
    */
    public static ArrayList Table_To_ArrayList(ArrayList data, String Field){
        ArrayList result= new ArrayList();
        for (Object tempdata:data){
            HashMap temp= (HashMap)tempdata;
            String Temp_Name=temp.get(Field).toString();
            result.add(Temp_Name);
        }
        
        return result;
    } 
     /**
     * Преобразовывает ArrayList из HashMap в HashMap с указанным полем в качестве ключа
     * @param list - Список
     * @param key - Имя поля
     * @return 
     */
    public static HashMap ArrayList_To_HashMap(ArrayList<HashMap> list, String key){
        HashMap result= new HashMap();
        for (HashMap rec:list){
            result.put(rec.get(key).toString(),rec);   
        }
        
        return result;
    }
    
     /**
   * Удаляет заданные ключи из HashMap
     * @param data Входные данные
   * @param Keys  список ключей на удаление
     * @return  - выходной массив
   */
  public static HashMap removeHashkeys(HashMap data, String[] Keys){
      HashMap result = new HashMap();
      for (String key:Keys){
          if (data.containsKey(key)){
              data.remove(key);
          }
      }
      result.putAll(data);
      
     return result; 
  }
  /**
   * Создает новый HashMap с полями только указанными в списке Kyes
   * @param data -  Исходные данные
   * @param Keys - Список разрешенных ключей
   * @return 
   */
  public static LinkedHashMap removeHashKeysWhiteList(HashMap data, List Keys){
      LinkedHashMap result = new LinkedHashMap();
     for (Object key : Keys) {
         if (data.containsKey(key)) {
             result.put(key, data.get(key));
         }
     }
    return result;
  }
  // Метод проверки возможности преобразования строки в double
    public static boolean isValidDouble(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    /**
     * Метод выдает строку с символами из строки str1 которые не содержатся в str2
     * @param str1 -  Исходная строка
     * @param str2-  Строка образец  
     * @return  - строка со\держащия символы из Исзодной строки которых нет в образце
     */
    public static String findMissingChars(String str1, String str2) {
        Set<Character> charSet2 = new HashSet<>();
        for (char c : str2.toCharArray()) {
            charSet2.add(c);
        }

        StringBuilder missingChars = new StringBuilder();
        for (char c : str1.toCharArray()) {
            if (!charSet2.contains(c)) {
                missingChars.append(c);
            }
        }

        return missingChars.toString();
    }
}
