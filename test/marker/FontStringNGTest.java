/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker;

import marker.FontString;
import java.util.ArrayList;
import java.util.List;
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
public class FontStringNGTest {
    
    public FontStringNGTest() {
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
     * Тест метод GetString, класса FontString.
     */
    @Test
    public void testGetString() {
        System.out.println("GetString");
        FontString instance = new FontString(1,"19");
        String expResult = "TTFONT \"GOST 2930-62 PART 1\",1.000,2,2,0,0";
        List result = instance.GetString();
        assertEquals(result.get(0).toString(), expResult);
        instance = new FontString(1,"40");
        expResult = "Font \"linear\",1.900,1.000,0.850,0";
        result = instance.GetString();
        assertEquals(result.get(0).toString(), expResult);
        
    }

    /**
     * Тест метод getCounter, класса FontString.
     */
    @Test
    public void testGetCounter() {
        System.out.println("getCounter");
        String N = "GF9999";
        String ProductType = "1";
        FontString instance = new FontString(2,"19");
        List expResult = new ArrayList();
        expResult.add("counter 1,9999,99999,1");
        expResult.add("textcounter 1,4,0,1,,,GF");
        List result = instance.getCounter(N, ProductType);
        assertEquals(result, expResult);
    }


    /**
     * Тест метод GetFontType, класса FontString.
     */
    @Test
    public void testGetFontType() {
        System.out.println("GetFontType");
        String Font = "19";
        String expResult = "TTF";
        String result = FontString.GetFontType(Font);
        assertEquals(result, expResult);
        Font = "40";
        expResult = "Vector1";
        result = FontString.GetFontType(Font);
        assertEquals(result, expResult);
    }

   
    
}
