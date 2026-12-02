
package Utils;

import java.util.HashMap;
import java.util.List;

/**
 *Класс вспомогательных функция для работы с таблицами в формате LIST of Map
 * @author dima
 */
public class Table {
 /**
  * Получает значение поля FIeld если в таблице array в поле FieldUsl содержится значение value
  * @param value - =Значение поля
  * @param Field - выходное поле
  * @param FieldUsl - поле условия
  * @param array - таблица
  * @return 
  */   
  public static String getValueConString(String value, String Field, String FieldUsl, List array){
       String result=null;
       for (Object row:array){
           HashMap temp=(HashMap)row;
           if (temp.get(FieldUsl).toString().contains(value)){
               result=temp.get(Field).toString();
           }
       }
       
       return result;
   }
  /**
   * Выводит в консоль данные синхронизации в формате таблице
   * @param data 
   */
 public void print_table(HashMap data){
     String server1 = "";
     String server2 = "";
     String server3 = "";
      TableList tl = new TableList(6, "Таблица", "Тип синхронизации","Размер","Сервер1 статус","Сервер2 статус","Сервер3 статус").sortBy(0).withUnicode(false);
      if (data.containsKey("Server1_Name")){
         server1 = data.get("Server1_Name").toString()+"  "+data.get("Server1_Sync_Status").toString();
      }
       if (data.containsKey("Server2_Name")){
         server2 = data.get("Server2_Name").toString()+"  "+data.get("Server2_Sync_Status").toString();
      }
        if (data.containsKey("Server3_Name")){
         server1 = data.get("Server3_Name").toString()+"  "+data.get("Server3_Sync_Status").toString();
      }
      tl.addRow(data.get("Table_Name").toString(),data.get("SyncType").toString(),data.get("Row_Count").toString(),server1,server2,server3);
      tl.print();
      System.out.println();
      System.out.print(ColorCons.RED);
      System.out.print("------------------------------------------------------------------------------------------------------------------");
      System.out.print(ColorCons.RESET);
      System.out.println();
 } 
  /**
   * Выводит в консоль данные синхронизации в формате таблице
   * @param data 
     * @param Server_Name 
   */
 public void print_table_Status(HashMap data, String Server_Name){
      TableList tl = new TableList(4, "Таблица", "Тип синхронизации","Размер","Cтатус").sortBy(0).withUnicode(false);
      tl.addRow(data.get("Table_Name").toString(),data.get("SyncType").toString(),data.get("Row_Count").toString(),data.get("Server"+Server_Name+"_Sync_Status").toString());
      tl.print();
      System.out.println();
      System.out.print(ColorCons.CYAN_BACKGROUND);
      System.out.print("------------------------------------------------------------------------------------------------------------------");
      System.out.print(ColorCons.RESET);
      System.out.println();
 }  
 
 
}
