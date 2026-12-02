/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import static org.testng.Assert.*;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 *
 * @author dima
 */
public class DataNGTest {
    
    public DataNGTest() {
    }

    @BeforeClass
    public static void setUpClass() throws Exception {
    }

    @AfterClass
    public static void tearDownClass() throws Exception {
    }

    @BeforeMethod
    public void setUpMethod() throws Exception {
    }

    @AfterMethod
    public void tearDownMethod() throws Exception {
    }

    /**
     * Тест метод getResonatorData, класса Data.
     */
    @Test
    public void testGetResonatorData() {
        System.out.println("getResonatorData");
        String Nomenklatura = "РК386М-4ВН-20000К-В";
        Data instance = new Data();
        String expResult = "20000К-В";
        HashMap result = instance.getResonatorData(Nomenklatura);
        assertEquals(result.get("текстМаркировки"), expResult);
     
    }

    /**
     * Тест метод getData, класса Data.
     */
    @Test
    public void testGetData() {
        System.out.println("getData");
        HashMap MSK = new HashMap();
        MSK.put("MSK","23-2175");
        MSK.put("Nomenklatura","РК546Н-135,1644М-IT");
        Data instance = new Data();
        String expResult = "7944";
        HashMap result = instance.getData(MSK);
        assertEquals(result.get("КодНоменклатуры"), expResult);
       
    }

    /**
     * Тест метод getText, класса Data.
     */
    @Test
    public void testGetText() {
        System.out.println("getText");
        HashMap MSK = new HashMap();
        MSK.put("MSK","23-2175");
        MSK.put("Nomenklatura","РК546Н-135,1644М-IT");
        Data instance = new Data();
        List expResult = new ArrayList();
        expResult.add("РК546Н-IT");
        expResult.add("135,1644М");
        List result = instance.getText(MSK);
        assertEquals(result, expResult);
       
    }
    
}
