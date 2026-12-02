/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

import java.util.Vector;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Dima
 */
public class SplitStringTest {
    
    public SplitStringTest() {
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
     * Test of split method, of class SplitString.
     */
    @Test
    public void testSplit_String_String() {
        System.out.println("split");
        String temp = "VA7365 VA7359 VA7589";
        String symbol = " ";
        Vector expResult = new Vector();
        expResult.addElement("VA7365");
       expResult.addElement("VA7359"); 
       expResult.addElement("VA7589");
        Vector result = SplitString.split(temp, symbol);
        assertEquals(expResult, result);

    }
    
}
