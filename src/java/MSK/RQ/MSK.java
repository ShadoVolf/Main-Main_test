/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package MSK.RQ;

import Admin.DB.Read.GetElementByID;
import Admin.DB.Read.GetElementsArray;
import Admin.DB.Write.SaveIntoBase;
import Admin.Servers.ServerDate;
import static RQ.SPEKTR.Bloks.getWritesBloks_Count;
import static Spektr.spektr_data.add_to_log;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.marker.getTextOptions;


/**
 *Получает строку МСК с указанными полями
 * @author dima
 */
public class MSK {
    public static HashMap getMsk(String msk,boolean Code){
     HashMap<String,String> data= new HashMap<>();
     GetElementByID t = new GetElementByID("MSSql","МСК");
     String FF;
     if (Code){
         FF="мск";
     }
     else {
         FF="мскРеал";
     }    
        try {
            data=t.getRowHash(msk, FF, null);
        } catch (SQLException ex) {
            Logger.getLogger(getTextOptions.class.getName()).log(Level.SEVERE, null, ex);
        }  
     return data;
 }
  /**
   * Получает код мск по названию
   * @param Msk
   * @return 
   */  
  public static int getMskCode(String Msk){
      int result = 0;
      HashMap<String,String> data= new HashMap<>();
     GetElementByID t = new GetElementByID("MSSql","МСК");
     String[] f ={"мск", "мскРеал"};
     ArrayList fields = new ArrayList(Arrays.asList(f));
        try {
            data=t.getRowHash(Msk, "мскРеал", fields);
        } catch (SQLException ex) {
            Logger.getLogger(getTextOptions.class.getName()).log(Level.SEVERE, null, ex);
        }  
      if (!data.isEmpty()){
          result = Integer.parseInt(data.get("мск"));
      }
      
      return result;
  } 
  
  /**
   * Возвращает код номинала для заданной мск
   * @param Msk
   * @return 
   */
 public static String getCode(String Msk){
     String result="";
     GetElementsArray t = new GetElementsArray("mySql","msk_rk");
     ArrayList Fields = new ArrayList();
     Fields.add("note");
     HashMap usl = new HashMap();
     usl.put("мскРеал", Msk);
     ArrayList temp= new ArrayList();
        try {
            temp = t.GetArray(usl, Fields, 0, 0);
        } catch (SQLException ex) {
            Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
        }
     if (temp.size() > 0){
         HashMap temp_H = (HashMap)temp.get(0);
         if (temp_H.get("note")!=null){
            result = temp_H.get("note").toString();
            result = result.replace(".", ",");
            if (!result.contains("(")){
                result = "("+result+")";
            }
         }else {
             result = "(*,*)";
         }
     }
     
     return result;
 } 
    /**
     * Получает остаток резонаторов в накопителе МСК
     * @param msk - код мск
     * @return 
     */
 public static int getMskCount_100(String msk){
     int result =0;
     GetElementsArray t = new GetElementsArray("MSSql","Операции");
     HashMap usl = new HashMap();
     usl.put("код операции", "99");
     usl.put("мск", msk);
     String[] F_list = {"годных", "брак"};
     ArrayList Fields = new ArrayList(Arrays.asList(F_list));
        try {
            ArrayList temp_res = t.GetArray(usl, Fields, 0, 1);
            if (temp_res.size()>0){
                HashMap temp = (HashMap)temp_res.get(0);
                int good = Integer.parseInt(temp.get("годных").toString());
                int bad = Integer.parseInt(temp.get("брак").toString());
                result =good;
            }
        } catch (SQLException ex) {
            Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
        }
     
     return result;
 }
 
 /**
  * Модифицирует значение остатка и статус шт таблицы МСК RQ. 
  * @param MSK - Название МСК
  * @return true если модификация успешна
  */
 public static boolean edit_MSK_RQ_Count(String MSK){
     boolean result = false;
     int MskCode = getMskCode(MSK); //Получаем код МСК
     int All = getMskCount_100(String.valueOf(MskCode)); // Получаем количество поступивших изделий
     int add = getWritesBloks_Count(String.valueOf(MskCode));//Получаем количество списанных блоков
     int out =All - add;
     SaveIntoBase rq = new SaveIntoBase("MSSql","МСК"); //Выбираем таблицу БД
     HashMap usl = new HashMap();
     usl.put("мскРеал", MSK);
     HashMap Data = new HashMap();
     Data.put("остаток", String.valueOf(out));
     Data.put("статус шт", String.valueOf(out));
        try {
            result = rq.updateRQ(usl, Data);//Сохраняем результаты
        } catch (SQLException ex) {
            Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
        }
    boolean result_1 = updateOperation99(MSK);
    return result & result_1; 
 }
 
