/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Data.Parameters;

import java.text.DecimalFormat;

/**
 *Класс для работы с параметром частота резонатора
 * @author dima
 */
public class Freq {
    private double freq;
/**
 * Принимает параметр частоты в виде строки в ГЦ
 * @param Freq 
 */
    
    
 public Freq(String Freq){
     Freq=Freq.replace(",", ".");
     if (Freq!=null){
         try {
           freq= Double.parseDouble(Freq);  
         }
         catch (NumberFormatException e){
             freq=0;
         }
            
     } 
 }   
 /**
  * 
  * @param Freq Строка частота
  * @param Type приставка или единицы измерения
  */
  public Freq(String Freq, String Type){
      Freq=Freq.replace(",", ".");
     try {
        switch (Type){
         case "М":
          freq=Double.parseDouble(Freq)*1000000;
          break;
         case "К":
          freq=Double.parseDouble(Freq)*1000; 
          break;
         case "Гц":
            freq=Double.parseDouble(Freq); 
          break;  
        }  
     }  
     catch (NumberFormatException e){
             freq=0;
         }
    
 }  
  /**
   * ВЫдает значение частоты в заданных единицах с округлением до 10 знака
   * @param Type
   * @return 
   */
 public String getFreq(String Type){
     String result;
     DecimalFormat df = new DecimalFormat("#.##########");
     double f;
     switch (Type){
         case "М":
             f=freq/1000000;
             break;
         case "К":
             f=freq/1000;
             break;
         case "Гц":
             f=freq;
             break;
         default:
             f=freq;
     }
     result=df.format(f);   
     return result;
 }
    
}
