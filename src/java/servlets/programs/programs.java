/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.programs;

import Admin.DB.Read.*;
import Admin.DB.Write.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.LogError;
import Utils.ServerDate;
import Utils.Utility;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author dima
 */
public class programs {
    
    public programs(){
     String sdf ="0";    
    }
    
    public  String getProgramID(HashMap data){
        String IP = data.get("IP").toString();
        String Type=data.get("Type").toString();
        String Serial =null;
        if (data.containsKey("Serial")){
            Serial= data.get("Serial").toString();
        }
        String ID = "";
        GetElementByID t = new GetElementByID("mySql","Program_Options_ID");
        GetElementByID t1= new GetElementByID("mySql","programs_type");
        
        try {
            String PR_Typ_Str=t1.get(Type,"ID", "Name");
            HashMap temp= new HashMap();
            temp.put("IP", data.get("IP").toString());
            temp.put("Type", PR_Typ_Str);
            if (Serial!=null){
                temp.put("Serial", Serial);
            }
            ID=t.get(temp,"ID");
            
            if (ID==null){
            String mes="Запуск не зарегистрированной программы IP"+IP+"Программа "+Type;
            Error(mes);    
            }
        } catch (SQLException ex) {
          String mes="Запуск не зарегистрированной программы IP"+IP+"Программа "+Type;
          Error(mes);
        }
        
        return ID;
    }
    public String getProgramType(String ID){
        GetElementByID t = new GetElementByID("mySql","Program_Options_ID");
        String result="";
        try {
            result=t.get(ID,"Type", "ID");
        } catch (SQLException ex) {
         String mes="Ошибка получения типа программы ID "+ID;
            Error(mes);      
        }
        return result;
    }
    public String getProgramTypeID(String Name){
        GetElementByID t = new GetElementByID("mySql","programs_type");
        String result="";
        try {
            result=t.get(Name,"ID", "Name");
        } catch (SQLException ex) {
         String mes="Ошибка получения типа программы типа "+Name;
            Error(mes);      
        }
        return result;
    }
    public  String getMachineType(String ID){
        String result = null;
        GetElementByID t = new GetElementByID("mySql","Program_Options_ID");
        try {     
            result=t.get(ID,"Machine_Type", "ID");
        } catch (SQLException ex) {
           String mes="Не удается получить тип установки для программы ID "+ID;
          Error(mes); 
        }
        
        return result;
    }
    public  HashMap getMachine(String ProgramID) throws SQLException{
       HashMap res = new HashMap();
       String Type =getMachineType(ProgramID);
       GetElementByID t1= new GetElementByID("mySql","machines");
       String Mtype=t1.get(Type, "M_Type", "ID");
       String Mtype_N=t1.get(Type, "Type", "ID");
       res.put("Type", Mtype);
       res.put("Type_Name", Mtype_N);
       GetElementByID t = new GetElementByID("mySql","Program_Options_ID");
       String Serial=t.get(ProgramID, "Serial", "ID");
       res.put("Serial", Serial);
       String IP=t.get(ProgramID, "IP", "ID");
       res.put("IP", IP);
       String Name_1=t1.get(Type, "IP", "ID");
       res.put("Name", Name_1);
       res.put("M_ID",Type);
       return res;
   }
    /**
     * Производит регистрацию новой программы в случае появления новой системы или смены IP адреса
     * @param data
     * @return 
     */
    public  String regProgram(HashMap data){
        String ID="";
        String Serial =data.get("Serial").toString();
        String IP=data.get("IP").toString();
        String PR_Type=data.get("Type").toString();
        
         String mes1="Начало регистрации программы IP"+IP+"Программа "+PR_Type+"Серийный номер установки "+Serial;
            Error(mes1);  
        GetElementByID t = new GetElementByID("mySql","machines");
        GetElementByID t1= new GetElementByID("mySql","programs_type");
        if (!Serial.equals("000")){
        try {
            String Type=t.get(Serial, "ID", "Serial_N");
            if (Type==null){
               String mes="Не найден серийный номер установки №"+Serial+" IP "+IP+"Программа "+PR_Type;
               Error(mes);
                
            }
            else {
                String PR_Typ_Str=t1.get(PR_Type,"ID", "Name");
                SaveIntoBase s = new SaveIntoBase("mySql","Program_Options_ID");
                HashMap sav= new HashMap();
                sav.put("Type", PR_Typ_Str);
                sav.put("IP", IP);
                sav.put("Serial", Serial);
                sav.put("Machine_Type", Type);
                GetElementByID tt = new GetElementByID("mySql","machines");
                String M_Type=tt.get(Serial,"M_Type", "Serial_N");
                boolean good=s.insert(sav);
                if (!good){
                String mes="Не удалось зарегистрировать программу №"+Serial+" IP "+IP+"Программа "+PR_Type;
               Error(mes); 
                }
                else {
                  HashMap d= new HashMap();
                  d.put("IP", IP);
                  d.put("Type",PR_Type);
                  d.put("Serial",Serial);
                  ID=getProgramID(d);  
                  HashMap create = new HashMap();
                  create.put("MType", M_Type);
                  create.put("PRType", PR_Typ_Str);
                  create.put("ID", ID);
                  createProgramOptions(create);
                  updateServerDir(data);
                  setStatus(ID,PR_Typ_Str,IP);
                  String mes2="Завершена регистрации программы IP"+IP+"Программа "+PR_Type+"Серийный номер установки "+Serial+"ID программы "+ID;
                 Error(mes2);  
                }
            } 
        } catch (SQLException ex) {
            String mes="Не найден серийный номер установки №"+Serial+" IP "+IP+"Программа "+PR_Type;
                Error(mes);
        }
        }
        else {
            SaveIntoBase s = new SaveIntoBase("mySql","Program_Options_ID");
            HashMap sav= new HashMap();
                sav.put("Type", getProgramTypeID(PR_Type));
                sav.put("IP", IP);
                sav.put("Serial", Serial);
                sav.put("Machine_Type", 0);
                boolean good = false;
            try {
                good = s.insert(sav);
            } catch (SQLException ex) {
                Logger.getLogger(programs.class.getName()).log(Level.SEVERE, null, ex);
            }
                if (!good){
                String mes="Не удалось зарегистрировать программу №"+Serial+" IP "+IP+"Программа "+PR_Type;
               Error(mes); 
                }
                else {
                  setStatus(ID,getProgramTypeID(PR_Type),IP);  
                  String mes2="Завершена регистрации программы IP"+IP+"Программа "+PR_Type+"Серийный номер установки "+Serial+"ID программы "+ID;
                }
        }
        return ID;
    }
    
