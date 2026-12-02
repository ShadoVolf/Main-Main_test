/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.DB.Write;

import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.util.ArrayList;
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
     * Test of insert method, of class SaveIntoBase.
     */
    @Test
    public void testInsert_Vector_Vector() throws Exception {
        System.out.println("insert");
        Vector Fields = null;
        Vector Values = null;
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.insert(Fields, Values);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of insertMSSQL method, of class SaveIntoBase.
     */
    @Test
    public void testInsertMSSQL() throws Exception {
        System.out.println("insertMSSQL");
        HashMap Data = null;
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.insertMSSQL(Data);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of insert method, of class SaveIntoBase.
     */
    @Test
    public void testInsert_Vector() throws Exception {
        System.out.println("insert");
        Vector DataV = null;
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.insert(DataV);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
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
    public void testUpdate_HashMap_HashMap() throws Exception {
        System.out.println("update");
        HashMap usl = null;
        HashMap data = null;
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.update(usl, data);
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
     * Test of DeleteAll method, of class SaveIntoBase.
     */
    @Test
    public void testDeleteAll() throws Exception {
        System.out.println("DeleteAll");
        SaveIntoBase instance = null;
        instance.DeleteAll();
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
     * Test of DropTable method, of class SaveIntoBase.
     */
    @Test
    public void testDropTable() throws Exception {
        System.out.println("DropTable");
        SaveIntoBase instance = null;
        instance.DropTable();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of create method, of class SaveIntoBase.
     */
    @Test
    public void testCreate() throws Exception {
        System.out.println("create");
        HashMap data = null;
        String Engine = "";
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.create(data, Engine);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of insert1 method, of class SaveIntoBase.
     */
    @Test
    public void testInsert() throws Exception {
        System.out.println("insert");
        HashMap Data = new HashMap();
        Data.put("ID", "2");
        Data.put("Test", "Insert1");
        SaveIntoBase instance = new SaveIntoBase("mySql","test");
        boolean expResult = true;
        boolean result = instance.insert(Data);
        assertEquals(expResult, result);
    }

    /**
     * Test of insert method, of class SaveIntoBase.
     */
    @Test
    public void testInsert_HashMap() throws Exception {
        System.out.println("insert");
        HashMap Data = null;
        SaveIntoBase instance = null;
        boolean expResult = false;
        boolean result = instance.insert(Data);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of insertByBlockPR method, of class SaveIntoBase.
     */
    @Test
    public void testInsertByBlockPR() throws Exception {
        System.out.println("insertByBlockPR");
        ArrayList dataarray= new ArrayList();
        for (int i=0;i<100;i++){
            HashMap data = new HashMap();
            data.put("ID",String.valueOf(i));
            data.put("Test", "insert"+String.valueOf(i));
            dataarray.add(data);
        }
        SaveIntoBase instance = new SaveIntoBase("mySql","test");
        boolean expResult = true;
        boolean result = instance.insertByBlockPR(dataarray,10);
        assertEquals(expResult, result);
    }
    
}
