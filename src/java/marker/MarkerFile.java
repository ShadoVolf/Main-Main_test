/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker;

import Utils.SplitString;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 *
 * @author dima
 */
public class MarkerFile {
    private final String[] move=new String[]{"StepXY","StepDateXY","Step1XY"};
    private final HashMap DrawData;
 
  public MarkerFile(){
    DrawData= new HashMap();   
   } 
   /**
    * Возвращет MAP для рисования картинки
    * @return 
    */
  public HashMap getDrawMap(){
      return DrawData;
  }
   /**
    * Возвращает скрипт маркировки
    * @param MSK
    * @param type
    * @return 
    */
   public  List get(HashMap MSK, String type){
       ArrayList result= new <String>ArrayList();
       if (type.equals("1")){
           result=(ArrayList) getResonator(MSK);
       }
       return result;
   } 
   /**
    * Преобразовывает строку разделенную , в координаты X/Y в формате HashMap
    * @param str 
    * @return 
    */
   private HashMap getXYfromStr(String str){
       ArrayList temp= SplitString.StrToArray(str, ",");
       HashMap result= new HashMap();
       result.put("X", temp.get(0).toString());
       result.put("Y", temp.get(1).toString());
       return result;
   }
   /**
    * Формирует скрипт маркировки для резонатора
    * @param MSK
    * @return 
    */
   public  List getResonator(HashMap MSK){
       ArrayList result= new <String>ArrayList();
       Data mData= new Data();
      
       //Получаем данные для маркировки
       HashMap Options = mData.getData(MSK);
        //Выводим корпус
       DrawData.put("Size",getXYfromStr(Options.get("Size").toString()));
       DrawData.put("Form", Options.get("Form").toString());
      // Выводим в скрипт режим маркировки         
       if (MSK.get("Laser").toString().equals("1")){
           result.add("Scale "+Options.get("ScaleXY"));
           result.add("Power "+Options.get("T_power").toString());
       }
       else {
         result.add("Power "+Options.get("T_Power_2").toString());  
       }
      result.add("Freq "+ Options.get("T_freq").toString());
      result.add("Speed "+ Options.get("T_speed").toString());
      // Добавляем шрифт
      FontString Font= new FontString(Integer.parseInt(MSK.get("Laser").toString()),Options.get("Laser1_Font").toString());
      ArrayList FontStr=(ArrayList) Font.GetString();
      result.addAll(FontStr);
      DrawData.put("Font", Font.getFont());
     //Получаем текст маркировки 
      ArrayList MarkerText=(ArrayList) mData.getText(MSK);
      //Добавляем дату
      MarkerText.add(Admin.Servers.ServerDate.get(Options.get("DateFormat_1").toString()));
     //Выводим текст в скрипт
     ArrayList drawText= new ArrayList();
     int k=0;
      for (int i=0; i<MarkerText.size();i++){
        if(!MarkerText.get(i).toString().isEmpty()){  
            HashMap temp = new HashMap();
            temp.put("Text", MarkerText.get(i).toString());
            if (k>0){
                temp.putAll(getXYfromStr(Options.get(move[k-1]).toString()));
            }
            else {
               temp.putAll(getXYfromStr("0,0")); 
            }
            drawText.add(temp);
            result.add("TEXT \""+MarkerText.get(i).toString()+"\"");
            result.add("VPR "+Options.get(move[k]).toString());
            k++;
        } 
      }
      
     String lastStr= result.get(result.size()-1).toString();
     result.remove(result.size()-1);
    // Проверяем наличие номенклатуры в списке  
    boolean VP_NOM=mData.testNom(MSK.get("Nomenklatura").toString());
    boolean smd = false;
       if (Options.get("ПМИ").toString().equals("2") & !Options.get("Участок").toString().equals("4")){  //Проверяем если номенклатура является ПМИ участка РК
           smd=true;
       }
 //*Добавляем маркировку знаков ОТК и ВП   
 
 //Добаляем маркировку ОТК РК386/РК379
 if (Options.get("РКНомер").toString().equals("18") || Options.get("РКНомер").toString().equals("19") || Options.get("РКНомер").toString().equals("50")){
        if(Options.get("OTK")!=null & Options.get("OTK_Size")!=null){
            HashMap OTK = new HashMap();
            result.addAll(getOTK(Options.get("OTK_Size").toString(),Options.get("OTK").toString(), OTK));
            DrawData.put("OTK", OTK);
    }        
 }
 //Добавляем знаки ВП на ПМИ и допонения по таблице
    if (Options.get("ПМИ").toString().equals("1") || VP_NOM==true||smd==true){
            if (Options.containsKey("Приемка") & Options.get("Приемка")!=null){
                if (Double.valueOf(Options.get("Приемка").toString())>=3){
                    if(Options.get("VP")!=null & Options.get("VP_Size")!=null){
                         HashMap VP = new HashMap();
                         result.addAll(getVP(Options.get("VP_Size").toString(),Options.get("VP").toString(), VP));
                         DrawData.put("VP", VP);
                    }  
                }
            }
        
        
    } 
     //Выводим счетчик номеров
     result.add(lastStr);
      ArrayList CounterStr=(ArrayList)Font.getCounter(MSK.get("BeginN").toString(), "1");
      HashMap temp = new HashMap();
      temp.put("Text", MSK.get("BeginN").toString());
      temp.putAll(getXYfromStr(Options.get(move[k-1]).toString()));
      drawText.add(temp);
      DrawData.put("Text", drawText);
      result.addAll(CounterStr);
       return result;
   }
  /**
   * Формирует скрипт для добавления знака ОТК заданного размера
   * @param circle_size размер мм
   * @param circle_pos положение
   * @return 
   */ 
   private List getOTK(String circle_size, String circle_pos, HashMap OTK){
      List result= new <String>ArrayList();
       result.add("vpr "+circle_pos);
       result.add("circle "+ circle_size+","+circle_size+",64");
       result.add(invertPos(circle_pos));
       OTK.put("Size", circle_size);
       OTK.putAll(getXYfromStr(circle_pos));
       return result;
   }
   /**
    * Метод возвращет обратные координаты для скрипта маркировки
    * @param pos координаты 
    * @return 
    */
   private String invertPos(String pos){
     String result;
       ArrayList temp=SplitString.StrToArray(pos, ",");
       StringBuilder f= new StringBuilder("vpr ");
       double t=Double.parseDouble(temp.get(0).toString());
       f.append(String.valueOf(t*(-1))).append(",");
       t=Double.parseDouble(temp.get(1).toString());
       f.append(String.valueOf(t*(-1))); 
       result=f.toString();
       return result;
   }
   /**
    * Формирует скрипт для добавления знака VP заданного размера
    * @param box_size размер мм
    * @param box_pos  положение
    * @return 
    */
   private List getVP(String box_size, String box_pos, HashMap VP){
      List result= new <String>ArrayList();
       result.add("vpr "+box_pos);
       result.add("rotate 45");
       result.add("box "+box_size+","+box_size);
       result.add("rotate 0");
       result.add(invertPos(box_pos));
       VP.put("Size", box_size);
       VP.putAll(getXYfromStr(box_pos));
       return result;
   }
  /**
   * Формирует скрипт маркировки для фильтра
   * @param MSK
   * @return 
   */
   public List getFiltr(HashMap MSK){
       ArrayList result= new <String>ArrayList();
       
       return result;
   }
}
