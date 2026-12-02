/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Vector;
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
public class SaveIntoBaseTest {
    
    public SaveIntoBaseTest() {
    }

    @BeforeClass
    public static void setUpClass() throws Exception {
    }

    @AfterClass
    public static void tearDownClass() throws Exception {
    }

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }
    
    /**
     * Test of update method, of class SaveIntoBase.
     */
    @Test
    public void testUpdate_HashMap_HashMap() throws Exception {
        System.out.println("update");
        HashMap usl = new HashMap();
        usl.put("ID", "1");
        HashMap data = new HashMap();
        data.put("Test", "Test");
        SaveIntoBase instance = new SaveIntoBase("mySql","Test");
        boolean expResult = true;
        boolean result = instance.update(usl, data);
        assertEquals(expResult, result);
    }


    /**
     * Test of update method, of class SaveIntoBase.
     */
    @Test
    public void testUpdate_4args() throws Exception {
        System.out.println("update_1");
        String id = "ID";
        String idValue = "1";
        Vector Fields =  new Vector();
        Fields.addElement("Test");
        Vector Values = new Vector();
        Values.addElement("test2");
        SaveIntoBase instance = new SaveIntoBase("mySql","Test");
        boolean expResult = true;
        boolean result = instance.update(id, idValue, Fields, Values);
        assertEquals(expResult, result);
    }

    /**
     * Test of insert method, of class SaveIntoBase.
     */
    @Test
    public void testInsert_Vector_Vector() throws Exception {
        System.out.println("insert VV");
        Vector Fields = new Vector();
        Fields.addElement("ID");
        Fields.addElement("Test");
        Vector Values = new Vector();
        Values.addElement("4");
        Values.addElement("InsertVV");
        SaveIntoBase instance = new SaveIntoBase("mySql","Test");
        boolean expResult = true;
        boolean result = instance.insert(Fields, Values);
        assertEquals(expResult, result);
    }

    /**
     * Test of insert method, of class SaveIntoBase.
     */
    @Test
    public void testInsert_HashMap() throws Exception {
        System.out.println("insert");
        HashMap Data = new HashMap();
        Data.put("ID", "2");
        Data.put("Test", "Insert1");
        SaveIntoBase instance = new SaveIntoBase("mySql","Test");
        boolean expResult = true;
        boolean result = instance.insert(Data);
        assertEquals(expResult, result);
    }

    /**
     * Test of insert method, of class SaveIntoBase.
     */
    @Test
    public void testInsert_Vector() throws Exception {
        System.out.println("insert Vector");
        Vector DataV = new Vector();
         HashMap Data = new HashMap();
        Data.put("ID", "3");
        Data.put("Test", "Insert_V");
        DataV.addElement(Data);
        SaveIntoBase instance = new SaveIntoBase("mySql","Test");
        boolean expResult = true;
        boolean result = instance.insert(DataV);
        assertEquals(expResult, result);
      
    }
    /**
     * Test of create method, of class SaveIntoBase.
     */
    @Test
    public void testCreate() throws Exception {
        System.out.println("create");
        HashMap data = new HashMap();
        data.put("ID", "INTEGER(11)");
        data.put("Test", "CHAR(20)");
        SaveIntoBase instance = new SaveIntoBase("mySql","Test2");
        boolean expResult = true;
        boolean result = instance.create(data,"HEAP");
        assertEquals(expResult, result);
    }

    /**
     * Test of insertByBlock method, of class SaveIntoBase.
     */
    @Test
    public void testInsertByBlock() throws Exception {
        System.out.println("insertByBlock");
        Vector Data = null;
        int BlockSize = 0;
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.insertByBlock(Data, BlockSize);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of insert method, of class SaveIntoBase.
     */
    @Test
    public void testInsert_3args_1() throws Exception {
        System.out.println("insert");
        HashMap Data = null;
        InputStream file = null;
        String Field = "";
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.insert(Data, file, Field);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of insert method, of class SaveIntoBase.
     */
    @Test
    public void testInsert_3args_2() throws Exception {
        System.out.println("insert");
        HashMap Data = null;
        File file = null;
        String Field = "";
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.insert(Data, file, Field);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of insert method, of class SaveIntoBase.
     */
    @Test
    public void testInsert_5args() throws Exception {
        System.out.println("insert");
        Vector source_Fields = null;
        Vector out_Fields = null;
        String source = "";
        String out = "";
        HashMap usl = null;
        SaveIntoBase instance = null;
        instance.insert(source_Fields, out_Fields, source, out, usl);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of update method, of class SaveIntoBase.
     */
    @Test
    public void testUpdate_4args_1() throws Exception {
        System.out.println("update");
        HashMap Fields = null;
        String source = "";
        String out = "";
        HashMap usl = null;
        SaveIntoBase instance = null;
        instance.update(Fields, source, out, usl);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of delete method, of class SaveIntoBase.
     */
    @Test
    public void testDelete_String_String() throws Exception {
        System.out.println("delete");
        String id = "";
        String idValue = "";
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.delete(id, idValue);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of delete method, of class SaveIntoBase.
     */
    @Test
    public void testDelete_HashMap() throws Exception {
        System.out.println("delete");
        HashMap usl = null;
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.delete(usl);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of update method, of class SaveIntoBase.
     */
    @Test
    public void testUpdate_4args_2() throws Exception {
        System.out.println("update");
        String id = "";
        String idValue = "";
        Vector Fields = null;
        Vector Values = null;
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.update(id, idValue, Fields, Values);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of update method, of class SaveIntoBase.
     */
    @Test
    public void testUpdate_3args() throws Exception {
        System.out.println("update");
        HashMap usl = null;
        HashMap data = null;
        Connection base = null;
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.update(usl, data, base);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of Trancate method, of class SaveIntoBase.
     */
    @Test
    public void testTrancate() throws Exception {
        System.out.println("Trancate");
        SaveIntoBase instance = null;
        instance.Trancate();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of CreateTable method, of class SaveIntoBase.
     */
    @Test
    public void testCreateTable() throws Exception {
        System.out.println("CreateTable");
        String Name = "DEPARTMENT";
        SaveIntoBase instance = new SaveIntoBase("mySql","TestTablesSql");
        SaveIntoBase test= new SaveIntoBase("mySql",Name);
        test.DropTable();
        instance.CreateTable(Name);
        GetElementsArray t= new GetElementsArray("mySql",Name);
        int count=t.GetElementsCount(null);
        assertEquals(count, 4);
    }


 
    
}
