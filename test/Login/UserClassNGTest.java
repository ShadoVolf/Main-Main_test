/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Login;

import java.util.HashMap;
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
public class UserClassNGTest {
    
    public UserClassNGTest() {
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
     * Тест метод listAllUsers, класса UserClass.
     */
    @Test
    public void testListAllUsers() {
        System.out.println("listAllUsers");
        UserClass instance = new UserClass();
        Vector expResult = null;
        Vector result = instance.listAllUsers();
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод findUser, класса UserClass.
     */
    @Test
    public void testFindUser_String_String() {
        System.out.println("findUser");
        String name = "";
        String pass = "";
        UserClass instance = new UserClass();
        User expResult = null;
        User result = instance.findUser(name, pass);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод findUserHashMap, класса UserClass.
     */
    @Test
    public void testFindUserHashMap_String_String() {
        System.out.println("findUserHashMap");
        String name = "";
        String pass = "";
        UserClass instance = new UserClass();
        HashMap expResult = null;
        HashMap result = instance.findUserHashMap(name, pass);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод findUserByLogin, класса UserClass.
     */
    @Test
    public void testFindUserByLogin() {
        System.out.println("findUserByLogin");
        String name = "";
        String pass = "";
        UserClass instance = new UserClass();
        HashMap expResult = null;
        HashMap result = instance.findUserByLogin(name, pass);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод findUser, класса UserClass.
     */
    @Test
    public void testFindUser_String() {
        System.out.println("findUser");
        String barcode = "";
        UserClass instance = new UserClass();
        User expResult = null;
        User result = instance.findUser(barcode);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод findUserHashMap, класса UserClass.
     */
    @Test
    public void testFindUserHashMap_String() {
        System.out.println("findUserHashMap");
        String barcode = "";
        UserClass instance = new UserClass();
        HashMap expResult = null;
        HashMap result = instance.findUserHashMap(barcode);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод findUserEKey, класса UserClass.
     */
    @Test
    public void testFindUserEKey() {
        System.out.println("findUserEKey");
        String key = "";
        UserClass instance = new UserClass();
        HashMap expResult = null;
        HashMap result = instance.findUserEKey(key);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод authorization, класса UserClass.
     */
    @Test
    public void testAuthorization() {
        System.out.println("authorization");
        HashMap data = null;
        UserClass instance = new UserClass();
        HashMap expResult = null;
        HashMap result = instance.authorization(data);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод getUser, класса UserClass.
     */
    @Test
    public void testGetUser() {
        System.out.println("getUser");
        HashMap data = new HashMap();
        data.put("Name", "Прокофьев Дмитрий");
        UserClass instance = new UserClass();
        HashMap result = instance.getUser(data);
        assertEquals(result.get("ID").toString(), "1");

    }

    /**
     * Тест метод getUserRole, класса UserClass.
     */
    @Test
    public void testGetUserRole() {
        System.out.println("getUserRole");
        String UserID = "1";
        UserClass instance = new UserClass();
        HashMap expResult =  new HashMap();
        expResult.put("Контроль маркировки", "1");
        expResult.put("Тестирование серверов", "1");
        HashMap result = instance.getUserRole(UserID);
        assertEquals(result, expResult);
    }

    /**
     * Тест метод HashMapToUser, класса UserClass.
     */
    @Test
    public void testHashMapToUser() {
        System.out.println("HashMapToUser");
        HashMap userhash = null;
        UserClass instance = new UserClass();
        User expResult = null;
        User result = instance.HashMapToUser(userhash);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод UserToHashMap, класса UserClass.
     */
    @Test
    public void testUserToHashMap() {
        System.out.println("UserToHashMap");
        User user = null;
        UserClass instance = new UserClass();
        HashMap expResult = null;
        HashMap result = instance.UserToHashMap(user);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод saveUser, класса UserClass.
     */
    @Test
    public void testSaveUser() {
        System.out.println("saveUser");
        User user = null;
        UserClass instance = new UserClass();
        boolean expResult = false;
        boolean result = instance.saveUser(user);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }

    /**
     * Тест метод getLogin, класса UserClass.
     */
    @Test
    public void testGetLogin() {
        System.out.println("getLogin");
        int login = 0;
        UserClass instance = new UserClass();
        String expResult = "";
        String result = instance.getLogin(login);
        assertEquals(result, expResult);
        // Просмотр списка задач TODO для сгенерированного кода теста и удаление вызова по умолчанию для случаев сбоя.
        fail("\u042d\u0442\u043e\u0442 \u0442\u0435\u0441\u0442 \u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f \u043f\u0440\u043e\u0442\u043e\u0442\u0438\u043f\u043e\u043c.");
    }
    
}
