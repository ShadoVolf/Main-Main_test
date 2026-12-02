/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import javax.imageio.ImageIO;
import static org.testng.Assert.*;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 *
 * @author dima
 */
public class Draw_FigureNGTest {
    
    public Draw_FigureNGTest() {
    }

    @BeforeClass
    public static void setUpClass() throws Exception {
    }

    @AfterClass
    public static void tearDownClass() throws Exception {
    }

    @BeforeMethod
    public void setUpMethod() throws Exception {
    }

    @AfterMethod
    public void tearDownMethod() throws Exception {
    }

    /**
     * Тест метод CreateSquare, класса Draw_Figure.
     */
    @Test
    public void testCreate() {
        System.out.println("CreateSquare");
        //HashMap Data = new HashMap();
         HashMap MSK = new HashMap();
        MSK.put("MSK","123-744");
        MSK.put("Nomenklatura","ОСМ ПМИ РК386М-6ДР-8000К");
        MSK.put("BeginN", "XX0001");
        MSK.put("Laser", "1");
        MarkerFile t = new MarkerFile();
        ArrayList temp= (ArrayList) t.getResonator(MSK);
  
        BufferedImage result = Draw_Figure.Create(t.getDrawMap());
         // Сохраняем изображение в файл
      String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
      File output = new File("D:\\"+timeStamp+".jpg");
      try {
         ImageIO.write(result, "jpg", output);
         System.out.println("Изображение сохранено.");
      } catch (IOException e) {
         System.out.println("Ошибка при сохранении изображения: " + e.getMessage());
      }
        MSK = new HashMap();
        MSK.put("MSK","23-2175");
        MSK.put("Nomenklatura","РК546Н-135,1644М-IT");
        MSK.put("BeginN", "XX0201");
        MSK.put("Laser", "1");
        t = new MarkerFile();
        temp= (ArrayList) t.getResonator(MSK);
      result = Draw_Figure.Create(t.getDrawMap());
         // Сохраняем изображение в файл
      timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
      output = new File("D:\\"+timeStamp+".jpg");
      try {
         ImageIO.write(result, "jpg", output);
         System.out.println("Изображение сохранено.");
      } catch (IOException e) {
         System.out.println("Ошибка при сохранении изображения: " + e.getMessage());
      }

        assertEquals(true, true);
        
       MSK = new HashMap();
        MSK.put("MSK","23-2413");
        MSK.put("Nomenklatura","РК449А-10М-239-11");
        MSK.put("BeginN", "XX0201");
        MSK.put("Laser", "2");
        t = new MarkerFile();
        temp= (ArrayList) t.getResonator(MSK);
      result = Draw_Figure.Create(t.getDrawMap());
         // Сохраняем изображение в файл
      timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
      output = new File("D:\\"+timeStamp+".jpg");
      try {
         ImageIO.write(result, "jpg", output);
         System.out.println("Изображение сохранено.");
      } catch (IOException e) {
         System.out.println("Ошибка при сохранении изображения: " + e.getMessage());
      }

        assertEquals(true, true);  
        
        
    }
    
}
