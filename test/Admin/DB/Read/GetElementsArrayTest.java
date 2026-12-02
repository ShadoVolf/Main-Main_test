/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Read;

import static Admin.DB.Connect.Connect.getConnection;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
 * @author dima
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
    }
    
    @After
    public void tearDown() {
    }



    /**
     * Test of GetElementsCount method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsCount_HashMap() {
        System.out.println("GetElementsCount");
        HashMap usl = null;
        GetElementsArray instance = null;
        Integer expResult = null;
        Integer result = instance.GetElementsCount(usl);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetArray method, of class GetElementsArray.
     * @throws java.lang.Exception
     */
    @Test
    public void testGetArray() throws Exception {
        System.out.println("GetArray");
        HashMap usl = new HashMap();
        usl.put("Sort", "ID");
        Integer Begin = 0;
        Integer Limit = 10;
        GetElementsArray instance = new GetElementsArray("mySql","пользователи");  
        List Fields = null;
        ArrayList result = instance.GetArray(usl, Fields, Begin, Limit);
        int countrow=result.size();
        assertEquals(countrow, 10);
          
    }
   @Test
    public void testGetArray1() throws Exception {
        System.out.println("GetArrayUSL");
        HashMap usl = new HashMap();
        usl.put("Name", "Прокофьев Дмитрий");
        Integer Begin = 0;
        Integer Limit = 10;
        GetElementsArray instance = new GetElementsArray("mySql","пользователи");  
        List Fields = null;
        ArrayList result = instance.GetArray(usl, Fields, Begin, Limit);
        int countrow=result.size();
        assertEquals(countrow, 1);       
    }
    /**
     * Test of GetElementsVector method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsVector_7args() throws Exception {
        System.out.println("GetElementsVector");
        HashMap usl = null;
        Vector Fields = null;
        Integer Begin = null;
        Integer Limit = null;
        Connection base = null;
        String SortWay = "";
        boolean distinct = false;
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElementsVector(usl, Fields, Begin, Limit, base, SortWay, distinct);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElementsVector method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsVector_3args() {
        System.out.println("GetElementsVector");
        HashMap usl = null;
        Vector Fields = null;
        String SortWay = "";
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElementsVector(usl, Fields, SortWay);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElements method, of class GetElementsArray.
     */
    @Test
    public void testGetElements_4args_1() throws Exception {
        System.out.println("GetElements");
        String ID = "";
        String IDName = "";
        Vector Fields = null;
        String Sort = "";
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElements(ID, IDName, Fields, Sort);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElements method, of class GetElementsArray.
     */
    @Test
    public void testGetElements_4args_2() throws Exception {
        System.out.println("GetElements");
        String ID = "";
        String IDName = "";
        String Field = "";
        String Sort = "";
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElements(ID, IDName, Field, Sort);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetDistinctElements method, of class GetElementsArray.
     */
    @Test
    public void testGetDistinctElements_3args() {
        System.out.println("GetDistinctElements");
        HashMap usl = null;
        String ID = "";
        Connection base = null;
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetDistinctElements(usl, ID, base);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetDistinctElements method, of class GetElementsArray.
     */
    @Test
    public void testGetDistinctElements_HashMap_String() {
        System.out.println("GetDistinctElements");
        HashMap usl = null;
        String ID = "";
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetDistinctElements(usl, ID);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElementsHashMap method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsHashMap_6args_1() throws Exception {
        System.out.println("GetElementsHashMap");
        HashMap usl = null;
        Vector Fields = null;
        Integer Begin = null;
        Integer Limit = null;
        Connection base = null;
        String SortWay = "";
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElementsHashMap(usl, Fields, Begin, Limit, base, SortWay);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetList method, of class GetElementsArray.
     */
    @Test
    public void testGetList() {
        System.out.println("GetList");
        HashMap usl = null;
        String SortWay = "";
        String Field = "";
        GetElementsArray instance = null;
        ArrayList expResult = null;
        ArrayList result = instance.GetList(usl, SortWay, Field);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetTable method, of class GetElementsArray.
     */
    @Test
    public void testGetTable() throws Exception {
        System.out.println("GetTable");
        GetElementsArray instance = null;
        ArrayList expResult = null;
        ArrayList result = instance.GetTable();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetColumnNames method, of class GetElementsArray.
     */
    @Test
    public void testGetColumnNames_0args() throws Exception {
        System.out.println("GetColumnNames");
        GetElementsArray instance = null;
        ArrayList expResult = null;
        ArrayList result = instance.GetColumnNames();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetColumnNames method, of class GetElementsArray.
     */
    @Test
    public void testGetColumnNames_Connection_HashMap() {
        System.out.println("GetColumnNames");
        Connection base = null;
        HashMap usl = null;
        GetElementsArray instance = null;
        HashMap expResult = null;
        HashMap result = instance.GetColumnNames(base, usl);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElementsHashMap method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsHashMap_4args_1() throws Exception {
        System.out.println("GetElementsHashMap");
        String ID = "";
        String IDName = "";
        Vector Fields = null;
        String Sort = "";
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElementsHashMap(ID, IDName, Fields, Sort);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElementsHashMap method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsHashMap_6args_2() throws Exception {
        System.out.println("GetElementsHashMap");
        String ID = "";
        String IDName = "";
        Vector Fields = null;
        String Sort = "";
        Connection base = null;
        String SortWay = "";
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElementsHashMap(ID, IDName, Fields, Sort, base, SortWay);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElementsHashMap method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsHashMap_5args_1() throws Exception {
        System.out.println("GetElementsHashMap");
        String ID = "";
        String IDName = "";
        Vector Fields = null;
        String Sort = "";
        Connection base = null;
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElementsHashMap(ID, IDName, Fields, Sort, base);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElementsHashMapDesc method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsHashMapDesc_4args_1() throws Exception {
        System.out.println("GetElementsHashMapDesc");
        String ID = "";
        String IDName = "";
        Vector Fields = null;
        String Sort = "";
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElementsHashMapDesc(ID, IDName, Fields, Sort);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElementsHashMapAsc method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsHashMapAsc() throws Exception {
        System.out.println("GetElementsHashMapAsc");
        String ID = "";
        String IDName = "";
        Vector Fields = null;
        String Sort = "";
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElementsHashMapAsc(ID, IDName, Fields, Sort);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElementsHashMap method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsHashMap_5args_2() throws Exception {
        System.out.println("GetElementsHashMap");
        HashMap usl = null;
        Vector Fields = null;
        Integer Begin = null;
        Integer Limit = null;
        Connection base = null;
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElementsHashMap(usl, Fields, Begin, Limit, base);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElementsHashMap method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsHashMap_4args_2() throws Exception {
        System.out.println("GetElementsHashMap");
        HashMap usl = null;
        Vector Fields = null;
        Integer Begin = null;
        Integer Limit = null;
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElementsHashMap(usl, Fields, Begin, Limit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetElementsHashMapDesc method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsHashMapDesc_4args_2() throws Exception {
        System.out.println("GetElementsHashMapDesc");
        HashMap usl = null;
        Vector Fields = null;
        Integer Begin = null;
        Integer Limit = null;
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.GetElementsHashMapDesc(usl, Fields, Begin, Limit);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of listNew method, of class GetElementsArray.
     */
    @Test
    public void testListNew_5args() {
        System.out.println("listNew");
        Vector all = null;
        HashMap usl = null;
        Vector index = null;
        Vector index1 = null;
        boolean g = false;
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.listNew(all, usl, index, index1, g);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of listNew method, of class GetElementsArray.
     */
    @Test
    public void testListNew_4args() {
        System.out.println("listNew");
        Vector all = null;
        HashMap usl = null;
        Vector index = null;
        boolean g = false;
        GetElementsArray instance = null;
        Vector expResult = null;
        Vector result = instance.listNew(all, usl, index, g);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of GetCount method, of class GetElementsArray.
     */
    @Test
    public void testGetCount() throws Exception {
         System.out.println("Test GetElements Array class function GetElementsCount");
        GetElementsArray instance = new GetElementsArray("mySql","test");
        Integer expResult = 2;
        Integer result = instance.GetCount(null);
        assertEquals(expResult, result);
    }

    /**
     * Test of GetElementsCount method, of class GetElementsArray.
     */
    @Test
    public void testGetElementsCount() {
        System.out.println("GetElementsCount");
        HashMap usl = null;
        GetElementsArray instance = null;
        Integer expResult = null;
        Integer result = instance.GetElementsCount(usl);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPrimaryKey method, of class GetElementsArray.
     */
    @Test
    public void testGetPrimaryKey() {
        System.out.println("getPrimaryKey");
        GetElementsArray instance = new GetElementsArray("mySql","msk_rk");
        String expResult = "мск";
        String result = instance.getPrimaryKey(null);
        assertEquals(expResult, result);
    }
    
}
