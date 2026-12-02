/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

import java.util.HashMap;
import java.util.LinkedHashMap;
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
public class DataConverterTest {
    
    public DataConverterTest() {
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
     * Test of ChangeHashMapToVectorDB method, of class DataConverter.
     */
    @Test
    public void testChangeHashMapToVectorDB() {
        System.out.println("test class: Conveter data function --- ChangeHashMapToVectorDB");
        Vector temp = new Vector(); 
        Vector expResult = new Vector();
        for (int j=0;j<5;j++){
            LinkedHashMap temphash = new LinkedHashMap();
            Vector tempvec = new Vector();
         for (int i=0; i<=10;i++ ){
             temphash.put("test"+String.valueOf(i), String.valueOf(j)+"_"+String.valueOf(i));
             tempvec.addElement(String.valueOf(j)+"_"+String.valueOf(i));
        }
        temp.addElement(temphash);
        expResult.addElement(tempvec);
        }
        Vector result = DataConverter.ChangeHashMapToVectorDB(temp);
        assertEquals(expResult, result);
        
    }
    
}
