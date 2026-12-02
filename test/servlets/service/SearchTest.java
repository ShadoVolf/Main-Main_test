/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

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
 * @author Dima
 */
public class SearchTest {
    
    public SearchTest() {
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
     * Test of SearchSimple method, of class Search.
     */
    @Test
    public void testSearchSimple() {
        System.out.println("SearchSimple");
        Vector data = new Vector();
        HashMap temp = new HashMap();
        temp.put("MSK", "17-7351");
        data.addElement(temp);
        HashMap temp1 = new HashMap();
        temp1.put("MSK", "17-7350");
        data.addElement(temp1);
        HashMap base = new HashMap();
        base.put("DB", "mySql");
        base.put("Table", "marker");
        Vector Fields = null;
        
        String Sort = "MSK";
        Search instance = new Search();
        Vector result = instance.SearchSimple(data, base, Fields, Sort);
        assertTrue(result.size()==2);

    }

    /**
     * Test of SearchByN method, of class Search.
     */
    @Test
    public void testSearchByN() {
        System.out.println("SearchByN");
        Vector data = new Vector();
        data.addElement("ZK8591");
        data.addElement("KS5010");
        data.addElement("KS5116");
        HashMap base = new HashMap();
        base.put("DB", "mySql");
        base.put("Table", "marker");
        Vector Fields = null;
        Search instance = new Search();
        Vector result = instance.SearchByN(data, base, Fields);
        System.out.println(result);
        assertTrue(result.size()==3);

    }
    
}
