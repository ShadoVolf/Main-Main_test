/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package MSK.RQ;

import java.util.HashMap;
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
public class MSKNGTest {
    
    public MSKNGTest() {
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
     * Тест метод getMsk, класса MSK.
     */
    @Test
    public void testGetMsk() {
        System.out.println("getMsk");
        String msk = "22-4653";
        boolean Code = false;
        HashMap result = MSK.getMsk(msk, Code);
        assertEquals(result.get("мскРеал"), msk);
 
    }

    /**
     * Тест метод getMskCode, класса MSK.
     */
    @Test
    public void testGetMskCode() {
        System.out.println("getMskCode");
        String Msk = "22-4653";
        int expResult = 90345;
        int result = MSK.getMskCode(Msk);
        assertEquals(result, expResult);

    }

    /**
     * Тест метод getMskCount_100, класса MSK.
     */
    @Test
    public void testGetMskCount_100() {
        System.out.println("getMskCount_100");
        String msk = "90345";
        int expResult = 12;
        int result = MSK.getMskCount_100(msk);
        assertEquals(result, expResult);

    }

    /**
     * Тест метод edit_MSK_RQ_Count, класса MSK.
     */
    @Test
    public void testEdit_MSK_RQ_Count() {
        System.out.println("edit_MSK_RQ_Count");
        String M = "22-4653";
        boolean expResult = true;
        boolean result = MSK.edit_MSK_RQ_Count(M);
        assertEquals(result, expResult);
   
    }

  

    /**
     * Тест метод test_MSK_RQ, класса MSK.
     */
    @Test
    public void testTest_MSK_RQ_String() {
        System.out.println("test_MSK_RQ");
        String msk = "22-4798";
        boolean expResult = true;
        boolean result = MSK.test_MSK_RQ(msk);
        assertEquals(result, expResult);
    }

    /**
     * Тест метод close_MSK_RQ, класса MSK.
     */
    @Test
    public void testClose_MSK_RQ() {
        System.out.println("close_MSK_RQ");
        String Msk = "22-4653";
        boolean expResult = true;
        boolean result = MSK.close_MSK_RQ(Msk);
        assertEquals(result, expResult);
 
    }
    
}