    /**
     * Производит регистрацию новой программы в случае появления новой системы или смены IP адреса для программы пользователя
     * @param data
     * @return 
     */
    public  String regUserProgram(HashMap data){
        String ID="";
        try {
            String IP=data.get("IP").toString();
            String PR_Type=data.get("Type").toString();
            
            String mes1="Начало регистрации программы IP"+IP+"Программа "+PR_Type;
            Error(mes1);
            GetElementByID t1= new GetElementByID("mySql","programs_type");
            String PR_Typ_Str=t1.get(PR_Type,"ID", "Name");
            SaveIntoBase s = new SaveIntoBase("mySql","Program_Options_ID");
            HashMap sav= new HashMap();
            sav.put("Type", PR_Typ_Str);
            sav.put("IP", IP);
            sav.put("Serial", "User");
            boolean good=s.insert(sav);
            if (!good){
                String mes="Не удалось зарегистрировать программу №"+" IP "+IP+"Программа "+PR_Type;
                Error(mes);
            }
            else {
                HashMap d= new HashMap();
                d.put("IP", IP);
                d.put("Type",PR_Type);
                d.put("Serial","User");
                ID=getProgramID(d);
                HashMap create = new HashMap();
                create.put("PRType", PR_Typ_Str);
                create.put("ID", ID);
                setStatus(ID,PR_Typ_Str,IP);
                String mes2="Завершена регистрации программы IP"+IP+"Программа "+PR_Type+"ID программы "+ID;
                Error(mes2);
            }
            
            
        } catch (SQLException ex) {
            Logger.getLogger(programs.class.getName()).log(Level.SEVERE, null, ex);
        }
        return ID;
    }
    /**
     * Устанавливает значение IP адреса на установке в таблице machines
     * @param Machine_ID
     * @param IP 
     */
   public void setMachine_User_IP(String Machine_ID, String IP){
       HashMap usl = new HashMap();
       usl.put("ID", Machine_ID);
       
       HashMap data = new HashMap();
       data.put("IP_Real", IP);
       
       SaveIntoBase my = new SaveIntoBase("mySql","machines");
        try {
            my.update(usl, data);
        } catch (SQLException ex) {
            Logger.getLogger(programs.class.getName()).log(Level.SEVERE, null, ex);
        }
   }
   /**
    * Заменяет директорию файлов на сервере на ту которая назначена именно этой машине
    * @param data 
    */
   private void updateServerDir(HashMap data){
       GetElementsArray t = new GetElementsArray("mySql","program_options_id");
       HashMap pr_options =  new HashMap();
       HashMap usl_f = new HashMap(data);
       usl_f.remove("Type");
        try {
            ArrayList temp_res = t.GetArray(usl_f, null, 0, 0);
            if (temp_res.size() > 0){
                pr_options = (HashMap)temp_res.get(0);// Получаем ID установки и ID программы
            }
            GetElementByID my =  new GetElementByID("mySql","machines");
            HashMap new_usl = new HashMap();
            new_usl.put("ID", pr_options.get("Machine_Type").toString());
           String WorkServerDir = my.get(new_usl, "Dir"); // Получаем требуемую директорию
           //Обновляем таблицу опций программы
           SaveIntoBase my_s = new SaveIntoBase("mySql","program_options_service");
           HashMap usl = new HashMap();
           usl.put("ID", pr_options.get("ID").toString());
           usl.put("Parametr", "3");
           HashMap new_dir = new HashMap();
           new_dir.put("Value", WorkServerDir);
           my_s.update(usl, new_dir);
           
        } catch (SQLException ex) {
            Logger.getLogger(programs.class.getName()).log(Level.SEVERE, null, ex);
        }
       
       

               
   }
   
