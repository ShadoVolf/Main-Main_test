/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Data.Parameters;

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
public class FreqNGTest {
    
    public FreqNGTest() {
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
     * Тест метод getFreq, класса Freq.
     */
    @Test
    public void testGetFreq() {
        System.out.println("getFreq");
        String Type = "М";
        Freq instance = new Freq("10000","К");
        String expResult = "10";
        String result = instance.getFreq(Type);
        assertEquals(result, expResult);

    }
    @Test
    public void testGetFreq1() {
        System.out.println("getFreq _1");
        String Type = "К";
        Freq instance = new Freq("10000","К");
        String expResult = "10000";
        String result = instance.getFreq(Type);
        assertEquals(result, expResult);

    } 
    
}
