/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.SyncFiles;

import Admin.DB.Read.GetElementsArray;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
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
public class DBFWriteTest {
    
    public DBFWriteTest() {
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
     * Test of Copy method, of class DBFWrite.
     */
    @Test
    public void testCopy() {
        System.out.println("Copy");
        HashMap FileName= new HashMap();
        FileName.put("Name", "111023-0.DBF");
        FileName.put("Path", "E:\\KH7700_0271");
        FileName.put("MD5", "TEST");
        FileName.put("Size", "11111111");
        FileName.put("ID", "999999999");
        FileName.put("Type", "11");
        DBFWrite instance = new DBFWrite(FileName,"39");
        boolean expResult = true;
        boolean result = instance.Copy();
        GetElementsArray t = new GetElementsArray("mySql","KH7700");
        try {
            HashMap usl = new HashMap();
            usl.put("FileName", "111023-0.DBF");
            ArrayList resultData=t.GetArray(usl, null, 0, 0);
            for (Object list:resultData){
                System.out.println(list);
            }
        } catch (SQLException ex) {
            Logger.getLogger(DBFWriteTest.class.getName()).log(Level.SEVERE, null, ex);
        }
        assertEquals(expResult, result);
       
    }
    
}
