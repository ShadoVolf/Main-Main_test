/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author dima
 */
public class LogErrorTest {
    
    public LogErrorTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of ErrorLog method, of class LogError.
     */
    @Test
    public void testErrorLog() {
        System.out.println("ErrorLog");
        String Mes = "Test message";
        boolean expResult = true;
        LogError log = new LogError();
        boolean result = log.ErrorLog(Mes);
        assertEquals(expResult, result);
    }

    /**
     * Test of ErrorMail method, of class LogError.
     */
    @Test
    public void testErrorMail() {
        System.out.println("ErrorMail");
        String Mes = "TEST MESSAGE";
        boolean expResult = true;
        LogError log = new LogError();
        boolean result = log.ErrorMail(Mes);
        assertEquals(expResult, result);
      
    }
    
}
