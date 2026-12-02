/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

import java.util.HashMap;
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
public class ServersTest {
    
    public ServersTest() {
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
     * Test of ApplicationTest method, of class Servers.
     */
    @Test
    public void testApplicationTest() {
        System.out.println("ApplicationTest");
        boolean expResult = false;
        Servers s  =new Servers();
        boolean result = s.ApplicationTest();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getServerID method, of class Servers.
     */
    @Test
    public void testGetServerID() {
        System.out.println("getServerID");
        int expResult = 0;
        Servers s  =new Servers();
        int result = s.getServerID();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getIPLocal method, of class Servers.
     */
    @Test
    public void testGetIPLocal() {
        System.out.println("getIPLocal");
        String expResult = "";
        Servers s  =new Servers();
        String result = s.getIPLocal();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getActiveServer method, of class Servers.
     */
    @Test
    public void testGetActiveServer() {
        System.out.println("getActiveServer");
        String Type = "Aplication";
        Servers s  =new Servers();
        HashMap result = s.getActiveServer(Type);
        assertTrue(result.size()>0);
  
    }
    
}
