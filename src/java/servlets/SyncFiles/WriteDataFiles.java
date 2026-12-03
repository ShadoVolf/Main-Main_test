/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.SyncFiles;

import Admin.DB.Read.GetElementsArray;
import Admin.DB.Write.SaveIntoBase;
import Utils.FilesUtils;
import Utils.dbf.DbfReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.SyncFiles.iintefaces.SyncFilesWrite;
import servlets.programs.programs;
import servlets.service.LogError;
import servlets.service.Loging;
import Utils.ServerDate;
import Utils.Utility;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.Connection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import servlets.service.Connect.ConnectAccess;

/**
 *Абстрактныый класс получения и переноса в БД фалов измерительных установок
 * 
 */
public abstract class WriteDataFiles implements SyncFilesWrite{
    protected final HashMap file;  //Данные измерительного файла.
    protected final String Program_ID; //ID установки
    protected final String path;
    protected final String Name;
    protected  HashMap machine;
    protected HashMap RowHeaders;
    protected HashMap FilesData;
    public WriteDataFiles(HashMap file,String Program_ID){
        this.file=file;
        this.Program_ID=Program_ID;
        path=file.get("Path").toString();
        Name=file.get("Name").toString();
        machine= new HashMap();
         try {
            programs  pr = new programs();
            machine=pr.getMachine(Program_ID);
        } catch (SQLException ex) {
         Error("Ошибка полшучения данных установки "+Program_ID);   
        }
        
    }
    /**
     * Возвращает информацию о записываемом файле
     * @return 
     */
    public HashMap getFileInf(){
        return file;
    }
 /**
   * Добавляет запись о записанном файле в таблицу saunders,  а также устанавливает флаг записи в таблицу Files
   * @param filename - Имя файла
   * @param machine -  Установка
   * @param ProgramID  - Номер ИД программы
   */
    private  void dbWrite(){
          String tableName="";
          
          if (machine.get("Type_Name").toString().equals("Saunders") || machine.get("Type_Name").toString().equals("Transat") || machine.get("Type_Name").toString().equals("KH7700")){
             tableName = "saunders";
          }
          else if (machine.get("Type_Name").toString().equals("ALPHA-N3") || machine.get("Type_Name").toString().equals("W5250") || machine.get("Type_Name").toString().equals("KH2200")){
            tableName = "final_plating_files";  
          }
        try {
            Admin.DB.Write.SaveIntoBase t = new Admin.DB.Write.SaveIntoBase("mySql",tableName);
            HashMap sav= new HashMap();
            sav.put("FileName", file.get("Name").toString());
            sav.put("Size", file.get("Size").toString());
            sav.put("Machine", machine.get("Name").toString());
            sav.put("File_ID", file.get("ID").toString());
            sav.put("Date", ServerDate.get());
            t.insert(sav);
            
            FilesUpdate();
            servlets.portal.MonitorService.logEvent("WriteDataFiles", "INFO", "db-write",
                    "Файл записан в БД: установка " + Program_ID + ", таблица " + tableName,
                    file.get("Path") + "\\" + file.get("Name"), 1);
        } catch (SQLException ex) {
         String Mes="Ошибка записи информации о файле в талицу " +tableName+" путь "+ file.get("Path").toString()+" файл "+file.get("Name").toString()+" установка "+Program_ID+" тип установки "+machine.get("Name").toString()+" File_ID "+file.get("ID").toString();
           Error(Mes);
             
        }      
    }

