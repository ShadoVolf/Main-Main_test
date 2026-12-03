/*
 * Тест логики класса Login.User.
 * Регрессионный тест: setUserID принимает int (ошибка компиляции
 * PortalApiServlet.java:416 — вызов setUserID(String.valueOf(newId))).
 */
package Login;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 *
 * @author QA
 */
public class UserNGTest {

    @Test
    public void testSetUserIDAcceptsInt() {
        User u = new User();
        u.setUserID(1024);
        Assert.assertEquals(u.getUserID(), 1024);
    }

    @Test
    public void testSetUserIDGeneratedKey() {
        // Сценарий из PortalApiServlet: newId = keys.getInt(1) — примитивный int
        int newId = 1;
        User u = new User();
        u.setUserID(newId);
        Assert.assertEquals(u.getUserID(), newId);
    }

    @Test
    public void testAccessLevel() {
        User u = new User();
        u.setAccessLevel(2);
        Assert.assertEquals(u.getAccessLevel(), 2);
    }

    @Test
    public void testUserFieldsRoundTrip() {
        User u = new User();
        u.setUser("ivanov");
        u.setFName("Иван");
        u.setName("Иванов");
        u.setPName("Иванович");
        u.setOtdel("НПК-2");
        Assert.assertEquals(u.getUser(), "ivanov");
        Assert.assertEquals(u.getFName(), "Иван");
        Assert.assertEquals(u.getName(), "Иванов");
        Assert.assertEquals(u.getPName(), "Иванович");
        Assert.assertEquals(u.getOtdel(), "НПК-2");
    }

    @Test
    public void testUserTablesColumns() {
        // Структура таблицы пользователей: ID первый столбец
        Assert.assertEquals(User.UserTables[0], "ID");
        Assert.assertTrue(User.UserTables.length >= 21);
    }
}