 /**
 * Корректирует количество годных и НаЗаказ в таблице Операции (код операции = 99, автор = 203) 
 * на значение списанных блоков.
 * @param MSK - название МСК
 * @return true если обновление успешно, false если запись не найдена или произошла ошибка
 */
public static boolean updateOperation99(String MSK) {
    boolean result = false;
    int mskCode = getMskCode(MSK);
    int add = getWritesBloks_Count(String.valueOf(mskCode)); // количество списанных блоков

    // Условие поиска записи
    HashMap usl = new HashMap();
    usl.put("мск", String.valueOf(mskCode));
    usl.put("код операции", "99");
    usl.put("КодАвтора", "203");

    // Данные для обновления
    HashMap data = new HashMap();
    data.put("годных", String.valueOf(add));
    data.put("НаЗаказ", String.valueOf(add));

    SaveIntoBase rq = new SaveIntoBase("MSSql", "Операции");
    try {
        result = rq.updateRQ(usl, data);
    } catch (SQLException ex) {
        Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
    }
    return result;
}
 /**
  * Получает номер последеней операции по мск
  * @param MskCode -  код мск
  * @return код операции / сток
  */
 private static HashMap getMSK_Last_Operation(String MskCode){
     HashMap result = new HashMap();
      GetElementsArray rq_read = new GetElementsArray("MSSql","Операции");//Открываем таблицу операции
      HashMap usl_rq = new HashMap();
      usl_rq.put("мск", MskCode);
      usl_rq.put("Sort", "Счетчик");
        try {
            ArrayList temp =  rq_read.GetArray(usl_rq, null, 0, 0); //Получаем дланные на все операции данной мск сортированные по времени
            if (temp.size() >0){
                HashMap op = (HashMap) temp.get(temp.size()-1);
                result.put("код операции", op.get("код операции").toString());
                result.put("сток", op.get("сток").toString());
            }
            
            
        } catch (SQLException ex) {
            Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
        }
     return result;
 }
 