    /**
     * Записывает бит окончания записи в БД в таблицу Files
     * @throws SQLException 
     */
   private void FilesUpdate() throws SQLException{
        Admin.DB.Write.SaveIntoBase t1 = new Admin.DB.Write.SaveIntoBase("mySql","files");
            HashMap usl= new HashMap();
            usl.put("ID", file.get("ID").toString());
            HashMap data= new HashMap();
            data.put("WriteBD", "1");
            t1.UpdatePR(usl, data, "coordinator");
   }
/**
 * Заменяет расширение файла
         * @param New_Ext - новое расширение
         * @return  
 */
    public boolean Change_Ext(String New_Ext) {
         boolean result = false;
        String filePath = path+"\\"+FileMask.getPointIndex(Name)+".xls"; // Путь к файлу
 
        File file = new File(filePath);
        // Проверяем, существует ли файл
        if (file.exists()) {
            // Изменяем имя файла
            String newFileName = file.getName().replaceFirst("\\.[^.]+$", "." + New_Ext);
            File newFile = new File(file.getParent(), newFileName);

            // Переименовываем файл
              file.renameTo(newFile);
            } 
        else
             {
            Error("Ошибка при изменении расширения файла." + Name);    
            }

       return result;
    }
    /**
     * парсинг имени файла для определения типа замера
     * @return 
     */
   private HashMap GetMeasureType(){
       HashMap result = new HashMap();
       String FileName = FileMask.getPointIndex(Name);//Получаем имя файла без расширения
       boolean lot_msk = false;
       ArrayList temp_array_msk =  new ArrayList(); // Создаем массив со списком МСК
       if (FileName.contains("+")){ // Если строчка содержит несколько мск разделенных знаком +
           temp_array_msk = Utils.SplitString.StrToArray(FileName, "\\+"); // Разбиваем на несколько строк по знаку +
           result.put("MSK_Count", temp_array_msk.size()); //Устанавлливаем счетчик мск
           lot_msk = true;
       }
       else {
          result.put("MSK_Count", 0); 
       }
       if (lot_msk) // Если в файле несколько мск
       { 
           FileName = temp_array_msk.get(temp_array_msk.size()-1).toString(); // Берем последнюю вместе с типом замера
           temp_array_msk.remove(temp_array_msk.size()-1);
       }
       ArrayList temp_array = Utils.SplitString.StrToArray(FileName, "_");
       String Serial_Index = "0";
       if (temp_array.size()>=2){
           String msk_str;
           if (temp_array.size() > 2){
              msk_str = temp_array.get(0).toString() + "/" + temp_array.get(1).toString();
           }
           else {
               msk_str = temp_array.get(0).toString();
           }
           
           result.put("MSK", msk_str); //Добавляем номер МСК
           String Measure_Type="0";
           //Определяем тип замера
           GetElementsArray my_read = new GetElementsArray("mySql","final_plating_measure_type");
           ArrayList measure_list = new ArrayList();
           try {
               measure_list = my_read.GetArray(null, null, 0, 0);
               Iterator it_1 =  measure_list.iterator();
               String mes_type_string;
               if (temp_array.size() > 2)
               {
                 mes_type_string = temp_array.get(2).toString().toLowerCase();  
               } else {
                   mes_type_string = temp_array.get(1).toString().toLowerCase();
               }
               
               while (it_1.hasNext()){
                  HashMap temp = (HashMap)it_1.next();
                  if (mes_type_string.contains(temp.get("File_ID").toString().toLowerCase()) || mes_type_string.contains(temp.get("File_ID_EN").toString().toLowerCase())){
                    Measure_Type =  temp.get("ID").toString();
                    String left_symbols = Utility.findMissingChars(mes_type_string, temp.get("File_ID").toString().toLowerCase());
                    if (left_symbols.length()>0){
                        Serial_Index = left_symbols;
                    }
                    break;
                  }
               }
               result.put("Serial_Index", Serial_Index);
               result.put("Measure_Type", Measure_Type);//Добавляем тип замера
               ArrayList msk_list = new ArrayList();
               if (lot_msk) // Если в файле несколько МСК
               {
                   //Создаем список мск
                   Iterator it = temp_array_msk.iterator();
                   while (it.hasNext()){
                       String msk_str_lot = "";
                       ArrayList temp_array_lot = Utils.SplitString.StrToArray(it.next().toString(), "_");
                        if (temp_array_lot.size()>=1){
                            if (temp_array_lot.size() > 1){
                                 msk_str_lot = temp_array_lot.get(0).toString() + "/" + temp_array_lot.get(1).toString();
                             }
                            else {
                                 msk_str_lot = temp_array_lot.get(0).toString();
                            }
                        }
                       msk_list.add(msk_str_lot);
                    }
                  //msk_list.remove(msk_str);
                  result.put("MSK_List", msk_list);
               }   
               
           } catch (SQLException ex) {
               Logger.getLogger(WriteDataFiles.class.getName()).log(Level.SEVERE, null, ex);
           }
             
        
       }
       
       return result;
   }
   private HashMap GetMeasureTypeKH2200() {
    HashMap result = new HashMap();
    String Serial_Index = "0";
    String FileName = FileMask.getPointIndex(Name); // Получаем имя файла без расширения
    ArrayList temp_array = Utils.SplitString.StrToArray(FileName, "-");
    
    if (temp_array.size() >= 2) {
        String msk_str = temp_array.get(0).toString() + "-" + temp_array.get(1).toString();
        if (msk_str.contains("_")) {
            msk_str = msk_str.replace("_", "/");
        }
        
        // Исправленная логика определения Serial_Index
        if (temp_array.contains("PRE")) {
            if (temp_array.size() == 6) {
                // Структура: XXX-YYY-Z-Дата-Время-PRE
                // Z - это Serial_Index
                Serial_Index = temp_array.get(2).toString();
            } else if (temp_array.size() == 5) {
                // Структура: XXX-YYY-Дата-Время-PRE
                // Нет Serial_Index, оставляем "0"
                Serial_Index = "0";
            }
        } else {
            if (temp_array.size() == 5) {
                // Структура: XXX-YYY-Z-Дата-Время
                // Z - это Serial_Index
                Serial_Index = temp_array.get(2).toString();
            } else if (temp_array.size() == 4) {
                // Структура: XXX-YYY-Дата-Время
                // Нет Serial_Index, оставляем "0"
                Serial_Index = "0";
            }
        }
        
        result.put("Serial_Index", Serial_Index);
        result.put("MSK", msk_str); // Добавляем номер МСК
        String Measure_Type = "";
        
        // Определяем тип замера
        GetElementsArray my_read = new GetElementsArray("mySql", "final_plating_measure_type");
        ArrayList measure_list;
        try {
            String MeasureID = "AFTER";
            if (temp_array.contains("PRE")) {
                MeasureID = "PRE";
            } else {
                MeasureID = "AFTER";
            }
            
            measure_list = my_read.GetArray(null, null, 0, 0); // Получаем весь список идентификаторов
            Iterator it = measure_list.iterator();
            while (it.hasNext()) {
                HashMap temp = (HashMap) it.next();
                if (temp.get("File_ID_EN").toString().contains(MeasureID)) {
                    Measure_Type = temp.get("ID").toString();
                    break;
                }
            }
            result.put("Measure_Type", Measure_Type); // Добавляем тип замера
        } catch (SQLException ex) {
            Logger.getLogger(WriteDataFiles.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    return result;
}
   //Старый вариант функции
   private HashMap GetMeasureTypeKH2200_OLD(){
       HashMap result = new HashMap();
       String Serial_Index="0";
       String FileName = FileMask.getPointIndex(Name);//Получаем имя файла без расширения
       ArrayList temp_array = Utils.SplitString.StrToArray(FileName, "-");
       if (temp_array.size()>=2){
           String msk_str = temp_array.get(0).toString()+"-"+temp_array.get(1).toString();
            if (msk_str.contains("_")){
                msk_str = msk_str.replace("_", "/");
            }
            if (temp_array.contains("PRE") & temp_array.size() > 5)
            {
                Serial_Index = temp_array.get(2).toString();
            } else if (temp_array.size() > 4){
               Serial_Index = temp_array.get(2).toString(); 
            } else {
               Serial_Index="0"; 
            }
           result.put("Serial_Index", Serial_Index);
           result.put("MSK", msk_str); //Добавляем номер МСК
           String Measure_Type="";
           //Определяем тип замера
           GetElementsArray my_read = new GetElementsArray("mySql","final_plating_measure_type");
           ArrayList measure_list;
           try {
               String MeasureID = "AFTER";
               if (temp_array.contains("PRE")){
                   MeasureID="PRE";
               }
               else {
                  MeasureID = "AFTER" ;
               }
               measure_list = my_read.GetArray(null, null, 0, 0); //Получаем весь список идентификаторов
               Iterator it = measure_list.iterator();
               while (it.hasNext()){
                   HashMap temp = (HashMap)it.next();
                   if (temp.get("File_ID_EN").toString().contains(MeasureID)){
                     Measure_Type = temp.get("ID").toString();
                     break;
                   }
               }
               result.put("Measure_Type", Measure_Type);//Добавляем тип замера
           } catch (SQLException ex) {
               Logger.getLogger(WriteDataFiles.class.getName()).log(Level.SEVERE, null, ex);
           }
             
        
       }
       
       return result;
   }
   /**
    * регистрирует новое измерение для настйроки и получает его ID 
    * @return 
    * @MeasureType формат MSK - ""/Measure_Type = ""
    */
   private String getMeasurePlatingID(HashMap MeasureType){
       HashMap result = new HashMap();
       String ID="000";
       GetElementsArray Rq_read = new GetElementsArray("MSSql","МСК");
       HashMap usl = new HashMap();
       usl.put("мскРеал", MeasureType.get("MSK").toString());
       ArrayList temp_res;
        try {
            temp_res = Rq_read.GetArray(usl, null, 0, 0);
            if (temp_res.size()>0)
            {
               HashMap msk = (HashMap)temp_res.get(0);
               result.put("MSK_ID", msk.get("мск").toString());
               result.put("Spc_ID_RQ", msk.get("КодНоменклатуры").toString());
               result.putAll(MeasureType);
               result.put("File_ID", file.get("ID").toString());
               result.put("DateTime", ServerDate.get());
               SaveIntoBase my_write = new SaveIntoBase("mySql","final_plating_id");//Записываем данные таблицу замеров
               my_write.insert(result);
               GetElementsArray my_read = new GetElementsArray("mySql","final_plating_id");//Получаем ID
               HashMap usl_read =  new HashMap();
               usl_read.put("MSK",MeasureType.get("MSK").toString());
               usl_read.put("Sort", "ID");
               usl_read.put("SortWay", "DESC");
               ArrayList temp_r = my_read.GetArray(usl_read, null, 0, 0);
               if (temp_r.size()>0){
                 HashMap temp = (HashMap)temp_r.get(0);
                 ID = temp.get("ID").toString();
               }
           
             }
        } catch (SQLException ex) {
            Logger.getLogger(WriteDataFiles.class.getName()).log(Level.SEVERE, null, ex);
        }
       
       
       return ID;
   } 
   /**
    * Копирует в таблицу базы данных MDB файл вертикального формата 
    * Данные записаны отдельно для каждого параметра
    * @param TableName
    * @return 
    */
   protected boolean CopyMDB_Vertical(String TableName){
       boolean result=false;
       HashMap TableHeaders=getTableHeaders("Default"); //Получаем заголовки таблицы
       
        try {
            Connection conn=ConnectAccess.ConnectAccessFile(path, FileMask.getPointIndex(Name)+".mdb");  //Загружаем файл
            //Получаем номинал
            GetElementsArray ar_n = new GetElementsArray("Access","Setup");
            ArrayList nom_temp =ar_n.GetArray(null, null, 0, 0, conn);
            String Nominal = "";
            String CL ="";
            String Spc_str = "";
            if (nom_temp.size()>0){
                HashMap t = (HashMap)nom_temp.get(0);
                if (Utility.isValidDouble(t.get("ReferenceFrequency").toString()))
                {
                 Nominal = t.get("ReferenceFrequency").toString(); 
                
                } else{
                    Nominal = String.valueOf("0");
                }
                 if (Utility.isValidDouble(t.get("ReferenceCL").toString()))
                { 
                 CL = t.get("ReferenceCL").toString();
                } else{
                    Nominal = String.valueOf("0");
                }
                 String spc_temp = t.get("FileName").toString();
                 int lastSlashIndex = spc_temp.lastIndexOf('\\'); // Используем \\ для экранирования \ в Java
                 
                    if (lastSlashIndex != -1) {
                        Spc_str = spc_temp.substring(lastSlashIndex + 1);
                        
                    } else {
                     System.out.println("Символ '/' не найден в пути.");
                    }
                
            }
            //Получаем референсные значения для точности настйройи
            GetElementsArray ar_t = new GetElementsArray("Access","Tests");
            ArrayList tests_temp =ar_t.GetArray(null, null, 0, 0, conn);
            String FL_nominal = String.valueOf("0");
            String FR_Nominal = String.valueOf("0");
            Iterator it_1 = tests_temp.iterator(); //Поиск по всем строкам
            while (it_1.hasNext())
            {
                HashMap t = (HashMap)it_1.next();
                if (t.get("MeasurementType").toString().equals("FL") & t.get("Unit").toString().equals("ppm"))//Ищем значение номинала FL
                {
                   if (Utility.isValidDouble(t.get("ReferenceValue").toString()))
                    {
                     FL_nominal = t.get("ReferenceValue").toString(); 
                
                    } else{
                         FL_nominal = String.valueOf("0");
                    } 
                }
                if (t.get("MeasurementType").toString().equals("FR") & t.get("Unit").toString().equals("ppm"))//Ищем значение номинала FL
                {
                   if (Utility.isValidDouble(t.get("ReferenceValue").toString()))
                    {
                     FR_Nominal = t.get("ReferenceValue").toString(); 
                
                    } else{
                         FR_Nominal = String.valueOf("0");
                    } 
                }
                
            }
            //Получаем данные
            GetElementsArray ar = new GetElementsArray("Access","Data");
            ArrayList result_list = ar.GetArray(null, null, 0, 0, conn);
            conn.commit();
            conn.close();//Закрываем соединение
            LinkedHashMap Data_result = new LinkedHashMap();// Создаем выходной массив
            Iterator it = result_list.iterator();
            while (it.hasNext()){
                HashMap temp =(HashMap)it.next();
                if (!Data_result.containsKey(temp.get("Crystal#").toString())){ //Если номер отсуствует добаляем
                    LinkedHashMap cr = new LinkedHashMap();
                    cr.put("Pos", temp.get("Crystal#").toString());
                    cr.put("Nominal", Nominal);
                    cr.put("CL", CL);
                    cr.put("FL_Nominal", FL_nominal);
                    cr.put("FR_Nominal", FR_Nominal);
                    cr.put("Spc", Spc_str);
                  Data_result.put(temp.get("Crystal#").toString(), cr);
                }
                LinkedHashMap crystal = (LinkedHashMap)Data_result.get(temp.get("Crystal#").toString());
                for (Object key: TableHeaders.keySet()){
                    HashMap Field = (HashMap)TableHeaders.get(key);
                    if (Field.get("Name").toString().equals(temp.get("MeasurementType").toString()) & Field.get("Name_Units").toString().equals(temp.get("Unit").toString())){
                        if (temp.get("Unit").toString().equals("KHz")){ //Если частота в кГц то преобразуем в Гц
                            if (Utility.isValidDouble(temp.get("Value").toString())){
                                double Temp_value = Double.parseDouble(temp.get("Value").toString());
                                Temp_value = Temp_value*1000;
                                temp.put("Value", String.valueOf(Temp_value));
                            }
                        }
                        crystal.put(Field.get("Out_Fields").toString(),temp.get("Value").toString());
                        break;
                    }
                }
                
            }
            SaveIntoBase my_save = new SaveIntoBase("mySql",TableName); //Сохраняем данные в БД
            HashMap MeasureType =GetMeasureType(); //Получаем МСК и тип замера
            if ((Integer)MeasureType.get("MSK_Count") > 0){
                ArrayList msk_list = (ArrayList)MeasureType.get("MSK_List");
                Iterator it_msk = msk_list.iterator();
                while (it_msk.hasNext()){
                    HashMap temp_msk = new HashMap(MeasureType); // Создаем копию данных
                    temp_msk.remove("MSK_List");
                    String temp_msk_str = it_msk.next().toString();
                    temp_msk.remove("MSK");
                    temp_msk.put("MSK", temp_msk_str);
                    String Measure_ID = getMeasurePlatingID(temp_msk); //Получаем ID замера
                         for (Object key: Data_result.keySet())
                            {
                                HashMap ins_data =(HashMap)Data_result.get(key.toString());
                                addFilesData(ins_data); //Добавляем данные файла измерений
                                ins_data.putAll(temp_msk);//Добавляем МСК и тип измерения
                                ins_data.put("Measure_ID", Measure_ID);//добавляем ID замера
                                my_save.insert(ins_data);
                            }
                }
                
            } 
// Если мск одно
                if (MeasureType.containsKey("MSK_List")){
                     MeasureType.remove("MSK_List");
                 }
                 String Measure_ID = getMeasurePlatingID(MeasureType); //Получаем ID замера
                 
                    for (Object key: Data_result.keySet())
                        {
                            HashMap ins_data =(HashMap)Data_result.get(key.toString());
                            addFilesData(ins_data); //Добавляем данные файла измерений
                            ins_data.putAll(MeasureType);//Добавляем МСК и тип измерения
                            ins_data.put("Measure_ID", Measure_ID);//добавляем ID замера
                            my_save.insert(ins_data);
            }
            
           dbWrite();// Запись информации в таблицу final plating files 
           FilesUpdate();// Обновляем таблицу Files
          if (Data_result.size()>0){
             result=true; 
          }
        } catch (SQLException ex) {
            Logger.getLogger(WriteDataFiles.class.getName()).log(Level.SEVERE, null, ex);
        }
      return result; 
   }
   /**
    * Записывает файл CSV в базу данных.
    * @param TableName - название таблицы приемника
    * @return 
    */
  protected boolean CopyCSV(String TableName){
    boolean result=false;
    HashMap TableHeaders=getTableHeaders("Default"); //Получаем заголовки таблицы
    try (BufferedReader br = new BufferedReader(new FileReader(path+"\\"+FileMask.getPointIndex(Name)+".CSV"))) {

            List data = new ArrayList<>();
            String line;
            // Проход по каждой строке файла
            while ((line = br.readLine()) != null) {
                // Разделение строки по пробелам
                String[] values = line.split("\t+");
                HashMap row = new HashMap();
                for (int i=0; i<values.length;i++) //Преобразуем строки в HashMap c Заголовками таблицы
                {
                    if (TableHeaders.containsKey(String.valueOf(i)))
                    {
                        HashMap temp =(HashMap)TableHeaders.get(String.valueOf(i));
                        row.put(temp.get("Name").toString(), values[i]);
                    }
                }
                data.add(row);
            }
            data.remove(0); // Удаляем строку с заголовками
            SaveIntoBase my_save = new SaveIntoBase("mySql",TableName); //Сохраняем данные в БД
            HashMap MeasureType =GetMeasureType(); //Получаем МСК и тип замера
            String Measure_ID = getMeasurePlatingID(MeasureType); //Получаем ID замера
            for (Object key: data)
            {
              HashMap ins_data =(HashMap)key;
              addFilesData(ins_data); //Добавляем данные файла измерений
              ins_data.putAll(MeasureType);//Добавляем МСК и тип измерения
              ins_data.put("Measure_ID", Measure_ID);//добавляем ID замера
              my_save.insert(ins_data);
            }
           dbWrite();// Запись информации в таблицу final plating files 
           FilesUpdate();// Обновляем таблицу Files
          if (data.size()>0){
             result=true; 
          }

        } catch (IOException e) {
            Error("Ошибка открытия файла на сервере" + Name +"Установка "+machine.get("Serial").toString());
        } catch (SQLException ex) {
            Error("Ошибка записи в БД файла CSV " + Name+"Установка "+machine.get("Serial").toString());
        }
    return result;
  } 
  
  protected boolean CopyCSV_KH2200(String TableName){
    boolean result=false;
    HashMap TableHeaders=getTableHeaders("Default"); //Получаем заголовки таблицы
    try (BufferedReader br = new BufferedReader(new FileReader(path+"\\"+FileMask.getPointIndex(Name)+".CSV"))) {
            BufferedReader brRPT = new BufferedReader(new FileReader(path+"\\"+FileMask.getPointIndex(Name)+".RPT")); //Читаем файл настроек
            
            String Nominal = null;
            String Spc = null;
            String line;
            while ((line = brRPT.readLine()) != null) { //Определяем спецификацию и номинал
                String[] values = line.split(",");
                if (values[0].equals("Setup reference F")){
                    Nominal = values[1];
                }
                if (values[0].equals("Setup project name"))
                {
                 Spc = values[1];  
                }
            }
            List data = new ArrayList<>();
            
            // Проход по каждой строке файла
            while ((line = br.readLine()) != null) {
                // Разделение строки по пробелам
                String[] values = line.split(",");
                HashMap row = new HashMap();
                for (int i=0; i<values.length;i++) //Преобразуем строки в HashMap c Заголовками таблицы
                {
                    if (TableHeaders.containsKey(String.valueOf(i)))
                    {
                        HashMap temp =(HashMap)TableHeaders.get(String.valueOf(i));
                        row.put(temp.get("Out_Fields").toString(), values[i]);
                    }
                }
                String Nom;
                if (!Utility.isValidDouble(Nominal)){
                    Nom = String.valueOf(0);
                }
                else {
                    double tt = Double.parseDouble(Nominal);
                    tt= tt*1E+6;
                    Nom = String.valueOf(tt);
                }
                row.put("Nominal", Nom);
                row.put("Spc", Spc);
                if (row.get("Status")!=null){
                    if (!row.get("Status").toString().equals("")){
                         if  (row.get("FL")!=null){
                            if (row.get("FL").equals("")){
                                row.put("FL", String.valueOf(1000000));
                            }
                         }else {
                             row.put("FL", String.valueOf(1000000));
                         } 
                         if  (row.get("Fs")!=null){
                            if (row.get("Fs").equals("")){
                                row.put("Fs", String.valueOf(1000000));
                            }
                         }else {
                             row.put("Fs", String.valueOf(1000000));
                         } 
                         if (row.get("Fr")!=null){
                              if (row.get("Fr").equals("")){
                                row.put("Fr", String.valueOf(1000000));
                            }
                         }else{
                            row.put("Fr", String.valueOf(1000000)); 
                         }
                         if (row.get("R")!=null){
                             if (row.get("R").equals("")){
                                row.put("R", String.valueOf(0));
                            }
                         }else {
                            row.put("R", String.valueOf(0)); 
                         }
                         if (row.get("C0")!=null){
                             if (row.get("C0").equals("")){
                                row.put("C0", String.valueOf(0));
                            }
                         }else{
                            row.put("C0", String.valueOf(0)); 
                         }
                         if (row.get("C1")!=null){
                              if (row.get("C1").equals("")){
                                row.put("C1", String.valueOf(0));
                            }
                         }else {
                              row.put("C1", String.valueOf(0));
                         }
                         if (row.get("L1")!=null){
                             if (row.get("L1").equals("")){
                                row.put("L1", String.valueOf(0));
                            }  
                         }else {
                            row.put("L1", String.valueOf(0)); 
                         }
                         if (row.get("Q")!=null){
                            if (row.get("Q").equals("")){
                                row.put("Q", String.valueOf(0));
                            }
                         }else {
                             row.put("Q", String.valueOf(0));
                         }
                        data.add(row);
                    } 
                } 
            }
            data.remove(0); // Удаляем строку с заголовками
            
            SaveIntoBase my_save = new SaveIntoBase("mySql",TableName); //Сохраняем данные в БД
            HashMap MeasureType =GetMeasureTypeKH2200(); //Получаем МСК и тип замера
            String Measure_ID = getMeasurePlatingID(MeasureType); //Получаем ID замера
            for (Object key: data)
            {
              HashMap ins_data =(HashMap)key;
              addFilesData(ins_data); //Добавляем данные файла измерений
              ins_data.putAll(MeasureType);//Добавляем МСК и тип измерения
              ins_data.put("Measure_ID", Measure_ID);//добавляем ID замера
              my_save.insert(ins_data);
            }
           dbWrite();// Запись информации в таблицу final plating files 
           FilesUpdate();// Обновляем таблицу Files
          if (data.size()>0){
             result=true; 
          }

        } catch (IOException e) {
            Error("Ошибка открытия файла на сервере" + Name +"Установка "+machine.get("Serial").toString());
        } catch (SQLException ex) {
            Error("Ошибка записи в БД файла CSV " + Name+"Установка "+machine.get("Serial").toString());
        }
    return result;
  } 
  /**
   * Копирует данные файла DBF в указанную таблицу
   * @param TableName Имя таблицы в БД mySQL
   * @return TRUE если копирование прошло успешно. 
   * @throws SQLException Исключения записи в БД
   */  
  protected boolean CopyDBF(String TableName) throws SQLException{
       boolean result=false;
            InputStream inputStream = null;
            DbfReader reader = null;  
            ArrayList allData = new ArrayList();   
      try {
           
            inputStream = new FileInputStream(path+"\\"+FileMask.getPointIndex(Name)+".DBF");
            reader = new DbfReader(inputStream);
            HashMap TableHeaders=getTableHeaders("Default");
            Object[] rowObjects;
            while((rowObjects = reader.nextRecord()) != null)
            {
                HashMap data= new HashMap();
                for (int i=0;i<rowObjects.length;i++){
                    if (TableHeaders.containsKey(String.valueOf(i))){
                        HashMap FieldsData=(HashMap)TableHeaders.get(String.valueOf(i));
                        String Field=FieldsData.get("Name").toString();
                        if (rowObjects[i]==null || rowObjects[i].toString().isEmpty()){
                            rowObjects[i]=0;
                        }
                        else {
                            String Column_Type=FieldsData.get("Type").toString();
                            if (Column_Type.equals("Double")){
                                double temp=Double.valueOf(rowObjects[i].toString());
                                rowObjects[i]=String.valueOf(temp);
                            }
                        }
                        data.put(Field, rowObjects[i]);
                    }
                }
                addFilesData(data);
                allData.add(data);
                SaveIntoBase st = new SaveIntoBase("mySql",TableName);
                result=st.insert(data);
            }
           dbWrite(); 
            String mes="Файл "+file.get("Name").toString()+" добавлен в БД "+ServerDate.get()+" Установка "+machine.get("Name").toString()+" # "+machine.get("Serial").toString();
            logMes(mes);
        } catch (FileNotFoundException ex) {
            result=false;
            Error("Ошибка доступа к файлу " +Name+" Установка "+machine.get("Name").toString());
            Logger.getLogger(WriteDataFiles.class.getName()).log(Level.SEVERE, null, ex);
        }
      finally {
          if (reader!=null){
              reader.close();
              try {
                  if (inputStream!=null){
                         inputStream.close();
                  }
              } catch (IOException ex) {
                  Logger.getLogger(WriteDataFiles.class.getName()).log(Level.SEVERE, null, ex);
              }
          }
      }
      try {
            WriteToMSFiles(allData);
      }
      catch (Exception ex){
        Error("Ошибка отправки файла в таблицу MS_Files "+machine.get("Type").toString());  
      }
    return result;  
  }  
 /**
  * Записывает результаты измерения в таблицу MS_Files Данные предварительно сжимаются. 
  * @param Data Данные ArrayList of HashMap
  * @return true при нормальной записи. 
  */ 
private boolean WriteToMSFiles(ArrayList Data){
    boolean result=false;
    SaveIntoBase st = new SaveIntoBase("mySql","MS_Files");
    HashMap save= new HashMap();
    save.put("FileName", file.get("Name").toString());
    save.put("FileSize", file.get("Size").toString());
    save.put("FileType", file.get("Type").toString());
    save.put("File_MD5", file.get("MD5").toString());
    save.put("File_ID", file.get("ID").toString());
    save.put("FileName", file.get("Name").toString());
    save.put("M_Type", machine.get("Type").toString());
    save.put("Machine", machine.get("Name").toString());
    save.put("Data", FilesUtils.ToZip(Data));
        try {
            result=st.insert(save, null, "Data");
        } catch (SQLException ex) {
             Error("Ошибка отправки файла в таблицу MS_Files "+machine.get("Type").toString());
            Logger.getLogger(WriteDataFiles.class.getName()).log(Level.SEVERE, null, ex);
        }
    return result;
}  
  /**
   * Добавляет параметры файла данных в исходящую строку данных БД
   * @param temp строка данных БД
   */  
protected void addFilesData(HashMap temp){
    temp.put(FilesData.get("Name"), file.get("Name").toString());
    temp.put(FilesData.get("Size"), file.get("Size").toString());
    temp.put(FilesData.get("MD5"), file.get("MD5").toString());
    temp.put(FilesData.get("ID"), file.get("ID").toString());
    temp.put(FilesData.get("M_Type"), machine.get("Type").toString());
    temp.put(FilesData.get("Machine"), machine.get("Name").toString());
}    
    
/**
 * Получает список полей таблицы файла данных и их индексы
 * @param TableName Название таблицы фалов данных
 * @return Упорядоченный HashMap
 */
    protected HashMap getTableHeaders(String TableName){
       HashMap result= new HashMap();
        try {
            Files f = new Files();
            result= f.getTableHeaders(TableName, machine.get("Type").toString());
            
        } catch (Exception ex) {
            Error("Ошибка получения полей файла данных для установки типа "+machine.get("Type").toString()+" Таблица "+TableName);
            Logger.getLogger(WriteDataFiles.class.getName()).log(Level.SEVERE, null, ex);
            
        }
       return result; 
    }
    /**
     * Лог процесса
     * @param Mes 
     */
    protected void logMes(String Mes){
                HashMap log = new HashMap();
                log.put("LogType","Sync_LOG");
                log.put("ID", Program_ID);
                log.put("Type", machine.get("Type").toString());
                log.put("Message", Mes);
                log.put("IP", machine.get("IP").toString());
                log.put("Date", ServerDate.get());
                Loging log1 = new Loging();
                log1.Log(log);
    }
    /**
     * Сообщение об ошибке
     * @param Mes 
     */
    protected void Error(String Mes){
     LogError log = new LogError();
     log.ErrorLog(Mes);
     log.ErrorMail(Mes);
     servlets.portal.MonitorService.logEvent("WriteDataFiles", "ERROR", "write",
             servlets.portal.PortalUtil.truncate(Mes, 900), path + "\\" + Name, 0);
 } 
    
}
