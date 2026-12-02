/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package marker;

import Admin.DB.Read.GetElementByID;
import Admin.DB.Read.GetElementsArray;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 * Класс для формирования шрифта для скрипта маркировки
 * @author Dima
 */
public class FontString {
    private final int Machine;
    private final String FontID;
    private final HashMap FontData;
    
    public FontString(int Machine, String Font){
        FontID=Font;
        this.Machine=Machine;
        FontData = getFontoptions();
    }
  /**
   * Возвращает опции построяния шрифта для маркировки по его типу в базе.
   * @return 
   */  
  private HashMap getFontoptions(){
      HashMap result= new HashMap();
      GetElementsArray t = new GetElementsArray("mySql","Marker_Fonts");
        HashMap usl = new HashMap();
        usl.put("ID", FontID);
        try {
            ArrayList temp=t.GetArray(usl, null, 0, 0);
            if (temp.size()>0){
                result=(HashMap)temp.get(0); //Получаем данные шрифта
            }
            
        } catch (SQLException ex) {
            Logger.getLogger(FontString.class.getName()).log(Level.SEVERE, null, ex);
        }
      return result;
  }  
    /**
     * Возвращает массив строк содержащий скрипт шрифта для маркировки 
     * @return 
     */
    public List GetString(){
        ArrayList result= new ArrayList();
        StringBuilder row1 = new StringBuilder();
        if (FontData.get("Type").toString().equals("TTF")){ // если шрифт True Type
            if (Machine<=2){
                row1.append("TTFONT \"").append(FontData.get("Font_Name").toString()).append("\",");
                row1.append(FontData.get("Size").toString()).append(",").append(FontData.get("Quality").toString()).append(",");
                row1.append(FontData.get("Fill").toString()).append(",").append(FontData.get("Bold").toString()).append(",");
                row1.append(FontData.get("italic").toString());
                
            }
            if (Machine>2){
                double ss= Double.valueOf(FontData.get("Size").toString());
                DecimalFormat df = new DecimalFormat("#.#");
                String FontSize=df.format(ss*0.35278);
                row1.append("ttfont \"").append(FontData.get("Font_Name").toString()).append("\",").append(FontSize);
                row1.append(FontData.get("Fill").toString()).append(",").append(FontData.get("Quality").toString()).append(",");
                row1.append(FontData.get("Bold").toString()).append(",").append(FontData.get("italic").toString());
   
            }
           result.add(row1.toString());
        }
        else if(FontData.get("Type").toString().equals("Vector1") & Machine<=1){//Тп шрифта векторный Минимаркер
            row1.append("Font \"").append(FontData.get("Font_Name").toString()).append("\",").append(FontData.get("Size").toString());
            row1.append(",").append(FontData.get("Wide").toString()).append(",").append(FontData.get("Aspect").toString()).append(",0");
            result.add(row1.toString());

        }
        else if(FontData.get("Type").toString().equals("Vector2") & Machine>2){//тип шрифта векторный LLNCS
                    result.add("sa \""+FontData.get("Font_Name")+"\"");
                    result.add("size "+FontData.get("Size").toString());
                    result.add("extraspace "+FontData.get("Wide").toString());

                }
        
        
        return result;
    }
   /**
    * Возвращает значение строк счетчика для маркировки
    * @param N  Номер резонатора
    * @param ProductType - тип изделия 1 резонатор 2 фильтр
    * @return 
    */ 
    public List getCounter(String N, String ProductType){
        ArrayList result= new ArrayList();  
        if (Machine<=2){
            result.add("counter 1,"+N.substring(2) +",99999,1");
            result.add("textcounter 1,4,0,1,,,"+N.substring(0,2));
        }
        else {
            if (FontData.get("Type").toString().equals("TTF")){
                double ss= Double.valueOf(FontData.get("Size").toString());
                DecimalFormat df = new DecimalFormat("#.#");
                String FontSize=df.format(ss*0.35278);
                StringBuilder row = new StringBuilder("defcounter \"Counter 1\",type_string, 1, \"");
                row.append(FontData.get("Font_Name").toString()).append("\", ").append(FontSize).append(",");
                row.append(FontData.get("Fill").toString()).append(" , 3, 0, ").append(FontData.get("italic").toString());
                if (ProductType.equals(1)){     
                      row.append(", input_serial,\"%fn0y4.3n0n \", \"").append(N.substring(0,2)).append("|\",").append(N.substring(2)).append(",9999,1");
                }
                else if (ProductType.equals(2)){
                     row.append(", input_serial,\"%fn0y3.3n0n \", \"|\",").append(N).append(",999,1"); 
                }  
               result.add(row.toString());
            }
            else {
                StringBuilder row = new StringBuilder("defcounter \"Counter 1\",type_string, 0, \"");
                double g= Double.valueOf(FontData.get("Wide").toString())*100;
                String extr=Double.toString(g);
                row.append(FontData.get("Font_Name").toString()).append("\", ").append(FontData.get("Size").toString()).append(", 1, 3, 0, ");
                if (ProductType.equals(1)){ 
                    row.append(extr).append(", input_serial,\"%fn0y4.3n0n \", \"").append(N.substring(0,2)).append("|\",");
                    row.append(N.substring(2)).append(",9999,1");
                    
                }
                else if (ProductType.equals(2)){
                   row.append(extr).append(", input_serial,\"%fn0y3.3n0n \", \"|\",").append(N).append(",999,1");
                 
                }
    
            }
        }
        return result;
    }
    /**
     * Возвращет название и высоту шрифта маркировки для TrueType если используется векторный шрифт 
     * возвращет Times New Roman соответсвующей высоты
     * @return HashMap (Name, Height)
     */
    public HashMap getFont(){
        HashMap result= new HashMap();
        if (FontData.get("Type").equals("TTF")){
             result.put("Name", FontData.get("Font_Name").toString());
            }
        else {
            
            result.put("Name", "Times New Roman");       
        } 
        result.put("Height", FontData.get("Size").toString()); 
        return result;
    }
    public static Vector GetFontString(int Machine, String Font){
        Vector FontString = new Vector();
        GetElementByID t = new GetElementByID("mySql","Marker_Fonts");
        Vector Fields= new Vector();
        Fields.add("Font_Name");
        Fields.add("Type");
        Fields.add("Size");
        Fields.add("Fill");
        Fields.add("Quality");
        Fields.add("Bold");
        Fields.add("italic");
        Fields.add("Wide");
        Fields.add("Aspect");
        try {
            HashMap v=t.getRowHash(Font,"ID", Fields);
            
            if (v.get("Type").toString().equals("TTF")){
                String f = null;
                if (Machine==1){
                    f="TTFONT \""+v.get("Font_Name")+"\","+v.get("Size").toString()+",2,"+v.get("Fill").toString()+","+
                            v.get("Bold").toString()+","+v.get("italic").toString();
                    
                }
                if (Machine==2){
                    double ss= Double.valueOf(v.get("Size").toString());
                    ss=(ss/0.231)*10;
                    int i=(int) Math.round(ss);
                    String sx=Double.toString(i/10);
                    
                    f="ttfont \""+v.get("Font_Name")+"\","+sx+","+v.get("Fill").toString()+",1,"+
                            v.get("Bold").toString()+","+v.get("italic").toString();
                }
                FontString.add(f);
            }
            else if(v.get("Type").toString().equals("Vector1")){
                 String f;
                if (Machine==1){
                    f="Font \""+v.get("Font_Name")+"\","+v.get("Size").toString()+","+v.get("Wide").toString()+","+
                            v.get("Aspect").toString()+",0";
                    FontString.add(f);
                    
                }
            }
            else if(v.get("Type").toString().equals("Vector2")){
                   String f;
                if (Machine==2){
                    f="sa \""+v.get("Font_Name")+"\"";
                    FontString.add(f);
                    f="size "+v.get("Size").toString();
                    FontString.add(f);
                    f="extraspace "+v.get("Wide").toString();
                    FontString.add(f);
                    
                }
            }
            
        } catch (SQLException ex) {
            Logger.getLogger(FontString.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return FontString;
    }
    /**
     * Возвращает тип шрифта для маркировка True Type, Vector1, Vector 2
     * @param Font - ID шрифта.
     * @return 
     */
    public static String GetFontType(String Font){
        String FontType = null;
        GetElementByID t = new GetElementByID("mySql","Marker_Fonts");
        try {
            FontType=t.get(Font,"Type" , "ID");
        } catch (SQLException ex) {
            Logger.getLogger(FontString.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return FontType;
    }
    
    
    public static String GetCounterString(String Font,String N,int TType){
        String counter = null;
        GetElementByID t = new GetElementByID("mySql","Marker_Fonts");
        Vector Fields= new Vector();
        Fields.add("Font_Name");
        Fields.add("Type");
        Fields.add("Size");
        Fields.add("Fill");
        Fields.add("Quality");
        Fields.add("Bold");
        Fields.add("italic");
        Fields.add("Wide");
        Fields.add("Aspect");
        
        try {
            HashMap v=t.getRowHash(Font,"ID", Fields);
            double g= Double.valueOf(v.get("Wide").toString())*100;
            String extr=Double.toString(g);
            if (v.get("Type").toString().equals("TTF") & TType==1){
                double ss= Double.valueOf(v.get("Size").toString());
                    ss=(ss/0.231)*10;
                    int i=(int) Math.round(ss);
                    String sx=Double.toString(i/10);
                counter="defcounter \"Counter 1\",type_string, 1, \""+v.get("Font_Name").toString()+"\", "+sx+","+
                        v.get("Fill").toString()+" , 3, 0, "+
               v.get("italic").toString() +", input_serial,\"%fn0y4.3n0n \", \""+N.substring(0,2)+"|\","+ N.substring(2)+",9999,1"; 
            }
            else if (!v.get("Type").toString().equals("TTF") & TType==1){
                counter="defcounter \"Counter 1\",type_string, 0, \""+v.get("Font_Name").toString()+"\", "+v.get("Size").toString()+", 1, 3, 0, "+
               extr +", input_serial,\"%fn0y4.3n0n \", \""+N.substring(0,2)+"|\","+ N.substring(2)+",9999,1";
            }
             else if (!v.get("Type").toString().equals("TTF") & TType==2){
                counter="defcounter \"Counter 1\",type_string, 0, \""+v.get("Font_Name").toString()+"\", "+v.get("Size").toString()+", 1, 3, 0, "+
               extr +", input_serial,\"%fn0y3.3n0n \", \"|\","+ N+",999,1";
            }
             else if (v.get("Type").toString().equals("TTF") & TType==2){
                double ss= Double.valueOf(v.get("Size").toString());
                    ss=(ss/0.231)*10;
                    int i=(int) Math.round(ss);
                    String sx=Double.toString(i/10);
                counter="defcounter \"Counter 1\",type_string, 1, \""+v.get("Font_Name").toString()+"\", "+sx+","+
                        v.get("Fill").toString()+" , 3, 0, "+
               v.get("italic").toString() +", input_serial,\"%fn0y3.3n0n \", \"|\","+ N+",999,1"; 
            }
            
        } catch (SQLException ex) {
            Logger.getLogger(FontString.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return counter;
    }
}
