/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
/**
 *
 * @author dima
 */
public class Draw_Figure {

 /**
  * Переводит размер из мм в px
  * @param x
  * @param dpi - разрешение изображения точек на дюйм
  * @return 
  */   
  private static int Size_mm_To_px(double x, int dpi){
      
      return (int) Math.round(x / 25.4 * dpi);
  }  
 /**
  * Возвращает ширину и высоту строки текста
  * @param str - строка
  * @param gr - графический контекст
  * @return 
  */ 
  private static int[] getStrSize(String str, Graphics2D gr){
      int[] result = new int[2];
      result[0]=gr.getFontMetrics().stringWidth(str);
      result[1]=gr.getFontMetrics().getHeight();
      return result;
  }
  /**
   * Возвращает число строк в маркировке
   * @param temp - лист с текстом
   * @return -число строк
   */
  private static int getRowCount(List temp){
      int result=1;
      for (Object L:temp){
          HashMap t= (HashMap)L;
          int yy=Size_mm_To_px(Double.valueOf(t.get("Y").toString()),300);
          if (yy!=0){
              result++;
          }
      }
      return result;
  }
  
   public static BufferedImage Create(HashMap Data) {
      HashMap size=(HashMap)Data.get("Size"); // Получаем размеры
      int X = Size_mm_To_px(Double.valueOf(size.get("X").toString()),300);
      int Y = Size_mm_To_px(Double.valueOf(size.get("Y").toString()),300);
      int width = (int)Math.round(X*1.5);   
      int height = (int)Math.round(Y*1.5);
      HashMap Font_Draw = (HashMap)Data.get("Font");  //Получаем шрифт надписи
      String Font_Name=Font_Draw.get("Name").toString();
      int Font_Height=Size_mm_To_px(Double.valueOf(Font_Draw.get("Height").toString()),300);
      ArrayList text = (ArrayList)Data.get("Text"); // Получаем текст
      int Centr_X=(width - X) / 2;
      int Centr_Y=(height - Y) / 2;
   
      int rowCount=getRowCount(text);
      int otstupY=Math.round(Y/rowCount);
      // Создаем изображение
      BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
      Graphics2D g = image.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      // Заполняем фон белым цветом
      g.setColor(Color.WHITE);
      g.fillRect(0, 0, width, height);
      // Задаем цвет рамки
      g.setColor(Color.BLACK);
      if (Data.get("Form").equals("Круг")){
          //Рисуем круг
       g.drawOval(Centr_X, Centr_Y, X, Y);
      }
      else {
         // Рисуем квадрат
      g.drawRect(Centr_X, Centr_Y, X, Y); 
      }    
      // Задаем шрифт и цвет надписи
      Font font = new Font(Font_Name,Font.PLAIN,Font_Height);
      g.setFont(font);
      g.setColor(Color.BLACK);
      //Выводим на печать размеры корпуса
      int[] SizeText=getStrSize(size.get("X").toString()+" мм",g);      
      g.drawString(size.get("X").toString()+" мм",(width-SizeText[0])/2 , SizeText[1]);
      SizeText=getStrSize(size.get("Y").toString()+" мм",g);      
      g.drawString(size.get("Y").toString()+" мм",0 , (height - SizeText[1]) / 2); 
      int Current_X, Current_Y;
      HashMap strH=(HashMap)text.get(0);
      SizeText=getStrSize(strH.get("Text").toString(),g);
      //Current_Y=((height - SizeText[1]) / 2)-(Y/2-otstupY);
      Current_Y=((height - SizeText[1]) / 2)-otstupY/2;
      int X_Center=width/2;
//Выводим на печать текст      
      for (Object strO:text){
          strH=(HashMap)strO;
          int Index_ar=text.indexOf(strO);
          SizeText=getStrSize(strH.get("Text").toString(),g);
          String str=strH.get("Text").toString();
          Current_X=X_Center - SizeText[0] / 2;
          int xx=Size_mm_To_px(Double.valueOf(strH.get("X").toString()),300);
          X_Center=X_Center-xx;
          int yy=Size_mm_To_px(Double.valueOf(strH.get("Y").toString()),300);
          int textX = Current_X-xx;
          int textY = Current_Y-yy; 
          Current_X=textX;
          Current_Y=textY;
           g.drawString(str, textX, textY);
 //*********************************************************************************************************
 //***************Знак ОТК (ВП) **********************************************************************************
          if (Index_ar==rowCount-2){
               if (Data.containsKey("OTK")){
                  HashMap OTK = (HashMap)Data.get("OTK");
                 addFigure(g, 0, OTK, Current_X+SizeText[0]/2, Current_Y-SizeText[1]/2);
                }
               if (Data.containsKey("VP")){
                  HashMap VP = (HashMap)Data.get("VP");
                 addFigure(g, 1, VP, Current_X+SizeText[0]/2, Current_Y-SizeText[1]/2);
                }
               
          }
          
      }
     g.dispose();
      return image;
      
   }
   /**
    * Добавляет на холст фигуру 0- круг /1 - ромб
    * @param g - холст
    * @param Type - тип фигуры 
    * @param Size - размер фигуры
    * @param Curr_X - текущая координата
    * @param Curr_Y  -  текущая координата
    */
   private static void addFigure(Graphics2D g, int Type, HashMap Size, int Curr_X, int Curr_Y){
       int size=Size_mm_To_px(Double.valueOf(Size.get("Size").toString()),300);
       int x=Size_mm_To_px(Double.valueOf(Size.get("X").toString()),300);
       int y=Size_mm_To_px(Double.valueOf(Size.get("Y").toString()),300);
      size=(int)Math.round(size*1.5);
       y=Curr_Y-y-size/4;
       x=Curr_X+x-size/2;
       switch (Type){
               case 0:
                   g.setColor(Color.GREEN);
                    g.fillOval(x, y, size, size); 
                break;
               case 1:
                   int[] xPoints = { (int) x+size / 2, x+size, (int) x + size / 2, (int) x };
                   int[] yPoints = { (int) y,(int) y+ size / 2, (int) y+size, (int) y+size / 2 };
                   g.setColor(Color.RED);
                   g.fillPolygon(xPoints, yPoints, 4);
                   break;
       }
      g.setColor(Color.BLACK);             
      
       
   }
}
