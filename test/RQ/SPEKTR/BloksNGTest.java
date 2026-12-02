/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package RQ.SPEKTR;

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
public class BloksNGTest {
    
    public BloksNGTest() {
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
     * Тест метод getWritesBloks_Count, класса Bloks.
     */
    @Test
    public void testGetWritesBloks_Count() {
        System.out.println("getWritesBloks_Count");
        String Msk = "96172";
        int expResult = 12;
        int result = Bloks.getWritesBloks_Count(Msk);
        assertEquals(result, expResult);

    }
    
}
