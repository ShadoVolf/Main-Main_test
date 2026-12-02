/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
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
public class UtilityNGTest {
    
    public UtilityNGTest() {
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
     * Тест метод Vector_To_ArrayList, класса Utility.
     */
    @Test
    public void testVector_To_ArrayList() {
        System.out.println("Vector_To_ArrayList");
        Vector data = null;
        String Field = "";
        ArrayList expResult = null;
        ArrayList result = Utility.Vector_To_ArrayList(data, Field);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод ArrayList_To_HashMap, класса Utility.
     */
    @Test
    public void testArrayList_To_HashMap_ArrayList_ArrayList() {
        System.out.println("ArrayList_To_HashMap");
        ArrayList keys = null;
        ArrayList values = null;
        HashMap expResult = null;
        HashMap result = Utility.ArrayList_To_HashMap(keys, values);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод ArrayListToVector, класса Utility.
     */
    @Test
    public void testArrayListToVector() {
        System.out.println("ArrayListToVector");
        ArrayList temp = null;
        Vector expResult = null;
        Vector result = Utility.ArrayListToVector(temp);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод getDBSeparator, класса Utility.
     */
    @Test
    public void testGetDBSeparator() {
        System.out.println("getDBSeparator");
        String DBType = "";
        String[] expResult = null;
        String[] result = Utility.getDBSeparator(DBType);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод getKeyByValue, класса Utility.
     */
    @Test
    public void testGetKeyByValue() {
        System.out.println("getKeyByValue");
        //Map<T, E> map = null;
        //Object value = null;
        //Object expResult = null;
        //Object result = Utility.getKeyByValue(map, value);
        //assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод ArrayList_To_HashMap, класса Utility.
     */
    @Test
    public void testArrayList_To_HashMap_List_String() {
        System.out.println("ArrayList_To_HashMap");
        List Data = null;
        String Field = "";
        HashMap expResult = null;
        HashMap result = Utility.ArrayList_To_HashMap(Data, Field);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод changetype, класса Utility.
     */
    @Test
    public void testChangetype() {
        System.out.println("changetype");
        double t = 10000.00;
        String expResult = "10000";
        String result = Utility.changetype(t);
        assertEquals(result, expResult);
    }
    
}