     /**
    * обервляем опции программы с ИД равным ID
     * @param ID - Ид программы 
     * @param data - настроки локальной программы
     * @return 
    */
   public boolean updateProgramOptions(String ID, ArrayList data){
          boolean result=false;
        try {
              GetElementsArray par_read = new GetElementsArray("mySql","program_options_parameters"); //Получаем возможный список параметров
              ArrayList par_t = par_read.GetArray(null, null, 0, 0);
              HashMap par_h =Utility.ArrayList_To_HashMap(par_t, "Name");
              Iterator it1 = data.iterator();
              while (it1.hasNext()){ //По всем строкам списка проверяем наличие параметра в разрешенном списке 
                  HashMap temp = (HashMap)it1.next();
                  if (par_h.containsKey(temp.get("Parametr").toString())){
                      GetElementsArray ser_read = new GetElementsArray("mySql","program_options_service");
                      HashMap usl = new HashMap();
                      usl.put("ID", ID);
                      HashMap parametr_row =(HashMap)par_h.get(temp.get("Parametr").toString());
                      usl.put("Parametr", parametr_row.get("ID").toString());
                      ArrayList rex = ser_read.GetArray(usl, null, 0, 0);
                      SaveIntoBase my_s = new SaveIntoBase("mySql","program_options_service");
                      if (rex.size()>0){ //Если параметр есть в БД обновляем
                          temp.remove("Parametr");
                          my_s.update(usl, temp);
                      }
                      else { //Иначе добавляем заново
                          temp.put("ID", ID);
                          my_s.insert(temp);
                      }
                  }
                  
              }
              result = true;
           
        } catch (SQLException ex) {
            Logger.getLogger(programs.class.getName()).log(Level.SEVERE, null, ex);
        }
       
       

      return result;         
   }
  /**
   * Создает новые опции для программы синхронизации из шаблона
   * @param data
   * @return 
   */  
 public boolean createProgramOptions(HashMap data){
     boolean f= false;
     
     String ID=data.get("ID").toString();
     String M_Type = "";
        try {
            HashMap machine =getMachine(ID);
            M_Type=machine.get("Type").toString();
        } catch (SQLException ex) {
            
        }
     String pr_Type=data.get("PRType").toString();
     GetElementsArray t = new GetElementsArray("mySql","Program_Options_Type");
     HashMap usl = new HashMap();
     usl.put("Type", pr_Type);
     usl.put("ID", M_Type);
        try {
            ArrayList res = t.GetArray(usl, null, 0, 0);
         for (Iterator it = res.iterator(); it.hasNext();) {
             HashMap re = (HashMap)it.next();
             HashMap new_str= new HashMap();
             new_str.put("ID", ID);
             new_str.put("Parametr", re.get("Parametr").toString());
             new_str.put("Value", re.get("Value").toString());
             SaveIntoBase s= new SaveIntoBase("mySql","Program_Options_Service");
             boolean good=s.insert(new_str);
             if (!good){
                String mes="Ошибка записи опций программы ID"+ID+"Программа "+pr_Type+" вызвано programs/createProgramOptions";
                Error(mes); 
             }
            
         }
           String mes="Созданы настройки опций программы ID"+ID+"Программа "+pr_Type+"";
                Error(mes);      
             
            
        } catch (SQLException ex) {
          String mes="Ошибка создания опций программы ID"+ID+"Программа "+pr_Type+" вызвано programs/createProgramOptions";
                Error(mes);
        }
     
     
     return f;
 }   
 /**
  * Установка статуса активности прогграммы в таблице program_status
  * @param ID
  * @param Type
  * @param IP
  * @return 
  */
 public  boolean setStatus(String ID,String Type,String IP){
     boolean f=false;
     HashMap data = new HashMap();
     
     if (Type.equals("User"))
     {
        data.put("Type", "0"); 
        data.put("Status","OPEN");
     }else {
        data.put("Type", Type);
        data.put("Status","ONLINE");
     }  
     data.put("Program_ID", ID);
     data.put("Date", ServerDate.get());
     data.put("IP", IP);
     GetElementByID t1 = new GetElementByID("mySql","Program_Status");
     SaveIntoBase t= new SaveIntoBase("mySql","Program_Status");
     if (ID!=null & Type!=null & IP!=null){
     
        try {
            if (t1.get(ID,"Status", "Program_ID")!=null){
              HashMap usl = new HashMap();
              usl.put("Program_ID", ID);
                t.update(usl, data);
                
            }  
            else {
                 t.insert(data);
            }
            f=true;
            setMachine_User_IP(Type, IP);
        } 
        catch (SQLException ex) {
          String mes="Ошибка обновления статуса программы ID"+ID+"Программа "+Type+"IP  "+IP+" вызвано programs/setStatus";
                Error(mes);  
     f=false;
        } 
     }  
     else {
         if (IP==null){
             IP ="Error";
         }
       String mes="Ошибка обновления статуса программы ID"+ID+"Программа "+Type+"IP  "+ IP;  
       Error(mes);
     }
     return f;
 }
 /**
  * Обновляет статус программы в БД
  * @param ID
  * @return 
  */
 public boolean setStatus(String ID){
     String Type = null;
     String Serial;
     GetElementsArray read = new GetElementsArray("mySql","Program_Options_ID");
     String IP = null;
        try {
            HashMap usl  = new HashMap();
            usl.put("ID", ID);
            ArrayList temp = read.GetArray(usl, null, 0, 0);
            HashMap temp_hash = (HashMap)temp.get(0);
            if (!temp_hash.isEmpty())
            {
                IP = temp_hash.get("IP").toString();
                if (temp_hash.containsKey("Serail")) {
                    if (temp_hash.get("Serail")!=null){
                        Serial = temp_hash.get("Serail").toString();
                    }
                    else {
                        Serial = "-------";
                    }
                }
                else {
                    Serial = "-----";
                }
                
                if (temp_hash.get("Type")!=null)
                {
                    Type = temp_hash.get("Type").toString();   
                    
                }else {
                    Type = Serial;
                }
             if (Serial.equals("User"))
             {
                 Type = Serial;
             }
            }
            return setStatus(ID,Type,IP);
        } catch (SQLException ex) {
            String mes="Ошибка обновления статуса программы ID"+ID+"Программа "+Type+" вызвано programs/setStatus";
               Error(mes);
           return false; 
        }
     
 }
 public HashMap LoadProgramOptions(String ID){
     HashMap data = new HashMap();
     GetElementsArray t = new GetElementsArray("mySql","Program_Options_Service");
     HashMap usl= new HashMap();
     usl.put("ID", ID);
     List Fields = new ArrayList();
     Fields.add("Parametr");
     Fields.add("Value");
        try {
            ArrayList temp = t.GetArray(usl, Fields, 0, 0);
         for (Iterator it = temp.iterator(); it.hasNext();) {
             HashMap temp1 = (HashMap)it.next();
             GetElementByID t1= new GetElementByID("mySql","Program_Options_Parameters");
             String ParName =t1.get(temp1.get("Parametr").toString(),"Name", "ID");
             data.put(ParName, temp1.get("Value").toString());
         }
        } catch (SQLException ex) {
            String mes="Ошибка загрузки опций программы ID "+ID;
            Error(mes);
        }
     return data;
 }
 private void Error(String Mes){
     LogError er  = new LogError();
     er.ErrorLog(Mes);
     er.ErrorMail(Mes);
 }
    
}