 /**
  * Отменяет закрытие мск для списка
  * @param mskList
  * @return Название мск - true/false true - если была проведена отмена закрытия
  */
 public static HashMap cancel_close_MSK_RQ(HashMap mskList){
     HashMap result = new HashMap();
     Iterator it1 = mskList.entrySet().iterator();
        while(it1.hasNext()){ //цикл по всем мск в списке
            Map.Entry msk_en= (Map.Entry)it1.next();
            HashMap msk=(HashMap)msk_en.getValue();
            boolean temp = cancel_close_MSK_RQ(msk.get("MSK").toString());
            result.put(msk.get("MSK").toString(), temp);
           }
     return result;   
 }
 /**
  * Отменяет закрытие мск
  * @param Msk -Название мск
  * @return 
  */
 public static boolean cancel_close_MSK_RQ(String Msk){
     boolean result = false;
     int MskCode = getMskCode(Msk); //Получаем код МСК
     //ПРоверяем наличие строк в таблице операции с кодом 99 и 104
     SaveIntoBase rq = new SaveIntoBase("MSSql","Операции");
     HashMap usl = new HashMap();
     usl.put("мск", String.valueOf(MskCode));
     usl.put("код операции", String.valueOf(99));
     usl.put("источник", String.valueOf(100));
        try {
            rq.deleteRQ(usl); //Удаляем строку с кодом операции 99
            usl.put("код операции", String.valueOf(104));
            usl.put("источник", String.valueOf(99));
            rq.deleteRQ(usl); // удаляем строку с кодом операции 104
            GetElementsArray rq_read = new GetElementsArray("MSSql","МСК"); //Проверяем текущее состояние МСК
            HashMap usl_rq = new HashMap();
            usl_rq.put("мскРеал", Msk);
            ArrayList tem_rq = rq_read.GetArray(usl_rq, null, 0, 0);
            boolean MskClose=false;
            if (tem_rq.size() > 0){ //Проверяем закрыта ли мск
                HashMap temp = (HashMap)tem_rq.get(0);
                if (temp.get("закрыта").toString().equals("1")){
                    MskClose = true;
                }
                
            }
            if (MskClose){// Если мск закрыта отменяем это
                int add = getWritesBloks_Count(String.valueOf(MskCode));//Получаем количество списанных блоков
                int All = getMskCount_100(String.valueOf(MskCode)); // Получаем количество поступивших изделий
                SaveIntoBase rq_msk = new SaveIntoBase("MSSql","МСК"); //Выбираем таблицу БД
                HashMap data = new HashMap();
                data.put("закрыта", String.valueOf(0));
                HashMap op = getMSK_Last_Operation(String.valueOf(MskCode));
                data.put("статус", op.get("сток").toString());
                data.put("статусСлед", op.get("код операции").toString());
                data.put("дата сдачи", "");
                data.put("сдано шт", String.valueOf(add));
                data.put("остаток", String.valueOf(All-add)); //Обновляем остаток на МСК
                rq_msk.updateRQ(usl_rq, data);
                edit_MSK_RQ_Count(Msk);
                SaveIntoBase rq_write = new SaveIntoBase("MSSql","Операции");
                HashMap usl_wr = new HashMap();
                usl_wr.put("мск", String.valueOf(MskCode));
                usl_wr.put("код операции", String.valueOf(100));
                HashMap data_wr = new HashMap();
                data_wr.put("сток", String.valueOf(0));
                rq_write.updateRQ(usl_wr, data_wr);//обновляем последнюю операцию в таблице операций код 100
                writeOffDefect(Msk, 0);// Обнуляем Брак по МСК
                HashMap usl_wr_psi = new HashMap();
                usl_wr_psi.put("мск", String.valueOf(MskCode));
                usl_wr_psi.put("код операции", String.valueOf(99));
                usl_wr_psi.put("КодАвтора", String.valueOf(203));
                HashMap data_wr_psi = new HashMap();
                data_wr_psi.put("годных", String.valueOf(add));
                data_wr_psi.put("НаЗаказ", String.valueOf(add));
                data_wr_psi.put("брак", String.valueOf(0));
                rq_write.updateRQ(usl_wr_psi, data_wr_psi);//обновляем последнюю операцию в таблице операций код 99
                
                
            }
        } catch (SQLException ex) {
            Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
        }
     
     
     return result;
 }
 /**
  * Закрывает мск с заданным названием
  * @param Msk - название мск
  * @return 
  */
 public static boolean close_MSK_RQ(String Msk){
     boolean result = false;
     int MskCode = getMskCode(Msk); //Получаем код МСК
     int add = getWritesBloks_Count(String.valueOf(MskCode));//Получаем количество списанных блоков
     SaveIntoBase rq = new SaveIntoBase("MSSql","МСК"); //Выбираем таблицу БД
     HashMap usl = new HashMap();
     usl.put("мскРеал", Msk);
     HashMap Data = new HashMap();
     Data.put("закрыта", String.valueOf(1));
     Data.put("дата сдачи", ServerDate.getDB_STR());
     Data.put("статус", String.valueOf(99));
     Data.put("статусСлед", String.valueOf(104));
     Data.put("статус шт", String.valueOf(0));
     Data.put("сдано шт", String.valueOf(add));
     Data.put("остаток", String.valueOf(0));
        try {
           result = rq.updateRQ(usl, Data);
        } catch (SQLException ex) {
            Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
        }
        
      
      
      
     return result;
 }
 /**
  * Проверяет статус всех мск из списка и выдает HashMap
  * @param MskList
  * @return Номер МСК/ true - если мск списана false - если нет.
  */
 public static HashMap test_MSK_RQ(HashMap MskList){
     HashMap result =  new HashMap();
     Iterator it1 = MskList.entrySet().iterator();
        while(it1.hasNext()){ //цикл по всем мск в списке
            Map.Entry msk_en= (Map.Entry)it1.next();
            HashMap msk=(HashMap)msk_en.getValue();
            result.put(msk.get("MSK").toString(), test_MSK_RQ(msk.get("MSK").toString()));
           }
     return result;
 }
 /**
  * Проверяет списана ли в архив данная мск
  * @param MSK
  * @return True если да и False сли нет.
  */
 public static boolean isClose(String MSK){
     boolean result = false;
     GetElementsArray rq_read = new GetElementsArray("MSSql","МСК"); //Проверяем текущее состояние МСК
                    HashMap usl_rq = new HashMap();
                    usl_rq.put("мскРеал", MSK);
                    usl_rq.put("Sort", "мск");
                    ArrayList tem_rq = new ArrayList();
        try {
            tem_rq = rq_read.GetArray(usl_rq, null, 0, 1);
        } catch (SQLException ex) {
            Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
        }
                    if (tem_rq.size() > 0){
                        HashMap temp1 = (HashMap)tem_rq.get(0);
                       if (temp1.get("закрыта").toString().equals("1")){ //Если МСК списано повторное списание не делаем
                           result = true;
                       } 
                    }
                    GetElementsArray rq_read_w = new GetElementsArray("MSSql","Операции");
                    
                    HashMap usl_rq_read_w = new HashMap();
                    usl_rq_read_w.put("код операции", String.valueOf(104));
                    int MskCode = getMskCode(MSK); //Получаем код МСК
                    usl_rq_read_w.put("мск", String.valueOf(MskCode));
                    ArrayList test_op = new ArrayList();
        try {
            test_op = rq_read_w.GetArray(usl_rq_read_w, null, 0, 0);
        } catch (SQLException ex) {
            Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
        }
                    
        if (result & !test_op.isEmpty())
        {
             result = true;   
        }
     
     return result;
 }
  /**
   * Проверка статуса мск Если в МСК нет резонаторов то она списывается в архив
   * @param msk
   * @return 
   */
 public static boolean test_MSK_RQ(String msk){
     boolean result = false;
     GetElementsArray t = new GetElementsArray("mySql","spektr_msk");
     HashMap usl = new HashMap();
     usl.put("MSK", msk);
        try {
            ArrayList temp = t.GetArray(usl, null, 0, 1);
            if (temp.size() > 0){
                HashMap msk_spk = (HashMap)temp.get(0);
                int count = Integer.parseInt(msk_spk.get("Count").toString());
                if (count == 0){
                    int MskCode = getMskCode(msk); //Получаем код МСК 
                    if (!isClose(msk))
                    {
                        int All = getMskCount_100(String.valueOf(MskCode)); // Получаем количество поступивших изделий
                        int add = getWritesBloks_Count(String.valueOf(MskCode));//Получаем количество списанных блоков
                        SaveIntoBase rq_write = new SaveIntoBase("MSSql","Операции");
                        HashMap usl_wr = new HashMap();
                        usl_wr.put("мск", String.valueOf(MskCode));
                        usl_wr.put("код операции", String.valueOf(99));
                        usl_wr.put("КодАвтора", "203");
                        HashMap data_wr = new HashMap();
                        data_wr.put("сток", String.valueOf(99));
                        data_wr.put("годных", String.valueOf(add));
                        data_wr.put("брак", String.valueOf(All - add));
                        data_wr.put("НаЗаказ", String.valueOf(add));
                        rq_write.updateRQ(usl_wr, data_wr);//обновляем последнюю операцию в таблице операций
                        writeOffDefect(msk,All - add); // Списываем Брак в таблице Брак
                        //add_operation(msk, 99, 100, add, add); // Добавляем операцию окончания МСК
                        add_operation(msk, 104, 99, 0, 0); //Списываем МСК в архив
                        close_MSK_RQ(msk); //Закрываем МСК
                    }  
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
        }
     
     return result;
 }
 
/**
 * Списание брака в таблицу Брак (upsert по мск и СчетчикОпераций, полученному из Операции).
 * @param Msk      - код МСК (строка)
 * @param quantity - количество бракованных изделий
 * @return true если запись успешно добавлена или обновлена, false в противном случае
 */
private static boolean writeOffDefect(String Msk, int quantity) {
    boolean result = false;
    int mskCode = getMskCode(Msk);
    
    try {
        // 1. Находим запись в таблице Операции с кодом 99 и автором 203
        GetElementsArray rq_operation = new GetElementsArray("MSSql", "Операции");
        HashMap uslOperation = new HashMap();
        uslOperation.put("мск", String.valueOf(mskCode));
        uslOperation.put("код операции", "99");
        uslOperation.put("КодАвтора", "203");
        
        ArrayList operations = rq_operation.GetArray(uslOperation, null, 0, 1);
        if (operations == null || operations.isEmpty()) {
            return false; // нет операции – списание невозможно
        }
        
        // Извлекаем значение Счетчик (или СчетчикОпераций) из найденной записи
        HashMap operationRecord = (HashMap) operations.get(0);
        Object counterObj = operationRecord.get("Счетчик"); // поле может называться "Счетчик" или "СчетчикОпераций"
        if (counterObj == null) {
            return false; // не удалось получить счетчик
        }
        int operationCounter = Integer.parseInt(counterObj.toString());
        
        // 2. Проверяем, есть ли уже запись в Брак с таким мск и СчетчикОпераций = operationCounter
        GetElementsArray rq_brak = new GetElementsArray("MSSql", "Брак");
        HashMap uslBrak = new HashMap();
        uslBrak.put("мск", String.valueOf(mskCode));
        uslBrak.put("СчетчикОпераций", String.valueOf(operationCounter));
        
        ArrayList existingRecords = rq_brak.GetArray(uslBrak, null, 0, 1);
        SaveIntoBase rq = new SaveIntoBase("MSSql", "Брак");
        
        if (existingRecords != null && existingRecords.size() > 0) {
            // Запись существует – обновляем количество
            HashMap dataUpdate = new HashMap();
            dataUpdate.put("количество", quantity);
            result = rq.updateRQ(uslBrak, dataUpdate);
        } else {
            // Вставка новой записи
            HashMap dataInsert = new HashMap();
            dataInsert.put("мск", String.valueOf(mskCode));
            dataInsert.put("код операции", 99);
            dataInsert.put("код брака", 6);
            dataInsert.put("количество", quantity);
            dataInsert.put("СчетчикОпераций", operationCounter); // используем полученный счетчик
            dataInsert.put("Категория", 2);
            dataInsert.put("Причина", 9);
            dataInsert.put("ТПБрак", 1);
            dataInsert.put("КодБракаВОтчет", 6);
            // Остальные поля (Код, КорДействия, КодАктаОБраке, ВАкте) не заполняются
            result = rq.insertMSSQL(dataInsert);
        }
        
    } catch (SQLException ex) {
        Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
    } catch (NumberFormatException ex) {
        Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, "Некорректное значение Счетчик", ex);
    }
    
    return result;
}
 /**
  * Добавляет операцию в таблицу Операции базы RQ
  * @param Msk - Название МСК
  * @param Op_Code - Код операции
  * @param OP_Source_Code - Код источника операции
  * @param All - Всего поступило
  * @param Good - годных изделий
  * @return true если запись прошла успешно
  */
 // Исходный метод (совместимость)
private static boolean add_operation(String Msk, int Op_Code, int OP_Source_Code, int All, int Good) {
    // Вычисляем брак по-старому и вызываем новый метод
    return add_operation(Msk, Op_Code, OP_Source_Code, All, Good, All - Good);
}

// Новый метод с возможностью явно указать брак
private static boolean add_operation(String Msk, int Op_Code, int OP_Source_Code, int All, int Good, int Bad) {
    boolean result = false;
    int mskCode = getMskCode(Msk);
    
    // Проверяем наличие записи в таблице операций
    GetElementsArray rq_read = new GetElementsArray("MSSql", "Операции");
    HashMap usl = new HashMap();
    usl.put("мск", String.valueOf(mskCode));
    usl.put("код операции", String.valueOf(Op_Code));
    usl.put("источник", String.valueOf(OP_Source_Code));
    usl.put("Sort", "мск");
    
    HashMap data = new HashMap();
    data.put("источник", String.valueOf(OP_Source_Code)); // Формируем данные
    data.put("поступило", String.valueOf(All));
    data.put("годных", String.valueOf(Good));
    if (Op_Code == 99) {
        data.put("НаЗаказ", String.valueOf(Good));
    } else if (Op_Code == 104) {
        data.put("НаЗаказ", String.valueOf(0));
    }
    
    data.put("брак", String.valueOf(Bad)); // Используем переданное значение брака
    data.put("проведена", String.valueOf(1));
    data.put("примечания", "MeasureSQL2 Комплектовка спектра");
    data.put("КодАвтора", "203");
    data.put("дата", ServerDate.getDB_STR());
    
    SaveIntoBase rq = new SaveIntoBase("MSSql", "Операции");
    try {
        ArrayList temp = rq_read.GetArray(usl, null, 0, 1);
        if (temp.size() > 0) {
            // Если есть – обновляем
            result = rq.updateRQ(usl, data);
        } else {
            // Если записи нет – добавляем
            data.put("код операции", String.valueOf(Op_Code));
            data.put("мск", String.valueOf(mskCode));
            result = rq.insertMSSQL(data);
        }
    } catch (SQLException ex) {
        Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
    }
    
    return result;
}
 /**
  * проверяет наличие мск в накопителе а затем добавляет операцию ПСИ. 
  * @param Msk
     * @param User
  * @return 
  */
 public static boolean add_msk_PSI_operation(String Msk, String User){
     boolean result=false;
     int MskCode = getMskCode(Msk); //Получаем код МСК
     int All = getMskCount_100(String.valueOf(MskCode)); // Получаем количество поступивших изделий
     if (All >0){
         add_operation(Msk, 99, 100, All, 0, 0); // Добавляем операцию ПСИ
         try {
             add_to_log("Добавлена операция ПСИ в таблицу Операции RQ", User);
         } catch (SQLException ex) {
             Logger.getLogger(MSK.class.getName()).log(Level.SEVERE, null, ex);
         }
     }
     return result;
 }
 
}
