/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

import static Admin.DB.Connect.Connect.getConnection;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.testng.Assert.assertEquals;


/**
 *
 * @author Dima
 */
public class GetElementsArrayTest {
    
    public GetElementsArrayTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
      System.out.println("Test GetElementsArray Class");  
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of GetElements method, of class GetElementsArray.
     */
    @Test
    public void testGetElements() throws Exception {
        System.out.println("GetElements");
        String ID = "1";
        String IDName = "ID";
        Vector Fields = new Vector();
        Fields.addElement("Name");
        String Sort = "ASC";
        GetElementsArray instance = new GetElementsArray("mySql","пользователи");
        Vector expResult = new Vector();
        Vector temp= new Vector();
        temp.addElement("Прокофьев Дмитрий");
        expResult.addElement(temp);
        Vector result = instance.GetElements(ID, IDName, Fields, Sort);
        assertEquals(expResult, result);
    }



    @Test
    public void testGetElementsCount_HashMap() {
        System.out.println("Test GetElements Array class function GetElementsCount");
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        usl.put("Допуск", "Измерения");
        GetElementsArray instance = new GetElementsArray("mySql","пользователи");
        Integer expResult = 26;
        Integer result = instance.GetElementsCount(usl);
        assertEquals(expResult, result);
    }

    /**
     * Test of GetElementsVector method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsVector() throws Exception {
        System.out.println("Test GetElements Array class function GetElementsVector");
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        usl.put("Name", "Прокофьев Дмитрий");
        Vector Fields = null;
        Integer Begin = 0;
        Integer Limit = 0;
         Connection base = null;
        try {
            base = getConnection("mySql");
        } catch (SQLException ex) {
            Logger.getLogger(GetElementsArray.class.getName()).log(Level.SEVERE, null, ex);
        }
        String SortWay = "ASC";
        boolean distinct = false;
        GetElementsArray instance = new GetElementsArray("mySql","пользователи");
        Vector result = instance.GetElementsVector(usl, Fields, Begin, Limit, base, SortWay, distinct);
        Vector result1=(Vector) result.get(0);
        assertTrue(result1.get(0).toString().equals("1"));
    }

    /**
     * Test of GetElementsHashMap method, of class GetElementsArray.
     */

    @Test
    public void testGetElementsHashMap() throws Exception {
        System.out.println("GetElementsHashMap");
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        usl.put("Name", "Прокофьев Дмитрий");
        Vector Fields = null;
        Integer Begin = 0;
        Integer Limit = 0;
        Connection base = null;
        try {
            base = getConnection("mySql");
        } catch (SQLException ex) {
            Logger.getLogger(GetElementsArray.class.getName()).log(Level.SEVERE, null, ex);
        }
        GetElementsArray instance = new GetElementsArray("mySql","пользователи");
        
        Vector result = instance.GetElementsHashMap(usl, Fields, Begin, Limit, base);
        HashMap result1=(HashMap) result.get(0);
        
        assertTrue(result1.get("ID").toString().equals("1"));
    }


    /**
     * Test of GetDistinctElements method, of class GetElementsArray.
     */
    @Test
    public void testGetDistinctElements_HashMap_String() {
        System.out.println("GetDistinctElements");
        HashMap usl = new HashMap();
        usl.put("Sort", "0");
        String ID = "Допуск";
        GetElementsArray instance = new GetElementsArray("mySql","пользователи");

        Vector result = instance.GetDistinctElements(usl, ID);
        
        assertEquals(4, result.size());
    }
    /**
     * Тест метод GetColumnNames, класса GetElementsArray.
     */
    @Test
    public void testGetColumnNames_0args() throws Exception {
        System.out.println("GetColumnNames");
        GetElementsArray instance = new GetElementsArray("mySql","msk_rk");
        ArrayList result = instance.GetColumnNames();
        int countR=result.size();
        assertEquals(countR, 69);
        instance = new GetElementsArray("MSSql","мск");
        result = instance.GetColumnNames();
        countR=result.size();
        assertEquals(countR, 69);
    }
    
}
