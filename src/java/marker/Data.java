/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker;

import Admin.DB.Read.GetElementByID;
import Admin.DB.Read.GetElementsArray;
import Admin.DB.Read.GetQuery;
import static MSK.RQ.MSK.getMsk;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import Data.Parameters.Freq;


/**
 *
 * @author dima
 */
public class Data {
    
    
 /**
  * Получает данные для маркировки резоантора в формате HashMap
  * Поля (наименование, ТУ, РКНомер, KorpusID, Корпус, Name, Form,
  * Size, isLogo, Scale, Type, Marker_Text_pos_ID, Laser1_Font, Laser2_Font,
  * radius, ScaleXY, StepXY,StepDateXY,Z_pos, Step_1, Type_1, freq, cap, climat,
  * spcnumber, korpus, Dop, Garmonica, DateForma_1, T_Power, T_freq, T_speed,
  * T_Power1, T_Freq1, T_Speed1
  * @param Nomenklatura
  * @return 
  */   
    public HashMap getResonatorData(String Nomenklatura){
        HashMap result= new HashMap();
        ArrayList temp= new ArrayList();
         GetElementsArray t = new GetElementsArray("MSSql","Номенклатура");
        HashMap usl = new HashMap();
        usl.put("наименование",Nomenklatura);
        try {
            temp=t.GetArray(usl, null, 0, 0);
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        HashMap nom =(HashMap)temp.get(0);
        
        GetQuery q =  new GetQuery("mySql",null);  
        ArrayList temp1=q.getData(SQL_Query.getResonatorMarkerData(), new ArrayList<>(Arrays.asList(nom.get("номенклатура").toString())));
        if (temp1!=null){
            if (!temp1.isEmpty()){
                result=(HashMap)temp1.get(0);
            }
        }
        
       result.putAll((HashMap)temp.get(0));
        return result;
    }
   /**
    * Проверяет наличие номенклатуры в списке на маркировку занков ВП и ОТК
    * @param spc
    * @return  True если маркировка там есть 
    */
   public boolean testNom (String spc){
        boolean result;
        GetElementByID k = new GetElementByID("mySql","marker_znak_VP");
        result=k.isNew(spc, "Name");
      return result;
                
    } 
    /**
     * Возвращает полные данные для маркировки резонатора
     * @param MSK в формате HashMap MSK/Nomenklatura/FirstN
     * @return 
     */
    
    public HashMap getData(HashMap MSK){
        HashMap result = new HashMap();
        HashMap Mskdata=getMsk(MSK.get("MSK").toString(), false);
        HashMap NomData=getResonatorData(MSK.get("Nomenklatura").toString());
        result.putAll(Mskdata);
        result.putAll(NomData); 
        GetElementByID t1 = new GetElementByID("MSSql","Заказы");  
        //Добавляем уровень приемки ОТК -1 ,2. ВП -3 ОСМ -5
        try {
            result.put("Приемка",t1.get(Mskdata.get("код Заказа").toString(),"Приемка","код Заказа"));
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
        return result;
    }
  /**
   * Формирует текст маркировки
   * @param MSK - МСК в формате HasgMap (MSK, "ХХХ") (Nomenklatura, "#######") (BeginN, "#######") 
   * @return 
   */  
   public List getText(HashMap MSK){
       List result = new ArrayList();
       HashMap Options= getData(MSK); 
       String row1 = null;
       int garmonica =Integer.valueOf(Options.get("Гармоника").toString());
       //Задаем номинальнкю частоту
       String Freqt=Options.get("частота").toString();
       Freq frq= new Freq(Freqt,"К");
      //Тип резонатора
       String RK_Type=GetMskCode.getTypeName(Options.get("РКНомер").toString());
       //Получаем нагрузочную емкость
       Double cp1=Double.valueOf(Options.get("НагрузочнаяЕмкость").toString());
       Double Cn1=Double.valueOf(Options.get("Емкость").toString());
       
//************************************************************************************************
//*********Тип резонатора*************************************************************************
        if (Options.get("isType").toString().equals("1")){
            row1=getNomSpecialText(MSK.get("Nomenklatura").toString());//Проверяем наличие специальной номенклатуры
            if (row1==null){ // если ее нет то формируем название стандартно
                row1=RK_Type;
            }
   
        }
        String row2=null;
    if (Options.get("freq").toString().equals("1")){ 
        
        if (garmonica>1){
            row2=frq.getFreq("М")+"М";   
        }
        else {
           row2=frq.getFreq("К")+"К";
        }
        if (Options.get("Dop").toString().equals(1)){
            row2=row2+"-"+getDop(Options.get("Дополнение").toString());
        }
        if (RK_Type.equals("ФП2Р1-731")){
            String tempSpektr;
            if (Options.get("текстМаркировки")!=null){
                tempSpektr=Options.get("текстМаркировки").toString();
            }
            else {
                tempSpektr=Options.get("примечания").toString();
            }
            row2=FreqKodFormat(tempSpektr);                      
        }
        if((Options.get("cap").toString().equals("1")) & (cp1>0 || Cn1>0)){
            row2=row2+"-П";
            }
        if(Options.get("Garmonica").toString().equals("1")){                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    
                row2=row2+"/"+garmonica;
            }
       if (Options.get("Всеклиматические")!=null){
            if(Options.get("climat").toString().equals("1") & Integer.parseInt(Options.get("Всеклиматические").toString())>1){
                row2=row2+"-В";
            } 
       }
       if (Options.get("Корпус").toString().equals("12")){
                row2="Г-"+row2;
            }
       if(Options.get("spcnumber").toString().equals("1")){
                if (Options.get("isType").toString().equals("1")){
                     if (Options.containsKey("НомерСпецификации")){
                        if (Options.get("НомерСпецификации")!=null){ 
                            if (!Options.get("НомерСпецификации").toString().equals("0")){
                                 row1=row1+"-"+Options.get("НомерСпецификации").toString();
                            }
                        }  
                       }
                 }
                else {
                  if (Options.containsKey("НомерСпецификации")){ 
                        if (Options.get("НомерСпецификации")!=null){ 
                         row2=Options.get("НомерСпецификации").toString()+"-"+row2;   
                        }
                      }                   
                  }
          
                }
    }
       //Проверяем порядковый номер строки для типа резонатора и добавляем строки в List
       if (row1!=null){
           int countN=getTextN(MSK.get("Nomenklatura").toString());
          if (row2!=null){ 
            if (countN==1){
                  result.add(row1); 
                 result.add(row2);
             }
             else {
                  result.add(row2); 
                 result.add(row1);
             }
          }else {
              result.add(""); 
              result.add(row1);
          }
       }
       else  {
          result.add(""); 
          result.add(row2); 
       }
        return result;
   } 
   /**
    * ВОзвращает 
    * @param msk
    * @return 
    */
    public static String getPriemka(String msk){
     String pr = null;
     GetElementByID t = new GetElementByID("MSSql","МСК");
      try {
          String f= t.get(msk,"код Заказа","мск");
        GetElementByID t1 = new GetElementByID("MSSql","Заказы");  
        pr=t1.get(f,"Приемка","код Заказа");
          
      } catch (SQLException ex) {
          
      }
     
     return pr;
 }
       
   /**
    * Получаем текс для маркировки номенклатуры со специфичиским текстом
    * Сначала проверяется маркировка по типу из таблицы Marker_Type_Text
    * Затем проверяется номенклатура из таблицы Marker_Nomanklatura_Special
    * @param Nom - название номенклатуры
    * @return Строка текста (Тип)
    */
   private String getNomSpecialText(String Nom){
       String result=null;
       
 
       GetElementsArray t = new GetElementsArray("mySql","Marker_Nomenklatura_Special"); //Получаем данные из таблицы Marker_Nomenklatura_Special
       
        try {
            ArrayList temp=t.GetArray(null, null, 0, 0);
            result=Utils.Table.getValueConString(Nom,"Text","Nomenklatura", temp);
            
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
       if (result==null){
            GetElementByID msqlt =  new GetElementByID("MSSql","Номенклатура");
             HashMap usl= new HashMap();
             usl.put("наименование", Nom);
       
           GetElementsArray t1 = new GetElementsArray("mySql","Marker_Type_Text");//Получаем данные из таблицы Marker_Type_Text
           try {
               String RType=msqlt.get(usl, "РКНомер");
               
               ArrayList temp1=t1.GetArray(null, null, 0, 0);
               result=Utils.Table.getValueConString(RType,"Text", "TypeCode", temp1);
           } catch (SQLException ex) {
               Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
           }
       }
       return result;
   }
 /**
  * Получает дополнение из таблицы НомРТДополнения по его коду
  * @param dop -  код дополнения
  * @return 
  */ 
 private String getDop(String dop){
     String result = null;
     GetElementByID t1 = new GetElementByID("MSSql","НомРТДополнения");
        try {
            result=t1.get(dop,"Дополнение", "Код");
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
    return result;
 } 
/**
 * Преобразует данные поля текстМаркировки для фильтра ФП2Р1-731
 * @param freqkod
 * @return 
 */
private String FreqKodFormat(String freqkod){
        String fkf = null;
        String temp;
        if (freqkod.substring(0, 1).equals("(")){
            temp=freqkod.substring(1);
            if (temp.substring(temp.length()-1, temp.length()).equals(")")){
                temp=temp.substring(0,temp.length()-1);
                  
                      
                      
                  }
            }
        else {
            temp=freqkod;
        }
        fkf=temp;
        for (int i=0; i<temp.length();i++){
                       if (temp.substring(i, i+1).equals(",")){
                           fkf=temp.substring(0, i)+"."+temp.substring(i+1);
                           break;
                       }
        }
        
        return fkf;
    } 
/**
 * Возвращает порядковый номер строки типа для маркировки
 * @param Nomenklatura - название номенктлатуры
 * @return  - порядковый номер строки int
 */
private int getTextN(String Nomenklatura){
    int result=1;
    GetElementsArray t = new GetElementsArray("mySql","Marker_Nomenklatura_Special"); //Получаем данные из таблицы Marker_Nomenklatura_Special
       
        try {
            ArrayList temp=t.GetArray(null, null, 0, 0);
            if (temp.size()>0){
                String rTemp=Utils.Table.getValueConString(Nomenklatura,"Nomenklatura", "TextN", temp);
                if (rTemp!=null){
                    result=Integer.parseInt(rTemp);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(Data.class.getName()).log(Level.SEVERE, null, ex);
        }
    return result;
}
}
