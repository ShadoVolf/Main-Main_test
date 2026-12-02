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
public class MailTest {
    
    public MailTest() {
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
     * Test of sendText method, of class Mail.
     */
    @Test
    public void testSendText() {
        System.out.println("sendText");
        String Server = "172.16.20.20";
        String adress = "root@npk2.morion";
        String Name = "dima@npk2.morion";
        String Subject = "Test";
        String MessageText = "test";
        boolean expResult = true;
        Mail m = new Mail();
        boolean result = m.sendText(Server, adress, Name, Subject, MessageText);
        assertEquals(expResult, result);
    }
    
}
